package com.example.ui.workspace

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropBottomNavBar
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropCardHeader
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropStepperCard
import com.example.ui.components.AirPropTextField
import com.example.ui.components.AirPropWorkspaceTopBar
import com.example.ui.components.WorkspaceTab
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder

@Composable
fun AddLeadScreen(
  formState: AddLeadFormState,
  onUpdate: ((AddLeadFormState) -> AddLeadFormState) -> Unit,
  onNextOrSave: () -> Unit,
  onCancel: () -> Unit,
  onBackClick: () -> Unit,
  onSelectTab: (WorkspaceTab) -> Unit,
) {
  Scaffold(
    topBar = {
      AirPropWorkspaceTopBar(
        title = stringResource(R.string.add_lead),
        onBackClick = onBackClick,
        onAvatarClick = { onSelectTab(WorkspaceTab.MORE) },
      )
    },
    bottomBar = {
      AirPropBottomNavBar(
        currentTab = WorkspaceTab.LEADS,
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
          AirPropStepperCard(
            currentStepIndex = formState.currentStep,
            steps = listOf("Contact", "Property", "Pipeline"),
            onStepSelected = { step -> onUpdate { it.copy(currentStep = step) } },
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

          when (formState.currentStep) {
            0 -> {
              AirPropCard {
                AirPropCardHeader(
                  icon = Icons.Outlined.PersonOutline,
                  title = "Contact Information",
                )
                AirPropTextField(
                  value = formState.fullName,
                  onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
                  label = stringResource(R.string.full_name),
                  placeholder = "e.g. Ananya Sharma",
                  required = true,
                  testTag = "lead_full_name_input",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.mobileNumber,
                  onValueChange = { v -> onUpdate { it.copy(mobileNumber = v) } },
                  label = "Mobile Number",
                  placeholder = "+91 98765 43210",
                  required = true,
                  keyboardType = KeyboardType.Phone,
                  testTag = "lead_mobile_input",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.email,
                  onValueChange = { v -> onUpdate { it.copy(email = v) } },
                  label = "Email",
                  placeholder = "ananya.sharma@email.com",
                  required = true,
                  keyboardType = KeyboardType.Email,
                  testTag = "lead_email_input",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropDropdownField(
                  value = formState.leadType,
                  options = listOf("Buyer", "Seller", "Tenant", "Investor"),
                  onOptionSelected = { v -> onUpdate { it.copy(leadType = v) } },
                  label = "Lead Type",
                  placeholder = "Select lead type",
                  required = true,
                  testTag = "lead_type_dropdown",
                )
              }
            }

            1 -> {
              AirPropCard {
                AirPropCardHeader(
                  icon = Icons.Outlined.Apartment,
                  title = "Property Preferences",
                )
                AirPropDropdownField(
                  value = formState.preferredPropertyType,
                  options = listOf("Apartment", "Villa", "Loft", "Penthouse", "Commercial"),
                  onOptionSelected = { v -> onUpdate { it.copy(preferredPropertyType = v) } },
                  label = "Preferred Property Type",
                  placeholder = "Select property type",
                  required = true,
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropDropdownField(
                  value = formState.budgetRange,
                  options = listOf("$500K - $1M", "$1M - $1.5M", "$1.5M - $2.5M", "$2.5M+"),
                  onOptionSelected = { v -> onUpdate { it.copy(budgetRange = v) } },
                  label = "Budget Range",
                  placeholder = "Select budget range",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.preferredLocation,
                  onValueChange = { v -> onUpdate { it.copy(preferredLocation = v) } },
                  label = "Preferred Location",
                  placeholder = "e.g. Downtown Financial District",
                )
              }
            }

            else -> {
              AirPropCard {
                AirPropCardHeader(
                  icon = Icons.Outlined.Timeline,
                  title = "Pipeline & Assignment",
                )
                AirPropDropdownField(
                  value = formState.pipelineStage,
                  options = listOf("New Lead", "Contacted", "Site Visit", "Negotiation"),
                  onOptionSelected = { v -> onUpdate { it.copy(pipelineStage = v) } },
                  label = "Pipeline Stage",
                  placeholder = "Select stage",
                  required = true,
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropDropdownField(
                  value = formState.leadSource,
                  options = listOf("Direct Inquiry", "Website", "Referral", "Walk-in", "Property Portal"),
                  onOptionSelected = { v -> onUpdate { it.copy(leadSource = v) } },
                  label = "Lead Source",
                  placeholder = "Select source",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropDropdownField(
                  value = formState.assignedAgent,
                  options = listOf("Rahul Kumar", "Arjun Mehta", "Elena Rostova"),
                  onOptionSelected = { v -> onUpdate { it.copy(assignedAgent = v) } },
                  label = "Assigned Agent",
                  placeholder = "Select agent",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.notes,
                  onValueChange = { v -> onUpdate { it.copy(notes = v) } },
                  label = "Notes",
                  placeholder = "Key client requirements or follow-up details...",
                  singleLine = false,
                  minLines = 3,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AirPropSecondaryButton(
              text = if (formState.currentStep == 0) stringResource(R.string.cancel) else stringResource(R.string.previous),
              onClick = {
                if (formState.currentStep == 0) {
                  onCancel()
                } else {
                  onUpdate { it.copy(currentStep = it.currentStep - 1) }
                }
              },
              modifier = Modifier.weight(1f),
              testTag = "lead_cancel_button",
            )
            AirPropPrimaryButton(
              text = if (formState.currentStep < 2) stringResource(R.string.next_step) else "Save Lead",
              onClick = onNextOrSave,
              trailingContent = if (formState.currentStep < 2) {
                {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
              } else {
                null
              },
              modifier = Modifier.weight(1f),
              testTag = "lead_next_button",
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
