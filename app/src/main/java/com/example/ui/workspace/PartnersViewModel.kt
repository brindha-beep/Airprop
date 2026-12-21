package com.example.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AirPropApiException
import com.example.data.AirPropRepository
import com.example.data.ChannelPartnerEntity
import com.example.data.IndependentAgentEntity
import com.example.data.InvitationEntity
import com.example.data.VerificationDocumentEntity
import com.example.util.AirPropDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ByoInviteFormState(
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val role: String = "Lead Referral Partner",
  val message: String = "",
  val errorMessage: String? = null,
)

data class PartnershipInviteFormState(
  val role: String = "Authorized Channel Partner",
  val commissionPercent: String = "2.0%",
  val inviteExpiry: String = "7 Days",
  val projectScope: String = "The Meridian Loft, Harborview Crest",
  val note: String = "We would love to collaborate with you on our South Mumbai luxury inventory.",
)

data class AgentRegistrationFormState(
  val photoUri: String = "",
  val fullName: String = "",
  val phone: String = "+91 98200 11223",
  val experience: String = "4–7 Years",
  val serviceAreas: String = "Bandra West, Worli, BKC",
  val specialization: String = "Luxury Residential",
  val attachedDocName: String = "",
  val consentAccepted: Boolean = true,
  val errorMessage: String? = null,
)

class PartnersViewModel(private val repository: AirPropRepository) : ViewModel() {

  val partners: StateFlow<List<ChannelPartnerEntity>> = repository.channelPartners
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val agents: StateFlow<List<IndependentAgentEntity>> = repository.independentAgents
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val invitations: StateFlow<List<InvitationEntity>> = repository.invitations
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val verificationDocs: StateFlow<List<VerificationDocumentEntity>> = repository.verificationDocuments
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _selectedPartnerId = MutableStateFlow<Int?>(null)
  val selectedPartnerId: StateFlow<Int?> = _selectedPartnerId.asStateFlow()

  private val _selectedAgentId = MutableStateFlow<Int?>(null)
  val selectedAgentId: StateFlow<Int?> = _selectedAgentId.asStateFlow()

  private val _byoInviteForm = MutableStateFlow(ByoInviteFormState())
  val byoInviteForm: StateFlow<ByoInviteFormState> = _byoInviteForm.asStateFlow()

  private val _partnershipInviteForm = MutableStateFlow(PartnershipInviteFormState())
  val partnershipInviteForm: StateFlow<PartnershipInviteFormState> = _partnershipInviteForm.asStateFlow()

  private val _agentRegForm = MutableStateFlow(AgentRegistrationFormState())
  val agentRegForm: StateFlow<AgentRegistrationFormState> = _agentRegForm.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun selectPartner(partnerId: Int) {
    _selectedPartnerId.value = partnerId
  }

  fun selectAgent(agentId: Int) {
    _selectedAgentId.value = agentId
  }

  private suspend fun persistProfile(action: suspend () -> Unit): Boolean {
    return try {
      action()
      true
    } catch (error: AirPropApiException) {
      _statusMessage.value = "Could not save profile: ${error.message}"
      false
    }
  }

  fun togglePartnerActive(partner: ChannelPartnerEntity) {
    viewModelScope.launch {
      if (persistProfile { repository.updateChannelPartner(partner.copy(isActive = !partner.isActive)) }) {
        _statusMessage.value = if (partner.isActive) "${partner.fullName} deactivated." else "${partner.fullName} reactivated."
      }
    }
  }

  fun updateVerificationDecision(partner: ChannelPartnerEntity, newStatus: String, remarks: String) {
    viewModelScope.launch {
      if (persistProfile { repository.updateChannelPartner(partner.copy(verificationStatus = newStatus)) }) {
        _statusMessage.value = "${partner.fullName} marked as $newStatus."
      }
    }
  }

  fun attachVerificationDoc(partnerCode: String, docTitle: String) {
    viewModelScope.launch {
      repository.addVerificationDoc(
        VerificationDocumentEntity(
          partnerCode = partnerCode,
          docTitle = docTitle,
          docMeta = "Uploaded document • PDF (1.1 MB)",
          docStatus = "Clear",
        ),
      )
      _statusMessage.value = "Document uploaded for review."
    }
  }

  fun updateByoInviteForm(transform: (ByoInviteFormState) -> ByoInviteFormState) {
    _byoInviteForm.update { transform(it).copy(errorMessage = null) }
  }

  fun submitByoInvite(onSent: () -> Unit) {
    val f = _byoInviteForm.value
    if (f.fullName.isBlank() || f.email.isBlank() || f.phone.isBlank()) {
      _byoInviteForm.update { it.copy(errorMessage = "Please fill in partner name, email, and contact number.") }
      return
    }
    viewModelScope.launch {
      val name = f.fullName.trim()
      val expiryDays = 7L
      val sentDate = AirPropDateTime.formatToday()
      val initials = name.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "BP" }
      repository.sendInvitation(
        InvitationEntity(
          recipientName = name,
          companyOrRole = "BYO Partner • ${f.role}",
          email = f.email.trim(),
          phone = f.phone.trim(),
          partnershipRole = f.role,
          commissionPercent = "2.0%",
          inviteExpiry = "7 Days",
          assignedProjectScope = "All Active Projects",
          invitationNote = f.message.trim(),
          status = "Pending",
          sentDate = sentDate,
          statusDateLabel = "Expires: ${AirPropDateTime.formatDate(AirPropDateTime.today().plusDays(expiryDays))}",
        ),
      )
      val saved = persistProfile {
        repository.saveChannelPartner(
          ChannelPartnerEntity(
          partnerCode = "#CP-${(1200..1999).random()}",
          initials = initials,
          avatarColorHex = 0xFF1B64C2L,
          fullName = name,
          companyOrTagline = "${f.role} • BYO Partner",
          partnerType = "BYO Channel Partner",
          role = f.role,
          phone = f.phone.trim(),
          email = f.email.trim(),
          reraId = "Pending",
          city = "Mumbai, MH",
          associatedCompaniesSummary = "Harborview Realty",
          joinedDate = sentDate,
          verificationStatus = "Pending",
          inviteStatus = "Pending",
          ),
        )
      }
      if (!saved) return@launch
      _byoInviteForm.value = ByoInviteFormState()
      _statusMessage.value = "Invitation sent to $name."
      onSent()
    }
  }

  fun resendInvitation(invitation: InvitationEntity) {
    viewModelScope.launch {
      val expiryDays = invitation.inviteExpiry.filter(Char::isDigit).toLongOrNull() ?: 7L
      repository.updateInvitation(
        invitation.copy(
          status = "Pending",
          sentDate = AirPropDateTime.formatToday(),
          statusDateLabel = "Expires: ${AirPropDateTime.formatDate(AirPropDateTime.today().plusDays(expiryDays))}",
        ),
      )
      _statusMessage.value = "Invitation resent to ${invitation.recipientName}."
    }
  }

  fun cancelInvitation(invitation: InvitationEntity) {
    viewModelScope.launch {
      repository.updateInvitation(
        invitation.copy(
          status = "Cancelled",
          statusDateLabel = "Cancelled: ${AirPropDateTime.formatToday()}",
        ),
      )
      _statusMessage.value = "Invitation cancelled."
    }
  }

  fun updatePartnershipInviteForm(transform: (PartnershipInviteFormState) -> PartnershipInviteFormState) {
    _partnershipInviteForm.update(transform)
  }

  fun sendCompanyPartnershipInvite(agent: IndependentAgentEntity, onSent: () -> Unit) {
    val f = _partnershipInviteForm.value
    viewModelScope.launch {
      val expiryDays = f.inviteExpiry.filter(Char::isDigit).toLongOrNull() ?: 7L
      val sentDate = AirPropDateTime.formatToday()
      repository.sendInvitation(
        InvitationEntity(
          recipientName = agent.fullName,
          companyOrRole = "Independent Agent • ${f.role}",
          email = "${agent.fullName.lowercase().replace(" ", ".")}@realty.in",
          phone = agent.phone,
          partnershipRole = f.role,
          commissionPercent = f.commissionPercent,
          inviteExpiry = f.inviteExpiry,
          assignedProjectScope = f.projectScope,
          invitationNote = f.note,
          status = "Pending",
          sentDate = sentDate,
          statusDateLabel = "Expires: ${AirPropDateTime.formatDate(AirPropDateTime.today().plusDays(expiryDays))}",
        ),
      )
      _statusMessage.value = "Partnership invite sent to ${agent.fullName}."
      onSent()
    }
  }

  fun updateAgentRegForm(transform: (AgentRegistrationFormState) -> AgentRegistrationFormState) {
    _agentRegForm.update { transform(it).copy(errorMessage = null) }
  }

  fun submitAgentRegistration(onRegistered: () -> Unit) {
    val f = _agentRegForm.value
    if (f.fullName.isBlank() || f.phone.isBlank() || f.serviceAreas.isBlank()) {
      _agentRegForm.update { it.copy(errorMessage = "Please fill in full name, phone, and service areas.") }
      return
    }
    if (!f.consentAccepted) {
      _agentRegForm.update { it.copy(errorMessage = "Please accept RERA verification consent to submit.") }
      return
    }
    viewModelScope.launch {
      val name = f.fullName.trim()
      val initials = name.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "IA" }
      val saved = persistProfile {
        repository.registerIndependentAgent(
          IndependentAgentEntity(
          agentCode = "#IA-${(2100..2999).random()}",
          initials = initials,
          avatarColorHex = 0xFF13345DL,
          fullName = name,
          serviceAreas = f.serviceAreas.trim(),
          experienceLabel = f.experience,
          specialization = f.specialization,
          availability = "Available",
          verificationStatus = "Pending",
          companiesCount = 0,
          closedDealsCount = 0,
          reraId = "A51900099120",
          phone = f.phone.trim(),
          photoUri = f.photoUri,
          ),
        )
      }
      if (!saved) return@launch
      _agentRegForm.value = AgentRegistrationFormState()
      _statusMessage.value = "Independent agent registration submitted."
      onRegistered()
    }
  }
}
