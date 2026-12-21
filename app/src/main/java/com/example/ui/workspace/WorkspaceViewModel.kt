package com.example.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AirPropRepository
import com.example.data.AirPropApiException
import com.example.data.BranchEntity
import com.example.data.CompanyProfileEntity
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.data.SiteVisitEntity
import com.example.util.AirPropDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddLeadFormState(
  val currentStep: Int = 0,
  val fullName: String = "",
  val mobileNumber: String = "",
  val email: String = "",
  val leadType: String = "",
  val preferredPropertyType: String = "Apartment",
  val budgetRange: String = "$1M - $1.5M",
  val preferredLocation: String = "",
  val pipelineStage: String = "New Lead",
  val leadSource: String = "Direct Inquiry",
  val assignedAgent: String = "Rahul Kumar",
  val notes: String = "",
  val errorMessage: String? = null,
)

data class AddPropertyFormState(
  val currentStep: Int = 0,
  val title: String = "",
  val propertyType: String = "",
  val listingType: String = "Sale",
  val tags: List<String> = listOf("Sea View", "Ready to Move"),
  val description: String = "",
  val address: String = "",
  val neighborhood: String = "",
  val city: String = "",
  val bedrooms: String = "3 BHK",
  val bathrooms: String = "2",
  val areaSqFt: String = "",
  val photoUris: List<String> = emptyList(),
  val priceDisplay: String = "",
  val availabilityStatus: String = "Available",
  val errorMessage: String? = null,
)

data class ScheduleVisitFormState(
  val selectedLeadId: Int? = null,
  val selectedPropertyId: Int? = null,
  val visitDate: String = "",
  val visitTime: String = "02:30 PM",
  val assignedAgent: String = "Rahul Kumar",
  val visitType: String = "In-person",
  val meetingLocation: String = "Main lobby reception • Gate Pass #12A",
  val reminderPreference: String = "Enable (SMS & Email 1 hr before)",
  val notes: String = "",
  val errorMessage: String? = null,
)

class WorkspaceViewModel(private val repository: AirPropRepository) : ViewModel() {

  val leads: StateFlow<List<LeadEntity>> = repository.leads
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val properties: StateFlow<List<PropertyEntity>> = repository.properties
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val siteVisits: StateFlow<List<SiteVisitEntity>> = repository.siteVisits
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val companyProfile: StateFlow<CompanyProfileEntity?> = repository.companyProfile
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val branches: StateFlow<List<BranchEntity>> = repository.branches
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _leadForm = MutableStateFlow(AddLeadFormState())
  val leadForm: StateFlow<AddLeadFormState> = _leadForm.asStateFlow()

  private val _propertyForm = MutableStateFlow(AddPropertyFormState())
  val propertyForm: StateFlow<AddPropertyFormState> = _propertyForm.asStateFlow()

  private val _visitForm = MutableStateFlow(ScheduleVisitFormState())
  val visitForm: StateFlow<ScheduleVisitFormState> = _visitForm.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _isSavingCompanyProfile = MutableStateFlow(false)
  val isSavingCompanyProfile: StateFlow<Boolean> = _isSavingCompanyProfile.asStateFlow()

  private val _isSavingProperty = MutableStateFlow(false)
  val isSavingProperty: StateFlow<Boolean> = _isSavingProperty.asStateFlow()

  init {
    viewModelScope.launch {
      if (!repository.hasRemoteApi) repository.ensureSeeded()
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun updateLeadForm(transform: (AddLeadFormState) -> AddLeadFormState) {
    _leadForm.update { transform(it).copy(errorMessage = null) }
  }

  fun nextLeadStep(onSaved: () -> Unit) {
    val form = _leadForm.value
    if (form.currentStep == 0) {
      if (form.fullName.isBlank() || form.mobileNumber.isBlank() || form.email.isBlank() || form.leadType.isBlank()) {
        _leadForm.update { it.copy(errorMessage = "Please fill in all required contact fields.") }
        return
      }
      _leadForm.update { it.copy(currentStep = 1) }
    } else if (form.currentStep == 1) {
      _leadForm.update { it.copy(currentStep = 2) }
    } else {
      viewModelScope.launch {
        repository.saveLead(
          LeadEntity(
            fullName = form.fullName.trim(),
            mobileNumber = form.mobileNumber.trim(),
            email = form.email.trim(),
            leadType = form.leadType,
            preferredPropertyType = form.preferredPropertyType,
            budgetRange = form.budgetRange,
            preferredLocation = form.preferredLocation.ifBlank { "Downtown Financial District" },
            pipelineStage = form.pipelineStage,
            leadSource = form.leadSource,
            assignedAgent = form.assignedAgent,
            notes = form.notes.trim(),
          ),
        )
        _leadForm.value = AddLeadFormState()
        _statusMessage.value = "Lead saved to workspace."
        onSaved()
      }
    }
  }

  fun resetLeadForm() {
    _leadForm.value = AddLeadFormState()
  }

  fun updatePropertyForm(transform: (AddPropertyFormState) -> AddPropertyFormState) {
    _propertyForm.update { transform(it).copy(errorMessage = null) }
  }

  fun nextPropertyStep(onSaved: () -> Unit) {
    val form = _propertyForm.value
    if (form.currentStep == 0) {
      if (form.title.isBlank() || form.propertyType.isBlank()) {
        _propertyForm.update { it.copy(errorMessage = "Please enter property title and property type.") }
        return
      }
      _propertyForm.update { it.copy(currentStep = 1) }
    } else if (form.currentStep < 4) {
      _propertyForm.update { it.copy(currentStep = it.currentStep + 1) }
    } else {
      viewModelScope.launch {
        if (_isSavingProperty.value) return@launch
        _isSavingProperty.value = true
        try {
          repository.saveProperty(
            PropertyEntity(
            title = form.title.trim(),
            propertyType = form.propertyType,
            listingType = form.listingType,
            tagsCsv = form.tags.joinToString(","),
            description = form.description.trim(),
            address = form.address.trim(),
            city = form.city.trim(),
            neighborhood = form.neighborhood.ifBlank { "Downtown Financial District" },
            bedrooms = form.bedrooms.ifBlank { "3 BHK" },
            bathrooms = form.bathrooms.ifBlank { "2" },
            areaSqFt = form.areaSqFt.ifBlank { "2,100 sq ft" },
            photoUrisCsv = form.photoUris.joinToString(","),
            priceDisplay = form.priceDisplay.ifBlank { "$1,250,000" },
            availabilityStatus = form.availabilityStatus,
            ),
          )
          _propertyForm.value = AddPropertyFormState()
          _statusMessage.value = "Property listing created."
          onSaved()
        } catch (error: AirPropApiException) {
          _statusMessage.value = "Could not create property: ${error.message}"
        } finally {
          _isSavingProperty.value = false
        }
      }
    }
  }

  fun resetPropertyForm() {
    _propertyForm.value = AddPropertyFormState()
  }

  fun updateVisitForm(transform: (ScheduleVisitFormState) -> ScheduleVisitFormState) {
    _visitForm.update { transform(it).copy(errorMessage = null) }
  }

  fun preselectPropertyForVisit(propertyId: Int) {
    _visitForm.update { it.copy(selectedPropertyId = propertyId, errorMessage = null) }
  }

  fun submitSiteVisit(onSaved: () -> Unit) {
    val form = _visitForm.value
    val leadList = leads.value
    val propertyList = properties.value
    val chosenLead = leadList.firstOrNull { it.id == form.selectedLeadId } ?: leadList.firstOrNull()
    val chosenProperty = propertyList.firstOrNull { it.id == form.selectedPropertyId } ?: propertyList.firstOrNull()

    if (chosenLead == null || chosenProperty == null || form.visitTime.isBlank() ||
      (form.visitDate.isNotBlank() && AirPropDateTime.parseDate(form.visitDate) == null)
    ) {
      _visitForm.update { it.copy(errorMessage = "Please select a lead, property, date, and time.") }
      return
    }

    viewModelScope.launch {
      val visitDate = AirPropDateTime.parseDate(form.visitDate)?.let(AirPropDateTime::formatDate) ?: AirPropDateTime.formatToday()
      repository.saveSiteVisit(
        SiteVisitEntity(
          leadId = chosenLead.id,
          leadName = chosenLead.fullName,
          leadPhone = chosenLead.mobileNumber,
          propertyId = chosenProperty.id,
          propertyTitle = chosenProperty.title,
          propertySummary = "${chosenProperty.neighborhood} • ${chosenProperty.bedrooms}",
          visitDate = visitDate,
          visitTime = form.visitTime.trim(),
          assignedAgent = form.assignedAgent,
          visitType = form.visitType,
          meetingLocation = form.meetingLocation.trim(),
          reminderPreference = form.reminderPreference,
          notes = form.notes.trim(),
        ),
      )
      _visitForm.value = ScheduleVisitFormState()
      _statusMessage.value = "Site visit scheduled with ${chosenLead.fullName}."
      onSaved()
    }
  }

  fun updateCompanyProfile(updated: CompanyProfileEntity, message: String = "Company profile updated.") {
    viewModelScope.launch {
      if (_isSavingCompanyProfile.value) return@launch
      _isSavingCompanyProfile.value = true
      try {
        repository.saveCompanyProfile(updated)
        _statusMessage.value = message
      } catch (error: AirPropApiException) {
        _statusMessage.value = "Could not save company profile: ${error.message}"
      } finally {
        _isSavingCompanyProfile.value = false
      }
    }
  }

  fun deleteCompanyLogo() {
    viewModelScope.launch {
      if (_isSavingCompanyProfile.value) return@launch
      _isSavingCompanyProfile.value = true
      try {
        repository.deleteCompanyLogo()
        _statusMessage.value = "Company logo deleted."
      } catch (error: AirPropApiException) {
        _statusMessage.value = "Could not delete company logo: ${error.message}"
      } finally {
        _isSavingCompanyProfile.value = false
      }
    }
  }

  fun addBranch(name: String, address: String, contactNumber: String) {
    if (name.isBlank() || address.isBlank() || contactNumber.isBlank()) return
    viewModelScope.launch {
      repository.addBranch(
        BranchEntity(
          branchName = name.trim(),
          branchAddress = address.trim(),
          branchContactNumber = contactNumber.trim(),
        ),
      )
      _statusMessage.value = "New branch added."
    }
  }
}
