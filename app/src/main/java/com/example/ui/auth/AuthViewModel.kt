package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AirPropRepository
import com.example.data.CompanyProfileEntity
import com.example.data.SessionState
import com.example.data.TeamMemberInviteEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

enum class LoginNetworkErrorType {
  NO_INTERNET,
  SERVER_UNAVAILABLE,
}

data class LoginErrorUiState(
  val errorType: LoginNetworkErrorType = LoginNetworkErrorType.NO_INTERNET,
  val attemptedEmail: String = "",
  val isRetrying: Boolean = false,
  val inlineFeedback: String? = null,
)

data class LoginUiState(
  val email: String = "",
  val password: String = "",
  val rememberMe: Boolean = false,
  val isLoading: Boolean = false,
  val isSuccess: Boolean = false,
  val bannerError: String? = null,
  val emailError: String? = null,
  val passwordError: String? = null,
)

data class ForgotPasswordUiState(
  val email: String = "",
  val emailError: String? = null,
  val resetTargetEmail: String = "elena@harborviewrealty.com",
  val confirmationBanner: String? = null,
)

data class ResetPasswordUiState(
  val newPassword: String = "",
  val confirmPassword: String = "",
  val confirmError: String? = null,
  val infoBanner: String? = null,
) {
  val hasMinLength: Boolean get() = newPassword.length >= 8
  val hasUppercase: Boolean get() = newPassword.any { it.isUpperCase() }
  val hasNumber: Boolean get() = newPassword.any { it.isDigit() }
  val allRulesMet: Boolean get() = hasMinLength && hasUppercase && hasNumber && confirmPassword.isNotEmpty() && newPassword == confirmPassword
}

data class WorkspaceOnboardingUiState(
  // Step 1: Company Info
  val companyName: String = "",
  val businessType: String = "",
  val companyEmail: String = "",
  val contactNumber: String = "",
  val businessAddress: String = "",
  val city: String = "",
  val state: String = "",
  val pinCode: String = "",
  val logoUri: String = "",
  val companyError: String? = null,

  // Step 2: Company Details
  val companyWebsite: String = "",
  val registrationType: String = "",
  val registrationNumber: String = "",
  val yearEstablished: String = "2018",
  val teamSize: String = "",
  val companyFocus: String = "",
  val detailsError: String? = null,

  // Step 3: Subscription Plan
  val billingCycle: String = "Monthly",
  val selectedPlan: String = "Growth",

  // Step 4: Invite Team
  val memberName: String = "",
  val memberEmail: String = "",
  val memberDepartment: String = "",
  val memberRole: String = "",
  val reportingManager: String = "",
  val addedMembersCount: Int = 1,
  val teamInviteError: String? = null,

  // Admin Account Setup
  val adminFullName: String = "",
  val adminEmail: String = "",
  val adminPassword: String = "",
  val adminConfirmPassword: String = "",
  val adminError: String? = null,
) {
  val adminHas8Chars: Boolean get() = adminPassword.length >= 8
  val adminHasUpper: Boolean get() = adminPassword.any { it.isUpperCase() }
  val adminHasDigit: Boolean get() = adminPassword.any { it.isDigit() }
  val adminHasSpecial: Boolean get() = adminPassword.any { !it.isLetterOrDigit() }
}

class AuthViewModel(
  private val repository: AirPropRepository,
  private val isNetworkAvailable: () -> Boolean = { true },
) : ViewModel() {

  private val _sessionState = MutableStateFlow(SessionState())
  val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

  val teamInvites: StateFlow<List<TeamMemberInviteEntity>> = repository.teamInvites
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _isSessionLoaded = MutableStateFlow(false)
  val isSessionLoaded: StateFlow<Boolean> = _isSessionLoaded.asStateFlow()

  private val _loginState = MutableStateFlow(LoginUiState())
  val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

  private val _loginErrorState = MutableStateFlow(LoginErrorUiState())
  val loginErrorState: StateFlow<LoginErrorUiState> = _loginErrorState.asStateFlow()

  private val _forgotState = MutableStateFlow(ForgotPasswordUiState())
  val forgotState: StateFlow<ForgotPasswordUiState> = _forgotState.asStateFlow()

  private val _resetState = MutableStateFlow(ResetPasswordUiState())
  val resetState: StateFlow<ResetPasswordUiState> = _resetState.asStateFlow()

  private val _onboardingState = MutableStateFlow(WorkspaceOnboardingUiState())
  val onboardingState: StateFlow<WorkspaceOnboardingUiState> = _onboardingState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      val initialSession = repository.session.first()
      _sessionState.value = initialSession
      if (initialSession.rememberMe && initialSession.savedEmail.isNotBlank()) {
        _loginState.update { it.copy(email = initialSession.savedEmail, rememberMe = true) }
      }
      _isSessionLoaded.value = true
      repository.session.collect { updated ->
        _sessionState.value = updated
      }
    }
  }

  fun onLoginEmailChanged(email: String) {
    _loginState.update {
      it.copy(email = email, emailError = null, bannerError = null, isSuccess = false)
    }
  }

  fun onLoginPasswordChanged(password: String) {
    _loginState.update {
      it.copy(password = password, passwordError = null, bannerError = null, isSuccess = false)
    }
  }

  fun onRememberMeChanged(remember: Boolean) {
    _loginState.update { it.copy(rememberMe = remember) }
  }

  fun submitLogin(onNetworkError: () -> Unit = {}) {
    val current = _loginState.value
    val trimmedEmail = current.email.trim()
    val password = current.password

    if (trimmedEmail.isEmpty() && password.isEmpty()) {
      _loginState.update {
        it.copy(
          bannerError = "Please enter your email and password to sign in.",
          emailError = "Email address is required.",
          passwordError = "Password is required.",
        )
      }
      return
    }

    if (trimmedEmail.isEmpty()) {
      _loginState.update {
        it.copy(emailError = "Email address is required.")
      }
      return
    }

    if (!EMAIL_REGEX.matches(trimmedEmail)) {
      _loginState.update {
        it.copy(emailError = "Please enter a valid email address.")
      }
      return
    }

    if (password.isEmpty()) {
      _loginState.update {
        it.copy(passwordError = "Password is required.")
      }
      return
    }

    viewModelScope.launch {
      _loginState.update {
        it.copy(isLoading = true, bannerError = null, emailError = null, passwordError = null)
      }
      delay(800)

      if (!isNetworkAvailable()) {
        _loginState.update { it.copy(isLoading = false) }
        _loginErrorState.value = LoginErrorUiState(
          errorType = LoginNetworkErrorType.NO_INTERNET,
          attemptedEmail = trimmedEmail,
          isRetrying = false,
        )
        onNetworkError()
        return@launch
      }

      if (trimmedEmail.endsWith(".offline", ignoreCase = true) ||
        trimmedEmail.contains("servererror", ignoreCase = true)
      ) {
        _loginState.update { it.copy(isLoading = false) }
        _loginErrorState.value = LoginErrorUiState(
          errorType = LoginNetworkErrorType.SERVER_UNAVAILABLE,
          attemptedEmail = trimmedEmail,
          isRetrying = false,
        )
        onNetworkError()
        return@launch
      }

      val session = repository.session.first()
      val matchesRegistered = trimmedEmail.equals(session.registeredEmail, ignoreCase = true) &&
        password == session.registeredPassword
      val matchesDefaultDemo = trimmedEmail.equals("elena@harborviewrealty.com", ignoreCase = true) &&
        password == "HarborView#2026"

      if (matchesRegistered || matchesDefaultDemo) {
        repository.setAuthenticated(
          authenticated = true,
          rememberMe = current.rememberMe,
          email = trimmedEmail,
        )
        _loginState.update { it.copy(isLoading = false, isSuccess = true) }
      } else {
        _loginState.update {
          it.copy(
            isLoading = false,
            isSuccess = false,
            passwordError = "Incorrect password. Please try again.",
          )
        }
      }
    }
  }

  fun retryLoginFromError(onReturnedToLogin: () -> Unit) {
    val current = _loginState.value
    val trimmedEmail = current.email.trim()
    val password = current.password

    viewModelScope.launch {
      _loginErrorState.update { it.copy(isRetrying = true, inlineFeedback = null) }
      delay(900)

      if (!isNetworkAvailable()) {
        _loginErrorState.update {
          it.copy(
            errorType = LoginNetworkErrorType.NO_INTERNET,
            isRetrying = false,
            inlineFeedback = "Still offline. Please verify your internet connection.",
          )
        }
        return@launch
      }

      if (trimmedEmail.endsWith(".offline", ignoreCase = true) ||
        trimmedEmail.contains("servererror", ignoreCase = true)
      ) {
        _loginErrorState.update {
          it.copy(
            errorType = LoginNetworkErrorType.SERVER_UNAVAILABLE,
            isRetrying = false,
            inlineFeedback = "Server is still unavailable. Please try again shortly.",
          )
        }
        return@launch
      }

      val session = repository.session.first()
      val matchesRegistered = trimmedEmail.equals(session.registeredEmail, ignoreCase = true) &&
        password == session.registeredPassword
      val matchesDefaultDemo = trimmedEmail.equals("elena@harborviewrealty.com", ignoreCase = true) &&
        password == "HarborView#2026"

      _loginErrorState.update { it.copy(isRetrying = false, inlineFeedback = null) }
      if (matchesRegistered || matchesDefaultDemo) {
        repository.setAuthenticated(
          authenticated = true,
          rememberMe = current.rememberMe,
          email = trimmedEmail,
        )
        _loginState.update { it.copy(isLoading = false, isSuccess = true, passwordError = null, bannerError = null) }
      } else {
        _loginState.update {
          it.copy(
            isLoading = false,
            isSuccess = false,
            passwordError = "Incorrect password. Please try again.",
          )
        }
      }
      onReturnedToLogin()
    }
  }

  fun resetLoginFeedback() {
    _loginState.update { it.copy(isSuccess = false, isLoading = false, bannerError = null) }
  }

  fun onForgotEmailChanged(email: String) {
    _forgotState.update { it.copy(email = email, emailError = null, confirmationBanner = null) }
  }

  fun submitForgotPassword(onLinkSent: () -> Unit) {
    val email = _forgotState.value.email.trim()
    if (email.isEmpty() || !EMAIL_REGEX.matches(email)) {
      _forgotState.update { it.copy(emailError = "Please enter a valid registered email address.") }
      return
    }
    _forgotState.update { it.copy(resetTargetEmail = email, emailError = null, confirmationBanner = null) }
    onLinkSent()
  }

  fun onNewPasswordChanged(value: String) {
    _resetState.update { it.copy(newPassword = value, confirmError = null, infoBanner = null) }
  }

  fun onConfirmNewPasswordChanged(value: String) {
    _resetState.update { it.copy(confirmPassword = value, confirmError = null, infoBanner = null) }
  }

  fun resendResetLink() {
    val message = "A new reset link has been sent to ${_forgotState.value.resetTargetEmail}."
    _forgotState.update { it.copy(confirmationBanner = message) }
    _resetState.update { it.copy(infoBanner = message) }
  }

  fun submitResetPassword(onCompleted: () -> Unit) {
    val state = _resetState.value
    if (!state.hasMinLength || !state.hasUppercase || !state.hasNumber) {
      _resetState.update { it.copy(confirmError = "Please satisfy all password requirements above.") }
      return
    }
    if (state.newPassword != state.confirmPassword) {
      _resetState.update { it.copy(confirmError = "Passwords do not match.") }
      return
    }
    viewModelScope.launch {
      repository.resetPassword(_forgotState.value.resetTargetEmail, state.newPassword)
      _loginState.update {
        it.copy(
          email = _forgotState.value.resetTargetEmail,
          password = "",
          isSuccess = false,
          bannerError = null,
        )
      }
      _resetState.value = ResetPasswordUiState()
      onCompleted()
    }
  }

  fun updateOnboarding(transform: (WorkspaceOnboardingUiState) -> WorkspaceOnboardingUiState) {
    _onboardingState.update {
      transform(it).copy(companyError = null, detailsError = null, teamInviteError = null, adminError = null)
    }
  }

  fun validateCompanyStepAndContinue(onValid: () -> Unit) {
    val s = _onboardingState.value
    if (s.companyName.isBlank() || s.businessType.isBlank() || s.companyEmail.isBlank() ||
      s.contactNumber.isBlank() || s.businessAddress.isBlank() || s.city.isBlank() ||
      s.state.isBlank() || s.pinCode.isBlank()
    ) {
      _onboardingState.update {
        it.copy(companyError = "Please complete all required company workspace fields.")
      }
      return
    }
    if (!EMAIL_REGEX.matches(s.companyEmail.trim())) {
      _onboardingState.update {
        it.copy(companyError = "Please enter a valid company email address.")
      }
      return
    }
    onValid()
  }

  fun validateAdminStepAndContinue(onValid: () -> Unit) {
    val s = _onboardingState.value
    if (s.adminFullName.isBlank() || s.adminEmail.isBlank()) {
      _onboardingState.update { it.copy(adminError = "Full name and administrator email are required.") }
      return
    }
    if (!EMAIL_REGEX.matches(s.adminEmail.trim())) {
      _onboardingState.update { it.copy(adminError = "Please enter a valid administrator email address.") }
      return
    }
    if (!s.adminHas8Chars || !s.adminHasUpper || !s.adminHasDigit || !s.adminHasSpecial) {
      _onboardingState.update { it.copy(adminError = "Please satisfy all password requirements.") }
      return
    }
    if (s.adminPassword != s.adminConfirmPassword) {
      _onboardingState.update { it.copy(adminError = "Passwords do not match.") }
      return
    }
    onValid()
  }

  fun validateCompanyDetailsAndContinue(onValid: () -> Unit) {
    val s = _onboardingState.value
    if (s.registrationType.isBlank() || s.registrationNumber.isBlank() || s.teamSize.isBlank() || s.companyFocus.isBlank()) {
      _onboardingState.update {
        it.copy(detailsError = "Please complete all required registration and profile fields.")
      }
      return
    }
    onValid()
  }

  fun addTeamMemberInvite() {
    val s = _onboardingState.value
    if (s.memberName.isBlank() || s.memberEmail.isBlank() || s.memberDepartment.isBlank() || s.memberRole.isBlank()) {
      _onboardingState.update {
        it.copy(teamInviteError = "Please fill in employee name, email, department, and role.")
      }
      return
    }
    if (!EMAIL_REGEX.matches(s.memberEmail.trim())) {
      _onboardingState.update {
        it.copy(teamInviteError = "Please enter a valid employee email address.")
      }
      return
    }
    viewModelScope.launch {
      repository.addTeamInvite(
        TeamMemberInviteEntity(
          employeeName = s.memberName.trim(),
          employeeEmail = s.memberEmail.trim(),
          department = s.memberDepartment,
          role = s.memberRole,
          reportingManager = s.reportingManager.ifBlank { s.adminFullName.trim().ifBlank { "Arjun Mehta" } },
          status = "Pending",
        ),
      )
      _onboardingState.update {
        it.copy(
          memberName = "",
          memberEmail = "",
          addedMembersCount = it.addedMembersCount + 1,
          teamInviteError = null,
        )
      }
    }
  }

  fun completeWorkspaceOnboarding(sendCurrentMember: Boolean, onCompleted: () -> Unit) {
    val s = _onboardingState.value
    viewModelScope.launch {
      if (sendCurrentMember && s.memberName.isNotBlank() && s.memberEmail.isNotBlank()) {
        repository.addTeamInvite(
          TeamMemberInviteEntity(
            employeeName = s.memberName.trim(),
            employeeEmail = s.memberEmail.trim(),
            department = s.memberDepartment.ifBlank { "Sales" },
            role = s.memberRole.ifBlank { "Advisor" },
            reportingManager = s.reportingManager.ifBlank { s.adminFullName.trim().ifBlank { "Arjun Mehta" } },
            status = "Pending",
          ),
        )
      }
      val existing = repository.companyProfile.first()
      val finalCompanyName = s.companyName.trim().ifBlank { existing?.companyName ?: "Harborview Realty" }
      val finalAdminName = s.adminFullName.trim().ifBlank { existing?.adminName ?: "Arjun Mehta" }
      val finalAdminEmail = s.adminEmail.trim().ifBlank { existing?.adminEmail ?: "elena@harborviewrealty.com" }
      val finalCompanyEmail = s.companyEmail.trim().ifBlank { existing?.companyEmail ?: "hello@harborviewrealty.com" }
      val finalPhone = if (s.contactNumber.isNotBlank()) "+91 ${s.contactNumber.trim()}" else existing?.phoneNumber ?: "+1 (415) 555-0192"

      repository.saveCompanyProfile(
        (existing ?: CompanyProfileEntity(
          id = 1,
          companyName = finalCompanyName,
          businessType = s.businessType.ifBlank { "Real Estate Brokerage" },
          registrationNumber = s.registrationNumber.ifBlank { "REG-CA-2019-88412" },
          website = s.companyWebsite.ifBlank { "www.harborviewrealty.com" },
          companyDescription = s.companyFocus.ifBlank { "Full-service real estate brokerage." },
          companyEmail = finalCompanyEmail,
          phoneNumber = finalPhone,
          alternatePhoneNumber = "",
          officeAddress = s.businessAddress.ifBlank { "450 Market St, Suite 300" },
          city = s.city.ifBlank { "Mumbai" },
          state = s.state.ifBlank { "Maharashtra" },
          pinCode = s.pinCode.ifBlank { "400051" },
          logoUri = s.logoUri,
          isVerified = true,
          adminName = finalAdminName,
          adminEmail = finalAdminEmail,
          adminPhone = finalPhone,
          adminRole = "Company Administrator",
          workspaceName = "$finalCompanyName Workspace",
          workspaceId = "WS-AP-9042",
          workspaceStatus = "Active",
          accountPlan = "${s.selectedPlan} Plan",
        )).copy(
          companyName = finalCompanyName,
          businessType = s.businessType.ifBlank { existing?.businessType ?: "Real Estate Brokerage" },
          companyEmail = finalCompanyEmail,
          phoneNumber = finalPhone,
          officeAddress = s.businessAddress.trim().ifBlank { existing?.officeAddress ?: "450 Market St, Suite 300" },
          city = s.city.trim().ifBlank { existing?.city ?: "Mumbai" },
          state = s.state.trim().ifBlank { existing?.state ?: "Maharashtra" },
          pinCode = s.pinCode.trim().ifBlank { existing?.pinCode ?: "400051" },
          logoUri = s.logoUri.ifBlank { existing?.logoUri ?: "" },
          adminName = finalAdminName,
          adminEmail = finalAdminEmail,
          adminRole = "Company Administrator",
          website = s.companyWebsite.trim().ifBlank { existing?.website ?: "www.harborviewrealty.com" },
          registrationType = s.registrationType.ifBlank { "RERA & GSTIN" },
          registrationNumber = s.registrationNumber.trim().ifBlank { existing?.registrationNumber ?: "REG-CA-2019-88412" },
          yearEstablished = s.yearEstablished.trim().ifBlank { "2018" },
          teamSize = s.teamSize.ifBlank { "15–50 Employees" },
          companyDescription = s.companyFocus.trim().ifBlank { existing?.companyDescription ?: "" },
          selectedPlan = s.selectedPlan,
          billingCycle = s.billingCycle,
          accountPlan = "${s.selectedPlan} Plan • 32 Active Seats",
          workspaceName = "$finalCompanyName Workspace",
          workspaceStatus = "Active",
        ),
      )

      if (s.adminEmail.isNotBlank() && s.adminPassword.isNotBlank()) {
        repository.registerWorkspaceAdmin(finalAdminEmail, s.adminPassword)
      } else {
        repository.setAuthenticated(
          authenticated = true,
          rememberMe = true,
          email = finalAdminEmail,
        )
      }
      _loginState.update {
        it.copy(
          email = finalAdminEmail,
          password = "",
          rememberMe = true,
          isSuccess = false,
          bannerError = null,
        )
      }
      onCompleted()
    }
  }

  fun createWorkspaceAndAdmin(onSuccess: () -> Unit) {
    val s = _onboardingState.value
    if (s.adminFullName.isBlank() || s.adminEmail.isBlank()) {
      _onboardingState.update { it.copy(adminError = "Full name and administrator email are required.") }
      return
    }
    if (!s.adminHas8Chars || !s.adminHasUpper || !s.adminHasDigit || !s.adminHasSpecial) {
      _onboardingState.update { it.copy(adminError = "Please satisfy all password requirements.") }
      return
    }
    if (s.adminPassword != s.adminConfirmPassword) {
      _onboardingState.update { it.copy(adminError = "Passwords do not match.") }
      return
    }

    viewModelScope.launch {
      val existing = repository.companyProfile.first()
      repository.saveCompanyProfile(
        CompanyProfileEntity(
          id = 1,
          companyName = s.companyName.ifBlank { existing?.companyName ?: "Harborview Realty" },
          businessType = s.businessType.ifBlank { existing?.businessType ?: "Real Estate Brokerage" },
          registrationNumber = existing?.registrationNumber ?: "REG-CA-2026-10421",
          website = existing?.website ?: "www.harborviewrealty.com",
          companyDescription = existing?.companyDescription ?: "Real estate workspace.",
          companyEmail = s.companyEmail.ifBlank { existing?.companyEmail ?: "hello@harborviewrealty.com" },
          phoneNumber = if (s.contactNumber.isNotBlank()) "+91 ${s.contactNumber.trim()}" else existing?.phoneNumber ?: "",
          alternatePhoneNumber = existing?.alternatePhoneNumber ?: "",
          officeAddress = existing?.officeAddress ?: "450 Market St, Suite 300",
          city = s.city.ifBlank { existing?.city ?: "Mumbai" },
          state = s.state.ifBlank { existing?.state ?: "Maharashtra" },
          pinCode = s.pinCode.ifBlank { existing?.pinCode ?: "400051" },
          logoUri = s.logoUri,
          isVerified = true,
          adminName = s.adminFullName.trim(),
          adminEmail = s.adminEmail.trim(),
          adminPhone = existing?.adminPhone ?: "+91 98200 12345",
          adminRole = "Company Administrator",
          workspaceName = "${s.companyName.ifBlank { existing?.companyName ?: "Harborview Realty" }} Workspace",
          workspaceId = existing?.workspaceId ?: "WS-AP-9042",
          workspaceStatus = "Active",
          accountPlan = existing?.accountPlan ?: "Growth Plan • 32 Active Seats",
        ),
      )
      repository.registerWorkspaceAdmin(s.adminEmail.trim(), s.adminPassword)
      onSuccess()
    }
  }

  fun signOut(onSignedOut: () -> Unit) {
    viewModelScope.launch {
      repository.signOut()
      _loginState.update { it.copy(password = "", isSuccess = false, bannerError = null) }
      onSignedOut()
    }
  }
}
