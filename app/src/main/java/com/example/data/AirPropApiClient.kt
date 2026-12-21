package com.example.data

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.json.JSONException
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AirPropApiException(
  message: String,
  val statusCode: Int? = null,
  cause: Throwable? = null,
) : IOException(message, cause)

class AirPropApiClient(
  private val contentResolver: ContentResolver,
  baseUrl: String,
) {
  private val apiBaseUrl = baseUrl.trimEnd('/') + "/"
  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(45, TimeUnit.SECONDS)
    .writeTimeout(45, TimeUnit.SECONDS)
    .build()

  suspend fun login(email: String, password: String): JSONObject =
    postJson("auth/login", JSONObject().put("email", email).put("password", password))

  suspend fun register(email: String, password: String, fullName: String, companyProfile: JSONObject): JSONObject =
    postJson(
      "auth/register",
      JSONObject()
        .put("email", email)
        .put("password", password)
        .put("full_name", fullName)
        .put("company_profile", companyProfile),
    )

  suspend fun getCompanyProfile(token: String): JSONObject =
    getJson("company/profile", token)

  suspend fun saveCompanyProfile(token: String, profile: JSONObject): JSONObject =
    requestJson("PUT", "company/profile", token, profile)

  suspend fun saveProfile(
    token: String,
    profileType: String,
    externalId: String,
    profile: JSONObject,
  ): JSONObject =
    requestJson(
      "PUT",
      "profiles/${Uri.encode(profileType)}/${Uri.encode(externalId)}",
      token,
      JSONObject().put("profile_data", profile),
    )

  suspend fun listProfiles(token: String, profileType: String): List<JSONObject> {
    val allProfiles = mutableListOf<JSONObject>()
    var offset = 0
    do {
      val response = request(
        "GET",
        "records/${Uri.encode(profileType)}?limit=$PROFILE_PAGE_SIZE&offset=$offset",
        token,
      )
      val page = org.json.JSONArray(response)
      repeat(page.length()) { index -> allProfiles += page.getJSONObject(index) }
      offset += page.length()
    } while (page.length() == PROFILE_PAGE_SIZE)
    return allProfiles
  }

  suspend fun deleteProfile(token: String, profileType: String, externalId: String) {
    request(
      "DELETE",
      "records/${Uri.encode(profileType)}/${Uri.encode(externalId)}",
      token,
    )
  }

  suspend fun getDashboard(token: String): JSONObject =
    getJson("dashboard", token)

  suspend fun getAnalytics(token: String): JSONObject =
    getJson("analytics", token)

  suspend fun createTeamInvitation(token: String, payload: JSONObject): JSONObject =
    requestJson("POST", "team/invitations", token, payload)

  suspend fun listEmployees(token: String): List<JSONObject> {
    val response = request("GET", "team/employees", token)
    val array = org.json.JSONArray(response)
    return List(array.length()) { index -> array.getJSONObject(index) }
  }

  suspend fun updateEmployee(token: String, employeeId: Int, payload: JSONObject): JSONObject =
    requestJson("PUT", "team/employees/$employeeId", token, payload)

  suspend fun deactivateEmployee(token: String, employeeId: Int) {
    request("DELETE", "team/employees/$employeeId", token)
  }

  suspend fun uploadImage(
    token: String,
    uriString: String,
    kind: String,
    profileType: String,
    externalId: String,
  ): JSONObject = withContext(Dispatchers.IO) {
    val uri = Uri.parse(uriString)
    if (uri.scheme == "http" || uri.scheme == "https") {
      return@withContext JSONObject().put("url", uriString)
    }
    val contentType = contentResolver.getType(uri)
      ?: throw AirPropApiException("The selected image type could not be determined.")
    val imageBytes = readBoundedImage(uri)
    val fileName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf(String::isNotBlank) ?: "upload"
    val multipart = MultipartBody.Builder()
      .setType(MultipartBody.FORM)
      .addFormDataPart(
        "file",
        fileName,
        imageBytes.toRequestBody(contentType.toMediaTypeOrNull()),
      )
      .build()
    val query = "media?kind=${Uri.encode(kind)}&profile_type=${Uri.encode(profileType)}&external_id=${Uri.encode(externalId)}"
    val response = execute(
      Request.Builder()
        .url(apiBaseUrl + query)
        .header("Authorization", "Bearer $token")
        .post(multipart)
        .build(),
    )
    JSONObject(response)
  }

  suspend fun deleteCompanyLogo(token: String) {
    request("DELETE", "company/logo", token)
  }

  suspend fun deleteImage(token: String, imageUrl: String) {
    val mediaId = Uri.parse(imageUrl).lastPathSegment
      ?.substringBefore('?')
      ?.takeIf(String::isNotBlank)
      ?: throw AirPropApiException("The selected image URL is invalid.")
    request("DELETE", "media/${Uri.encode(mediaId)}", token)
  }

  private suspend fun postJson(path: String, payload: JSONObject): JSONObject =
    requestJson("POST", path, null, payload)

  private suspend fun getJson(path: String, token: String): JSONObject =
    JSONObject(request("GET", path, token))

  private suspend fun requestJson(method: String, path: String, token: String?, payload: JSONObject): JSONObject =
    JSONObject(request(method, path, token, payload))

  private suspend fun request(
    method: String,
    path: String,
    token: String?,
    payload: JSONObject? = null,
  ): String {
    val requestBuilder = Request.Builder().url(apiBaseUrl + path)
    if (!token.isNullOrBlank()) requestBuilder.header("Authorization", "Bearer $token")
    val body = payload?.toString()?.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
    requestBuilder.method(method, body)
    return execute(requestBuilder.build())
  }

  private suspend fun execute(request: Request): String = withContext(Dispatchers.IO) {
    val response = try {
      httpClient.newCall(request).execute()
    } catch (error: IOException) {
      throw AirPropApiException("Could not reach the AirProp server. Check the API URL and network connection.", cause = error)
    }
    response.use {
      val body = it.body?.string().orEmpty()
      if (!it.isSuccessful) {
        val detail = try {
          JSONObject(body).optString("detail")
        } catch (_: JSONException) {
          null
        }
        throw AirPropApiException(
          detail?.takeIf(String::isNotBlank) ?: "AirProp server returned HTTP ${it.code}.",
          it.code,
        )
      }
      body
    }
  }

  private fun readBoundedImage(uri: Uri): ByteArray {
    val input = contentResolver.openInputStream(uri)
      ?: throw AirPropApiException("The selected image could not be opened.")
    input.use { stream ->
      val output = ByteArrayOutputStream()
      val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
      var totalBytes = 0
      while (true) {
        val count = stream.read(buffer)
        if (count < 0) break
        totalBytes += count
        if (totalBytes > MAX_UPLOAD_BYTES) {
          throw AirPropApiException("Images must be 20 MiB or smaller.")
        }
        output.write(buffer, 0, count)
      }
      if (totalBytes == 0) throw AirPropApiException("The selected image is empty.")
      return output.toByteArray()
    }
  }

  private companion object {
    const val MAX_UPLOAD_BYTES = 20 * 1024 * 1024
    const val PROFILE_PAGE_SIZE = 200
  }
}
