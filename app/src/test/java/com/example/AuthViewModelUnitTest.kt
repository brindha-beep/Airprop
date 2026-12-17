package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.AirPropDao
import com.example.data.AirPropRepository
import com.example.data.CompanyProfileEntity
import com.example.data.SessionPreferences
import com.example.data.TeamMemberInviteEntity
import com.example.ui.auth.AuthViewModel
import java.io.File
import java.lang.reflect.Proxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelUnitTest {

  @get:Rule
  val tempFolder = TemporaryFolder()

  private val testDispatcher = UnconfinedTestDispatcher()
  private lateinit var prefsFile: File
  private lateinit var savedProfile: MutableStateFlow<CompanyProfileEntity?>
  private lateinit var savedInvites: MutableStateFlow<List<TeamMemberInviteEntity>>
  private lateinit var repository: AirPropRepository

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    prefsFile = tempFolder.newFile("airprop_session_test.preferences_pb")
    savedProfile = MutableStateFlow(null)
    savedInvites = MutableStateFlow(emptyList())

    val daoProxy = Proxy.newProxyInstance(
      AirPropDao::class.java.classLoader,
      arrayOf(AirPropDao::class.java),
    ) { _, method, args ->
      when (method.name) {
        "getCompanyProfile" -> savedProfile
        "getAllTeamInvites" -> savedInvites
        "upsertCompanyProfile", "updateCompanyProfile" -> {
          savedProfile.value = args?.get(0) as? CompanyProfileEntity
          Unit
        }
        "insertTeamInvite" -> {
          val invite = args?.get(0) as TeamMemberInviteEntity
          savedInvites.value = savedInvites.value + invite
          1L
        }
        "getCompanyProfileCount" -> if (savedProfile.value == null) 0 else 1
        "getTeamInviteCount" -> savedInvites.value.size
        else -> when {
          method.name.startsWith("get") && method.returnType.name.contains("Flow") -> emptyFlow<List<Any>>()
          method.name.startsWith("get") -> 1
          method.name.startsWith("insert") -> 1L
          else -> Unit
        }
      }
    } as AirPropDao

    val dataStore = PreferenceDataStoreFactory.create(produceFile = { prefsFile })
    val sessionPreferences = SessionPreferences(dataStore)
    repository = AirPropRepository(daoProxy, sessionPreferences)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private suspend fun awaitLoaded(vm: AuthViewModel) {
    withContext(Dispatchers.Default) {
      withTimeout(3000) {
        vm.isSessionLoaded.first { it }
      }
    }
  }

  @Test
  fun initialSession_isUnauthenticated_andLoadedFlagBecomesTrue() = runTest {
    val vm = AuthViewModel(repository)
    awaitLoaded(vm)

    assertTrue(vm.isSessionLoaded.value)
    assertFalse(vm.sessionState.value.isAuthenticated)
  }

  @Test
  fun onboardingValidation_andCompletion_savesAdminCredentialsAndPersistsSessionAcrossRestart() = runTest {
    val vm = AuthViewModel(repository)
    awaitLoaded(vm)

    // Step 1: Company Setup validation
    var step1Valid = false
    vm.validateCompanyStepAndContinue { step1Valid = true }
    assertFalse(step1Valid)
    assertNotNull(vm.onboardingState.value.companyError)

    vm.updateOnboarding {
      it.copy(
        companyName = "Springreen Realty",
        businessType = "Real Estate Brokerage",
        companyEmail = "hello@springreen.in",
        contactNumber = "9820012345",
        businessAddress = "BKC Tower 4",
        city = "Mumbai",
        state = "Maharashtra",
        pinCode = "400051",
      )
    }
    vm.validateCompanyStepAndContinue { step1Valid = true }
    assertTrue(step1Valid)

    // Step 2: Admin Setup validation (weak password rejected)
    var step2Valid = false
    vm.updateOnboarding {
      it.copy(
        adminFullName = "Brindha Admin",
        adminEmail = "brindha@springreen.in",
        adminPassword = "weak",
        adminConfirmPassword = "weak",
      )
    }
    vm.validateAdminStepAndContinue { step2Valid = true }
    assertFalse(step2Valid)
    assertNotNull(vm.onboardingState.value.adminError)

    vm.updateOnboarding {
      it.copy(
        adminPassword = "Password#2026",
        adminConfirmPassword = "Password#2026",
      )
    }
    vm.validateAdminStepAndContinue { step2Valid = true }
    assertTrue(step2Valid)
    assertNull(vm.onboardingState.value.adminError)

    // Step 3: Company Details validation
    var step3Valid = false
    vm.updateOnboarding {
      it.copy(
        registrationType = "RERA & GSTIN",
        registrationNumber = "A51800099999",
        teamSize = "11–25 Employees",
        companyFocus = "Residential & Commercial",
      )
    }
    vm.validateCompanyDetailsAndContinue { step3Valid = true }
    assertTrue(step3Valid)

    // Step 5 -> Complete onboarding & persist session
    val completed = kotlinx.coroutines.CompletableDeferred<Unit>()
    vm.completeWorkspaceOnboarding(sendCurrentMember = false) { completed.complete(Unit) }
    withContext(Dispatchers.Default) {
      withTimeout(3000) {
        completed.await()
        vm.sessionState.first { it.isAuthenticated }
      }
    }
    assertTrue(completed.isCompleted)

    // Check CompanyProfileEntity & DataStore session
    assertEquals("Springreen Realty", savedProfile.value?.companyName)
    assertEquals("Brindha Admin", savedProfile.value?.adminName)
    assertEquals("brindha@springreen.in", savedProfile.value?.adminEmail)

    val session = repository.session.first()
    assertTrue(session.isAuthenticated)
    assertEquals("brindha@springreen.in", session.registeredEmail)
    assertEquals("Password#2026", session.registeredPassword)

    // Simulate full app restart with a brand new AuthViewModel reading from the same DataStore
    val restartedVm = AuthViewModel(repository)
    awaitLoaded(restartedVm)

    assertTrue(restartedVm.isSessionLoaded.value)
    assertTrue(restartedVm.sessionState.value.isAuthenticated)
    assertEquals("brindha@springreen.in", restartedVm.sessionState.value.savedEmail)

    // Sign out clears authenticated session
    val signedOut = kotlinx.coroutines.CompletableDeferred<Unit>()
    restartedVm.signOut { signedOut.complete(Unit) }
    withContext(Dispatchers.Default) {
      withTimeout(3000) {
        signedOut.await()
        restartedVm.sessionState.first { !it.isAuthenticated }
      }
    }
    assertTrue(signedOut.isCompleted)
    assertFalse(restartedVm.sessionState.value.isAuthenticated)
  }

  @Test
  fun forgotPassword_andResetLinkConfirmation_resendAndResetPasswordWork() = runTest {
    val vm = AuthViewModel(repository)
    awaitLoaded(vm)

    var linkSent = false
    vm.onForgotEmailChanged("brindha@springreen.in")
    vm.submitForgotPassword { linkSent = true }
    assertTrue(linkSent)
    assertEquals("brindha@springreen.in", vm.forgotState.value.resetTargetEmail)

    vm.resendResetLink()
    assertTrue(vm.forgotState.value.confirmationBanner?.contains("brindha@springreen.in") == true)

    var resetDone = false
    vm.onNewPasswordChanged("NewPass99")
    vm.onConfirmNewPasswordChanged("NewPass99")
    vm.submitResetPassword { resetDone = true }
    withContext(Dispatchers.Default) {
      withTimeout(3000) {
        repository.session.first { it.registeredPassword == "NewPass99" }
      }
    }
    assertTrue(resetDone)

    val session = repository.session.first()
    assertEquals("brindha@springreen.in", session.registeredEmail)
    assertEquals("NewPass99", session.registeredPassword)
  }
}
