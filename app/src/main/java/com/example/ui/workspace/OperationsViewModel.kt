package com.example.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AirPropApiException
import com.example.data.AirPropRepository
import com.example.data.CommissionApprovalHistoryEntity
import com.example.data.CommissionPayoutEntity
import com.example.data.NotificationEntity
import com.example.data.NotificationPreferencesState
import com.example.data.PropertyActivityEntity
import com.example.data.PropertyDocumentEntity
import com.example.data.PropertyEntity
import com.example.data.SiteVisitEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionTimelineEntity
import com.example.data.VisitFeedbackEntity
import com.example.data.VisitFollowUpEntity
import com.example.util.AirPropDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPropertyFormState(
  val propertyId: Int = 0,
  val propertyCode: String = "",
  val title: String = "",
  val description: String = "",
  val propertyType: String = "Apartment",
  val listingStatus: String = "Available",
  val localityCity: String = "",
  val fullAddress: String = "",
  val askingPrice: String = "",
  val carpetArea: String = "",
  val configuration: String = "3 BHK",
  val floorLabel: String = "",
  val furnishing: String = "Semi-Furnished",
  val ownershipType: String = "Freehold",
  val propertySource: String = "Direct Owner",
  val ownerName: String = "",
  val ownerPhone: String = "",
  val photoUris: List<String> = emptyList(),
  val titleDeedFileName: String = "Title_Deed_Unit14B.pdf",
  val reraPlanCountLabel: String = "3 existing documents linked",
  val errorMessage: String? = null,
)

data class RescheduleVisitFormState(
  val newDate: String = "",
  val newTime: String = "11:30 AM",
  val reason: String = "Buyer requested a morning slot to inspect natural daylight in the living room.",
  val errorMessage: String? = null,
)

data class CancelVisitFormState(
  val reason: String = "Buyer Unavailable",
  val details: String = "Buyer is travelling out of Mumbai this week and asked to cancel for now.",
  val confirmed: Boolean = true,
  val errorMessage: String? = null,
)

data class VisitFeedbackFormState(
  val overallFeedback: String = "Very Positive (5/5)",
  val interestLevel: String = "High",
  val suitability: String = "Strong Fit (Layout, Budget & Location)",
  val customerComments: String = "",
  val additionalNotes: String = "",
  val errorMessage: String? = null,
)

data class VisitFollowUpFormState(
  val date: String = "",
  val time: String = "03:00 PM",
  val assignedEmployee: String = "Priya Nair (Senior RM)",
  val notes: String = "",
  val errorMessage: String? = null,
)

data class CreateTransactionFormState(
  val selectedPropertyId: Int? = null,
  val buyerName: String = "Ananya Sharma",
  val buyerPhone: String = "+91 98201 44120",
  val sellerName: String = "Rajeshwar Kulkarni",
  val sellerPhone: String = "+91 98204 51120",
  val assignedEmployee: String = "Priya Nair",
  val channelPartner: String = "Apex Realty",
  val amountInr: String = "3,45,00,000",
  val transactionDate: String = "",
  val notes: String = "Token agreement signed. Sale deed registration scheduled next week.",
  val errorMessage: String? = null,
)

class OperationsViewModel(private val repository: AirPropRepository) : ViewModel() {

  val properties: StateFlow<List<PropertyEntity>> = repository.properties
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val propertyDocuments: StateFlow<List<PropertyDocumentEntity>> = repository.propertyDocuments
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val propertyActivities: StateFlow<List<PropertyActivityEntity>> = repository.propertyActivities
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val siteVisits: StateFlow<List<SiteVisitEntity>> = repository.siteVisits
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val visitFeedbacks: StateFlow<List<VisitFeedbackEntity>> = repository.visitFeedbacks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val visitFollowUps: StateFlow<List<VisitFollowUpEntity>> = repository.visitFollowUps
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val transactions: StateFlow<List<TransactionEntity>> = repository.transactions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val transactionTimelines: StateFlow<List<TransactionTimelineEntity>> = repository.transactionTimelines
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val commissionApprovalHistory: StateFlow<List<CommissionApprovalHistoryEntity>> = repository.commissionApprovalHistory
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val commissionPayouts: StateFlow<List<CommissionPayoutEntity>> = repository.commissionPayouts
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notificationPreferences: StateFlow<NotificationPreferencesState> = repository.notificationPreferences
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationPreferencesState())

  private val _selectedPropertyId = MutableStateFlow<Int?>(null)
  val selectedPropertyId: StateFlow<Int?> = _selectedPropertyId.asStateFlow()

  private val _selectedVisitId = MutableStateFlow<Int?>(null)
  val selectedVisitId: StateFlow<Int?> = _selectedVisitId.asStateFlow()

  private val _selectedTransactionId = MutableStateFlow<Int?>(null)
  val selectedTransactionId: StateFlow<Int?> = _selectedTransactionId.asStateFlow()

  private val _selectedNotificationId = MutableStateFlow<Int?>(null)
  val selectedNotificationId: StateFlow<Int?> = _selectedNotificationId.asStateFlow()

  private val _approvalRemarks = MutableStateFlow("")
  val approvalRemarks: StateFlow<String> = _approvalRemarks.asStateFlow()

  private val _editPropertyForm = MutableStateFlow(EditPropertyFormState())
  val editPropertyForm: StateFlow<EditPropertyFormState> = _editPropertyForm.asStateFlow()

  private val _verificationNotes = MutableStateFlow("")
  val verificationNotes: StateFlow<String> = _verificationNotes.asStateFlow()

  private val _rescheduleForm = MutableStateFlow(RescheduleVisitFormState())
  val rescheduleForm: StateFlow<RescheduleVisitFormState> = _rescheduleForm.asStateFlow()

  private val _cancelVisitForm = MutableStateFlow(CancelVisitFormState())
  val cancelVisitForm: StateFlow<CancelVisitFormState> = _cancelVisitForm.asStateFlow()

  private val _visitFeedbackForm = MutableStateFlow(VisitFeedbackFormState())
  val visitFeedbackForm: StateFlow<VisitFeedbackFormState> = _visitFeedbackForm.asStateFlow()

  private val _visitFollowUpForm = MutableStateFlow(VisitFollowUpFormState())
  val visitFollowUpForm: StateFlow<VisitFollowUpFormState> = _visitFollowUpForm.asStateFlow()

  private val _createTransactionForm = MutableStateFlow(CreateTransactionFormState())
  val createTransactionForm: StateFlow<CreateTransactionFormState> = _createTransactionForm.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _isSavingProperty = MutableStateFlow(false)
  val isSavingProperty: StateFlow<Boolean> = _isSavingProperty.asStateFlow()

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun selectProperty(propertyId: Int) {
    _selectedPropertyId.value = propertyId
  }

  fun selectVisit(visitId: Int) {
    _selectedVisitId.value = visitId
  }

  fun selectTransaction(transactionId: Int) {
    _selectedTransactionId.value = transactionId
  }

  fun selectNotification(notificationId: Int) {
    _selectedNotificationId.value = notificationId
  }

  fun updateApprovalRemarks(remarks: String) {
    _approvalRemarks.value = remarks
  }

  fun loadPropertyForEdit(property: PropertyEntity) {
    _selectedPropertyId.value = property.id
    val photos = property.photoUrisCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    _editPropertyForm.value = EditPropertyFormState(
      propertyId = property.id,
      propertyCode = property.propertyCode,
      title = property.title,
      description = property.description,
      propertyType = property.propertyType,
      listingStatus = property.availabilityStatus,
      localityCity = property.neighborhood,
      fullAddress = property.address,
      askingPrice = property.priceDisplay.removePrefix("₹").trim(),
      carpetArea = property.areaSqFt.replace("sq.ft", "", ignoreCase = true).replace("sq ft", "", ignoreCase = true).trim(),
      configuration = property.bedrooms,
      floorLabel = property.floorLabel,
      furnishing = property.furnishing,
      ownershipType = if (property.ownershipType.startsWith("Freehold")) "Freehold" else property.ownershipType,
      propertySource = property.propertySource,
      ownerName = property.ownerName,
      ownerPhone = property.ownerContact,
      photoUris = photos,
    )
  }

  fun updateEditPropertyForm(transform: (EditPropertyFormState) -> EditPropertyFormState) {
    _editPropertyForm.update { transform(it).copy(errorMessage = null) }
  }

  fun addPhotoToEditProperty(uri: String) {
    _editPropertyForm.update { current ->
      current.copy(photoUris = current.photoUris + uri)
    }
    _statusMessage.value = "Photo attached to property."
  }

  fun saveEditedProperty(original: PropertyEntity, onSaved: () -> Unit) {
    val f = _editPropertyForm.value
    if (f.title.isBlank() || f.localityCity.isBlank() || f.fullAddress.isBlank() || f.askingPrice.isBlank()) {
      _editPropertyForm.update { it.copy(errorMessage = "Please fill in property name, locality, address, and asking price.") }
      return
    }
    viewModelScope.launch {
      if (_isSavingProperty.value) return@launch
      _isSavingProperty.value = true
      val formattedPrice = if (f.askingPrice.trim().startsWith("₹") || f.askingPrice.trim().startsWith("$")) {
        f.askingPrice.trim()
      } else {
        "₹ ${f.askingPrice.trim()}"
      }
      val areaFormatted = if (f.carpetArea.contains("sq", ignoreCase = true)) {
        f.carpetArea.trim()
      } else {
        "${f.carpetArea.trim()} sq.ft"
      }
      val updated = original.copy(
        title = f.title.trim(),
        description = f.description.trim(),
        propertyType = f.propertyType,
        availabilityStatus = f.listingStatus,
        neighborhood = f.localityCity.trim(),
        address = f.fullAddress.trim(),
        priceDisplay = formattedPrice,
        areaSqFt = areaFormatted,
        bedrooms = f.configuration,
        floorLabel = f.floorLabel.trim().ifBlank { original.floorLabel },
        furnishing = f.furnishing,
        ownershipType = f.ownershipType,
        propertySource = f.propertySource,
        ownerName = f.ownerName.trim().ifBlank { original.ownerName },
        ownerContact = f.ownerPhone.trim().ifBlank { original.ownerContact },
        photoUrisCsv = f.photoUris.joinToString(","),
      )
      try {
        repository.updateProperty(updated)
        repository.addPropertyActivity(
          PropertyActivityEntity(
            propertyId = original.id,
            title = "Property Details Updated",
            subtitle = "Updated ${updated.title} (${updated.availabilityStatus}) • Just now",
            dotColorType = "blue",
          ),
        )
        _statusMessage.value = "Changes saved for ${updated.title}."
        onSaved()
      } catch (error: AirPropApiException) {
        _statusMessage.value = "Could not save property: ${error.message}"
      } finally {
        _isSavingProperty.value = false
      }
    }
  }

  fun updateVerificationNotes(notes: String) {
    _verificationNotes.value = notes
  }

  fun markDocumentUploaded(doc: PropertyDocumentEntity, property: PropertyEntity) {
    viewModelScope.launch {
      repository.updatePropertyDocument(
        doc.copy(
          status = "Verified",
          photoAttached = true,
        ),
      )
      _statusMessage.value = "${doc.title} uploaded & verified."
    }
  }

  fun attachPropertyVerificationPhoto(property: PropertyEntity) {
    viewModelScope.launch {
      repository.updateProperty(
        property.copy(verificationPhotoAttached = true),
      )
      _statusMessage.value = "Property verification photo attached."
    }
  }

  fun submitPropertyVerification(
    property: PropertyEntity,
    docsForProperty: List<PropertyDocumentEntity>,
  ) {
    val allDocsVerified = docsForProperty.isNotEmpty() && docsForProperty.all { it.status.equals("Verified", ignoreCase = true) }
    val newStatus = if (allDocsVerified && property.verificationPhotoAttached) {
      "Verified"
    } else if (_verificationNotes.value.contains("reject", ignoreCase = true)) {
      "Rejected"
    } else {
      "Verified"
    }
    viewModelScope.launch {
      if (!allDocsVerified) {
        docsForProperty.forEach { d ->
          if (!d.status.equals("Verified", ignoreCase = true)) {
            repository.updatePropertyDocument(d.copy(status = "Verified", photoAttached = true))
          }
        }
      }
      repository.updateProperty(
        property.copy(
          verificationStatus = newStatus,
          verificationPhotoAttached = true,
          verificationNotes = _verificationNotes.value.trim(),
        ),
      )
      repository.addPropertyActivity(
        PropertyActivityEntity(
          propertyId = property.id,
          title = "Verification Status: $newStatus",
          subtitle = "Compliance Review • Just now",
          dotColorType = if (newStatus == "Verified") "green" else "blue",
        ),
      )
      _statusMessage.value = "Property marked as $newStatus."
    }
  }

  fun updateSiteVisitStatus(visit: SiteVisitEntity, newStatus: String) {
    if (visit.status.equals(newStatus, ignoreCase = true)) return
    viewModelScope.launch {
      repository.updateSiteVisit(visit.copy(status = newStatus))
      _statusMessage.value = "Visit status updated to $newStatus."
    }
  }

  fun prepareReschedule(visit: SiteVisitEntity) {
    _selectedVisitId.value = visit.id
    _rescheduleForm.value = RescheduleVisitFormState()
  }

  fun updateRescheduleForm(transform: (RescheduleVisitFormState) -> RescheduleVisitFormState) {
    _rescheduleForm.update { transform(it).copy(errorMessage = null) }
  }

  fun confirmRescheduleVisit(visit: SiteVisitEntity, onDone: () -> Unit) {
    val f = _rescheduleForm.value
    if (f.newTime.isBlank() || f.reason.isBlank() || (f.newDate.isNotBlank() && AirPropDateTime.parseDate(f.newDate) == null)) {
      _rescheduleForm.update { it.copy(errorMessage = "Please provide new date, time, and rescheduling reason.") }
      return
    }
    viewModelScope.launch {
      val newDate = AirPropDateTime.parseDate(f.newDate)?.let(AirPropDateTime::formatDate) ?: AirPropDateTime.formatToday()
      repository.updateSiteVisit(
        visit.copy(
          visitDate = newDate,
          visitTime = f.newTime.trim(),
          rescheduleReason = f.reason.trim(),
          status = "Rescheduled",
        ),
      )
      _statusMessage.value = "Visit rescheduled to $newDate at ${f.newTime.trim()}."
      onDone()
    }
  }

  fun prepareCancelVisit(visit: SiteVisitEntity) {
    _selectedVisitId.value = visit.id
    _cancelVisitForm.value = CancelVisitFormState()
  }

  fun updateCancelVisitForm(transform: (CancelVisitFormState) -> CancelVisitFormState) {
    _cancelVisitForm.update { transform(it).copy(errorMessage = null) }
  }

  fun confirmCancelVisit(visit: SiteVisitEntity, onDone: () -> Unit) {
    val f = _cancelVisitForm.value
    if (!f.confirmed) {
      _cancelVisitForm.update { it.copy(errorMessage = "Please confirm that this site visit should be marked as Cancelled.") }
      return
    }
    if (f.details.isBlank()) {
      _cancelVisitForm.update { it.copy(errorMessage = "Please enter cancellation details.") }
      return
    }
    viewModelScope.launch {
      repository.updateSiteVisit(
        visit.copy(
          status = "Cancelled",
          cancellationReason = f.reason,
          cancellationDetails = f.details.trim(),
        ),
      )
      _statusMessage.value = "Site visit ${visit.visitCode} cancelled."
      onDone()
    }
  }

  fun prepareVisitFeedback(visit: SiteVisitEntity) {
    _selectedVisitId.value = visit.id
    _visitFeedbackForm.value = VisitFeedbackFormState(
      customerComments = "Buyer loved the west-facing sea view and modular kitchen. Requested society maintenance breakdown and parking allotment letter.",
      additionalNotes = "Ready to submit token if seller agrees to ₹3.35 Cr.",
    )
  }

  fun updateVisitFeedbackForm(transform: (VisitFeedbackFormState) -> VisitFeedbackFormState) {
    _visitFeedbackForm.update { transform(it).copy(errorMessage = null) }
  }

  fun submitVisitFeedback(visit: SiteVisitEntity, onDone: () -> Unit) {
    val f = _visitFeedbackForm.value
    if (f.customerComments.isBlank()) {
      _visitFeedbackForm.update { it.copy(errorMessage = "Please enter customer comments.") }
      return
    }
    viewModelScope.launch {
      repository.addVisitFeedback(
        VisitFeedbackEntity(
          visitId = visit.id,
          overallRating = f.overallFeedback,
          interestLevel = f.interestLevel,
          suitability = f.suitability,
          customerComments = f.customerComments.trim(),
          additionalNotes = f.additionalNotes.trim(),
        ),
      )
      if (!visit.status.equals("Completed", ignoreCase = true) && !visit.status.equals("Cancelled", ignoreCase = true)) {
        repository.updateSiteVisit(visit.copy(status = "Completed"))
      }
      _statusMessage.value = "Visit feedback submitted."
      onDone()
    }
  }

  fun updateVisitFollowUpForm(transform: (VisitFollowUpFormState) -> VisitFollowUpFormState) {
    _visitFollowUpForm.update { transform(it).copy(errorMessage = null) }
  }

  fun saveVisitFollowUp(visit: SiteVisitEntity) {
    val f = _visitFollowUpForm.value
    if (f.time.isBlank() || f.notes.isBlank() || (f.date.isNotBlank() && AirPropDateTime.parseDate(f.date) == null)) {
      _visitFollowUpForm.update { it.copy(errorMessage = "Please enter follow-up date, time, and notes.") }
      return
    }
    viewModelScope.launch {
      val followUpDate = AirPropDateTime.parseDate(f.date)?.let(AirPropDateTime::formatDate) ?: AirPropDateTime.formatToday()
      repository.addVisitFollowUp(
        VisitFollowUpEntity(
          visitId = visit.id,
          title = f.notes.trim(),
          dateLabel = followUpDate,
          timeLabel = f.time.trim(),
          assignedEmployee = f.assignedEmployee.substringBefore(" (").trim(),
          notes = f.notes.trim(),
          status = "Pending",
        ),
      )
      _visitFollowUpForm.update { it.copy(notes = "") }
      _statusMessage.value = "Post-visit follow-up saved."
    }
  }

  fun markVisitFollowUpCompleted(item: VisitFollowUpEntity) {
    viewModelScope.launch {
      repository.updateVisitFollowUp(item.copy(status = "Completed"))
      _statusMessage.value = "Follow-up marked as completed."
    }
  }

  fun updateTransactionStage(txn: TransactionEntity, newStage: String) {
    if (txn.dealStage.equals(newStage, ignoreCase = true)) return
    viewModelScope.launch {
      repository.updateTransaction(txn.copy(dealStage = newStage))
      repository.addTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = txn.id,
          title = "$newStage Stage",
          subtitle = "${AirPropDateTime.formatDateTime(System.currentTimeMillis())} • Updated by ${txn.assignedEmployee.substringBefore(" (")}",
          dotColorType = if (newStage == "Deal Closed") "green" else "amber",
        ),
      )
      _statusMessage.value = "Deal stage updated to $newStage."
    }
  }

  fun prepareNewTransaction(defaultPropertyId: Int?) {
    _createTransactionForm.value = CreateTransactionFormState(
      selectedPropertyId = defaultPropertyId,
    )
  }

  fun updateCreateTransactionForm(transform: (CreateTransactionFormState) -> CreateTransactionFormState) {
    _createTransactionForm.update { transform(it).copy(errorMessage = null) }
  }

  fun saveNewTransaction(propertiesList: List<PropertyEntity>, onSaved: (Int) -> Unit) {
    val f = _createTransactionForm.value
    val chosenProperty = propertiesList.firstOrNull { it.id == f.selectedPropertyId } ?: propertiesList.firstOrNull()
    if (chosenProperty == null || f.buyerName.isBlank() || f.sellerName.isBlank() || f.amountInr.isBlank() ||
      (f.transactionDate.isNotBlank() && AirPropDateTime.parseDate(f.transactionDate) == null)
    ) {
      _createTransactionForm.update { it.copy(errorMessage = "Please fill in property, buyer, seller, amount, and date.") }
      return
    }
    viewModelScope.launch {
      val transactionDate = AirPropDateTime.parseDate(f.transactionDate)?.let(AirPropDateTime::formatDate) ?: AirPropDateTime.formatToday()
      val cleanDigits = f.amountInr.filter { it.isDigit() }.toLongOrNull() ?: 34500000L
      val crVal = cleanDigits / 10000000.0
      val amountShort = if (crVal >= 1.0) String.format("₹%.2f Cr", crVal) else "₹${cleanDigits / 100000} L"
      val txnId = repository.saveTransaction(
        TransactionEntity(
          txnCode = "TXN-MUM-${(910..999).random()}",
          dateLabel = transactionDate,
          propertyId = chosenProperty.id,
          propertyTitle = chosenProperty.title,
          propertyLocation = chosenProperty.neighborhood,
          buyerName = f.buyerName,
          buyerPhone = f.buyerPhone,
          sellerName = f.sellerName,
          sellerPhone = f.sellerPhone,
          assignedEmployee = f.assignedEmployee,
          channelPartner = f.channelPartner,
          dealAttribution = if (f.channelPartner == "Direct Deal") "Direct Employee" else "Co-brokered (Employee + Partner)",
          amountFull = "₹${f.amountInr.trim()}",
          amountShort = amountShort,
          dealStage = "Negotiation",
          notes = f.notes.trim(),
        ),
      )
      repository.addTransactionTimeline(
        TransactionTimelineEntity(
          transactionId = txnId,
          title = "Negotiation & Initial Discussion",
          subtitle = "$transactionDate • ${f.buyerName}",
          dotColorType = "blue",
        ),
      )
      _selectedTransactionId.value = txnId
      _statusMessage.value = "Transaction created for ${chosenProperty.title}."
      onSaved(txnId)
    }
  }

  fun approveCommission(txn: TransactionEntity, ratePercent: String) {
    val cleanRate = ratePercent.replace("%", "").trim().toDoubleOrNull() ?: 2.0
    val dealDigits = txn.amountFull.filter { it.isDigit() }.toLongOrNull() ?: 34500000L
    val totalComm = (dealDigits * (cleanRate / 100.0)).toLong()
    val empComm = (totalComm * 0.6).toLong()
    val partnerComm = totalComm - empComm
    viewModelScope.launch {
      repository.updateTransaction(
        txn.copy(
          commissionRate = "$cleanRate%",
          totalCommission = formatInr(totalComm),
          commissionTerms = "Confirmed Brokerage Agreement",
          approvalStatus = "Approved",
          employeeShareLabel = "Employee Share: ${String.format("%.1f", cleanRate * 0.6)}%",
          employeeAmountLabel = formatInr(empComm),
          partnerShareLabel = "Partner Share: ${String.format("%.1f", cleanRate * 0.4)}%",
          partnerAmountLabel = formatInr(partnerComm),
        ),
      )
      _statusMessage.value = "Commission approved at $cleanRate%."
    }
  }

  fun advancePayoutStatus(txn: TransactionEntity, newPayoutStatus: String) {
    viewModelScope.launch {
      repository.updateTransaction(txn.copy(payoutStatus = newPayoutStatus))
      _statusMessage.value = "Payout status updated to $newPayoutStatus."
    }
  }

  fun approveCommissionFromQueue(txn: TransactionEntity, remarks: String) {
    val cleanRate = txn.commissionRate.replace("%", "").trim().toDoubleOrNull() ?: 2.0
    val dealDigits = txn.amountFull.filter { it.isDigit() }.toLongOrNull() ?: 34500000L
    val totalComm = (dealDigits * (cleanRate / 100.0)).toLong()
    val empComm = (totalComm * 0.6).toLong()
    val partnerComm = totalComm - empComm
    val noteSuffix = if (remarks.isNotBlank()) " • ${remarks.trim()}" else ""
    viewModelScope.launch {
      repository.updateTransaction(
        txn.copy(
          commissionRate = if (txn.commissionRate.contains("Pending", ignoreCase = true)) "$cleanRate%" else txn.commissionRate,
          totalCommission = if (txn.totalCommission.contains("Placeholder", ignoreCase = true)) formatInr(totalComm) else txn.totalCommission,
          commissionTerms = "Confirmed Brokerage Agreement",
          approvalStatus = "Approved",
          employeeShareLabel = if (txn.employeeShareLabel.contains("Placeholder", ignoreCase = true)) {
            "Employee Share: ${String.format("%.1f", cleanRate * 0.6)}%"
          } else txn.employeeShareLabel,
          employeeAmountLabel = if (txn.employeeAmountLabel.contains("TBD", ignoreCase = true)) {
            formatInr(empComm)
          } else txn.employeeAmountLabel,
          partnerShareLabel = if (txn.partnerShareLabel.contains("Placeholder", ignoreCase = true)) {
            "Partner Share: ${String.format("%.1f", cleanRate * 0.4)}%"
          } else txn.partnerShareLabel,
          partnerAmountLabel = if (txn.partnerAmountLabel.contains("TBD", ignoreCase = true)) {
            formatInr(partnerComm)
          } else txn.partnerAmountLabel,
        ),
      )
      repository.addCommissionApprovalHistory(
        CommissionApprovalHistoryEntity(
          transactionId = txn.id,
          requestCode = "REQ-COM-412",
          title = "Approved by Finance",
          subtitle = "Arjun Mehta • Just now$noteSuffix",
          dotColorType = "green",
        ),
      )
      _approvalRemarks.value = ""
      _statusMessage.value = "Commission request approved for ${txn.txnCode}."
    }
  }

  fun rejectCommissionFromQueue(txn: TransactionEntity, remarks: String) {
    val cleanRemarks = remarks.trim().ifBlank { "Returned for compliance verification" }
    viewModelScope.launch {
      repository.updateTransaction(
        txn.copy(approvalStatus = "Rejected"),
      )
      repository.addCommissionApprovalHistory(
        CommissionApprovalHistoryEntity(
          transactionId = txn.id,
          requestCode = "REQ-COM-412",
          title = "Commission Approval Rejected",
          subtitle = "Arjun Mehta • Just now • $cleanRemarks",
          dotColorType = "red",
        ),
      )
      _approvalRemarks.value = ""
      _statusMessage.value = "Commission request rejected for ${txn.txnCode}."
    }
  }

  fun updatePayoutRecord(
    payout: CommissionPayoutEntity,
    newStatus: String,
    paymentRef: String,
    payoutDate: String,
  ) {
    viewModelScope.launch {
      val updated = payout.copy(
        status = newStatus,
        paymentReference = paymentRef.trim().ifBlank { if (newStatus == "Paid") "UTR-HDFC-${(100000..999999).random()}" else "—" },
        payoutDate = payoutDate.trim().ifBlank {
          if (newStatus == "Paid") AirPropDateTime.formatToday() else "Awaiting Approval"
        },
        amountLabel = if (newStatus == "Paid" && payout.amountLabel.contains("TBD")) "[₹ Placeholder — Confirmed]" else payout.amountLabel,
      )
      repository.updateCommissionPayout(updated)
      val matchedTxn = transactions.value.firstOrNull { it.id == payout.transactionId || it.txnCode == payout.txnCode }
      if (matchedTxn != null) {
        val mappedTxnStatus = when (newStatus.lowercase()) {
          "paid" -> "Paid"
          "approved" -> "Processing"
          else -> "Pending Payout"
        }
        repository.updateTransaction(matchedTxn.copy(payoutStatus = mappedTxnStatus))
      }
      _statusMessage.value = "Payout ${payout.txnCode} updated to $newStatus."
    }
  }

  fun markNotificationRead(notification: NotificationEntity) {
    if (notification.isRead) return
    viewModelScope.launch {
      repository.updateNotification(notification.copy(isRead = true))
    }
  }

  fun markAllNotificationsRead() {
    viewModelScope.launch {
      repository.markAllNotificationsRead()
      _statusMessage.value = "All notifications marked as read."
    }
  }

  fun clearNotification(id: Int, onCleared: () -> Unit) {
    viewModelScope.launch {
      repository.deleteNotification(id)
      _statusMessage.value = "Notification cleared."
      onCleared()
    }
  }

  fun saveNotificationPreferences(state: NotificationPreferencesState, onSaved: () -> Unit) {
    viewModelScope.launch {
      repository.saveNotificationPreferences(state)
      _statusMessage.value = "Notification preferences saved."
      onSaved()
    }
  }

  private fun formatInr(amount: Long): String {
    val str = amount.toString()
    if (str.length <= 3) return "₹$str"
    val last3 = str.takeLast(3)
    var rest = str.dropLast(3)
    val parts = mutableListOf<String>()
    while (rest.length > 2) {
      parts.add(0, rest.takeLast(2))
      rest = rest.dropLast(2)
    }
    if (rest.isNotEmpty()) parts.add(0, rest)
    return "₹${parts.joinToString(",")},$last3"
  }
}
