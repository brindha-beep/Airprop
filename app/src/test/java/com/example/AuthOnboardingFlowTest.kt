package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AirPropDatabase
import com.example.data.AirPropRepository
import com.example.data.SessionPreferences
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.LoginUiState
import com.example.ui.auth.SplashScreen
import com.example.ui.theme.AirPropTheme
import com.example.ui.workspace.CrmViewModel
import com.example.ui.workspace.OperationsViewModel
import com.example.ui.workspace.PartnersViewModel
import com.example.ui.workspace.WorkspaceViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthOnboardingFlowTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var database: AirPropDatabase
  private lateinit var sessionPrefs: SessionPreferences
  private lateinit var repository: AirPropRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    database = Room.inMemoryDatabaseBuilder(context, AirPropDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    sessionPrefs = SessionPreferences(context)
    repository = AirPropRepository(database.airPropDao(), sessionPrefs)
    runBlocking {
      repository.signOut()
      repository.setAuthenticated(authenticated = false, rememberMe = false, email = "")
    }
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun splashScreen_autoNavigatesToLogin_whenUnauthenticated() {
    var navigatedToLogin = false
    var navigatedToDashboard = false

    composeTestRule.setContent {
      AirPropTheme {
        SplashScreen(
          isAuthenticated = false,
          isSessionLoaded = true,
          splashDelayMs = 10L,
          onNavigateToLogin = { navigatedToLogin = true },
          onNavigateToDashboard = { navigatedToDashboard = true },
        )
      }
    }

    composeTestRule.onNodeWithTag("splash_not_authenticated_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("splash_already_authenticated_button").assertDoesNotExist()
    composeTestRule.waitUntil(timeoutMillis = 3000) { navigatedToLogin }
    assertTrue(navigatedToLogin)
    assertFalse(navigatedToDashboard)
  }

  @Test
  fun splashScreen_autoNavigatesToDashboard_whenAuthenticated() {
    var navigatedToLogin = false
    var navigatedToDashboard = false

    composeTestRule.setContent {
      AirPropTheme {
        SplashScreen(
          isAuthenticated = true,
          isSessionLoaded = true,
          splashDelayMs = 10L,
          onNavigateToLogin = { navigatedToLogin = true },
          onNavigateToDashboard = { navigatedToDashboard = true },
        )
      }
    }

    composeTestRule.waitUntil(timeoutMillis = 3000) { navigatedToDashboard }
    assertTrue(navigatedToDashboard)
    assertFalse(navigatedToLogin)
  }

  @Test
  fun loginScreen_createWorkspaceLink_triggersCallback() {
    var clicked = false

    composeTestRule.setContent {
      AirPropTheme {
        LoginScreen(
          uiState = LoginUiState(),
          onEmailChange = {},
          onPasswordChange = {},
          onRememberMeChange = {},
          onForgotPasswordClick = {},
          onLoginClick = {},
          onCreateWorkspaceClick = { clicked = true },
        )
      }
    }

    composeTestRule.onNodeWithTag("create_workspace_link").performScrollTo().performClick()
    assertTrue(clicked)
  }

  @Test
  fun loginScreen_doesNotShowSuccessBannerOrContinueButton() {
    composeTestRule.setContent {
      AirPropTheme {
        LoginScreen(
          uiState = LoginUiState(isSuccess = true),
          onEmailChange = {},
          onPasswordChange = {},
          onRememberMeChange = {},
          onForgotPasswordClick = {},
          onLoginClick = {},
          onCreateWorkspaceClick = {},
        )
      }
    }

    composeTestRule.onNodeWithTag("login_success_banner").assertDoesNotExist()
    composeTestRule.onNodeWithText("Continue to Dashboard").assertDoesNotExist()
  }

  @Test
  fun forgotPassword_flowsThroughResetLinkConfirmation_toResetPassword_andBack() {
    val authViewModel = AuthViewModel(repository)
    val workspaceViewModel = WorkspaceViewModel(repository)
    val partnersViewModel = PartnersViewModel(repository)
    val crmViewModel = CrmViewModel(repository)
    val operationsViewModel = OperationsViewModel(repository)
    var currentRoute: String? = null

    composeTestRule.setContent {
      val navController = rememberNavController()
      AirPropTheme {
        AirPropApp(
          authViewModel = authViewModel,
          workspaceViewModel = workspaceViewModel,
          partnersViewModel = partnersViewModel,
          crmViewModel = crmViewModel,
          operationsViewModel = operationsViewModel,
          navController = navController,
        )
      }
      currentRoute = navController.currentBackStackEntry?.destination?.route
    }

    composeTestRule.waitUntil(timeoutMillis = 4000) {
      composeTestRule.onAllNodes(androidx.compose.ui.test.hasTestTag("forgot_password_link"))
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithTag("forgot_password_link").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_FORGOT_PASSWORD, currentRoute)

    composeTestRule.onNodeWithTag("forgot_email_input").performTextInput("brindha@springreen.in")
    composeTestRule.onNodeWithTag("send_reset_link_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Intermediate Reset Link Confirmation screen must appear before Reset Password
    assertEquals(AirPropRoutes.ROUTE_RESET_LINK_CONFIRMATION, currentRoute)
    composeTestRule.onNodeWithTag("reset_confirmation_email_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reset_confirmation_resend_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("reset_confirmation_resend_banner").assertIsDisplayed()

    // Continue to Reset Password
    composeTestRule.onNodeWithTag("reset_confirmation_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_RESET_PASSWORD, currentRoute)

    // Back arrow from Reset Password returns to Reset Link Confirmation
    composeTestRule.onNodeWithTag("auth_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_RESET_LINK_CONFIRMATION, currentRoute)
  }

  @Test
  fun onboardingFlow_sixStepsWithAdminSetupStep2_persistsSessionAfterCompletionAndRestart() {
    val authViewModel = AuthViewModel(repository)
    val workspaceViewModel = WorkspaceViewModel(repository)
    val partnersViewModel = PartnersViewModel(repository)
    val crmViewModel = CrmViewModel(repository)
    val operationsViewModel = OperationsViewModel(repository)
    var currentRoute: String? = null

    composeTestRule.setContent {
      val navController = rememberNavController()
      AirPropTheme {
        AirPropApp(
          authViewModel = authViewModel,
          workspaceViewModel = workspaceViewModel,
          partnersViewModel = partnersViewModel,
          crmViewModel = crmViewModel,
          operationsViewModel = operationsViewModel,
          navController = navController,
        )
      }
      currentRoute = navController.currentBackStackEntry?.destination?.route
    }

    // Wait for automatic Splash -> Login
    composeTestRule.waitUntil(timeoutMillis = 4000) {
      composeTestRule.onAllNodes(androidx.compose.ui.test.hasTestTag("create_workspace_link"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    assertEquals(AirPropRoutes.ROUTE_LOGIN, currentRoute)

    // Tap Create Workspace -> Step 1: Company Setup
    composeTestRule.onNodeWithTag("create_workspace_link").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_COMPANY_SETUP, currentRoute)
    composeTestRule.onNodeWithText("Step 1 of 6").assertIsDisplayed()

    // Fill Step 1 via state helper & UI button to test validation + continuation
    authViewModel.updateOnboarding {
      it.copy(
        companyName = "Springreen Estates",
        businessType = "Real Estate Brokerage",
        companyEmail = "hello@springreen.in",
        contactNumber = "9820012345",
        businessAddress = "BKC Tower 4",
        city = "Mumbai",
        state = "Maharashtra",
        pinCode = "400051",
      )
    }
    composeTestRule.onNodeWithTag("company_setup_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Step 2: Admin Setup
    assertEquals(AirPropRoutes.ROUTE_ADMIN_SETUP, currentRoute)
    composeTestRule.onNodeWithText("Step 2 of 6").assertIsDisplayed()

    // Test back navigation Step 2 -> Step 1 and forward again Step 1 -> Step 2
    composeTestRule.onNodeWithTag("admin_previous_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_COMPANY_SETUP, currentRoute)
    composeTestRule.onNodeWithTag("company_setup_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_ADMIN_SETUP, currentRoute)

    // Test validation error if password requirements are not met
    composeTestRule.onNodeWithTag("admin_full_name_input").performTextInput("Brindha Admin")
    composeTestRule.onNodeWithTag("admin_email_input").performTextInput("brindha@springreen.in")
    composeTestRule.onNodeWithTag("admin_password_input").performTextInput("weak")
    composeTestRule.onNodeWithTag("admin_continue_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("admin_error_banner").assertIsDisplayed()
    assertEquals(AirPropRoutes.ROUTE_ADMIN_SETUP, currentRoute)

    // Provide strong matching password and proceed to Step 3: Company Details
    authViewModel.updateOnboarding {
      it.copy(
        adminPassword = "Password#2026",
        adminConfirmPassword = "Password#2026",
      )
    }
    composeTestRule.onNodeWithTag("admin_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_COMPANY_DETAILS, currentRoute)
    composeTestRule.onNodeWithText("Step 3 of 6").assertIsDisplayed()

    // Step 3 -> Step 4: Subscription Plan
    authViewModel.updateOnboarding {
      it.copy(
        registrationType = "RERA & GSTIN",
        registrationNumber = "A51800099999",
        teamSize = "11–25 Employees",
        companyFocus = "Residential & Commercial Brokerage",
      )
    }
    composeTestRule.onNodeWithTag("details_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_SUBSCRIPTION_PLAN, currentRoute)
    composeTestRule.onNodeWithText("Step 4 of 6").assertIsDisplayed()

    // Step 4 -> Step 5: Invite Team
    composeTestRule.onNodeWithTag("plan_continue_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(AirPropRoutes.ROUTE_INVITE_TEAM, currentRoute)
    composeTestRule.onNodeWithText("Step 5 of 6").assertIsDisplayed()

    // Step 5 -> Step 6: Workspace Created
    composeTestRule.onNodeWithTag("skip_invitations_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      currentRoute == AirPropRoutes.ROUTE_WORKSPACE_CREATED
    }
    composeTestRule.onNodeWithText("Step 6 of 6").assertIsDisplayed()
    composeTestRule.onNodeWithText("brindha@springreen.in").assertIsDisplayed()

    // Go to Dashboard
    composeTestRule.onNodeWithTag("workspace_created_dashboard_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      currentRoute == AirPropRoutes.ROUTE_DASHBOARD
    }

    // Verify persisted session & company/admin profile in Room + DataStore
    runBlocking {
      val persistedSession = repository.session.first()
      assertTrue(persistedSession.isAuthenticated)
      assertEquals("brindha@springreen.in", persistedSession.registeredEmail)
      assertEquals("Password#2026", persistedSession.registeredPassword)
      assertEquals("brindha@springreen.in", persistedSession.savedEmail)

      val profile = repository.companyProfile.first()
      assertEquals("Springreen Estates", profile?.companyName)
      assertEquals("Brindha Admin", profile?.adminName)
      assertEquals("brindha@springreen.in", profile?.adminEmail)
    }

    // Simulate app restart with a fresh AuthViewModel reading from persisted DataStore
    val restartedAuthViewModel = AuthViewModel(repository)
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      restartedAuthViewModel.isSessionLoaded.value
    }
    assertTrue(restartedAuthViewModel.sessionState.value.isAuthenticated)
    assertEquals("brindha@springreen.in", restartedAuthViewModel.sessionState.value.savedEmail)
  }
}
