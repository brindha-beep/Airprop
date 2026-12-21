package com.example.ui.workspace

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FollowUpEntity
import com.example.data.LeadActivityEntity
import com.example.data.LeadAssignmentHistoryEntity
import com.example.data.LeadEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropCardHeader
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.HeaderAvatarBadge
import com.example.ui.components.HeaderPillAction
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

// 3. Edit Lead Screen
@Composable
fun EditLeadScreen(
  lead: LeadEntity?,
  formState: EditLeadFormState,
  onUpdate: ((EditLeadFormState) -> EditLeadFormState) -> Unit,
  onOpenAssignLead: (Int) -> Unit,
  onSaveClick: (LeadEntity) -> Unit,
  onCancelClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  if (lead == null) return

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Edit Lead",
        subtitle = "${lead.fullName} • ${lead.leadCode}",
        onBackClick = onCancelClick,
        trailingContent = { HeaderAvatarBadge() },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.LEADS, onSelectTab = onSelectMainTab)
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AnimatedVisibility(visible = formState.errorMessage != null) {
            ErrorBanner(formState.errorMessage ?: "")
          }

          AirPropCard {
            AirPropCardHeader(icon = Icons.Outlined.PersonOutline, title = "Contact Information")
            AirPropTextField(
              value = formState.fullName,
              onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
              label = "Full Name",
              placeholder = "e.g. Ananya Sharma",
              required = true,
              testTag = "edit_lead_name_input",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.phone,
              onValueChange = { v -> onUpdate { it.copy(phone = v) } },
              label = "Phone Number",
              placeholder = "+91 98765 43210",
              required = true,
              keyboardType = KeyboardType.Phone,
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.email,
              onValueChange = { v -> onUpdate { it.copy(email = v) } },
              label = "Email Address",
              placeholder = "ananya.sharma@email.com",
              required = true,
              keyboardType = KeyboardType.Email,
            )
          }

          AirPropCard {
            AirPropCardHeader(icon = Icons.Outlined.Apartment, title = "Preferences & Status")
            AirPropDropdownField(
              value = formState.propertyType,
              options = listOf("3BHK Apartment", "2BHK Apartment", "4BHK Villa", "3BHK Sea-View", "Penthouse", "Villa", "Commercial", "Loft"),
              onOptionSelected = { v -> onUpdate { it.copy(propertyType = v) } },
              label = "Interested Property Type",
              placeholder = "Select property type",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.preferredLocation,
              onValueChange = { v -> onUpdate { it.copy(preferredLocation = v) } },
              label = "Preferred Location",
              placeholder = "e.g. Bandra West, Mumbai",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.requirements,
              onValueChange = { v -> onUpdate { it.copy(requirements = v) } },
              label = "Property Requirements",
              placeholder = "e.g. 1,650+ sq ft • East-facing • 2 Covered Parking",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropDropdownField(
              value = formState.budgetRange,
              options = listOf("₹95L", "₹1 Cr – ₹2.5 Cr", "₹2.4 Cr", "₹3.2 Cr", "$1M - $1.5M", "$1.5M - $2.5M"),
              onOptionSelected = { v -> onUpdate { it.copy(budgetRange = v) } },
              label = "Budget Range",
              placeholder = "Select budget",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropDropdownField(
              value = formState.leadSource,
              options = listOf("Website", "Channel Partner", "Referral", "Walk-in", "Direct Inquiry"),
              onOptionSelected = { v -> onUpdate { it.copy(leadSource = v) } },
              label = "Lead Source",
              placeholder = "Select source",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropDropdownField(
              value = formState.lifecycleStatus,
              options = listOf("New", "Contacted", "Qualified", "Interested", "Site Visit Scheduled", "Negotiation", "Converted", "Lost"),
              onOptionSelected = { v -> onUpdate { it.copy(lifecycleStatus = v) } },
              label = "Lead Lifecycle Status",
              placeholder = "Select status",
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row {
                Text("Assigned Employee", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                Text(" *", style = MaterialTheme.typography.labelMedium, color = AirPropRequiredRed)
              }
              Text(
                text = "Assign / Reassign",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropBlue,
                modifier = Modifier.clickable { onOpenAssignLead(lead.id) },
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            CompactFilterDropdown(
              value = formState.assignedEmployee,
              options = listOf("Rahul Kumar", "Priya Nair", "Sara Lin", "Alex Mercer", "Nandini Iyer"),
              onSelected = { v -> onUpdate { it.copy(assignedEmployee = v) } },
              modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.relatedBuyerSellerInfo,
              onValueChange = { v -> onUpdate { it.copy(relatedBuyerSellerInfo = v) } },
              label = "Related Buyer / Seller Info",
              placeholder = "Buyer #BY-412 • Pre-approved Home Loan",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdate { it.copy(notes = v) } },
              label = "Notes",
              placeholder = "Lead preferences and internal remarks...",
              singleLine = false,
              minLines = 3,
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AirPropSecondaryButton(text = "Cancel", onClick = onCancelClick, modifier = Modifier.weight(1f))
            AirPropPrimaryButton(
              text = "Save Changes",
              onClick = { onSaveClick(lead) },
              modifier = Modifier.weight(1f),
              testTag = "edit_lead_save_button",
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }
  }
}

// 4. Assign / Reassign Lead Screen
@Composable
fun AssignLeadScreen(
  lead: LeadEntity?,
  formState: AssignLeadFormState,
  history: List<LeadAssignmentHistoryEntity>,
  onUpdate: ((AssignLeadFormState) -> AssignLeadFormState) -> Unit,
  onConfirmAssignment: (LeadEntity) -> Unit,
  onFollowUpClick: (Int) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  if (lead == null) return

  val leadHistory = history.filter { it.leadId == lead.id }.ifEmpty { history.take(2) }
  val initials = lead.assignedAgent.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "RK" }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Assign Lead",
        subtitle = "${lead.fullName} • ${lead.leadCode}",
        onBackClick = onBackClick,
        trailingContent = {
          HeaderPillAction(
            text = "Follow-up",
            onClick = { onFollowUpClick(lead.id) },
            leadingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(15.dp)) },
          )
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.LEADS, onSelectTab = onSelectMainTab)
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AnimatedVisibility(visible = formState.errorMessage != null) {
            ErrorBanner(formState.errorMessage ?: "")
          }

          // Current Lead Owner Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Current Lead Owner", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              StatusPill(text = "Harborview Realty")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                InitialsAvatar(initials = initials, bgColor = AirPropBlue, size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(lead.assignedAgent, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text("Senior Property Advisor", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("Assigned Date", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                  Text(AirPropDateTime.formatDateOrOriginal(lead.assignedDateLabel), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
                }
              }
            }
          }

          // Assign / Reassign Form Card
          AirPropCard {
            AirPropCardHeader(icon = Icons.Outlined.SwapHoriz, title = "Assign / Reassign Lead")
            AirPropDropdownField(
              value = formState.selectedEmployee,
              options = listOf("Rahul Kumar", "Priya Nair", "Sara Lin", "Alex Mercer", "Nandini Iyer"),
              onOptionSelected = { v -> onUpdate { it.copy(selectedEmployee = v) } },
              label = "Select Employee / Authorized Agent",
              placeholder = "Choose employee or agent...",
              required = true,
              testTag = "assign_lead_employee_dropdown",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.reasonNote,
              onValueChange = { v -> onUpdate { it.copy(reasonNote = v) } },
              label = "Reassignment Reason / Note",
              placeholder = "e.g. Territory specialist for Bandra West 3BHK inventory",
              required = true,
              singleLine = false,
              minLines = 3,
              testTag = "assign_lead_reason_input",
            )
            Spacer(modifier = Modifier.height(16.dp))
            AirPropPrimaryButton(
              text = "Confirm Assignment",
              onClick = { onConfirmAssignment(lead) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "assign_lead_confirm_button",
            )
          }

          // Assignment History Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Assignment History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Ownership log", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Spacer(modifier = Modifier.height(10.dp))

            val latest = leadHistory.firstOrNull()
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Previous Assignee", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                  Text(latest?.previousAssignee ?: "Priya Nair", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Text("Assigned: ${AirPropDateTime.formatDateOrOriginal(latest?.dateLabel ?: lead.assignedDateLabel)}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text("Current Assignee", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                  Text(lead.assignedAgent, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropBlue)
                  Text(AirPropDateTime.formatDateOrOriginal(lead.assignedDateLabel), style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              leadHistory.forEach { entry ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("${entry.previousAssignee} → ${entry.currentAssignee}", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                      Text(AirPropDateTime.formatDateOrOriginal(entry.dateLabel), style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(entry.reason, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }
  }
}

// 5. Lead Activity History Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeadActivityHistoryScreen(
  lead: LeadEntity?,
  activities: List<LeadActivityEntity>,
  onFollowUpsClick: (Int) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  if (lead == null) return
  var selectedFilter by remember { mutableStateOf("All") }

  val leadActivities = activities.filter { it.leadId == lead.id }.ifEmpty { activities }
  val filtered = when (selectedFilter) {
    "All" -> leadActivities
    "Calls & Meetings" -> leadActivities.filter { it.category == "Calls" || it.category == "Meetings" }
    else -> leadActivities.filter { it.category.equals(selectedFilter, ignoreCase = true) }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Activity History",
        subtitle = "${lead.fullName} • ${lead.leadCode}",
        onBackClick = onBackClick,
        trailingContent = {
          HeaderPillAction(
            text = "Follow-ups",
            onClick = { onFollowUpsClick(lead.id) },
            leadingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(15.dp)) },
          )
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.LEADS, onSelectTab = onSelectMainTab)
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Status", "Calls & Meetings", "Notes", "Follow-ups", "Site Visits", "Assignments").forEach { filter ->
              val active = selectedFilter == filter
              val label = if (filter == "All") "All (${leadActivities.size})" else filter
              Surface(
                onClick = { selectedFilter = filter },
                shape = RoundedCornerShape(999.dp),
                color = if (active) AirPropNavy else AirPropSurface,
                border = if (active) null else BorderStroke(1.dp, AirPropBorder),
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) Color.White else AirPropTextSecondary,
                  modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                )
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              filtered.forEach { act ->
                val isPrimaryNode = act.title.contains("Lead Created", ignoreCase = true)
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Surface(
                      shape = CircleShape,
                      color = if (isPrimaryNode) AirPropNavy else AirPropBlueTint,
                      modifier = Modifier.size(34.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = activityCategoryIcon(act.category),
                          contentDescription = null,
                          tint = if (isPrimaryNode) Color.White else AirPropBlue,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(act.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropNavy, modifier = Modifier.weight(1f))
                        Text(act.timeLabel, style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                      }
                      Spacer(modifier = Modifier.height(3.dp))
                      Text(act.description, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

// 6. Follow-up Management Screen
@Composable
fun FollowUpManagementScreen(
  lead: LeadEntity?,
  followUps: List<FollowUpEntity>,
  formState: FollowUpFormState,
  onUpdateForm: ((FollowUpFormState) -> FollowUpFormState) -> Unit,
  onScheduleFollowUp: (LeadEntity) -> Unit,
  onMarkCompleted: (FollowUpEntity) -> Unit,
  onActivityHistoryClick: (Int) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  if (lead == null) return
  var queueFilter by remember { mutableStateOf("All") }

  val overdueCount = followUps.count { it.status.equals("Overdue", ignoreCase = true) }
  val upcomingCount = followUps.count { it.status.equals("Upcoming", ignoreCase = true) }
  val completedCount = followUps.count { it.status.equals("Completed", ignoreCase = true) }

  val filteredQueue = when (queueFilter) {
    "Overdue" -> followUps.filter { it.status.equals("Overdue", ignoreCase = true) }
    "Upcoming" -> followUps.filter { it.status.equals("Upcoming", ignoreCase = true) }
    "Completed" -> followUps.filter { it.status.equals("Completed", ignoreCase = true) }
    else -> followUps
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Follow-ups",
        subtitle = "${lead.fullName} • ${lead.leadCode}",
        onBackClick = onBackClick,
        trailingContent = { HeaderAvatarBadge() },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.LEADS, onSelectTab = onSelectMainTab)
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AnimatedVisibility(visible = formState.errorMessage != null) {
            ErrorBanner(formState.errorMessage ?: "")
          }

          AirPropCard {
            AirPropCardHeader(icon = Icons.Outlined.EventAvailable, title = "Schedule Follow-up")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.date.ifBlank { AirPropDateTime.formatDate(today) },
                onValueChange = { v -> onUpdateForm { it.copy(date = v) } },
                label = "Date",
                placeholder = AirPropDateTime.formatDate(today),
                required = true,
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.time,
                onValueChange = { v -> onUpdateForm { it.copy(time = v) } },
                label = "Time",
                placeholder = "11:30 AM",
                required = true,
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.type,
                options = listOf("Phone Call", "Site Visit Confirmation", "In-Person Meeting", "WhatsApp / Message", "Email"),
                onOptionSelected = { v -> onUpdateForm { it.copy(type = v) } },
                label = "Follow-up Type",
                placeholder = "Select type",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.reminder,
                options = listOf("15 mins before", "30 mins before", "1 hour before", "1 day before"),
                onOptionSelected = { v -> onUpdateForm { it.copy(reminder = v) } },
                label = "Set Reminder",
                placeholder = "Select reminder",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdateForm { it.copy(notes = v) } },
              label = "Follow-up Notes",
              placeholder = "Add discussion points or next action...",
              required = true,
              singleLine = false,
              minLines = 3,
              testTag = "followup_notes_input",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropPrimaryButton(
              text = "Schedule Follow-up",
              onClick = { onScheduleFollowUp(lead) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "schedule_followup_button",
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Follow-up Queue", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "Activity History",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropBlue,
                modifier = Modifier.clickable { onActivityHistoryClick(lead.id) },
              )
              StatusPill(text = "${followUps.size} total")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val tabs = listOf(
              "All" to "All",
              "Overdue" to "Overdue ($overdueCount)",
              "Upcoming" to "Upcoming ($upcomingCount)",
              "Completed" to "Completed ($completedCount)",
            )
            tabs.forEach { (key, label) ->
              val active = queueFilter == key
              val isOverdueChip = key == "Overdue" && !active
              Surface(
                onClick = { queueFilter = key },
                shape = RoundedCornerShape(999.dp),
                color = when {
                  active -> AirPropNavy
                  isOverdueChip -> AirPropErrorBg
                  else -> AirPropSurface
                },
                border = when {
                  active -> null
                  isOverdueChip -> BorderStroke(1.dp, AirPropErrorBorder)
                  else -> BorderStroke(1.dp, AirPropBorder)
                },
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = when {
                    active -> Color.White
                    isOverdueChip -> AirPropError
                    else -> AirPropTextSecondary
                  },
                  modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                )
              }
            }
          }

          filteredQueue.forEach { item ->
            val isOverdue = item.status.equals("Overdue", ignoreCase = true)
            val isCompleted = item.status.equals("Completed", ignoreCase = true)
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = AirPropSurface,
              border = BorderStroke(1.dp, if (isOverdue) AirPropErrorBorder else AirPropBorder),
              shadowElevation = 1.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.Top,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                      imageVector = when {
                        isOverdue -> Icons.Outlined.NotificationsActive
                        item.followUpType.contains("Visit", ignoreCase = true) -> Icons.Outlined.CalendarToday
                        item.followUpType.contains("Meeting", ignoreCase = true) -> Icons.Outlined.Groups
                        else -> Icons.Outlined.Call
                      },
                      contentDescription = null,
                      tint = if (isOverdue) AirPropError else AirPropBlue,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${item.followUpType} • ${item.leadName}", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  }
                  StatusPill(text = item.status, styleType = item.status)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "${item.dateLabel} • ${item.timeLabel} ${item.overdueLabel}".trim(),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isOverdue) FontWeight.SemiBold else FontWeight.Normal),
                  color = if (isOverdue) AirPropError else AirPropTextSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.notes, style = MaterialTheme.typography.bodyMedium, color = AirPropNavy)

                if (!isCompleted) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Reminder: ${item.reminderLabel}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Button(
                      onClick = { onMarkCompleted(item) },
                      shape = RoundedCornerShape(8.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier = Modifier.height(34.dp),
                    ) {
                      Text("Mark as Completed", style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
fun ErrorBanner(message: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropErrorBg,
    border = BorderStroke(1.dp, AirPropErrorBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(message, style = MaterialTheme.typography.bodySmall, color = AirPropError)
    }
  }
}
