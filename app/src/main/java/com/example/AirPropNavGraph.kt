package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.auth.AdminSetupScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.CompanyDetailsScreen
import com.example.ui.auth.CompanySetupScreen
import com.example.ui.auth.ForgotPasswordScreen
import com.example.ui.auth.InviteTeamScreen
import com.example.ui.auth.LoginErrorScreen
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.ResetLinkConfirmationScreen
import com.example.ui.auth.ResetPasswordScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.auth.SubscriptionPlanScreen
import com.example.ui.auth.WorkspaceCreatedScreen
import com.example.ui.components.ClientNavTab
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerNavTab
import com.example.ui.components.WorkspaceTab
import com.example.ui.workspace.AddLeadScreen
import com.example.ui.workspace.AddPropertyScreen
import com.example.ui.workspace.AgentDiscoveryScreen
import com.example.ui.workspace.AgentRegistrationScreen
import com.example.ui.workspace.AssignLeadScreen
import com.example.ui.workspace.BusinessAnalyticsScreen
import com.example.ui.workspace.BuyerListingScreen
import com.example.ui.workspace.BuyerProfileScreen
import com.example.ui.workspace.BuyerRequirementMatchingScreen
import com.example.ui.workspace.CancelVisitScreen
import com.example.ui.workspace.ChannelPartnersScreen
import com.example.ui.workspace.CommissionApprovalScreen
import com.example.ui.workspace.CommissionManagementScreen
import com.example.ui.workspace.CommissionPayoutScreen
import com.example.ui.workspace.CommunicationLogScreen
import com.example.ui.workspace.CompanyPartnershipInviteScreen
import com.example.ui.workspace.CompanyProfileScreen
import com.example.ui.workspace.CompanyRelationshipsScreen
import com.example.ui.workspace.CreateTransactionScreen
import com.example.ui.workspace.CrmViewModel
import com.example.ui.workspace.DashboardScreen
import com.example.ui.workspace.EditBuyerScreen
import com.example.ui.workspace.EditLeadScreen
import com.example.ui.workspace.EditPropertyScreen
import com.example.ui.workspace.EditSellerScreen
import com.example.ui.workspace.FollowUpManagementScreen
import com.example.ui.workspace.IndependentAgentProfileScreen
import com.example.ui.workspace.InvitationStatusScreen
import com.example.ui.workspace.InviteByoPartnerScreen
import com.example.ui.workspace.LeadActivityHistoryScreen
import com.example.ui.workspace.LeadConversionReportScreen
import com.example.ui.workspace.LeadDetailsScreen
import com.example.ui.workspace.LeadListingScreen
import com.example.ui.workspace.NotificationCentreScreen
import com.example.ui.workspace.NotificationDetailsScreen
import com.example.ui.workspace.NotificationPreferencesScreen
import com.example.ui.workspace.OperationsViewModel
import com.example.ui.workspace.PartnerProfileScreen
import com.example.ui.workspace.PartnerVerificationScreen
import com.example.ui.workspace.PartnersViewModel
import com.example.ui.workspace.PropertyDetailsScreen
import com.example.ui.workspace.PropertyInventoryReportScreen
import com.example.ui.workspace.PropertyListingScreen
import com.example.ui.workspace.PropertySearchFiltersScreen
import com.example.ui.workspace.PropertyVerificationScreen
import com.example.ui.workspace.RescheduleVisitScreen
import com.example.ui.workspace.ScheduleSiteVisitScreen
import com.example.ui.workspace.SellerListingScreen
import com.example.ui.workspace.SellerProfileScreen
import com.example.ui.workspace.SiteVisitDetailsScreen
import com.example.ui.workspace.SiteVisitFollowUpScreen
import com.example.ui.workspace.SiteVisitListingScreen
import com.example.ui.workspace.TransactionDetailsScreen
import com.example.ui.workspace.TransactionListingScreen
import com.example.ui.workspace.VisitFeedbackScreen
import com.example.ui.workspace.WorkspaceViewModel

object AirPropRoutes {
  const val ROUTE_SPLASH = "splash"
  const val ROUTE_LOGIN = "login"
  const val ROUTE_LOGIN_ERROR = "login_error"
  const val ROUTE_FORGOT_PASSWORD = "forgot_password"
  const val ROUTE_RESET_LINK_CONFIRMATION = "reset_link_confirmation"
  const val ROUTE_RESET_PASSWORD = "reset_password"
  const val ROUTE_COMPANY_SETUP = "company_setup"
  const val ROUTE_COMPANY_DETAILS = "company_details"
  const val ROUTE_SUBSCRIPTION_PLAN = "subscription_plan"
  const val ROUTE_INVITE_TEAM = "invite_team"
  const val ROUTE_WORKSPACE_CREATED = "workspace_created"
  const val ROUTE_ADMIN_SETUP = "admin_setup"
  const val ROUTE_DASHBOARD = "dashboard"
  const val ROUTE_BUSINESS_ANALYTICS = "business_analytics"
  const val ROUTE_ADD_LEAD = "add_lead"
  const val ROUTE_ADD_PROPERTY = "add_property"
  const val ROUTE_SCHEDULE_VISIT = "schedule_visit"
  const val ROUTE_COMPANY_PROFILE = "company_profile"
  const val ROUTE_CHANNEL_PARTNERS = "channel_partners"
  const val ROUTE_PARTNER_PROFILE = "partner_profile"
  const val ROUTE_INVITE_BYO_PARTNER = "invite_byo_partner"
  const val ROUTE_INVITATION_STATUS = "invitation_status"
  const val ROUTE_PARTNER_VERIFICATION = "partner_verification"
  const val ROUTE_AGENT_DISCOVERY = "agent_discovery"
  const val ROUTE_AGENT_PROFILE = "agent_profile"
  const val ROUTE_COMPANY_PARTNERSHIP_INVITE = "company_partnership_invite"
  const val ROUTE_AGENT_REGISTRATION = "agent_registration"
  // Next 16 screens
  const val ROUTE_LEAD_LISTING = "lead_listing"
  const val ROUTE_LEAD_DETAILS = "lead_details"
  const val ROUTE_EDIT_LEAD = "edit_lead"
  const val ROUTE_ASSIGN_LEAD = "assign_lead"
  const val ROUTE_LEAD_ACTIVITY_HISTORY = "lead_activity_history"
  const val ROUTE_FOLLOW_UP_MANAGEMENT = "follow_up_management"
  const val ROUTE_LEAD_CONVERSION_REPORT = "lead_conversion_report"
  const val ROUTE_PROPERTY_INVENTORY_REPORT = "property_inventory_report"
  const val ROUTE_BUYER_LISTING = "buyer_listing"
  const val ROUTE_BUYER_PROFILE = "buyer_profile"
  const val ROUTE_EDIT_BUYER = "edit_buyer"
  const val ROUTE_SELLER_LISTING = "seller_listing"
  const val ROUTE_SELLER_PROFILE = "seller_profile"
  const val ROUTE_EDIT_SELLER = "edit_seller"
  const val ROUTE_COMMUNICATION_LOG = "communication_log"
  const val ROUTE_COMPANY_RELATIONSHIPS = "company_relationships"
  // Property, Site Visit, Transaction & Commission screens (next 16)
  const val ROUTE_PROPERTY_LISTING = "property_listing"
  const val ROUTE_PROPERTY_DETAILS = "property_details"
  const val ROUTE_EDIT_PROPERTY = "edit_property"
  const val ROUTE_PROPERTY_SEARCH_FILTERS = "property_search_filters"
  const val ROUTE_PROPERTY_VERIFICATION = "property_verification"
  const val ROUTE_BUYER_MATCHING = "buyer_matching"
  const val ROUTE_SITE_VISIT_LISTING = "site_visit_listing"
  const val ROUTE_SITE_VISIT_DETAILS = "site_visit_details"
  const val ROUTE_RESCHEDULE_VISIT = "reschedule_visit"
  const val ROUTE_CANCEL_VISIT = "cancel_visit"
  const val ROUTE_VISIT_FEEDBACK = "visit_feedback"
  const val ROUTE_SITE_VISIT_FOLLOW_UP = "site_visit_follow_up"
  const val ROUTE_TRANSACTION_LISTING = "transaction_listing"
  const val ROUTE_TRANSACTION_DETAILS = "transaction_details"
  const val ROUTE_CREATE_TRANSACTION = "create_transaction"
  const val ROUTE_COMMISSION_MANAGEMENT = "commission_management"
  // Final 5 screens: Commission Approval, Commission Payout, Notifications
  const val ROUTE_COMMISSION_APPROVAL = "commission_approval"
  const val ROUTE_COMMISSION_PAYOUT = "commission_payout"
  const val ROUTE_NOTIFICATION_CENTRE = "notification_centre"
  const val ROUTE_NOTIFICATION_DETAILS = "notification_details"
  const val ROUTE_NOTIFICATION_PREFERENCES = "notification_preferences"
}

@Composable
fun AirPropApp(
  authViewModel: AuthViewModel,
  workspaceViewModel: WorkspaceViewModel,
  partnersViewModel: PartnersViewModel,
  crmViewModel: CrmViewModel,
  operationsViewModel: OperationsViewModel,
  navController: NavHostController = rememberNavController(),
) {
  val session by authViewModel.sessionState.collectAsStateWithLifecycle()
  val isSessionLoaded by authViewModel.isSessionLoaded.collectAsStateWithLifecycle()
  val loginState by authViewModel.loginState.collectAsStateWithLifecycle()
  val loginErrorState by authViewModel.loginErrorState.collectAsStateWithLifecycle()
  val forgotState by authViewModel.forgotState.collectAsStateWithLifecycle()
  val resetState by authViewModel.resetState.collectAsStateWithLifecycle()
  val onboardingState by authViewModel.onboardingState.collectAsStateWithLifecycle()
  val teamInvites by authViewModel.teamInvites.collectAsStateWithLifecycle()

  val leads by workspaceViewModel.leads.collectAsStateWithLifecycle()
  val properties by workspaceViewModel.properties.collectAsStateWithLifecycle()
  val siteVisits by workspaceViewModel.siteVisits.collectAsStateWithLifecycle()
  val companyProfile by workspaceViewModel.companyProfile.collectAsStateWithLifecycle()
  val isSavingCompanyProfile by workspaceViewModel.isSavingCompanyProfile.collectAsStateWithLifecycle()
  val isSavingProperty by workspaceViewModel.isSavingProperty.collectAsStateWithLifecycle()
  val branches by workspaceViewModel.branches.collectAsStateWithLifecycle()
  val leadForm by workspaceViewModel.leadForm.collectAsStateWithLifecycle()
  val propertyForm by workspaceViewModel.propertyForm.collectAsStateWithLifecycle()
  val visitForm by workspaceViewModel.visitForm.collectAsStateWithLifecycle()
  val statusMessage by workspaceViewModel.statusMessage.collectAsStateWithLifecycle()

  val partners by partnersViewModel.partners.collectAsStateWithLifecycle()
  val agents by partnersViewModel.agents.collectAsStateWithLifecycle()
  val invitations by partnersViewModel.invitations.collectAsStateWithLifecycle()
  val verificationDocs by partnersViewModel.verificationDocs.collectAsStateWithLifecycle()
  val selectedPartnerId by partnersViewModel.selectedPartnerId.collectAsStateWithLifecycle()
  val selectedAgentId by partnersViewModel.selectedAgentId.collectAsStateWithLifecycle()
  val byoInviteForm by partnersViewModel.byoInviteForm.collectAsStateWithLifecycle()
  val partnershipInviteForm by partnersViewModel.partnershipInviteForm.collectAsStateWithLifecycle()
  val agentRegForm by partnersViewModel.agentRegForm.collectAsStateWithLifecycle()
  val partnerStatusMessage by partnersViewModel.statusMessage.collectAsStateWithLifecycle()

  val leadActivities by crmViewModel.leadActivities.collectAsStateWithLifecycle()
  val followUps by crmViewModel.followUps.collectAsStateWithLifecycle()
  val assignmentHistory by crmViewModel.assignmentHistory.collectAsStateWithLifecycle()
  val buyers by crmViewModel.buyers.collectAsStateWithLifecycle()
  val sellers by crmViewModel.sellers.collectAsStateWithLifecycle()
  val communicationRecords by crmViewModel.communicationRecords.collectAsStateWithLifecycle()
  val companyRelationships by crmViewModel.companyRelationships.collectAsStateWithLifecycle()
  val selectedLeadId by crmViewModel.selectedLeadId.collectAsStateWithLifecycle()
  val selectedBuyerId by crmViewModel.selectedBuyerId.collectAsStateWithLifecycle()
  val selectedSellerId by crmViewModel.selectedSellerId.collectAsStateWithLifecycle()
  val commContextType by crmViewModel.commContextType.collectAsStateWithLifecycle()
  val commContextEntityId by crmViewModel.commContextEntityId.collectAsStateWithLifecycle()
  val editLeadForm by crmViewModel.editLeadForm.collectAsStateWithLifecycle()
  val assignLeadForm by crmViewModel.assignLeadForm.collectAsStateWithLifecycle()
  val followUpForm by crmViewModel.followUpForm.collectAsStateWithLifecycle()
  val editBuyerForm by crmViewModel.editBuyerForm.collectAsStateWithLifecycle()
  val editSellerForm by crmViewModel.editSellerForm.collectAsStateWithLifecycle()
  val commForm by crmViewModel.commForm.collectAsStateWithLifecycle()
  val crmStatusMessage by crmViewModel.statusMessage.collectAsStateWithLifecycle()

  val propertyDocuments by operationsViewModel.propertyDocuments.collectAsStateWithLifecycle()
  val propertyActivities by operationsViewModel.propertyActivities.collectAsStateWithLifecycle()
  val visitFollowUps by operationsViewModel.visitFollowUps.collectAsStateWithLifecycle()
  val transactions by operationsViewModel.transactions.collectAsStateWithLifecycle()
  val transactionTimelines by operationsViewModel.transactionTimelines.collectAsStateWithLifecycle()
  val selectedPropertyId by operationsViewModel.selectedPropertyId.collectAsStateWithLifecycle()
  val isSavingEditedProperty by operationsViewModel.isSavingProperty.collectAsStateWithLifecycle()
  val selectedVisitId by operationsViewModel.selectedVisitId.collectAsStateWithLifecycle()
  val selectedTransactionId by operationsViewModel.selectedTransactionId.collectAsStateWithLifecycle()
  val editPropertyForm by operationsViewModel.editPropertyForm.collectAsStateWithLifecycle()
  val verificationNotes by operationsViewModel.verificationNotes.collectAsStateWithLifecycle()
  val rescheduleForm by operationsViewModel.rescheduleForm.collectAsStateWithLifecycle()
  val cancelVisitForm by operationsViewModel.cancelVisitForm.collectAsStateWithLifecycle()
  val visitFeedbackForm by operationsViewModel.visitFeedbackForm.collectAsStateWithLifecycle()
  val visitFollowUpForm by operationsViewModel.visitFollowUpForm.collectAsStateWithLifecycle()
  val createTransactionForm by operationsViewModel.createTransactionForm.collectAsStateWithLifecycle()
  val commissionApprovalHistory by operationsViewModel.commissionApprovalHistory.collectAsStateWithLifecycle()
  val commissionPayouts by operationsViewModel.commissionPayouts.collectAsStateWithLifecycle()
  val notifications by operationsViewModel.notifications.collectAsStateWithLifecycle()
  val notificationPreferences by operationsViewModel.notificationPreferences.collectAsStateWithLifecycle()
  val selectedNotificationId by operationsViewModel.selectedNotificationId.collectAsStateWithLifecycle()
  val approvalRemarks by operationsViewModel.approvalRemarks.collectAsStateWithLifecycle()
  val opsStatusMessage by operationsViewModel.statusMessage.collectAsStateWithLifecycle()
  val unreadNotificationsCount = notifications.count { !it.isRead }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(statusMessage) {
    statusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      workspaceViewModel.clearStatusMessage()
    }
  }

  LaunchedEffect(partnerStatusMessage) {
    partnerStatusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      partnersViewModel.clearStatusMessage()
    }
  }

  LaunchedEffect(crmStatusMessage) {
    crmStatusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      crmViewModel.clearStatusMessage()
    }
  }

  LaunchedEffect(opsStatusMessage) {
    opsStatusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      operationsViewModel.clearStatusMessage()
    }
  }

  val navigateToWorkspaceTab: (WorkspaceTab) -> Unit = { tab ->
    val targetRoute = when (tab) {
      WorkspaceTab.DASHBOARD -> AirPropRoutes.ROUTE_DASHBOARD
      WorkspaceTab.LEADS -> AirPropRoutes.ROUTE_LEAD_LISTING
      WorkspaceTab.PROPERTIES -> AirPropRoutes.ROUTE_PROPERTY_LISTING
      WorkspaceTab.SITE_VISITS -> AirPropRoutes.ROUTE_SITE_VISIT_LISTING
      WorkspaceTab.MORE -> AirPropRoutes.ROUTE_COMPANY_PROFILE
    }
    navController.navigate(targetRoute) {
      launchSingleTop = true
    }
  }

  val navigateToMainAnalyticsTab: (MainAnalyticsTab) -> Unit = { tab ->
    val targetRoute = when (tab) {
      MainAnalyticsTab.DASHBOARD -> AirPropRoutes.ROUTE_DASHBOARD
      MainAnalyticsTab.LEADS -> AirPropRoutes.ROUTE_LEAD_LISTING
      MainAnalyticsTab.PROPERTIES -> AirPropRoutes.ROUTE_PROPERTY_LISTING
      MainAnalyticsTab.SITE_VISITS -> AirPropRoutes.ROUTE_SITE_VISIT_LISTING
      MainAnalyticsTab.ANALYTICS -> AirPropRoutes.ROUTE_BUSINESS_ANALYTICS
    }
    navController.navigate(targetRoute) {
      launchSingleTop = true
    }
  }

  val navigateToPartnerTab: (PartnerNavTab) -> Unit = { tab ->
    val targetRoute = when (tab) {
      PartnerNavTab.DASHBOARD -> AirPropRoutes.ROUTE_DASHBOARD
      PartnerNavTab.PARTNERS -> AirPropRoutes.ROUTE_CHANNEL_PARTNERS
      PartnerNavTab.BUYERS -> AirPropRoutes.ROUTE_BUYER_LISTING
      PartnerNavTab.AGENTS -> AirPropRoutes.ROUTE_AGENT_DISCOVERY
    }
    navController.navigate(targetRoute) {
      launchSingleTop = true
    }
  }

  val navigateToClientTab: (ClientNavTab) -> Unit = { tab ->
    val targetRoute = when (tab) {
      ClientNavTab.DASHBOARD -> AirPropRoutes.ROUTE_DASHBOARD
      ClientNavTab.PARTNERS -> AirPropRoutes.ROUTE_CHANNEL_PARTNERS
      ClientNavTab.BUYERS -> AirPropRoutes.ROUTE_BUYER_LISTING
      ClientNavTab.SELLERS -> AirPropRoutes.ROUTE_SELLER_LISTING
    }
    navController.navigate(targetRoute) {
      launchSingleTop = true
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
      navController = navController,
      startDestination = AirPropRoutes.ROUTE_SPLASH,
    ) {
      composable(AirPropRoutes.ROUTE_SPLASH) {
        SplashScreen(
          isAuthenticated = session.isAuthenticated,
          isSessionLoaded = isSessionLoaded,
          onNavigateToLogin = {
            navController.navigate(AirPropRoutes.ROUTE_LOGIN) {
              popUpTo(AirPropRoutes.ROUTE_SPLASH) { inclusive = true }
            }
          },
          onNavigateToDashboard = {
            navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
              popUpTo(AirPropRoutes.ROUTE_SPLASH) { inclusive = true }
            }
          },
        )
      }

      composable(AirPropRoutes.ROUTE_LOGIN) {
        LoginScreen(
          uiState = loginState,
          onEmailChange = authViewModel::onLoginEmailChanged,
          onPasswordChange = authViewModel::onLoginPasswordChanged,
          onRememberMeChange = authViewModel::onRememberMeChanged,
          onForgotPasswordClick = {
            navController.navigate(AirPropRoutes.ROUTE_FORGOT_PASSWORD)
          },
          onLoginClick = {
            authViewModel.submitLogin(
              onNetworkError = {
                navController.navigate(AirPropRoutes.ROUTE_LOGIN_ERROR) {
                  launchSingleTop = true
                }
              },
              onLoginSuccess = {
                authViewModel.resetLoginFeedback()
                navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
                  popUpTo(AirPropRoutes.ROUTE_LOGIN) { inclusive = true }
                }
              }
            )
          },
          onCreateWorkspaceClick = {
            navController.navigate(AirPropRoutes.ROUTE_COMPANY_SETUP)
          },
        )
      }

      composable(AirPropRoutes.ROUTE_LOGIN_ERROR) {
        LoginErrorScreen(
          uiState = loginErrorState,
          onTryAgain = {
            authViewModel.retryLoginFromError {
              navController.popBackStack(AirPropRoutes.ROUTE_LOGIN, inclusive = false)
            }
          },
          onBackToLogin = {
            navController.popBackStack(AirPropRoutes.ROUTE_LOGIN, inclusive = false)
          },
        )
      }

      composable(AirPropRoutes.ROUTE_FORGOT_PASSWORD) {
        ForgotPasswordScreen(
          uiState = forgotState,
          onEmailChange = authViewModel::onForgotEmailChanged,
          onSendResetLink = {
            authViewModel.submitForgotPassword {
              navController.navigate(AirPropRoutes.ROUTE_RESET_LINK_CONFIRMATION) {
                launchSingleTop = true
              }
            }
          },
          onBackToLogin = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_RESET_LINK_CONFIRMATION) {
        ResetLinkConfirmationScreen(
          targetEmail = forgotState.resetTargetEmail,
          confirmationBanner = forgotState.confirmationBanner,
          onContinueToResetPassword = {
            navController.navigate(AirPropRoutes.ROUTE_RESET_PASSWORD) {
              launchSingleTop = true
            }
          },
          onResendLink = authViewModel::resendResetLink,
          onBackToForgotPassword = { navController.popBackStack() },
          onBackToLogin = {
            navController.popBackStack(AirPropRoutes.ROUTE_LOGIN, inclusive = false)
          },
        )
      }

      composable(AirPropRoutes.ROUTE_RESET_PASSWORD) {
        ResetPasswordScreen(
          targetEmail = forgotState.resetTargetEmail,
          uiState = resetState,
          onNewPasswordChange = authViewModel::onNewPasswordChanged,
          onConfirmPasswordChange = authViewModel::onConfirmNewPasswordChanged,
          onSubmitReset = {
            authViewModel.submitResetPassword {
              navController.popBackStack(AirPropRoutes.ROUTE_LOGIN, inclusive = false)
            }
          },
          onResendLink = authViewModel::resendResetLink,
          onBackToLogin = {
            navController.popBackStack(AirPropRoutes.ROUTE_LOGIN, inclusive = false)
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_COMPANY_SETUP) {
        CompanySetupScreen(
          uiState = onboardingState,
          onUpdate = authViewModel::updateOnboarding,
          onContinueClick = {
            authViewModel.validateCompanyStepAndContinue {
              navController.navigate(AirPropRoutes.ROUTE_ADMIN_SETUP)
            }
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_ADMIN_SETUP) {
        AdminSetupScreen(
          uiState = onboardingState,
          onUpdate = authViewModel::updateOnboarding,
          onContinueClick = {
            authViewModel.validateAdminStepAndContinue {
              navController.navigate(AirPropRoutes.ROUTE_COMPANY_DETAILS)
            }
          },
          onPreviousClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_COMPANY_DETAILS) {
        CompanyDetailsScreen(
          uiState = onboardingState,
          onUpdate = authViewModel::updateOnboarding,
          onContinueClick = {
            authViewModel.validateCompanyDetailsAndContinue {
              navController.navigate(AirPropRoutes.ROUTE_SUBSCRIPTION_PLAN)
            }
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_SUBSCRIPTION_PLAN) {
        SubscriptionPlanScreen(
          uiState = onboardingState,
          onSelectBilling = { cycle -> authViewModel.updateOnboarding { it.copy(billingCycle = cycle) } },
          onSelectPlan = { plan -> authViewModel.updateOnboarding { it.copy(selectedPlan = plan) } },
          onBackClick = { navController.popBackStack() },
          onContinueClick = { navController.navigate(AirPropRoutes.ROUTE_INVITE_TEAM) },
        )
      }

      composable(AirPropRoutes.ROUTE_INVITE_TEAM) {
        InviteTeamScreen(
          uiState = onboardingState,
          teamInvites = teamInvites,
          onUpdate = authViewModel::updateOnboarding,
          onAddAnotherMember = authViewModel::addTeamMemberInvite,
          onSendInvitations = {
            authViewModel.completeWorkspaceOnboarding(sendCurrentMember = true) {
              navController.navigate(AirPropRoutes.ROUTE_WORKSPACE_CREATED)
            }
          },
          onSkipForNow = {
            authViewModel.completeWorkspaceOnboarding(sendCurrentMember = false) {
              navController.navigate(AirPropRoutes.ROUTE_WORKSPACE_CREATED)
            }
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_WORKSPACE_CREATED) {
        WorkspaceCreatedScreen(
          companyName = onboardingState.companyName.ifBlank { companyProfile?.companyName ?: "Harborview Realty" },
          selectedPlan = onboardingState.selectedPlan,
          adminEmail = onboardingState.adminEmail.ifBlank { companyProfile?.adminEmail ?: "" },
          onGoToDashboard = {
            navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
              popUpTo(0) { inclusive = true }
            }
          },
          onBackClick = { navController.popBackStack() },
        )
      }

      composable(AirPropRoutes.ROUTE_DASHBOARD) {
        DashboardScreen(
          profile = companyProfile,
          leads = leads,
          properties = properties,
          siteVisits = siteVisits,
          onNavigateToAddLead = { navController.navigate(AirPropRoutes.ROUTE_ADD_LEAD) },
          onNavigateToAddProperty = { navController.navigate(AirPropRoutes.ROUTE_ADD_PROPERTY) },
          onNavigateToScheduleVisit = { navController.navigate(AirPropRoutes.ROUTE_SCHEDULE_VISIT) },
          onNavigateToCompanyProfile = { navController.navigate(AirPropRoutes.ROUTE_COMPANY_PROFILE) },
          onNavigateToChannelPartners = { navController.navigate(AirPropRoutes.ROUTE_CHANNEL_PARTNERS) },
          onNavigateToAgentDiscovery = { navController.navigate(AirPropRoutes.ROUTE_AGENT_DISCOVERY) },
          onNavigateToInvitations = { navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) },
          onNavigateToAnalytics = { navigateToMainAnalyticsTab(MainAnalyticsTab.ANALYTICS) },
          onNavigateToCompanySetup = { navController.navigate(AirPropRoutes.ROUTE_COMPANY_SETUP) },
          onSignOut = {
            authViewModel.signOut {
              navController.navigate(AirPropRoutes.ROUTE_LOGIN) {
                popUpTo(0) { inclusive = true }
              }
            }
          },
          onSelectTab = navigateToMainAnalyticsTab,
          onNavigateToLeadsList = { navController.navigate(AirPropRoutes.ROUTE_LEAD_LISTING) },
          onNavigateToLeadDetails = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_LEAD_DETAILS)
          },
          onNavigateToBuyers = { navController.navigate(AirPropRoutes.ROUTE_BUYER_LISTING) },
          onNavigateToSellers = { navController.navigate(AirPropRoutes.ROUTE_SELLER_LISTING) },
          onNavigateToLeadConversion = { navController.navigate(AirPropRoutes.ROUTE_LEAD_CONVERSION_REPORT) },
          onNavigateToPropertyInventory = { navController.navigate(AirPropRoutes.ROUTE_PROPERTY_INVENTORY_REPORT) },
          onNavigateToCompanyRelationships = { navController.navigate(AirPropRoutes.ROUTE_COMPANY_RELATIONSHIPS) },
          onNavigateToPropertiesList = { navController.navigate(AirPropRoutes.ROUTE_PROPERTY_LISTING) },
          onNavigateToPropertyDetails = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_DETAILS)
          },
          onNavigateToSiteVisitsList = { navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_LISTING) },
          onNavigateToSiteVisitDetails = { visitId ->
            operationsViewModel.selectVisit(visitId)
            navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_DETAILS)
          },
          onNavigateToTransactions = { navController.navigate(AirPropRoutes.ROUTE_TRANSACTION_LISTING) },
          onNavigateToBuyerMatching = { navController.navigate(AirPropRoutes.ROUTE_BUYER_MATCHING) },
          unreadNotificationCount = unreadNotificationsCount,
          onNavigateToNotifications = { navController.navigate(AirPropRoutes.ROUTE_NOTIFICATION_CENTRE) },
          onNavigateToCommissionApproval = {
            transactions.firstOrNull()?.let { operationsViewModel.selectTransaction(it.id) }
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_APPROVAL)
          },
          onNavigateToCommissionPayout = { navController.navigate(AirPropRoutes.ROUTE_COMMISSION_PAYOUT) },
          onNavigateToNotificationPreferences = { navController.navigate(AirPropRoutes.ROUTE_NOTIFICATION_PREFERENCES) },
        )
      }

      composable(AirPropRoutes.ROUTE_BUSINESS_ANALYTICS) {
        BusinessAnalyticsScreen(
          leads = leads,
          properties = properties,
          siteVisits = siteVisits,
          onBackClick = { navController.popBackStack() },
          onNavigateToCompanyProfile = { navController.navigate(AirPropRoutes.ROUTE_COMPANY_PROFILE) },
          onNavigateToInvitations = { navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) },
          onSelectTab = navigateToMainAnalyticsTab,
          onOpenLeadConversionReport = { navController.navigate(AirPropRoutes.ROUTE_LEAD_CONVERSION_REPORT) },
          onOpenPropertyInventoryReport = { navController.navigate(AirPropRoutes.ROUTE_PROPERTY_INVENTORY_REPORT) },
          onOpenTransactions = { navController.navigate(AirPropRoutes.ROUTE_TRANSACTION_LISTING) },
          unreadNotificationCount = unreadNotificationsCount,
          onNavigateToNotifications = { navController.navigate(AirPropRoutes.ROUTE_NOTIFICATION_CENTRE) },
        )
      }

      composable(AirPropRoutes.ROUTE_ADD_LEAD) {
        AddLeadScreen(
          formState = leadForm,
          onUpdate = workspaceViewModel::updateLeadForm,
          onNextOrSave = {
            workspaceViewModel.nextLeadStep {
              navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
                launchSingleTop = true
              }
            }
          },
          onCancel = {
            workspaceViewModel.resetLeadForm()
            navController.popBackStack()
          },
          onBackClick = { navController.popBackStack() },
          onSelectTab = navigateToWorkspaceTab,
        )
      }

      composable(AirPropRoutes.ROUTE_ADD_PROPERTY) {
        AddPropertyScreen(
          formState = propertyForm,
          onUpdate = workspaceViewModel::updatePropertyForm,
          onNextOrSave = {
            workspaceViewModel.nextPropertyStep {
              navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
                launchSingleTop = true
              }
            }
          },
          onCancel = {
            workspaceViewModel.resetPropertyForm()
            navController.popBackStack()
          },
          onBackClick = { navController.popBackStack() },
          onSelectTab = navigateToWorkspaceTab,
          isSaving = isSavingProperty,
        )
      }

      composable(AirPropRoutes.ROUTE_SCHEDULE_VISIT) {
        ScheduleSiteVisitScreen(
          leads = leads,
          properties = properties,
          formState = visitForm,
          onUpdate = workspaceViewModel::updateVisitForm,
          onScheduleClick = {
            workspaceViewModel.submitSiteVisit {
              navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) {
                launchSingleTop = true
              }
            }
          },
          onCancelClick = { navController.popBackStack() },
          onBackClick = { navController.popBackStack() },
          onSelectTab = navigateToWorkspaceTab,
        )
      }

      composable(AirPropRoutes.ROUTE_COMPANY_PROFILE) {
        CompanyProfileScreen(
          profile = companyProfile,
          branches = branches,
          onUpdateProfile = { updated -> workspaceViewModel.updateCompanyProfile(updated) },
          onDeleteLogo = workspaceViewModel::deleteCompanyLogo,
          isSavingProfile = isSavingCompanyProfile,
          onAddBranch = workspaceViewModel::addBranch,
          onBackClick = { navController.popBackStack() },
          onSelectTab = navigateToWorkspaceTab,
          onLogout = {
            authViewModel.signOut {
              navController.navigate(AirPropRoutes.ROUTE_LOGIN) {
                popUpTo(0) { inclusive = true }
              }
            }
          },
        )
      }

      composable(AirPropRoutes.ROUTE_CHANNEL_PARTNERS) {
        ChannelPartnersScreen(
          partners = partners,
          invitationsCount = invitations.size,
          onBackClick = { navController.popBackStack() },
          onOpenByoInvite = { navController.navigate(AirPropRoutes.ROUTE_INVITE_BYO_PARTNER) },
          onOpenInvitations = { navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) },
          onOpenPartnerProfile = { partnerId ->
            partnersViewModel.selectPartner(partnerId)
            navController.navigate(AirPropRoutes.ROUTE_PARTNER_PROFILE)
          },
          onOpenPartnerVerification = { partnerId ->
            partnersViewModel.selectPartner(partnerId)
            navController.navigate(AirPropRoutes.ROUTE_PARTNER_VERIFICATION)
          },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_PARTNER_PROFILE) {
        val partner = partners.firstOrNull { it.id == selectedPartnerId } ?: partners.firstOrNull()
        PartnerProfileScreen(
          partner = partner,
          onBackClick = { navController.popBackStack() },
          onToggleDeactivate = partnersViewModel::togglePartnerActive,
          onOpenVerification = { partnerId ->
            partnersViewModel.selectPartner(partnerId)
            navController.navigate(AirPropRoutes.ROUTE_PARTNER_VERIFICATION)
          },
          onOpenInvitations = { navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) },
          onSelectPartnerTab = navigateToPartnerTab,
          onOpenRelationships = { navController.navigate(AirPropRoutes.ROUTE_COMPANY_RELATIONSHIPS) },
        )
      }

      composable(AirPropRoutes.ROUTE_INVITE_BYO_PARTNER) {
        InviteByoPartnerScreen(
          formState = byoInviteForm,
          onUpdate = partnersViewModel::updateByoInviteForm,
          onSendInvite = {
            partnersViewModel.submitByoInvite {
              navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) {
                popUpTo(AirPropRoutes.ROUTE_INVITE_BYO_PARTNER) { inclusive = true }
              }
            }
          },
          onCancelClick = { navController.popBackStack() },
          onOpenStatus = { navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_INVITATION_STATUS) {
        InvitationStatusScreen(
          invitations = invitations,
          onBackClick = { navController.popBackStack() },
          onNewInviteClick = { navController.navigate(AirPropRoutes.ROUTE_INVITE_BYO_PARTNER) },
          onResendInvitation = partnersViewModel::resendInvitation,
          onCancelInvitation = partnersViewModel::cancelInvitation,
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_PARTNER_VERIFICATION) {
        val partner = partners.firstOrNull { it.id == selectedPartnerId } ?: partners.firstOrNull()
        PartnerVerificationScreen(
          partner = partner,
          documents = verificationDocs,
          onBackClick = { navController.popBackStack() },
          onUploadDoc = partnersViewModel::attachVerificationDoc,
          onDecisionSubmit = { targetPartner, newStatus, remarks ->
            partnersViewModel.updateVerificationDecision(targetPartner, newStatus, remarks)
            navController.popBackStack()
          },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_AGENT_DISCOVERY) {
        AgentDiscoveryScreen(
          agents = agents,
          onBackClick = { navController.popBackStack() },
          onRegisterClick = { navController.navigate(AirPropRoutes.ROUTE_AGENT_REGISTRATION) },
          onViewProfile = { agentId ->
            partnersViewModel.selectAgent(agentId)
            navController.navigate(AirPropRoutes.ROUTE_AGENT_PROFILE)
          },
          onInviteToCompany = { agentId ->
            partnersViewModel.selectAgent(agentId)
            navController.navigate(AirPropRoutes.ROUTE_COMPANY_PARTNERSHIP_INVITE)
          },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_AGENT_PROFILE) {
        val agent = agents.firstOrNull { it.id == selectedAgentId } ?: agents.firstOrNull()
        IndependentAgentProfileScreen(
          agent = agent,
          onBackClick = { navController.popBackStack() },
          onInviteClick = { agentId ->
            partnersViewModel.selectAgent(agentId)
            navController.navigate(AirPropRoutes.ROUTE_COMPANY_PARTNERSHIP_INVITE)
          },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_COMPANY_PARTNERSHIP_INVITE) {
        val agent = agents.firstOrNull { it.id == selectedAgentId } ?: agents.firstOrNull()
        CompanyPartnershipInviteScreen(
          agent = agent,
          formState = partnershipInviteForm,
          onUpdate = partnersViewModel::updatePartnershipInviteForm,
          onSendInvite = { targetAgent ->
            partnersViewModel.sendCompanyPartnershipInvite(targetAgent) {
              navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS) {
                popUpTo(AirPropRoutes.ROUTE_COMPANY_PARTNERSHIP_INVITE) { inclusive = true }
              }
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      composable(AirPropRoutes.ROUTE_AGENT_REGISTRATION) {
        AgentRegistrationScreen(
          formState = agentRegForm,
          onUpdate = partnersViewModel::updateAgentRegForm,
          onSubmitRegistration = {
            partnersViewModel.submitAgentRegistration {
              navController.popBackStack()
            }
          },
          onBackClick = { navController.popBackStack() },
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      // 1. Lead Listing
      composable(AirPropRoutes.ROUTE_LEAD_LISTING) {
        LeadListingScreen(
          leads = leads,
          onBackClick = { navController.popBackStack() },
          onAddLeadClick = { navController.navigate(AirPropRoutes.ROUTE_ADD_LEAD) },
          onViewLeadDetails = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_LEAD_DETAILS)
          },
          onOpenLeadFollowUp = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 2. Lead Details
      composable(AirPropRoutes.ROUTE_LEAD_DETAILS) {
        val lead = leads.firstOrNull { it.id == selectedLeadId } ?: leads.firstOrNull()
        LeadDetailsScreen(
          lead = lead,
          activities = leadActivities,
          followUps = followUps,
          assignmentHistory = assignmentHistory,
          onBackClick = { navController.popBackStack() },
          onEditClick = { target ->
            crmViewModel.loadLeadForEdit(target)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_LEAD)
          },
          onAssignClick = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_ASSIGN_LEAD)
          },
          onUpdateLifecycleStage = crmViewModel::updateLeadLifecycleStage,
          onManageFollowUps = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT)
          },
          onMarkFollowUpCompleted = crmViewModel::markFollowUpCompleted,
          onFullTimelineClick = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_LEAD_ACTIVITY_HISTORY)
          },
          onAddQuickNote = crmViewModel::addQuickLeadNote,
          onOpenBuyerProfile = {
            val matchedBuyer = lead?.let { targetLead ->
              buyers.firstOrNull { it.fullName.equals(targetLead.fullName, ignoreCase = true) }
            } ?: buyers.firstOrNull()
            matchedBuyer?.let { crmViewModel.selectBuyer(it.id) }
            navController.navigate(AirPropRoutes.ROUTE_BUYER_PROFILE)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 3. Edit Lead
      composable(AirPropRoutes.ROUTE_EDIT_LEAD) {
        val lead = leads.firstOrNull { it.id == selectedLeadId } ?: leads.firstOrNull()
        EditLeadScreen(
          lead = lead,
          formState = editLeadForm,
          onUpdate = crmViewModel::updateEditLeadForm,
          onOpenAssignLead = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_ASSIGN_LEAD)
          },
          onSaveClick = { target ->
            crmViewModel.saveEditedLead(target) {
              navController.popBackStack()
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 4. Assign / Reassign Lead
      composable(AirPropRoutes.ROUTE_ASSIGN_LEAD) {
        val lead = leads.firstOrNull { it.id == selectedLeadId } ?: leads.firstOrNull()
        AssignLeadScreen(
          lead = lead,
          formState = assignLeadForm,
          history = assignmentHistory,
          onUpdate = crmViewModel::updateAssignLeadForm,
          onConfirmAssignment = { target ->
            crmViewModel.confirmLeadAssignment(target) {
              navController.popBackStack()
            }
          },
          onFollowUpClick = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT)
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 5. Lead Activity History
      composable(AirPropRoutes.ROUTE_LEAD_ACTIVITY_HISTORY) {
        val lead = leads.firstOrNull { it.id == selectedLeadId } ?: leads.firstOrNull()
        LeadActivityHistoryScreen(
          lead = lead,
          activities = leadActivities,
          onFollowUpsClick = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT)
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 6. Follow-up Management
      composable(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT) {
        val lead = leads.firstOrNull { it.id == selectedLeadId } ?: leads.firstOrNull()
        FollowUpManagementScreen(
          lead = lead,
          followUps = followUps,
          formState = followUpForm,
          onUpdateForm = crmViewModel::updateFollowUpForm,
          onScheduleFollowUp = crmViewModel::scheduleFollowUp,
          onMarkCompleted = crmViewModel::markFollowUpCompleted,
          onActivityHistoryClick = { leadId ->
            crmViewModel.selectLead(leadId)
            navController.navigate(AirPropRoutes.ROUTE_LEAD_ACTIVITY_HISTORY)
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 7. Lead Conversion Report
      composable(AirPropRoutes.ROUTE_LEAD_CONVERSION_REPORT) {
        LeadConversionReportScreen(
          leads = leads,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 8. Property Inventory Report
      composable(AirPropRoutes.ROUTE_PROPERTY_INVENTORY_REPORT) {
        PropertyInventoryReportScreen(
          properties = properties,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 9. Buyer Listing
      composable(AirPropRoutes.ROUTE_BUYER_LISTING) {
        BuyerListingScreen(
          buyers = buyers,
          onBackClick = { navController.popBackStack() },
          onOpenSellers = { navController.navigate(AirPropRoutes.ROUTE_SELLER_LISTING) { launchSingleTop = true } },
          onAddBuyerClick = {
            crmViewModel.prepareNewBuyer()
            navController.navigate(AirPropRoutes.ROUTE_EDIT_BUYER)
          },
          onViewProfile = { buyerId ->
            crmViewModel.selectBuyer(buyerId)
            navController.navigate(AirPropRoutes.ROUTE_BUYER_PROFILE)
          },
          onOpenCommLog = { buyerId ->
            crmViewModel.openCommunicationContext("Buyer", buyerId)
            navController.navigate(AirPropRoutes.ROUTE_COMMUNICATION_LOG)
          },
          onEditBuyer = { buyer ->
            crmViewModel.loadBuyerForEdit(buyer)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_BUYER)
          },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 10. Buyer Profile
      composable(AirPropRoutes.ROUTE_BUYER_PROFILE) {
        val buyer = buyers.firstOrNull { it.id == selectedBuyerId } ?: buyers.firstOrNull()
        BuyerProfileScreen(
          buyer = buyer,
          commRecords = communicationRecords,
          onBackClick = { navController.popBackStack() },
          onEditClick = { target ->
            crmViewModel.loadBuyerForEdit(target)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_BUYER)
          },
          onAddNote = crmViewModel::addQuickBuyerNote,
          onScheduleVisitClick = { navController.navigate(AirPropRoutes.ROUTE_SCHEDULE_VISIT) },
          onFullHistoryClick = { buyerId ->
            crmViewModel.openCommunicationContext("Buyer", buyerId)
            navController.navigate(AirPropRoutes.ROUTE_COMMUNICATION_LOG)
          },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 11. Create / Edit Buyer
      composable(AirPropRoutes.ROUTE_EDIT_BUYER) {
        val existingBuyer = if (editBuyerForm.buyerId > 0) {
          buyers.firstOrNull { it.id == editBuyerForm.buyerId }
        } else null
        EditBuyerScreen(
          formState = editBuyerForm,
          onUpdate = crmViewModel::updateEditBuyerForm,
          onSaveClick = {
            crmViewModel.saveBuyer(existingBuyer) {
              navController.popBackStack()
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 12. Seller Listing
      composable(AirPropRoutes.ROUTE_SELLER_LISTING) {
        SellerListingScreen(
          sellers = sellers,
          onBackClick = { navController.popBackStack() },
          onOpenBuyers = { navController.navigate(AirPropRoutes.ROUTE_BUYER_LISTING) { launchSingleTop = true } },
          onAddSellerClick = {
            crmViewModel.prepareNewSeller()
            navController.navigate(AirPropRoutes.ROUTE_EDIT_SELLER)
          },
          onViewProfile = { sellerId ->
            crmViewModel.selectSeller(sellerId)
            navController.navigate(AirPropRoutes.ROUTE_SELLER_PROFILE)
          },
          onOpenCommLog = { sellerId ->
            crmViewModel.openCommunicationContext("Seller", sellerId)
            navController.navigate(AirPropRoutes.ROUTE_COMMUNICATION_LOG)
          },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 13. Seller Profile
      composable(AirPropRoutes.ROUTE_SELLER_PROFILE) {
        val seller = sellers.firstOrNull { it.id == selectedSellerId } ?: sellers.firstOrNull()
        SellerProfileScreen(
          seller = seller,
          commRecords = communicationRecords,
          onBackClick = { navController.popBackStack() },
          onEditClick = { target ->
            crmViewModel.loadSellerForEdit(target)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_SELLER)
          },
          onViewAllCommClick = { sellerId ->
            crmViewModel.openCommunicationContext("Seller", sellerId)
            navController.navigate(AirPropRoutes.ROUTE_COMMUNICATION_LOG)
          },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 14. Create / Edit Seller
      composable(AirPropRoutes.ROUTE_EDIT_SELLER) {
        val existingSeller = if (editSellerForm.sellerId > 0) {
          sellers.firstOrNull { it.id == editSellerForm.sellerId }
        } else null
        EditSellerScreen(
          formState = editSellerForm,
          onUpdate = crmViewModel::updateEditSellerForm,
          onSaveClick = {
            crmViewModel.saveSeller(existingSeller) {
              navController.popBackStack()
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 15. Communication Log
      composable(AirPropRoutes.ROUTE_COMMUNICATION_LOG) {
        val isSeller = commContextType.equals("Seller", ignoreCase = true)
        val entityId = commContextEntityId ?: if (isSeller) sellers.firstOrNull()?.id ?: 1 else buyers.firstOrNull()?.id ?: 1
        val entityName = if (isSeller) {
          sellers.firstOrNull { it.id == entityId }?.fullName ?: "Vikram Singhania"
        } else {
          buyers.firstOrNull { it.id == entityId }?.fullName ?: "Ananya Sharma"
        }
        val entityCode = if (isSeller) {
          sellers.firstOrNull { it.id == entityId }?.sellerCode ?: "#SL-3028"
        } else {
          buyers.firstOrNull { it.id == entityId }?.buyerCode ?: "#BY-4091"
        }
        CommunicationLogScreen(
          entityType = commContextType,
          entityId = entityId,
          entityName = entityName,
          entityCode = entityCode,
          records = communicationRecords,
          formState = commForm,
          onUpdateForm = crmViewModel::updateCommForm,
          onAddRecord = crmViewModel::addCommunicationRecord,
          onBackClick = { navController.popBackStack() },
          onSelectClientTab = navigateToClientTab,
        )
      }

      // 16. Company Relationships
      composable(AirPropRoutes.ROUTE_COMPANY_RELATIONSHIPS) {
        CompanyRelationshipsScreen(
          relationships = companyRelationships,
          onBackClick = { navController.popBackStack() },
          onTerminateRelationship = crmViewModel::terminateCompanyRelationship,
          onSelectPartnerTab = navigateToPartnerTab,
        )
      }

      // === NEXT 16 SCREENS: PROPERTIES, SITE VISITS, TRANSACTIONS & COMMISSIONS ===

      // 1. Property Listing
      composable(AirPropRoutes.ROUTE_PROPERTY_LISTING) {
        PropertyListingScreen(
          properties = properties,
          onBackClick = { navController.popBackStack() },
          onAddPropertyClick = { navController.navigate(AirPropRoutes.ROUTE_ADD_PROPERTY) },
          onOpenSearchFilters = { navController.navigate(AirPropRoutes.ROUTE_PROPERTY_SEARCH_FILTERS) },
          onOpenBuyerMatching = { navController.navigate(AirPropRoutes.ROUTE_BUYER_MATCHING) },
          onOpenVerificationQueue = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_VERIFICATION)
          },
          onPropertyClick = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_DETAILS)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 2. Property Details
      composable(AirPropRoutes.ROUTE_PROPERTY_DETAILS) {
        val property = properties.firstOrNull { it.id == selectedPropertyId } ?: properties.firstOrNull()
        PropertyDetailsScreen(
          property = property,
          documents = propertyDocuments,
          activities = propertyActivities,
          onBackClick = { navController.popBackStack() },
          onEditClick = { target ->
            operationsViewModel.loadPropertyForEdit(target)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_PROPERTY)
          },
          onOpenVerification = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_VERIFICATION)
          },
          onOpenBuyerMatching = { navController.navigate(AirPropRoutes.ROUTE_BUYER_MATCHING) },
          onScheduleVisit = { propId ->
            workspaceViewModel.preselectPropertyForVisit(propId)
            navController.navigate(AirPropRoutes.ROUTE_SCHEDULE_VISIT)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 3. Edit Property
      composable(AirPropRoutes.ROUTE_EDIT_PROPERTY) {
        val property = properties.firstOrNull { it.id == selectedPropertyId } ?: properties.firstOrNull()
        EditPropertyScreen(
          property = property,
          formState = editPropertyForm,
          onUpdate = operationsViewModel::updateEditPropertyForm,
          onAddPhotoUri = operationsViewModel::addPhotoToEditProperty,
          onSaveClick = { target ->
            operationsViewModel.saveEditedProperty(target) {
              navController.popBackStack()
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
          isSaving = isSavingEditedProperty,
        )
      }

      // 4. Property Search & Filters
      composable(AirPropRoutes.ROUTE_PROPERTY_SEARCH_FILTERS) {
        PropertySearchFiltersScreen(
          properties = properties,
          onBackClick = { navController.popBackStack() },
          onOpenFullList = {
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_LISTING) { launchSingleTop = true }
          },
          onOpenPropertyDetails = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_DETAILS)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 5. Property Verification
      composable(AirPropRoutes.ROUTE_PROPERTY_VERIFICATION) {
        val property = properties.firstOrNull { it.id == selectedPropertyId } ?: properties.firstOrNull()
        PropertyVerificationScreen(
          property = property,
          documents = propertyDocuments,
          verificationNotes = verificationNotes,
          onNotesChange = operationsViewModel::updateVerificationNotes,
          onUploadDocument = operationsViewModel::markDocumentUploaded,
          onUploadVerificationPhoto = operationsViewModel::attachPropertyVerificationPhoto,
          onEditPropertyClick = { target ->
            operationsViewModel.loadPropertyForEdit(target)
            navController.navigate(AirPropRoutes.ROUTE_EDIT_PROPERTY)
          },
          onSubmitVerification = operationsViewModel::submitPropertyVerification,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 6. Buyer Requirement & Property Matching
      composable(AirPropRoutes.ROUTE_BUYER_MATCHING) {
        BuyerRequirementMatchingScreen(
          buyers = buyers,
          properties = properties,
          onBackClick = { navController.popBackStack() },
          onAllLeadsClick = { navController.navigate(AirPropRoutes.ROUTE_LEAD_LISTING) },
          onViewPropertyDetails = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_DETAILS)
          },
          onScheduleVisitForProperty = { propId ->
            workspaceViewModel.preselectPropertyForVisit(propId)
            navController.navigate(AirPropRoutes.ROUTE_SCHEDULE_VISIT)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 7. Site Visit Listing
      composable(AirPropRoutes.ROUTE_SITE_VISIT_LISTING) {
        SiteVisitListingScreen(
          visits = siteVisits,
          onBackClick = { navController.popBackStack() },
          onScheduleVisitClick = { navController.navigate(AirPropRoutes.ROUTE_SCHEDULE_VISIT) },
          onOpenFollowUps = { visitId ->
            operationsViewModel.selectVisit(visitId)
            navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_FOLLOW_UP)
          },
          onVisitDetailsClick = { visitId ->
            operationsViewModel.selectVisit(visitId)
            navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_DETAILS)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 8. Site Visit Details
      composable(AirPropRoutes.ROUTE_SITE_VISIT_DETAILS) {
        val visit = siteVisits.firstOrNull { it.id == selectedVisitId } ?: siteVisits.firstOrNull()
        SiteVisitDetailsScreen(
          visit = visit,
          onBackClick = { navController.popBackStack() },
          onViewPropertyClick = { propId ->
            operationsViewModel.selectProperty(propId)
            navController.navigate(AirPropRoutes.ROUTE_PROPERTY_DETAILS)
          },
          onUpdateStatus = operationsViewModel::updateSiteVisitStatus,
          onRescheduleClick = { target ->
            operationsViewModel.prepareReschedule(target)
            navController.navigate(AirPropRoutes.ROUTE_RESCHEDULE_VISIT)
          },
          onCancelVisitClick = { target ->
            operationsViewModel.prepareCancelVisit(target)
            navController.navigate(AirPropRoutes.ROUTE_CANCEL_VISIT)
          },
          onVisitFeedbackClick = { target ->
            operationsViewModel.prepareVisitFeedback(target)
            navController.navigate(AirPropRoutes.ROUTE_VISIT_FEEDBACK)
          },
          onFollowUpClick = { visitId ->
            operationsViewModel.selectVisit(visitId)
            navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_FOLLOW_UP)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 9. Reschedule Visit
      composable(AirPropRoutes.ROUTE_RESCHEDULE_VISIT) {
        val visit = siteVisits.firstOrNull { it.id == selectedVisitId } ?: siteVisits.firstOrNull()
        RescheduleVisitScreen(
          visit = visit,
          formState = rescheduleForm,
          onUpdate = operationsViewModel::updateRescheduleForm,
          onConfirmClick = { target ->
            operationsViewModel.confirmRescheduleVisit(target) {
              navController.popBackStack()
            }
          },
          onCancelClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 10. Cancel Visit
      composable(AirPropRoutes.ROUTE_CANCEL_VISIT) {
        val visit = siteVisits.firstOrNull { it.id == selectedVisitId } ?: siteVisits.firstOrNull()
        CancelVisitScreen(
          visit = visit,
          formState = cancelVisitForm,
          onUpdate = operationsViewModel::updateCancelVisitForm,
          onConfirmCancellation = { target ->
            operationsViewModel.confirmCancelVisit(target) {
              navController.popBackStack()
            }
          },
          onKeepVisitClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 11. Visit Feedback
      composable(AirPropRoutes.ROUTE_VISIT_FEEDBACK) {
        val visit = siteVisits.firstOrNull { it.id == selectedVisitId } ?: siteVisits.firstOrNull()
        VisitFeedbackScreen(
          visit = visit,
          formState = visitFeedbackForm,
          onUpdate = operationsViewModel::updateVisitFeedbackForm,
          onSubmitFeedback = { target ->
            operationsViewModel.submitVisitFeedback(target) {
              navController.popBackStack()
            }
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 12. Site Visit Follow-up Management
      composable(AirPropRoutes.ROUTE_SITE_VISIT_FOLLOW_UP) {
        val visit = siteVisits.firstOrNull { it.id == selectedVisitId } ?: siteVisits.firstOrNull()
        SiteVisitFollowUpScreen(
          visit = visit,
          followUps = visitFollowUps,
          formState = visitFollowUpForm,
          onUpdateForm = operationsViewModel::updateVisitFollowUpForm,
          onSaveFollowUp = operationsViewModel::saveVisitFollowUp,
          onMarkCompleted = operationsViewModel::markVisitFollowUpCompleted,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 13. Transaction Listing
      composable(AirPropRoutes.ROUTE_TRANSACTION_LISTING) {
        TransactionListingScreen(
          transactions = transactions,
          onBackClick = { navController.popBackStack() },
          onNewDealClick = {
            operationsViewModel.prepareNewTransaction(properties.firstOrNull()?.id)
            navController.navigate(AirPropRoutes.ROUTE_CREATE_TRANSACTION)
          },
          onOpenCommissions = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_MANAGEMENT)
          },
          onTransactionClick = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_TRANSACTION_DETAILS)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
          onOpenApprovals = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_APPROVAL)
          },
          onOpenPayouts = { navController.navigate(AirPropRoutes.ROUTE_COMMISSION_PAYOUT) },
        )
      }

      // 14. Transaction Details
      composable(AirPropRoutes.ROUTE_TRANSACTION_DETAILS) {
        val txn = transactions.firstOrNull { it.id == selectedTransactionId } ?: transactions.firstOrNull()
        TransactionDetailsScreen(
          transaction = txn,
          timelines = transactionTimelines,
          properties = properties,
          onBackClick = { navController.popBackStack() },
          onStageChanged = operationsViewModel::updateTransactionStage,
          onManageCommission = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_MANAGEMENT)
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
          onOpenApprovalQueue = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_APPROVAL)
          },
        )
      }

      // 15. Create Transaction
      composable(AirPropRoutes.ROUTE_CREATE_TRANSACTION) {
        CreateTransactionScreen(
          properties = properties,
          buyers = buyers,
          sellers = sellers,
          formState = createTransactionForm,
          onUpdate = operationsViewModel::updateCreateTransactionForm,
          onSaveClick = {
            operationsViewModel.saveNewTransaction(properties) {
              navController.popBackStack()
            }
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 16. Commission Management
      composable(AirPropRoutes.ROUTE_COMMISSION_MANAGEMENT) {
        val txn = transactions.firstOrNull { it.id == selectedTransactionId } ?: transactions.firstOrNull()
        CommissionManagementScreen(
          transaction = txn,
          onBackClick = { navController.popBackStack() },
          onApproveCommission = operationsViewModel::approveCommission,
          onUpdatePayoutStatus = operationsViewModel::advancePayoutStatus,
          onSelectMainTab = navigateToMainAnalyticsTab,
          onOpenApprovalScreen = { txnId ->
            operationsViewModel.selectTransaction(txnId)
            navController.navigate(AirPropRoutes.ROUTE_COMMISSION_APPROVAL)
          },
          onOpenPayoutScreen = { navController.navigate(AirPropRoutes.ROUTE_COMMISSION_PAYOUT) },
        )
      }

      // 17. Commission Approval
      composable(AirPropRoutes.ROUTE_COMMISSION_APPROVAL) {
        val txn = transactions.firstOrNull { it.id == selectedTransactionId } ?: transactions.firstOrNull()
        CommissionApprovalScreen(
          transaction = txn,
          approvalHistory = commissionApprovalHistory,
          remarks = approvalRemarks,
          onRemarksChange = operationsViewModel::updateApprovalRemarks,
          onApproveClick = operationsViewModel::approveCommissionFromQueue,
          onRejectClick = operationsViewModel::rejectCommissionFromQueue,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 18. Commission Payout
      composable(AirPropRoutes.ROUTE_COMMISSION_PAYOUT) {
        CommissionPayoutScreen(
          payouts = commissionPayouts,
          onUpdatePayout = operationsViewModel::updatePayoutRecord,
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 19. Notification Centre
      composable(AirPropRoutes.ROUTE_NOTIFICATION_CENTRE) {
        NotificationCentreScreen(
          notifications = notifications,
          onBackClick = { navController.popBackStack() },
          onOpenPreferences = { navController.navigate(AirPropRoutes.ROUTE_NOTIFICATION_PREFERENCES) },
          onOpenDetails = { notif ->
            operationsViewModel.selectNotification(notif.id)
            operationsViewModel.markNotificationRead(notif)
            navController.navigate(AirPropRoutes.ROUTE_NOTIFICATION_DETAILS)
          },
          onMarkRead = operationsViewModel::markNotificationRead,
          onMarkAllRead = operationsViewModel::markAllNotificationsRead,
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 20. Notification Details
      composable(AirPropRoutes.ROUTE_NOTIFICATION_DETAILS) {
        val notif = notifications.firstOrNull { it.id == selectedNotificationId } ?: notifications.firstOrNull()
        NotificationDetailsScreen(
          notification = notif,
          onBackClick = { navController.popBackStack() },
          onClearNotification = { notifId ->
            operationsViewModel.clearNotification(notifId) {
              navController.popBackStack()
            }
          },
          onViewDetailsTarget = { target ->
            when (target.targetRoute) {
              AirPropRoutes.ROUTE_COMMISSION_APPROVAL -> {
                val matchedTxn = transactions.firstOrNull { it.txnCode == target.relatedTransactionCode } ?: transactions.firstOrNull()
                matchedTxn?.let { operationsViewModel.selectTransaction(it.id) }
                navController.navigate(AirPropRoutes.ROUTE_COMMISSION_APPROVAL)
              }
              AirPropRoutes.ROUTE_TRANSACTION_DETAILS -> {
                val matchedTxn = transactions.firstOrNull { it.txnCode == target.relatedTransactionCode } ?: transactions.firstOrNull()
                matchedTxn?.let { operationsViewModel.selectTransaction(it.id) }
                navController.navigate(AirPropRoutes.ROUTE_TRANSACTION_DETAILS)
              }
              AirPropRoutes.ROUTE_LEAD_DETAILS -> {
                val matchedLead = leads.firstOrNull { it.fullName.equals(target.relatedLeadBuyer, ignoreCase = true) } ?: leads.firstOrNull()
                matchedLead?.let { crmViewModel.selectLead(it.id) }
                navController.navigate(AirPropRoutes.ROUTE_LEAD_DETAILS)
              }
              AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT -> {
                val matchedLead = leads.firstOrNull { it.fullName.equals(target.relatedLeadBuyer, ignoreCase = true) } ?: leads.firstOrNull()
                matchedLead?.let { crmViewModel.selectLead(it.id) }
                navController.navigate(AirPropRoutes.ROUTE_FOLLOW_UP_MANAGEMENT)
              }
              AirPropRoutes.ROUTE_SITE_VISIT_DETAILS -> {
                val matchedVisit = siteVisits.firstOrNull { it.visitCode == target.relatedTransactionCode } ?: siteVisits.firstOrNull()
                matchedVisit?.let { operationsViewModel.selectVisit(it.id) }
                navController.navigate(AirPropRoutes.ROUTE_SITE_VISIT_DETAILS)
              }
              AirPropRoutes.ROUTE_INVITATION_STATUS -> {
                navController.navigate(AirPropRoutes.ROUTE_INVITATION_STATUS)
              }
              else -> {
                navController.navigate(AirPropRoutes.ROUTE_DASHBOARD) { launchSingleTop = true }
              }
            }
          },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }

      // 21. Notification Preferences
      composable(AirPropRoutes.ROUTE_NOTIFICATION_PREFERENCES) {
        NotificationPreferencesScreen(
          prefsState = notificationPreferences,
          onSavePreferences = { newPrefs ->
            operationsViewModel.saveNotificationPreferences(newPrefs) {
              navController.popBackStack()
            }
          },
          onBackClick = { navController.popBackStack() },
          onSelectMainTab = navigateToMainAnalyticsTab,
        )
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .navigationBarsPadding()
        .padding(bottom = 84.dp, start = 16.dp, end = 16.dp),
    )
  }
}
