package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FollowUpEntity
import com.example.data.LeadActivityEntity
import com.example.data.LeadAssignmentHistoryEntity
import com.example.data.LeadEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSearchField
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropFieldBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextPlaceholder
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate
import kotlin.math.ceil

private enum class LeadListPreviewState(val label: String) {
  ALL("All Leads"),
  LOADING("Loading"),
  EMPTY("Empty List"),
  NO_RESULTS("No Results"),
  ERROR("Error"),
}

@Composable
fun LeadListingScreen(
  leads: List<LeadEntity>,
  onBackClick: () -> Unit,
  onAddLeadClick: () -> Unit,
  onViewLeadDetails: (Int) -> Unit,
  onOpenLeadFollowUp: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val today = rememberCurrentDate()
  var searchQuery by remember { mutableStateOf("") }
  var previewState by remember { mutableStateOf(LeadListPreviewState.ALL) }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var sourceFilter by remember { mutableStateOf("All Sources") }
  var employeeFilter by remember { mutableStateOf("All Employees") }
  var dateFilter by remember { mutableStateOf("All Dates") }
  var sortOrder by remember { mutableStateOf("Newest First") }
  var sortExpanded by remember { mutableStateOf(false) }
  var currentPage by remember { mutableIntStateOf(1) }

  val filteredLeads = remember(leads, searchQuery, statusFilter, sourceFilter, employeeFilter, dateFilter, sortOrder, today) {
    val filtered = leads.filter { lead ->
      val q = searchQuery.trim()
      val matchesSearch = q.isBlank() ||
        lead.fullName.contains(q, ignoreCase = true) ||
        lead.mobileNumber.contains(q, ignoreCase = true) ||
        lead.email.contains(q, ignoreCase = true) ||
        lead.preferredLocation.contains(q, ignoreCase = true)
      val matchesStatus = statusFilter == "All Statuses" ||
        lead.pipelineStage.equals(statusFilter, ignoreCase = true) ||
        (statusFilter == "Site Visit" && lead.pipelineStage.contains("Site Visit", ignoreCase = true))
      val matchesSource = sourceFilter == "All Sources" || lead.leadSource.equals(sourceFilter, ignoreCase = true)
      val matchesEmployee = employeeFilter == "All Employees" || lead.assignedAgent.equals(employeeFilter, ignoreCase = true)
      val matchesDate = when (dateFilter) {
        "Overdue Only" -> lead.isOverdue
        "This Month", "Last 30 Days" -> AirPropDateTime.isWithinDateRange(lead.createdAt, dateFilter, today)
        else -> true
      }
      matchesSearch && matchesStatus && matchesSource && matchesEmployee && matchesDate
    }

    when (sortOrder) {
      "Oldest First" -> filtered.sortedBy { it.createdAt }
      "Name A–Z" -> filtered.sortedBy { it.fullName }
      "Overdue First" -> filtered.sortedByDescending { it.isOverdue }
      else -> filtered.sortedByDescending { it.createdAt }
    }
  }

  val pageSize = 4
  val totalPages = ceil(filteredLeads.size.coerceAtLeast(1) / pageSize.toDouble()).toInt().coerceAtLeast(1)
  val safePage = currentPage.coerceIn(1, totalPages)
  val startIdx = (safePage - 1) * pageSize
  val pagedLeads = filteredLeads.drop(startIdx).take(pageSize)
  val showingStart = if (filteredLeads.isEmpty()) 0 else startIdx + 1
  val showingEnd = startIdx + pagedLeads.size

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
              modifier = Modifier.size(44.dp).testTag("leads_back_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(19.dp))
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            AirPropLogoBox(size = 32.dp, cornerRadius = 8.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Leads", style = MaterialTheme.typography.titleLarge, color = AirPropNavy, modifier = Modifier.weight(1f))
            Button(
              onClick = onAddLeadClick,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier.height(38.dp).testTag("leads_add_button"),
            ) {
              Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Add Lead", style = MaterialTheme.typography.labelMedium)
            }
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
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
          AirPropSearchField(
            query = searchQuery,
            onQueryChange = {
              searchQuery = it
              currentPage = 1
            },
            placeholder = "Search name, phone, email...",
            testTag = "leads_search_input",
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LeadListPreviewState.entries.forEach { state ->
              val active = previewState == state
              Surface(
                onClick = { previewState = state },
                shape = RoundedCornerShape(999.dp),
                color = if (active) AirPropNavy else AirPropSurface,
                border = if (active) null else BorderStroke(1.dp, AirPropBorder),
              ) {
                Text(
                  text = state.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) Color.White else AirPropTextSecondary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
          }

          // Filters & Sort Card
          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Tune, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filters & Sort", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { previewState = LeadListPreviewState.ALL },
                ) {
                  Icon(Icons.Outlined.Refresh, contentDescription = "Sync", tint = AirPropBlue, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Sync", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
                }
                Text(
                  text = "Reset",
                  style = MaterialTheme.typography.labelMedium,
                  color = AirPropTextSecondary,
                  modifier = Modifier.clickable {
                    searchQuery = ""
                    statusFilter = "All Statuses"
                    sourceFilter = "All Sources"
                    employeeFilter = "All Employees"
                    dateFilter = "All Dates"
                    sortOrder = "Newest First"
                    previewState = LeadListPreviewState.ALL
                    currentPage = 1
                  },
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CompactFilterDropdown(
                value = statusFilter,
                options = listOf("All Statuses", "New", "Contacted", "Qualified", "Interested", "Site Visit Scheduled", "Negotiation", "Converted", "Lost"),
                onSelected = { statusFilter = it; currentPage = 1 },
                modifier = Modifier.weight(1f),
              )
              CompactFilterDropdown(
                value = sourceFilter,
                options = listOf("All Sources", "Website", "Channel Partner", "Referral", "Walk-in", "Direct Inquiry"),
                onSelected = { sourceFilter = it; currentPage = 1 },
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CompactFilterDropdown(
                value = employeeFilter,
                options = listOf("All Employees", "Rahul Kumar", "Sara Lin", "Alex Mercer", "Priya Nair"),
                onSelected = { employeeFilter = it; currentPage = 1 },
                modifier = Modifier.weight(1f),
              )
              CompactFilterDropdown(
                value = dateFilter,
                options = listOf("All Dates", "This Month", "Last 30 Days", "Overdue Only"),
                onSelected = { dateFilter = it; currentPage = 1 },
                modifier = Modifier.weight(1f),
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Showing $showingStart–$showingEnd of ${filteredLeads.size} leads",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
              Box {
                Surface(
                  onClick = { sortExpanded = true },
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Sort: $sortOrder", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = "Sort", tint = AirPropTextSecondary, modifier = Modifier.size(16.dp))
                  }
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }, modifier = Modifier.background(AirPropSurface)) {
                  listOf("Newest First", "Oldest First", "Name A–Z", "Overdue First").forEach { option ->
                    DropdownMenuItem(
                      text = { Text(option, color = if (option == sortOrder) AirPropBlue else AirPropTextBody) },
                      onClick = { sortOrder = option; sortExpanded = false },
                    )
                  }
                }
              }
            }
          }

          when {
            previewState == LeadListPreviewState.LOADING -> {
              LeadStateCard(
                icon = null,
                title = "Loading leads…",
                subtitle = "Syncing inquiries, assignments, and follow-up schedules.",
                actionLabel = "Show Leads",
                onAction = { previewState = LeadListPreviewState.ALL },
              )
            }
            previewState == LeadListPreviewState.ERROR -> {
              LeadStateCard(
                icon = Icons.Outlined.ErrorOutline,
                iconTint = AirPropError,
                title = "Unable to sync leads",
                subtitle = "A temporary network issue interrupted your lead refresh.",
                actionLabel = "Retry Sync",
                onAction = { previewState = LeadListPreviewState.ALL },
              )
            }
            previewState == LeadListPreviewState.EMPTY || leads.isEmpty() -> {
              LeadStateCard(
                icon = Icons.Outlined.Inbox,
                title = "No leads yet",
                subtitle = "Add your first buyer or seller inquiry to start tracking.",
                actionLabel = "Add Lead",
                onAction = onAddLeadClick,
              )
            }
            previewState == LeadListPreviewState.NO_RESULTS || pagedLeads.isEmpty() -> {
              LeadStateCard(
                icon = Icons.Outlined.SearchOff,
                title = "No matching leads found",
                subtitle = "Try clearing filters or searching by a different name or email.",
                actionLabel = "Clear Filters",
                onAction = {
                  searchQuery = ""
                  statusFilter = "All Statuses"
                  sourceFilter = "All Sources"
                  employeeFilter = "All Employees"
                  dateFilter = "All Dates"
                  previewState = LeadListPreviewState.ALL
                },
              )
            }
            else -> {
              pagedLeads.forEachIndexed { idx, lead ->
                LeadListingCard(
                  lead = lead,
                  avatarColor = leadAvatarColor(idx),
                  onFollowUpClick = { onOpenLeadFollowUp(lead.id) },
                  onViewDetailsClick = { onViewLeadDetails(lead.id) },
                )
              }

              // Pagination Bar
              AirPropCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    onClick = { if (safePage > 1) currentPage = safePage - 1 },
                    shape = RoundedCornerShape(10.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(2.dp))
                      Text("Prev", style = MaterialTheme.typography.labelMedium, color = if (safePage > 1) AirPropNavy else AirPropTextSecondary)
                    }
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..totalPages).forEach { page ->
                      val active = page == safePage
                      Surface(
                        onClick = { currentPage = page },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) AirPropNavy else AirPropSurface,
                        border = if (active) null else BorderStroke(1.dp, AirPropBorder),
                        modifier = Modifier.size(width = 36.dp, height = 36.dp),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Text(
                            text = page.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color.White else AirPropNavy,
                          )
                        }
                      }
                    }
                  }

                  Surface(
                    onClick = { if (safePage < totalPages) currentPage = safePage + 1 },
                    shape = RoundedCornerShape(10.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text("Next", style = MaterialTheme.typography.labelMedium, color = if (safePage < totalPages) AirPropNavy else AirPropTextSecondary)
                      Spacer(modifier = Modifier.width(2.dp))
                      Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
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
private fun LeadListingCard(
  lead: LeadEntity,
  avatarColor: Color,
  onFollowUpClick: () -> Unit,
  onViewDetailsClick: () -> Unit,
) {
  val initials = lead.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "LD" }
  val pillLabel = if (lead.pipelineStage == "Site Visit Scheduled") "Site Visit" else lead.pipelineStage
  val sourceIcon = when {
    lead.leadSource.contains("Partner", ignoreCase = true) -> Icons.Outlined.Groups
    lead.leadSource.contains("Referral", ignoreCase = true) -> Icons.Outlined.Groups
    lead.leadSource.contains("Walk", ignoreCase = true) -> Icons.Outlined.Storefront
    else -> Icons.Outlined.Public
  }

  AirPropCard(contentPadding = PaddingValues(14.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      InitialsAvatar(initials = initials, bgColor = avatarColor, size = 42.dp)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(lead.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        Text("${lead.preferredPropertyType} • ${lead.budgetRange}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      StatusPill(text = pillLabel, styleType = pillLabel)
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
        Icon(Icons.Outlined.Call, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(lead.mobileNumber, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(sourceIcon, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(lead.leadSource, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
        Icon(Icons.Outlined.Email, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(lead.email, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(lead.assignedAgent, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropNavy)
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(lead.lastActivityLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      Text(
        text = lead.nextFollowUpLabel,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (lead.isOverdue || lead.nextFollowUpLabel.contains("Overdue", ignoreCase = true)) AirPropError else AirPropBlue,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = onFollowUpClick,
        shape = RoundedCornerShape(10.dp),
        color = AirPropSurface,
        border = BorderStroke(1.dp, AirPropBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Follow-up", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
        }
      }

      Button(
        onClick = onViewDetailsClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = Modifier.height(38.dp),
      ) {
        Text("View Details", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
fun CompactFilterDropdown(
  value: String,
  options: List<String>,
  onSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier) {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(10.dp),
      color = AirPropSurface,
      border = BorderStroke(1.dp, AirPropFieldBorder),
      modifier = Modifier.fillMaxWidth().height(42.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.bodyMedium,
          color = AirPropNavy,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(18.dp))
      }
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(AirPropSurface)) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option, color = if (option == value) AirPropBlue else AirPropTextBody) },
          onClick = {
            onSelected(option)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun LeadStateCard(
  icon: ImageVector?,
  title: String,
  subtitle: String,
  actionLabel: String,
  onAction: () -> Unit,
  iconTint: Color = AirPropTextSecondary,
) {
  AirPropCard(contentPadding = PaddingValues(26.dp)) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
      if (icon == null) {
        CircularProgressIndicator(color = AirPropBlue, modifier = Modifier.size(32.dp))
      } else {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(34.dp))
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
      Spacer(modifier = Modifier.height(4.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, textAlign = TextAlign.Center)
      Spacer(modifier = Modifier.height(14.dp))
      AirPropPrimaryButton(text = actionLabel, onClick = onAction)
    }
  }
}

private fun leadAvatarColor(index: Int): Color {
  return when (index % 4) {
    0 -> AirPropBlue
    1 -> AirPropNavy
    2 -> Color(0xFFF3E8D2)
    else -> AirPropFieldBg
  }
}

// 2. Lead Details Screen
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeadDetailsScreen(
  lead: LeadEntity?,
  activities: List<LeadActivityEntity>,
  followUps: List<FollowUpEntity>,
  assignmentHistory: List<LeadAssignmentHistoryEntity>,
  onBackClick: () -> Unit,
  onEditClick: (LeadEntity) -> Unit,
  onAssignClick: (Int) -> Unit,
  onUpdateLifecycleStage: (LeadEntity, String) -> Unit,
  onManageFollowUps: (Int) -> Unit,
  onMarkFollowUpCompleted: (FollowUpEntity) -> Unit,
  onFullTimelineClick: (Int) -> Unit,
  onAddQuickNote: (LeadEntity, String) -> Unit,
  onOpenBuyerProfile: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  if (lead == null) return

  var activityFilter by remember { mutableStateOf("All") }
  var quickNote by remember { mutableStateOf("") }

  val leadActivities = activities.filter { it.leadId == lead.id || (activities.none { a -> a.leadId == lead.id } && it.leadId == 1) }
  val filteredActivities = if (activityFilter == "All") {
    leadActivities
  } else {
    leadActivities.filter { it.category.equals(activityFilter, ignoreCase = true) }
  }
  val upcomingFollowUp = followUps.firstOrNull { it.leadId == lead.id && it.status != "Completed" }
    ?: followUps.firstOrNull { it.status != "Completed" }
  val leadAssignments = assignmentHistory.filter { it.leadId == lead.id }
    .ifEmpty { assignmentHistory.take(2) }

  val initials = lead.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "LD" }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Lead Details",
        subtitle = "ID ${lead.leadCode}",
        onBackClick = onBackClick,
        trailingContent = {
          Surface(
            onClick = { onEditClick(lead) },
            shape = RoundedCornerShape(10.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Edit, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Edit", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            }
          }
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
          // Company Isolation Banner
          AirPropCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Apartment, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Harborview Realty", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Agent Edit & Reassign", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
            }
          }

          // Main Profile Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              InitialsAvatar(initials = initials, bgColor = AirPropBlue, size = 48.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(lead.fullName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                Text("${lead.leadType} • ${lead.preferredPropertyType}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              StatusPill(text = lead.pipelineStage)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(8.dp))

            LeadDetailKeyValueRow(Icons.Outlined.Call, "Phone", lead.mobileNumber)
            LeadDetailKeyValueRow(Icons.Outlined.Email, "Email", lead.email)
            LeadDetailKeyValueRow(Icons.Outlined.AccountBalanceWallet, "Budget Range", lead.budgetRange)
            LeadDetailKeyValueRow(Icons.Outlined.LocationOn, "Preferred Location", lead.preferredLocation)
            LeadDetailKeyValueRow(Icons.Outlined.Apartment, "Requirements", lead.requirements.ifBlank { lead.preferredPropertyType })
            LeadDetailKeyValueRow(Icons.Outlined.Public, "Lead Source", lead.leadSource)
            LeadDetailKeyValueRow(Icons.Outlined.Badge, "Assigned Employee", "${lead.assignedAgent} • ${AirPropDateTime.formatDateOrOriginal(lead.assignedDateLabel)}")
            LeadDetailKeyValueRow(Icons.Outlined.VerifiedUser, "Lead Owner", lead.leadOwner)
            LeadDetailKeyValueRow(
              icon = Icons.Outlined.PersonOutline,
              label = "Related Buyer",
              value = lead.relatedBuyerInfo.ifBlank { "Link Buyer Profile" },
              valueColor = AirPropBlue,
              onClick = onOpenBuyerProfile,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(
                onClick = { onEditClick(lead) },
                shape = RoundedCornerShape(12.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.weight(1f).height(46.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxSize(),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Outlined.Edit, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Edit Lead", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                }
              }

              Button(
                onClick = { onAssignClick(lead.id) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                modifier = Modifier.weight(1.25f).height(46.dp),
              ) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Assign / Reassign", style = MaterialTheme.typography.labelLarge, maxLines = 1)
              }
            }
          }

          // Lead Lifecycle Status
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Lead Lifecycle Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("8 stages", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            val stages = listOf(
              "New", "Contacted", "Qualified", "Interested",
              "Site Visit Scheduled", "Negotiation", "Converted", "Lost",
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              stages.forEach { stage ->
                val active = lead.pipelineStage.equals(stage, ignoreCase = true)
                Surface(
                  onClick = { onUpdateLifecycleStage(lead, stage) },
                  shape = RoundedCornerShape(999.dp),
                  color = if (active) AirPropNavy else AirPropSurface,
                  border = if (active) null else BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = stage,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else AirPropTextSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          // Upcoming Follow-up Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Upcoming Follow-up", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Manage All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable { onManageFollowUps(lead.id) })
            }
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.EventAvailable, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = upcomingFollowUp?.let { "${it.dateLabel} • ${it.timeLabel}" } ?: "No pending follow-up",
                      style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                      color = AirPropNavy,
                    )
                  }
                  StatusPill(text = upcomingFollowUp?.status ?: "Scheduled", styleType = upcomingFollowUp?.status ?: "Scheduled")
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = upcomingFollowUp?.notes ?: "Schedule a follow-up call or property visit reminder.",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Surface(
                    onClick = { onManageFollowUps(lead.id) },
                    shape = RoundedCornerShape(8.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.dp, AirPropBorder),
                    modifier = Modifier.weight(1f).height(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text("Schedule New", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                    }
                  }
                  if (upcomingFollowUp != null) {
                    Button(
                      onClick = { onMarkFollowUpCompleted(upcomingFollowUp) },
                      shape = RoundedCornerShape(8.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier = Modifier.weight(1f).height(38.dp),
                    ) {
                      Text("Mark Completed", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                  }
                }
              }
            }
          }

          // Activity History Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Activity History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Full Timeline", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable { onFullTimelineClick(lead.id) })
            }
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("All", "Calls", "Meetings", "Notes", "Follow-ups", "Status").forEach { cat ->
                val active = activityFilter == cat
                Surface(
                  onClick = { activityFilter = cat },
                  shape = RoundedCornerShape(999.dp),
                  color = if (active) AirPropNavy else AirPropSurface,
                  border = if (active) null else BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = cat,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else AirPropTextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropFieldBorder),
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                  if (quickNote.isEmpty()) {
                    Text("Add a note or comment...", style = MaterialTheme.typography.bodyMedium, color = AirPropTextPlaceholder)
                  }
                  BasicTextField(
                    value = quickNote,
                    onValueChange = { quickNote = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = AirPropTextBody),
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
              Button(
                onClick = {
                  if (quickNote.isNotBlank()) {
                    onAddQuickNote(lead, quickNote)
                    quickNote = ""
                  }
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.height(44.dp),
              ) {
                Text("Add Note", style = MaterialTheme.typography.labelMedium)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              filteredActivities.take(5).forEach { act ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Surface(shape = CircleShape, color = AirPropBlueTint, modifier = Modifier.size(32.dp)) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = activityCategoryIcon(act.category),
                          contentDescription = null,
                          tint = AirPropBlue,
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

            val latest = leadAssignments.firstOrNull()
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Previous Employee", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                  Text(latest?.previousAssignee ?: "Priya Nair", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Text("Assigned: ${lead.assignedDateLabel}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text("Current Employee", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
                  Text(lead.assignedAgent, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropBlue)
                  Text("Reassigned: ${lead.assignedDateLabel}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            leadAssignments.take(3).forEachIndexed { i, entry ->
              if (i > 0) HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 8.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(
                  text = if (entry.previousAssignee == "Initial Assignment") "Initial assignment to ${entry.currentAssignee}" else "Reassigned from ${entry.previousAssignee} to ${entry.currentAssignee}",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = AirPropNavy,
                  modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Text(entry.dateLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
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
private fun LeadDetailKeyValueRow(
  icon: ImageVector,
  label: String,
  value: String,
  valueColor: Color = AirPropNavy,
  onClick: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(0.95f)) {
      Icon(icon, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(15.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
    }
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = valueColor,
      textAlign = TextAlign.End,
      modifier = Modifier.weight(1.25f),
    )
  }
}

fun activityCategoryIcon(category: String): ImageVector {
  return when (category.lowercase()) {
    "calls" -> Icons.Outlined.Call
    "meetings" -> Icons.Outlined.Groups
    "notes" -> Icons.Outlined.Description
    "follow-ups" -> Icons.Outlined.EventAvailable
    "site visits" -> Icons.Outlined.CalendarToday
    "assignments" -> Icons.Outlined.SwapHoriz
    else -> Icons.Outlined.Refresh
  }
}
