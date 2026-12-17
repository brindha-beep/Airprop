package com.example.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AirPropRepository
import com.example.data.BuyerEntity
import com.example.data.CommunicationRecordEntity
import com.example.data.CompanyRelationshipEntity
import com.example.data.FollowUpEntity
import com.example.data.LeadActivityEntity
import com.example.data.LeadAssignmentHistoryEntity
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.data.SellerEntity
import com.example.data.SiteVisitEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditLeadFormState(
  val leadId: Int = 0,
  val leadCode: String = "",
  val fullName: String = "",
  val phone: String = "",
  val email: String = "",
  val propertyType: String = "3BHK Apartment",
  val preferredLocation: String = "",
  val requirements: String = "",
  val budgetRange: String = "₹1 Cr – ₹2.5 Cr",
  val leadSource: String = "Website",
  val lifecycleStatus: String = "Qualified",
  val assignedEmployee: String = "Rahul Kumar",
  val relatedBuyerSellerInfo: String = "",
  val notes: String = "",
  val errorMessage: String? = null,
)

data class AssignLeadFormState(
  val selectedEmployee: String = "",
  val reasonNote: String = "",
  val errorMessage: String? = null,
)

data class FollowUpFormState(
  val date: String = "12/14/2026",
  val time: String = "11:30 AM",
  val type: String = "Phone Call",
  val reminder: String = "15 mins before",
  val notes: String = "",
  val errorMessage: String? = null,
)

data class EditBuyerFormState(
  val buyerId: Int = 0,
  val buyerCode: String = "",
  val fullName: String = "",
  val phone: String = "+91 ",
  val email: String = "",
  val budgetMin: String = "₹1.5 Cr",
  val budgetMax: String = "₹2.5 Cr",
  val preferredLocations: String = "",
  val propertyType: String = "3 BHK Apartment",
  val assignedAgent: String = "Rahul Kumar",
  val status: String = "Active",
  val notes: String = "",
  val errorMessage: String? = null,
)

data class EditSellerFormState(
  val sellerId: Int = 0,
  val sellerCode: String = "",
  val fullName: String = "",
  val phone: String = "+91 ",
  val email: String = "",
  val city: String = "Mumbai",
  val category: String = "Residential",
  val assignedAgent: String = "Rahul Kumar",
  val mandateNotes: String = "",
  val errorMessage: String? = null,
)

data class CommunicationFormState(
  val type: String = "Phone Call",
  val date: String = "12/14/2026",
  val summary: String = "",
  val errorMessage: String? = null,
)

class CrmViewModel(private val repository: AirPropRepository) : ViewModel() {

  val leads: StateFlow<List<LeadEntity>> = repository.leads
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val leadActivities: StateFlow<List<LeadActivityEntity>> = repository.leadActivities
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val followUps: StateFlow<List<FollowUpEntity>> = repository.followUps
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val assignmentHistory: StateFlow<List<LeadAssignmentHistoryEntity>> = repository.leadAssignmentHistory
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val buyers: StateFlow<List<BuyerEntity>> = repository.buyers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val sellers: StateFlow<List<SellerEntity>> = repository.sellers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val communicationRecords: StateFlow<List<CommunicationRecordEntity>> = repository.communicationRecords
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val companyRelationships: StateFlow<List<CompanyRelationshipEntity>> = repository.companyRelationships
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val properties: StateFlow<List<PropertyEntity>> = repository.properties
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val siteVisits: StateFlow<List<SiteVisitEntity>> = repository.siteVisits
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _selectedLeadId = MutableStateFlow<Int?>(null)
  val selectedLeadId: StateFlow<Int?> = _selectedLeadId.asStateFlow()

  private val _selectedBuyerId = MutableStateFlow<Int?>(null)
  val selectedBuyerId: StateFlow<Int?> = _selectedBuyerId.asStateFlow()

  private val _selectedSellerId = MutableStateFlow<Int?>(null)
  val selectedSellerId: StateFlow<Int?> = _selectedSellerId.asStateFlow()

  private val _commContextType = MutableStateFlow("Buyer")
  val commContextType: StateFlow<String> = _commContextType.asStateFlow()

  private val _commContextEntityId = MutableStateFlow<Int?>(null)
  val commContextEntityId: StateFlow<Int?> = _commContextEntityId.asStateFlow()

  private val _editLeadForm = MutableStateFlow(EditLeadFormState())
  val editLeadForm: StateFlow<EditLeadFormState> = _editLeadForm.asStateFlow()

  private val _assignLeadForm = MutableStateFlow(AssignLeadFormState())
  val assignLeadForm: StateFlow<AssignLeadFormState> = _assignLeadForm.asStateFlow()

  private val _followUpForm = MutableStateFlow(FollowUpFormState())
  val followUpForm: StateFlow<FollowUpFormState> = _followUpForm.asStateFlow()

  private val _editBuyerForm = MutableStateFlow(EditBuyerFormState())
  val editBuyerForm: StateFlow<EditBuyerFormState> = _editBuyerForm.asStateFlow()

  private val _editSellerForm = MutableStateFlow(EditSellerFormState())
  val editSellerForm: StateFlow<EditSellerFormState> = _editSellerForm.asStateFlow()

  private val _commForm = MutableStateFlow(CommunicationFormState())
  val commForm: StateFlow<CommunicationFormState> = _commForm.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun selectLead(leadId: Int) {
    _selectedLeadId.value = leadId
  }

  fun selectBuyer(buyerId: Int) {
    _selectedBuyerId.value = buyerId
  }

  fun selectSeller(sellerId: Int) {
    _selectedSellerId.value = sellerId
  }

  fun openCommunicationContext(entityType: String, entityId: Int) {
    _commContextType.value = entityType
    _commContextEntityId.value = entityId
    _commForm.value = CommunicationFormState()
  }

  fun loadLeadForEdit(lead: LeadEntity) {
    _selectedLeadId.value = lead.id
    _editLeadForm.value = EditLeadFormState(
      leadId = lead.id,
      leadCode = lead.leadCode,
      fullName = lead.fullName,
      phone = lead.mobileNumber,
      email = lead.email,
      propertyType = lead.preferredPropertyType,
      preferredLocation = lead.preferredLocation,
      requirements = lead.requirements,
      budgetRange = lead.budgetRange,
      leadSource = lead.leadSource,
      lifecycleStatus = lead.pipelineStage,
      assignedEmployee = lead.assignedAgent,
      relatedBuyerSellerInfo = lead.relatedBuyerInfo,
      notes = lead.notes,
    )
  }

  fun updateEditLeadForm(transform: (EditLeadFormState) -> EditLeadFormState) {
    _editLeadForm.update { transform(it).copy(errorMessage = null) }
  }

  fun saveEditedLead(original: LeadEntity, onSaved: () -> Unit) {
    val f = _editLeadForm.value
    if (f.fullName.isBlank() || f.phone.isBlank() || f.email.isBlank() || f.assignedEmployee.isBlank()) {
      _editLeadForm.update { it.copy(errorMessage = "Please fill in all required lead fields.") }
      return
    }
    viewModelScope.launch {
      val updated = original.copy(
        fullName = f.fullName.trim(),
        mobileNumber = f.phone.trim(),
        email = f.email.trim(),
        preferredPropertyType = f.propertyType,
        preferredLocation = f.preferredLocation.trim(),
        requirements = f.requirements.trim(),
        budgetRange = f.budgetRange,
        leadSource = f.leadSource,
        pipelineStage = f.lifecycleStatus,
        assignedAgent = f.assignedEmployee,
        relatedBuyerInfo = f.relatedBuyerSellerInfo.trim(),
        notes = f.notes.trim(),
        lastActivityLabel = "Last: Dec 14",
      )
      repository.updateLead(updated)
      if (original.pipelineStage != f.lifecycleStatus) {
        repository.addLeadActivity(
          LeadActivityEntity(
            leadId = original.id,
            category = "Status",
            title = "Status Changed",
            description = "Moved from ${original.pipelineStage} to ${f.lifecycleStatus} by ${f.assignedEmployee}.",
            actor = f.assignedEmployee,
            timeLabel = "Dec 14 • Just now",
          ),
        )
      }
      _statusMessage.value = "Lead ${updated.fullName} updated."
      onSaved()
    }
  }

  fun updateLeadLifecycleStage(lead: LeadEntity, newStage: String) {
    if (lead.pipelineStage.equals(newStage, ignoreCase = true)) return
    viewModelScope.launch {
      val previous = lead.pipelineStage
      repository.updateLead(
        lead.copy(
          pipelineStage = newStage,
          lastActivityLabel = "Last: Dec 14",
        ),
      )
      repository.addLeadActivity(
        LeadActivityEntity(
          leadId = lead.id,
          category = "Status",
          title = "Status Changed",
          description = "Moved from $previous to $newStage by ${lead.assignedAgent}.",
          actor = lead.assignedAgent,
          timeLabel = "Dec 14 • Just now",
        ),
      )
      _statusMessage.value = "Lifecycle updated to $newStage."
    }
  }

  fun addQuickLeadNote(lead: LeadEntity, noteText: String) {
    val clean = noteText.trim()
    if (clean.isBlank()) return
    viewModelScope.launch {
      repository.addLeadActivity(
        LeadActivityEntity(
          leadId = lead.id,
          category = "Notes",
          title = "Note Added • ${lead.assignedAgent}",
          description = clean,
          actor = lead.assignedAgent,
          timeLabel = "Dec 14 • Just now",
        ),
      )
      repository.updateLead(lead.copy(lastActivityLabel = "Last: Dec 14"))
      _statusMessage.value = "Note added to activity timeline."
    }
  }

  fun updateAssignLeadForm(transform: (AssignLeadFormState) -> AssignLeadFormState) {
    _assignLeadForm.update { transform(it).copy(errorMessage = null) }
  }

  fun confirmLeadAssignment(lead: LeadEntity, onAssigned: () -> Unit) {
    val f = _assignLeadForm.value
    if (f.selectedEmployee.isBlank() || f.reasonNote.isBlank()) {
      _assignLeadForm.update { it.copy(errorMessage = "Select an employee/agent and enter an assignment reason.") }
      return
    }
    viewModelScope.launch {
      val prevOwner = lead.assignedAgent
      val newOwner = f.selectedEmployee
      repository.updateLead(
        lead.copy(
          assignedAgent = newOwner,
          assignedDateLabel = "Dec 14, 2026",
          lastActivityLabel = "Last: Dec 14",
        ),
      )
      repository.addLeadAssignmentHistory(
        LeadAssignmentHistoryEntity(
          leadId = lead.id,
          previousAssignee = prevOwner,
          currentAssignee = newOwner,
          reason = f.reasonNote.trim(),
          assignedBy = "Arjun Mehta",
          dateLabel = "Dec 14, 2026",
        ),
      )
      repository.addLeadActivity(
        LeadActivityEntity(
          leadId = lead.id,
          category = "Assignments",
          title = "Lead Reassigned",
          description = "Reassigned from $prevOwner to $newOwner by Arjun Mehta.",
          actor = "Arjun Mehta",
          timeLabel = "Dec 14 • Just now",
        ),
      )
      _assignLeadForm.value = AssignLeadFormState()
      _statusMessage.value = "Lead assigned to $newOwner."
      onAssigned()
    }
  }

  fun updateFollowUpForm(transform: (FollowUpFormState) -> FollowUpFormState) {
    _followUpForm.update { transform(it).copy(errorMessage = null) }
  }

  fun scheduleFollowUp(lead: LeadEntity) {
    val f = _followUpForm.value
    if (f.date.isBlank() || f.time.isBlank() || f.notes.isBlank()) {
      _followUpForm.update { it.copy(errorMessage = "Please fill in date, time, and follow-up notes.") }
      return
    }
    viewModelScope.launch {
      val shortReminder = f.reminder
        .replace("15 mins before", "15m before")
        .replace("30 mins before", "30m before")
        .replace("1 hour before", "1h before")
        .replace("1 day before", "1d before")

      repository.addFollowUp(
        FollowUpEntity(
          leadId = lead.id,
          leadName = lead.fullName,
          leadCode = lead.leadCode,
          followUpType = f.type,
          dateLabel = f.date.trim(),
          timeLabel = f.time.trim(),
          reminderLabel = shortReminder,
          notes = f.notes.trim(),
          status = "Upcoming",
        ),
      )
      repository.addLeadActivity(
        LeadActivityEntity(
          leadId = lead.id,
          category = "Follow-ups",
          title = "Follow-up Scheduled",
          description = "${f.type} scheduled for ${f.date.trim()} at ${f.time.trim()} ($shortReminder reminder).",
          actor = lead.assignedAgent,
          timeLabel = "Dec 14 • Just now",
        ),
      )
      repository.updateLead(
        lead.copy(
          nextFollowUpLabel = "Next: ${f.date.trim()}",
          isOverdue = false,
          lastActivityLabel = "Last: Dec 14",
        ),
      )
      _followUpForm.value = FollowUpFormState()
      _statusMessage.value = "Follow-up scheduled for ${lead.fullName}."
    }
  }

  fun markFollowUpCompleted(followUp: FollowUpEntity) {
    viewModelScope.launch {
      repository.updateFollowUp(
        followUp.copy(
          status = "Completed",
          overdueLabel = "",
        ),
      )
      repository.addLeadActivity(
        LeadActivityEntity(
          leadId = followUp.leadId,
          category = "Follow-ups",
          title = "Follow-up Completed",
          description = "${followUp.followUpType} marked completed for ${followUp.leadName}.",
          actor = "Rahul Kumar",
          timeLabel = "Dec 14 • Just now",
        ),
      )
      _statusMessage.value = "Follow-up marked as completed."
    }
  }

  fun prepareNewBuyer() {
    _editBuyerForm.value = EditBuyerFormState()
  }

  fun loadBuyerForEdit(buyer: BuyerEntity) {
    _selectedBuyerId.value = buyer.id
    _editBuyerForm.value = EditBuyerFormState(
      buyerId = buyer.id,
      buyerCode = buyer.buyerCode,
      fullName = buyer.fullName,
      phone = buyer.phone,
      email = buyer.email,
      budgetMin = buyer.budgetMin,
      budgetMax = buyer.budgetMax,
      preferredLocations = buyer.preferredLocations,
      propertyType = buyer.propertyType,
      assignedAgent = buyer.assignedAgent,
      status = buyer.status,
      notes = buyer.notes,
    )
  }

  fun updateEditBuyerForm(transform: (EditBuyerFormState) -> EditBuyerFormState) {
    _editBuyerForm.update { transform(it).copy(errorMessage = null) }
  }

  fun saveBuyer(existing: BuyerEntity?, onSaved: (Int) -> Unit) {
    val f = _editBuyerForm.value
    if (f.fullName.isBlank() || f.phone.isBlank() || f.email.isBlank()) {
      _editBuyerForm.update { it.copy(errorMessage = "Please fill in full name, phone number, and email.") }
      return
    }
    viewModelScope.launch {
      val id = if (existing != null && f.buyerId > 0) {
        repository.updateBuyer(
          existing.copy(
            fullName = f.fullName.trim(),
            phone = f.phone.trim(),
            email = f.email.trim(),
            budgetMin = f.budgetMin.trim(),
            budgetMax = f.budgetMax.trim(),
            preferredLocations = f.preferredLocations.trim().ifBlank { "Mumbai" },
            propertyType = f.propertyType,
            requirementSummary = "${f.propertyType} (1,650+ sq ft)",
            assignedAgent = f.assignedAgent,
            status = f.status,
            notes = f.notes.trim(),
          ),
        )
        existing.id
      } else {
        repository.saveBuyer(
          BuyerEntity(
            buyerCode = "#BY-${(4100..4999).random()}",
            fullName = f.fullName.trim(),
            phone = f.phone.trim(),
            email = f.email.trim(),
            propertyType = f.propertyType,
            preferredLocations = f.preferredLocations.trim().ifBlank { "Bandra West, Mumbai" },
            budgetMin = f.budgetMin.trim().ifBlank { "₹1.5 Cr" },
            budgetMax = f.budgetMax.trim().ifBlank { "₹2.5 Cr" },
            requirementSummary = "${f.propertyType} (1,650+ sq ft)",
            assignedAgent = f.assignedAgent,
            status = "Active",
            notes = f.notes.trim(),
          ),
        )
      }
      _selectedBuyerId.value = id
      _statusMessage.value = if (existing != null && f.buyerId > 0) "Buyer profile updated." else "New buyer created."
      onSaved(id)
    }
  }

  fun addQuickBuyerNote(buyer: BuyerEntity, noteText: String) {
    val clean = noteText.trim()
    if (clean.isBlank()) return
    viewModelScope.launch {
      repository.addCommunicationRecord(
        CommunicationRecordEntity(
          entityType = "Buyer",
          entityId = buyer.id,
          commType = "Message",
          dateLabel = "Dec 14, Just now",
          summary = clean,
          loggedBy = buyer.assignedAgent,
        ),
      )
      _statusMessage.value = "Note saved for ${buyer.fullName}."
    }
  }

  fun prepareNewSeller() {
    _editSellerForm.value = EditSellerFormState()
  }

  fun loadSellerForEdit(seller: SellerEntity) {
    _selectedSellerId.value = seller.id
    _editSellerForm.value = EditSellerFormState(
      sellerId = seller.id,
      sellerCode = seller.sellerCode,
      fullName = seller.fullName,
      phone = seller.phone,
      email = seller.email,
      city = seller.city,
      category = seller.category,
      assignedAgent = seller.assignedAgent,
      mandateNotes = seller.mandateNotes,
    )
  }

  fun updateEditSellerForm(transform: (EditSellerFormState) -> EditSellerFormState) {
    _editSellerForm.update { transform(it).copy(errorMessage = null) }
  }

  fun saveSeller(existing: SellerEntity?, onSaved: (Int) -> Unit) {
    val f = _editSellerForm.value
    if (f.fullName.isBlank() || f.phone.isBlank() || f.email.isBlank()) {
      _editSellerForm.update { it.copy(errorMessage = "Please enter seller name, phone number, and email.") }
      return
    }
    viewModelScope.launch {
      val id = if (existing != null && f.sellerId > 0) {
        repository.updateSeller(
          existing.copy(
            fullName = f.fullName.trim(),
            phone = f.phone.trim(),
            email = f.email.trim(),
            city = f.city.trim().ifBlank { "Mumbai, MH" },
            category = f.category,
            assignedAgent = f.assignedAgent,
            mandateNotes = f.mandateNotes.trim(),
          ),
        )
        existing.id
      } else {
        repository.saveSeller(
          SellerEntity(
            sellerCode = "#SL-${(3100..3999).random()}",
            fullName = f.fullName.trim(),
            phone = f.phone.trim(),
            email = f.email.trim(),
            city = f.city.trim().ifBlank { "Mumbai, MH" },
            category = f.category,
            listedPropertiesCount = 1,
            inquiriesCount = 4,
            assignedAgent = f.assignedAgent,
            verificationStatus = "Verified",
            mandateNotes = f.mandateNotes.trim(),
          ),
        )
      }
      _selectedSellerId.value = id
      _statusMessage.value = if (existing != null && f.sellerId > 0) "Seller profile updated." else "New seller added."
      onSaved(id)
    }
  }

  fun updateCommForm(transform: (CommunicationFormState) -> CommunicationFormState) {
    _commForm.update { transform(it).copy(errorMessage = null) }
  }

  fun addCommunicationRecord(entityType: String, entityId: Int) {
    val f = _commForm.value
    if (f.summary.isBlank()) {
      _commForm.update { it.copy(errorMessage = "Please enter call summary or follow-up notes.") }
      return
    }
    viewModelScope.launch {
      repository.addCommunicationRecord(
        CommunicationRecordEntity(
          entityType = entityType,
          entityId = entityId,
          commType = f.type,
          dateLabel = "${f.date.trim()} • Just now",
          summary = f.summary.trim(),
          loggedBy = "Rahul Kumar",
        ),
      )
      _commForm.value = CommunicationFormState()
      _statusMessage.value = "Communication record added."
    }
  }

  fun terminateCompanyRelationship(rel: CompanyRelationshipEntity) {
    viewModelScope.launch {
      repository.updateCompanyRelationship(
        rel.copy(
          status = "Terminated",
          historyMeta = "Ended by company administrator",
          historyDateLabel = "Dec 14",
        ),
      )
      _statusMessage.value = "Partnership with ${rel.companyName} terminated."
    }
  }
}
