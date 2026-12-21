package com.example.ui.workspace

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropBottomNavBar
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropCardHeader
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropFieldLabel
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropRadioCard
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.AirPropWorkspaceTopBar
import com.example.ui.components.WorkspaceTab
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSiteVisitScreen(
  leads: List<LeadEntity>,
  properties: List<PropertyEntity>,
  formState: ScheduleVisitFormState,
  onUpdate: ((ScheduleVisitFormState) -> ScheduleVisitFormState) -> Unit,
  onScheduleClick: () -> Unit,
  onCancelClick: () -> Unit,
  onBackClick: () -> Unit,
  onSelectTab: (WorkspaceTab) -> Unit,
) {
  val today = rememberCurrentDate()
  val selectedLead = leads.firstOrNull { it.id == formState.selectedLeadId } ?: leads.firstOrNull()
  val selectedProperty = properties.firstOrNull { it.id == formState.selectedPropertyId } ?: properties.firstOrNull()
  var showDatePicker by remember { mutableStateOf(false) }

  if (showDatePicker) {
    val selectedDate = AirPropDateTime.parseDate(formState.visitDate) ?: today
    val datePickerState = rememberDatePickerState(
      initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
              onUpdate { it.copy(visitDate = AirPropDateTime.formatDate(date)) }
            }
            showDatePicker = false
          },
        ) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text("Cancel")
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  Scaffold(
    topBar = {
      AirPropWorkspaceTopBar(
        title = stringResource(R.string.schedule_site_visit),
        onBackClick = onBackClick,
        onAvatarClick = { onSelectTab(WorkspaceTab.MORE) },
      )
    },
    bottomBar = {
      AirPropBottomNavBar(
        currentTab = WorkspaceTab.SITE_VISITS,
        onSelectTab = onSelectTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
          Text(
            text = stringResource(R.string.schedule_site_visit),
            style = MaterialTheme.typography.headlineLarge,
            color = AirPropNavy,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Schedule a property visit with your customer.",
            style = MaterialTheme.typography.bodyLarge,
            color = AirPropTextSecondary,
          )

          Spacer(modifier = Modifier.height(16.dp))

          AnimatedVisibility(visible = formState.errorMessage != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropErrorBg,
              border = BorderStroke(1.dp, AirPropErrorBorder),
              modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.ErrorOutline,
                  contentDescription = null,
                  tint = AirPropError,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = formState.errorMessage ?: "",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropError,
                )
              }
            }
          }

          // Card 1: Lead / Customer Details
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.PersonSearch,
              title = "Lead / Customer Details",
              trailingContent = {
                Text(
                  text = stringResource(R.string.required_indicator),
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropRequiredRed,
                )
              },
            )

            val leadDisplayOptions = leads.map { "${it.fullName} (${it.leadType})" }
            val currentLeadLabel = selectedLead?.let { "${it.fullName} (${it.leadType})" } ?: ""

            AirPropDropdownField(
              value = currentLeadLabel,
              options = leadDisplayOptions,
              onOptionSelected = { label ->
                val idx = leadDisplayOptions.indexOf(label)
                if (idx >= 0) {
                  val lead = leads[idx]
                  onUpdate { it.copy(selectedLeadId = lead.id) }
                }
              },
              label = "Select Lead / Customer",
              placeholder = "Select lead / customer",
              required = true,
              testTag = "visit_lead_dropdown",
            )

            if (selectedLead != null) {
              Spacer(modifier = Modifier.height(12.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = selectedLead.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = AirPropNavy,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = selectedLead.mobileNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AirPropTextSecondary,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Card 2: Property Details
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.Apartment,
              title = "Property Details",
              trailingContent = {
                Text(
                  text = stringResource(R.string.required_indicator),
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropRequiredRed,
                )
              },
            )

            val propertyOptions = properties.map { it.title }
            AirPropDropdownField(
              value = selectedProperty?.title ?: "",
              options = propertyOptions,
              onOptionSelected = { title ->
                val chosen = properties.firstOrNull { it.title == title }
                if (chosen != null) {
                  onUpdate { it.copy(selectedPropertyId = chosen.id) }
                }
              },
              label = "Select Property",
              placeholder = "Select property",
              required = true,
              testTag = "visit_property_dropdown",
            )

            if (selectedProperty != null) {
              Spacer(modifier = Modifier.height(12.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = selectedProperty.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AirPropNavy,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = "${selectedProperty.neighborhood} • ${selectedProperty.bedrooms}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AirPropTextSecondary,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = "${selectedProperty.priceDisplay} • ${selectedProperty.availabilityStatus}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = AirPropBlue,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Card 3: Visit Schedule
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.CalendarToday,
              title = "Visit Schedule",
            )

            Surface(
              onClick = { showDatePicker = true },
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxWidth(),
            ) {
              AirPropTextField(
                value = formState.visitDate.ifBlank { AirPropDateTime.formatDate(today) },
                onValueChange = { v -> onUpdate { it.copy(visitDate = v) } },
                label = "Visit Date",
                placeholder = AirPropDateTime.formatDate(today),
                required = true,
                testTag = "visit_date_input",
              )
            }
            Spacer(modifier = Modifier.height(14.dp))

            AirPropDropdownField(
              value = formState.visitTime,
              options = listOf("10:00 AM", "11:30 AM", "02:30 PM", "04:00 PM", "05:30 PM"),
              onOptionSelected = { v -> onUpdate { it.copy(visitTime = v) } },
              label = "Visit Time",
              placeholder = "02:30 PM",
              required = true,
              testTag = "visit_time_dropdown",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropDropdownField(
              value = formState.assignedAgent,
              options = listOf("Rahul Kumar", "Arjun Mehta", "Elena Rostova"),
              onOptionSelected = { v -> onUpdate { it.copy(assignedAgent = v) } },
              label = "Assigned Employee / Agent",
              placeholder = "Select agent",
              required = true,
              testTag = "visit_agent_dropdown",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropFieldLabel(label = "Visit Type", required = true)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              AirPropRadioCard(
                label = "In-person",
                selected = formState.visitType == "In-person",
                onClick = { onUpdate { it.copy(visitType = "In-person") } },
                modifier = Modifier.weight(1f),
                testTag = "visit_type_in_person",
              )
              AirPropRadioCard(
                label = "Virtual",
                selected = formState.visitType == "Virtual",
                onClick = { onUpdate { it.copy(visitType = "Virtual") } },
                modifier = Modifier.weight(1f),
                testTag = "visit_type_virtual",
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Card 4: Additional Details
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.AutoMirrored.Outlined.Notes,
              title = "Additional Details",
            )

            AirPropTextField(
              value = formState.meetingLocation,
              onValueChange = { v -> onUpdate { it.copy(meetingLocation = v) } },
              label = "Meeting Location / Instructions",
              placeholder = "Main lobby reception • Gate Pass #12A",
              testTag = "visit_location_input",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropDropdownField(
              value = formState.reminderPreference,
              options = listOf(
                "Enable (SMS & Email 1 hr before)",
                "SMS Only (30 mins before)",
                "Email Only (24 hrs before)",
                "No Reminder",
              ),
              onOptionSelected = { v -> onUpdate { it.copy(reminderPreference = v) } },
              label = "Reminder Preference",
              placeholder = "Select reminder",
              testTag = "visit_reminder_dropdown",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdate { it.copy(notes = v) } },
              label = "Notes",
              placeholder = "Key highlights to show during the property tour...",
              singleLine = false,
              minLines = 3,
              testTag = "visit_notes_input",
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AirPropSecondaryButton(
              text = stringResource(R.string.cancel),
              onClick = onCancelClick,
              modifier = Modifier.weight(1f),
              testTag = "visit_cancel_button",
            )
            AirPropPrimaryButton(
              text = stringResource(R.string.schedule_visit),
              onClick = onScheduleClick,
              modifier = Modifier.weight(1f),
              testTag = "schedule_visit_submit_button",
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
