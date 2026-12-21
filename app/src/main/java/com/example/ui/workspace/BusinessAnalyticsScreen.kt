package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.data.SiteVisitEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropWorkspaceTopBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

@Composable
fun BusinessAnalyticsScreen(
  leads: List<LeadEntity>,
  properties: List<PropertyEntity>,
  siteVisits: List<SiteVisitEntity>,
  onBackClick: () -> Unit,
  onNavigateToCompanyProfile: () -> Unit,
  onNavigateToInvitations: () -> Unit,
  onSelectTab: (MainAnalyticsTab) -> Unit,
  onOpenLeadConversionReport: () -> Unit = {},
  onOpenPropertyInventoryReport: () -> Unit = {},
  onOpenTransactions: () -> Unit = {},
  unreadNotificationCount: Int = 4,
  onNavigateToNotifications: () -> Unit = onNavigateToInvitations,
) {
  val today = rememberCurrentDate()
  var dateRange by remember { mutableStateOf("This Month") }
  var dateMenuExpanded by remember { mutableStateOf(false) }
  var viewState by remember { mutableStateOf(ViewDisplayState.DATA) }
  var leadSourceFilter by remember { mutableStateOf("All Sources") }
  var employeeFilter by remember { mutableStateOf("All Employees") }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var selectedMonthIndex by remember { mutableIntStateOf(5) }

  Scaffold(
    topBar = {
      AirPropWorkspaceTopBar(
        title = "Business Analytics",
        onBackClick = onBackClick,
        notificationCount = unreadNotificationCount,
        onNotificationsClick = onNavigateToNotifications,
        onAvatarClick = onNavigateToCompanyProfile,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.ANALYTICS,
        onSelectTab = onSelectTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = true) {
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
          // Date Range
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Date Range", style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
            }
            Box {
              Surface(
                onClick = { dateMenuExpanded = true },
                shape = RoundedCornerShape(10.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.width(200.dp).height(42.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(dateRange, style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                  Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(18.dp))
                }
              }
              DropdownMenu(expanded = dateMenuExpanded, onDismissRequest = { dateMenuExpanded = false }, modifier = Modifier.background(AirPropSurface)) {
                listOf("This Month", "Last 30 Days", "This Quarter", "Year to Date").forEach { item ->
                  DropdownMenuItem(text = { Text(item) }, onClick = { dateRange = item; dateMenuExpanded = false })
                }
              }
            }
          }

          ViewStateToggleCard(
            title = "Analytics View State",
            selectedState = viewState,
            onSelectState = { viewState = it },
          )

          // Filters Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FilterList, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filters", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              }
              Text(
                text = "Clear Filters",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropBlue,
                modifier = Modifier.clickable {
                  leadSourceFilter = "All Sources"
                  employeeFilter = "All Employees"
                  statusFilter = "All Statuses"
                },
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = leadSourceFilter,
              options = listOf("All Sources", "Website", "Referral", "Channel Partner", "Direct Inquiry"),
              onOptionSelected = { leadSourceFilter = it },
              label = "Lead Source",
              placeholder = "All Sources",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = employeeFilter,
              options = listOf("All Employees", "Rahul Kumar", "Sara Lin", "Alex Mercer", "Priya Nair"),
              onOptionSelected = { employeeFilter = it },
              label = "Employee",
              placeholder = "All Employees",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropDropdownField(
              value = statusFilter,
              options = listOf("All Statuses", "Available", "Reserved", "Sold", "Rented"),
              onOptionSelected = { statusFilter = it },
              label = "Property Status",
              placeholder = "All Statuses",
            )
          }

          if (viewState != ViewDisplayState.DATA) {
            ViewStatePlaceholderCard(state = viewState, onRetry = { viewState = ViewDisplayState.DATA })
          } else {
            val filteredLeads = leads.filter { lead ->
              AirPropDateTime.isWithinDateRange(lead.createdAt, dateRange, today) &&
                (leadSourceFilter == "All Sources" || lead.leadSource.equals(leadSourceFilter, ignoreCase = true)) &&
                (employeeFilter == "All Employees" || lead.assignedAgent.equals(employeeFilter, ignoreCase = true))
            }
            val filteredProperties = properties.filter { property ->
              AirPropDateTime.isWithinDateRange(property.createdAt, dateRange, today) &&
                (employeeFilter == "All Employees" || property.assignedAgent.equals(employeeFilter, ignoreCase = true)) &&
                (statusFilter == "All Statuses" || property.availabilityStatus.equals(statusFilter, ignoreCase = true))
            }
            val filteredVisits = siteVisits.filter { visit ->
              AirPropDateTime.parseDate(visit.visitDate)?.let { AirPropDateTime.isWithinDateRange(it, dateRange, today) } == true &&
                (employeeFilter == "All Employees" || visit.assignedAgent.equals(employeeFilter, ignoreCase = true))
            }

            BusinessOverviewGridSection(
              periodLabel = dateRange,
              totalLeads = filteredLeads.size,
              activeLeads = filteredLeads.count { it.pipelineStage !in listOf("Converted", "Lost") },
              totalProperties = filteredProperties.size,
              activeProperties = filteredProperties.count { it.availabilityStatus.equals("Available", ignoreCase = true) },
              scheduledVisits = filteredVisits.count { it.status.equals("Scheduled", ignoreCase = true) || it.status.equals("Rescheduled", ignoreCase = true) },
              completedVisits = filteredVisits.count { it.status.equals("Completed", ignoreCase = true) },
              onNavigateTransactions = onOpenTransactions,
            )

            AnalyticsChartsBundle(
              selectedMonthIndex = selectedMonthIndex,
              onSelectMonth = { selectedMonthIndex = it },
              onOpenLeadConversionReport = onOpenLeadConversionReport,
              onOpenPropertyInventoryReport = onOpenPropertyInventoryReport,
              onOpenTransactions = onOpenTransactions,
            )

            // Team Performance Card
            AirPropCard(contentPadding = PaddingValues(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Team Performance", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
                Text("Top agents", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              Spacer(modifier = Modifier.height(12.dp))

              TeamAgentPerformanceRow("RK", "Rahul Kumar", "38 leads • 10 deals closed", "94%", 0.94f)
              Spacer(modifier = Modifier.height(10.dp))
              TeamAgentPerformanceRow("SL", "Sara Lin", "34 leads • 9 deals closed", "89%", 0.89f)
              Spacer(modifier = Modifier.height(10.dp))
              TeamAgentPerformanceRow("AM", "Alex Mercer", "30 leads • 7 deals closed", "84%", 0.84f)
              Spacer(modifier = Modifier.height(10.dp))
              TeamAgentPerformanceRow("PN", "Priya Nair", "26 leads • 6 deals closed", "81%", 0.81f)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun TeamAgentPerformanceRow(
  initials: String,
  name: String,
  subtitle: String,
  scoreLabel: String,
  fraction: Float,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        InitialsAvatar(initials = initials, bgColor = AirPropBlue, size = 36.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(name, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
          Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        StatusPill(text = scoreLabel, styleType = "verified")
      }
      Spacer(modifier = Modifier.height(8.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(AirPropCanvas),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(fraction)
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(AirPropNavy),
        )
      }
    }
  }
}
