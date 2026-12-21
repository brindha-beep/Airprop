package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.FollowTheSigns
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SiteVisitEntity
import com.example.data.VisitFollowUpEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropAmberBg
import com.example.ui.components.AirPropAmberBorder
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSearchField
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.HeaderPillAction
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.PropertyHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

// Screen 7: Site Visit Listing
@Composable
fun SiteVisitListingScreen(
  visits: List<SiteVisitEntity>,
  onBackClick: () -> Unit,
  onScheduleVisitClick: () -> Unit,
  onOpenFollowUps: (Int) -> Unit,
  onVisitDetailsClick: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  var searchQuery by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var agentFilter by remember { mutableStateOf("All Agents") }
  var dateFilter by remember { mutableStateOf("All Dates") }

  val filtered = remember(visits, searchQuery, statusFilter, agentFilter, dateFilter, today) {
    val q = searchQuery.trim().lowercase()
    visits.filter { v ->
      val matchQ = q.isEmpty() ||
        v.propertyTitle.lowercase().contains(q) ||
        v.leadName.lowercase().contains(q) ||
        v.assignedAgent.lowercase().contains(q) ||
        v.visitCode.lowercase().contains(q)
      val matchStatus = statusFilter == "All Statuses" || v.status.equals(statusFilter, ignoreCase = true)
      val matchAgent = agentFilter == "All Agents" || v.assignedAgent.equals(agentFilter, ignoreCase = true)
      val visitDate = AirPropDateTime.parseDate(v.visitDate)
      val matchDate = when (dateFilter) {
        "Today" -> visitDate == today
        "This Week" -> !v.status.equals("Cancelled", ignoreCase = true) &&
          visitDate?.let { AirPropDateTime.isWithinCurrentWeek(it, today) } == true
        else -> true
      }
      matchQ && matchStatus && matchAgent && matchDate
    }
  }

  Scaffold(
    topBar = {
      Surface(color = AirPropSurface, modifier = Modifier.fillMaxWidth()) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              onClick = onBackClick,
              shape = CircleShape,
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.size(40.dp).testTag("visit_list_back"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            AirPropLogoBox(size = 30.dp, cornerRadius = 8.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Site Visits",
              style = MaterialTheme.typography.titleLarge,
              color = AirPropNavy,
              modifier = Modifier.weight(1f),
              maxLines = 1,
            )
            HeaderPillAction(
              text = "Schedule Visit",
              onClick = onScheduleVisitClick,
              isPrimary = true,
              leadingIcon = {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
              },
              modifier = Modifier.testTag("visit_list_schedule_btn"),
            )
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = false) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search property, buyer, agent...",
            testTag = "visit_search_input",
          )

          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FilterList, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filter Visits", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { statusFilter = statusFilter },
                ) {
                  Icon(Icons.Outlined.Refresh, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(3.dp))
                  Text("Refresh", style = MaterialTheme.typography.labelSmall, color = AirPropBlue)
                }
                Text(
                  text = "Reset",
                  style = MaterialTheme.typography.labelSmall,
                  color = AirPropTextSecondary,
                  modifier = Modifier.clickable {
                    searchQuery = ""
                    statusFilter = "All Statuses"
                    agentFilter = "All Agents"
                    dateFilter = "All Dates"
                  },
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SmallDropdownChip(
                value = statusFilter,
                options = listOf("All Statuses", "Scheduled", "Rescheduled", "Completed", "Cancelled"),
                onSelected = { statusFilter = it },
              )
              SmallDropdownChip(
                value = agentFilter,
                options = listOf("All Agents", "Priya Nair", "Arjun Mehta", "Kavita Rao", "Rahul Kumar"),
                onSelected = { agentFilter = it },
              )
              SmallDropdownChip(
                value = dateFilter,
                options = listOf("All Dates", "Today", "This Week"),
                onSelected = { dateFilter = it },
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Showing ${filtered.size} site visits", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenFollowUps(filtered.firstOrNull()?.id ?: visits.firstOrNull()?.id ?: 1) },
              ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Follow-ups", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
              }
            }
          }

          filtered.forEach { visit ->
            AirPropCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier
                .clickable { onVisitDetailsClick(visit.id) }
                .testTag("visit_card_${visit.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(visit.propertyTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Spacer(modifier = Modifier.height(3.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(visit.propertyLocation.ifBlank { visit.propertySummary }, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(text = visit.status, styleType = visit.status)
              }

              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Buyer", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(visit.leadName, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                    Text(visit.leadPhone, style = MaterialTheme.typography.bodySmall, color = AirPropBlue)
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Visit Date & Time", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(AirPropDateTime.formatDateOrOriginal(visit.visitDate), style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                    Text(visit.visitTime, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Agent: ${visit.assignedAgent}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropNavy)
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { onVisitDetailsClick(visit.id) },
                ) {
                  Text("Details", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
                  Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 8: Site Visit Details
@Composable
fun SiteVisitDetailsScreen(
  visit: SiteVisitEntity?,
  onBackClick: () -> Unit,
  onViewPropertyClick: (Int) -> Unit,
  onUpdateStatus: (SiteVisitEntity, String) -> Unit,
  onRescheduleClick: (SiteVisitEntity) -> Unit,
  onCancelVisitClick: (SiteVisitEntity) -> Unit,
  onVisitFeedbackClick: (SiteVisitEntity) -> Unit,
  onFollowUpClick: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Visit Details",
        onBackClick = onBackClick,
        trailingContent = {
          if (visit != null) {
            StatusPill(text = visit.status, styleType = visit.status)
          }
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (visit == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Site visit not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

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
          AirPropCard(contentPadding = PaddingValues(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
              PropertyHeroBanner(propertyType = visit.propertyTitle, modifier = Modifier.fillMaxSize())
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = AirPropNavy.copy(alpha = 0.88f),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
              ) {
                Text(
                  text = visit.propertyPriceShort.ifBlank { "₹3.45 Cr" },
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(visit.visitCode, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AirPropBlue)
              Text(
                text = "View Property",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropBlue,
                modifier = Modifier.clickable { onViewPropertyClick(visit.propertyId) },
              )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(visit.propertyTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(visit.propertyLocation.ifBlank { visit.propertySummary }, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Schedule & Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("${AirPropDateTime.formatDateOrOriginal(visit.visitDate)} • ${visit.visitTime}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = visit.status,
              options = listOf("Scheduled", "Rescheduled", "Completed", "Cancelled"),
              onOptionSelected = { onUpdateStatus(visit, it) },
              label = "Visit Status Management",
              placeholder = "Scheduled",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { onRescheduleClick(visit) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.weight(1f).height(46.dp),
              ) {
                Icon(Icons.Outlined.EventRepeat, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reschedule", color = AirPropNavy)
              }
              OutlinedButton(
                onClick = { onCancelVisitClick(visit) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AirPropErrorBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = AirPropErrorBg, contentColor = AirPropError),
                modifier = Modifier.weight(1f).height(46.dp),
              ) {
                Icon(Icons.Outlined.Cancel, contentDescription = null, tint = AirPropError, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cancel Visit", color = AirPropError)
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Buyer & Agent Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(10.dp))
            KeyValRow("Buyer Name", visit.leadName)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Buyer Contact", visit.leadPhone, valueColor = AirPropBlue)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Buyer Email", visit.buyerEmail)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Assigned Agent", "${visit.assignedAgent} (Senior RM)")
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Meeting Point", visit.meetingLocation)
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropPrimaryButton(
              text = "Visit Feedback",
              onClick = { onVisitFeedbackClick(visit) },
              leadingContent = { Icon(Icons.Outlined.Feedback, contentDescription = null, modifier = Modifier.size(17.dp)) },
              modifier = Modifier.weight(1f),
              testTag = "visit_details_feedback_btn",
            )
            OutlinedButton(
              onClick = { onFollowUpClick(visit.id) },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, AirPropBorder),
              colors = ButtonDefaults.outlinedButtonColors(containerColor = AirPropSurface, contentColor = AirPropNavy),
              modifier = Modifier.weight(1f).height(52.dp).testTag("visit_details_followup_btn"),
            ) {
              Icon(Icons.Outlined.FollowTheSigns, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Follow-up", style = MaterialTheme.typography.labelLarge)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 9: Reschedule Visit
@Composable
fun RescheduleVisitScreen(
  visit: SiteVisitEntity?,
  formState: RescheduleVisitFormState,
  onUpdate: ((RescheduleVisitFormState) -> RescheduleVisitFormState) -> Unit,
  onConfirmClick: (SiteVisitEntity) -> Unit,
  onCancelClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Reschedule Visit",
        onBackClick = onCancelClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (visit == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Site visit not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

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
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Current Schedule: ${AirPropDateTime.formatDateOrOriginal(visit.visitDate)} • ${visit.visitTime}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(visit.propertyTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(2.dp))
            Text("Buyer: ${visit.leadName} • Agent: ${visit.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.newDate.ifBlank { AirPropDateTime.formatDate(today) },
                onValueChange = { v -> onUpdate { it.copy(newDate = v) } },
                label = "New Date",
                placeholder = AirPropDateTime.formatDate(today),
                required = true,
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.newTime,
                onValueChange = { v -> onUpdate { it.copy(newTime = v) } },
                label = "New Time",
                placeholder = "11:30 AM",
                required = true,
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.reason,
              onValueChange = { v -> onUpdate { it.copy(reason = v) } },
              label = "Rescheduling Reason",
              placeholder = "Reason for rescheduling visit...",
              required = true,
              singleLine = false,
              minLines = 3,
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropSecondaryButton(
              text = "Cancel",
              onClick = onCancelClick,
              modifier = Modifier.weight(0.38f),
            )
            AirPropPrimaryButton(
              text = "Confirm Reschedule",
              onClick = { onConfirmClick(visit) },
              modifier = Modifier.weight(0.62f),
              testTag = "reschedule_confirm_btn",
            )
          }
        }
      }
    }
  }
}

// Screen 10: Cancel Visit
@Composable
fun CancelVisitScreen(
  visit: SiteVisitEntity?,
  formState: CancelVisitFormState,
  onUpdate: ((CancelVisitFormState) -> CancelVisitFormState) -> Unit,
  onConfirmCancellation: (SiteVisitEntity) -> Unit,
  onKeepVisitClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Cancel Visit",
        onBackClick = onKeepVisitClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (visit == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Site visit not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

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
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = AirPropAmberBg,
            border = BorderStroke(1.dp, AirPropAmberBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
              Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = AirPropAmber, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Cancel Scheduled Site Visit?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropAmber)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Cancelling ${visit.visitCode} (${visit.propertyTitle}) will notify ${visit.leadName} and ${visit.assignedAgent} immediately.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF78350F),
                )
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropDropdownField(
              value = formState.reason,
              options = listOf("Buyer Unavailable", "Schedule Conflict", "Property Sold / Reserved", "Agent Unavailable", "Other"),
              onOptionSelected = { v -> onUpdate { it.copy(reason = v) } },
              label = "Cancellation Reason",
              placeholder = "Select reason",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.details,
              onValueChange = { v -> onUpdate { it.copy(details = v) } },
              label = "Additional Details",
              placeholder = "Provide context for visit cancellation...",
              required = true,
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onUpdate { it.copy(confirmed = !it.confirmed) } },
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = formState.confirmed,
                onCheckedChange = { c -> onUpdate { it.copy(confirmed = c) } },
                colors = CheckboxDefaults.colors(checkedColor = AirPropBlue),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "I confirm that this site visit should be marked as Cancelled.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = AirPropNavy,
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropSecondaryButton(
              text = "Keep Visit",
              onClick = onKeepVisitClick,
              modifier = Modifier.weight(0.38f),
            )
            AirPropPrimaryButton(
              text = "Confirm Cancellation",
              onClick = { onConfirmCancellation(visit) },
              containerColor = AirPropRequiredRed,
              contentColor = Color.White,
              modifier = Modifier.weight(0.62f),
              testTag = "cancel_visit_confirm_btn",
            )
          }
        }
      }
    }
  }
}

// Screen 11: Visit Feedback
@Composable
fun VisitFeedbackScreen(
  visit: SiteVisitEntity?,
  formState: VisitFeedbackFormState,
  onUpdate: ((VisitFeedbackFormState) -> VisitFeedbackFormState) -> Unit,
  onSubmitFeedback: (SiteVisitEntity) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Visit Feedback",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (visit == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Site visit not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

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
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("${visit.visitCode} • ${visit.status}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AirPropBlue)
            Spacer(modifier = Modifier.height(3.dp))
            Text(visit.propertyTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Text("Buyer: ${visit.leadName} • Agent: ${visit.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropDropdownField(
              value = formState.overallFeedback,
              options = listOf("Very Positive (5/5)", "Positive (4/5)", "Neutral (3/5)", "Needs Follow-up (2/5)", "Not Interested (1/5)"),
              onOptionSelected = { v -> onUpdate { it.copy(overallFeedback = v) } },
              label = "Overall Visit Feedback",
              placeholder = "Select rating",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Buyer Interest Level", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("High", "Medium", "Low").forEach { level ->
                val selected = level == formState.interestLevel
                Surface(
                  onClick = { onUpdate { it.copy(interestLevel = level) } },
                  shape = RoundedCornerShape(10.dp),
                  color = if (selected) AirPropSuccessBg else AirPropSurface,
                  border = BorderStroke(1.2.dp, if (selected) AirPropSuccessText else AirPropBorder),
                  modifier = Modifier.weight(1f).height(42.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = level,
                      style = MaterialTheme.typography.labelLarge,
                      color = if (selected) AirPropSuccessText else AirPropNavy,
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = formState.suitability,
              options = listOf(
                "Strong Fit (Layout, Budget & Location)",
                "Moderate Fit (Minor Compromise)",
                "Budget Stretch Needed",
                "Not Suitable",
              ),
              onOptionSelected = { v -> onUpdate { it.copy(suitability = v) } },
              label = "Property Suitability",
              placeholder = "Select suitability",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.customerComments,
              onValueChange = { v -> onUpdate { it.copy(customerComments = v) } },
              label = "Customer Comments",
              placeholder = "Summarize buyer reactions and feedback...",
              required = true,
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.additionalNotes,
              onValueChange = { v -> onUpdate { it.copy(additionalNotes = v) } },
              label = "Additional Notes",
              placeholder = "Next offer price, timeline, or special requests...",
              singleLine = false,
              minLines = 2,
            )
          }

          AirPropPrimaryButton(
            text = "Submit Feedback",
            onClick = { onSubmitFeedback(visit) },
            modifier = Modifier.fillMaxWidth(),
            testTag = "visit_feedback_submit_btn",
          )

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 12: Site Visit Follow-up Management
@Composable
fun SiteVisitFollowUpScreen(
  visit: SiteVisitEntity?,
  followUps: List<VisitFollowUpEntity>,
  formState: VisitFollowUpFormState,
  onUpdateForm: ((VisitFollowUpFormState) -> VisitFollowUpFormState) -> Unit,
  onSaveFollowUp: (SiteVisitEntity) -> Unit,
  onMarkCompleted: (VisitFollowUpEntity) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Visit Follow-ups",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.SITE_VISITS,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (visit == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("No site visit selected.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val visitFollowUps = remember(followUps, visit.id) {
      followUps.filter { it.visitId == visit.id }.ifEmpty { followUps }
    }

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
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Schedule Next Follow-up", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.date.ifBlank { AirPropDateTime.formatDate(today) },
                onValueChange = { v -> onUpdateForm { it.copy(date = v) } },
                label = "Follow-up Date",
                placeholder = AirPropDateTime.formatDate(today),
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.time,
                onValueChange = { v -> onUpdateForm { it.copy(time = v) } },
                label = "Follow-up Time",
                placeholder = "03:00 PM",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = formState.assignedEmployee,
              options = listOf("Priya Nair (Senior RM)", "Rahul Kumar (Advisor)", "Arjun Mehta (Lead)", "Kavita Rao (Commercial)"),
              onOptionSelected = { v -> onUpdateForm { it.copy(assignedEmployee = v) } },
              label = "Assigned Employee",
              placeholder = "Select employee",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdateForm { it.copy(notes = v) } },
              label = "Follow-up Notes",
              placeholder = "Share society maintenance statement and confirm token amount with ${visit.leadName}.",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropPrimaryButton(
              text = "Save Follow-up",
              onClick = { onSaveFollowUp(visit) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "visit_followup_save_btn",
            )
          }

          Text("Post-Visit Follow-ups", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)

          visitFollowUps.forEach { item ->
            val isCompleted = item.status.equals("Completed", ignoreCase = true)
            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(item.title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Spacer(modifier = Modifier.height(3.dp))
                  Text("${item.dateLabel} • ${item.timeLabel} • ${item.assignedEmployee}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(text = item.status, styleType = item.status)
              }
              if (!isCompleted) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                  onClick = { onMarkCompleted(item) },
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, AirPropBorder),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                  Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Mark as Completed", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}
