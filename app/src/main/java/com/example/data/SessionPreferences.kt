package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "airprop_session")

data class SessionState(
  val isAuthenticated: Boolean = false,
  val rememberMe: Boolean = false,
  val savedEmail: String = "",
  val registeredEmail: String = "",
  val registeredPassword: String = "",
  val accessToken: String = "",
)

class SessionPreferences internal constructor(
  private val dataStore: DataStore<Preferences>,
) {
  constructor(context: Context) : this(context.dataStore)

  private object Keys {
    val IS_AUTHENTICATED = booleanPreferencesKey("is_authenticated")
    val REMEMBER_ME = booleanPreferencesKey("remember_me")
    val SAVED_EMAIL = stringPreferencesKey("saved_email")
    val REGISTERED_EMAIL = stringPreferencesKey("registered_email")
    val REGISTERED_PASSWORD = stringPreferencesKey("registered_password")
    val ACCESS_TOKEN = stringPreferencesKey("access_token")
  }

  val sessionFlow: Flow<SessionState> = dataStore.data.map { prefs ->
    SessionState(
      isAuthenticated = prefs[Keys.IS_AUTHENTICATED] ?: false,
      rememberMe = prefs[Keys.REMEMBER_ME] ?: false,
      savedEmail = prefs[Keys.SAVED_EMAIL].orEmpty(),
      registeredEmail = prefs[Keys.REGISTERED_EMAIL].orEmpty(),
      registeredPassword = prefs[Keys.REGISTERED_PASSWORD].orEmpty(),
      accessToken = prefs[Keys.ACCESS_TOKEN].orEmpty(),
    )
  }

  suspend fun setAuthenticated(authenticated: Boolean, rememberMe: Boolean, email: String, accessToken: String? = null) {
    dataStore.edit { prefs ->
      prefs[Keys.IS_AUTHENTICATED] = authenticated
      prefs[Keys.REMEMBER_ME] = rememberMe
      if (rememberMe) {
        prefs[Keys.SAVED_EMAIL] = email
      }
      if (accessToken != null) prefs[Keys.ACCESS_TOKEN] = accessToken
      if (!authenticated) prefs.remove(Keys.ACCESS_TOKEN)
    }
  }

  suspend fun registerAdminCredentials(email: String, password: String, accessToken: String? = null) {
    dataStore.edit { prefs ->
      prefs[Keys.REGISTERED_EMAIL] = email
      prefs[Keys.REGISTERED_PASSWORD] = password
      prefs[Keys.SAVED_EMAIL] = email
      prefs[Keys.IS_AUTHENTICATED] = true
      prefs[Keys.REMEMBER_ME] = true
      if (accessToken != null) prefs[Keys.ACCESS_TOKEN] = accessToken
    }
  }

  suspend fun saveAccessToken(token: String) {
    dataStore.edit { prefs -> prefs[Keys.ACCESS_TOKEN] = token }
  }

  suspend fun updatePassword(email: String, newPassword: String) {
    dataStore.edit { prefs ->
      prefs[Keys.REGISTERED_EMAIL] = email
      prefs[Keys.REGISTERED_PASSWORD] = newPassword
    }
  }

  suspend fun signOut() {
    dataStore.edit { prefs ->
      prefs[Keys.IS_AUTHENTICATED] = false
    }
  }

  val notificationPrefsFlow: Flow<NotificationPreferencesState> = dataStore.data.map { prefs ->
    NotificationPreferencesState(
      pushEnabled = prefs[NotifKeys.PUSH] ?: true,
      emailEnabled = prefs[NotifKeys.EMAIL] ?: true,
      leadAssignmentAlerts = prefs[NotifKeys.LEAD_ASSIGNMENT] ?: true,
      invitationAlerts = prefs[NotifKeys.INVITATION] ?: true,
      siteVisitReminders = prefs[NotifKeys.SITE_VISIT] ?: true,
      followUpReminders = prefs[NotifKeys.FOLLOW_UP] ?: true,
      transactionUpdates = prefs[NotifKeys.TRANSACTION] ?: true,
      commissionUpdates = prefs[NotifKeys.COMMISSION] ?: true,
    )
  }

  suspend fun saveNotificationPreferences(state: NotificationPreferencesState) {
    dataStore.edit { prefs ->
      prefs[NotifKeys.PUSH] = state.pushEnabled
      prefs[NotifKeys.EMAIL] = state.emailEnabled
      prefs[NotifKeys.LEAD_ASSIGNMENT] = state.leadAssignmentAlerts
      prefs[NotifKeys.INVITATION] = state.invitationAlerts
      prefs[NotifKeys.SITE_VISIT] = state.siteVisitReminders
      prefs[NotifKeys.FOLLOW_UP] = state.followUpReminders
      prefs[NotifKeys.TRANSACTION] = state.transactionUpdates
      prefs[NotifKeys.COMMISSION] = state.commissionUpdates
    }
  }

  private object NotifKeys {
    val PUSH = booleanPreferencesKey("notif_push")
    val EMAIL = booleanPreferencesKey("notif_email")
    val LEAD_ASSIGNMENT = booleanPreferencesKey("notif_lead_assignment")
    val INVITATION = booleanPreferencesKey("notif_invitation")
    val SITE_VISIT = booleanPreferencesKey("notif_site_visit")
    val FOLLOW_UP = booleanPreferencesKey("notif_follow_up")
    val TRANSACTION = booleanPreferencesKey("notif_transaction")
    val COMMISSION = booleanPreferencesKey("notif_commission")
  }
}

data class NotificationPreferencesState(
  val pushEnabled: Boolean = true,
  val emailEnabled: Boolean = true,
  val leadAssignmentAlerts: Boolean = true,
  val invitationAlerts: Boolean = true,
  val siteVisitReminders: Boolean = true,
  val followUpReminders: Boolean = true,
  val transactionUpdates: Boolean = true,
  val commissionUpdates: Boolean = true,
)

