package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanyProfileEntity
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.data.SiteVisitEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

@Composable
fun DashboardScreen(
  profile: CompanyProfileEntity?,
  leads: List<LeadEntity>,
  properties: List<PropertyEntity>,
  siteVisits: List<SiteVisitEntity>,
  onNavigateToAddLead: () -> Unit,
  onNavigateToAddProperty: () -> Unit,
  onNavigateToScheduleVisit: () -> Unit,
  onNavigateToCompanyProfile: () -> Unit,
  onNavigateToChannelPartners: () -> Unit,
  onNavigateToAgentDiscovery: () -> Unit,
  onNavigateToInvitations: () -> Unit,
  onNavigateToAnalytics: () -> Unit,
  onNavigateToCompanySetup: () -> Unit,
  onSignOut: () -> Unit,
  onSelectTab: (MainAnalyticsTab) -> Unit,
  onNavigateToLeadsList: () -> Unit = onNavigateToAddLead,
  onNavigateToLeadDetails: (Int) -> Unit = { onNavigateToAddLead() },
  onNavigateToBuyers: () -> Unit = onNavigateToChannelPartners,
  onNavigateToSellers: () -> Unit = onNavigateToAgentDiscovery,
  onNavigateToLeadConversion: () -> Unit = onNavigateToAnalytics,
  onNavigateToPropertyInventory: () -> Unit = onNavigateToAnalytics,
  onNavigateToCompanyRelationships: () -> Unit = onNavigateToChannelPartners,
  onNavigateToPropertiesList: () -> Unit = onNavigateToAddProperty,
  onNavigateToPropertyDetails: (Int) -> Unit = { onNavigateToAddProperty() },
  onNavigateToSiteVisitsList: () -> Unit = onNavigateToScheduleVisit,
  onNavigateToSiteVisitDetails: (Int) -> Unit = { onNavigateToScheduleVisit() },
  onNavigateToTransactions: () -> Unit = onNavigateToAnalytics,
  onNavigateToBuyerMatching: () -> Unit = onNavigateToPropertiesList,
  unreadNotificationCount: Int = 4,
  onNavigateToNotifications: () -> Unit = onNavigateToInvitations,
  onNavigateToCommissionApproval: () -> Unit = onNavigateToTransactions,
  onNavigateToCommissionPayout: () -> Unit = onNavigateToTransactions,
  onNavigateToNotificationPreferences: () -> Unit = onNavigateToNotifications,
) {
  val today = rememberCurrentDate()
  var dateRange by remember { mutableStateOf("This Month") }
  var dateMenuExpanded by remember { mutableStateOf(false) }
  var viewState by remember { mutableStateOf(ViewDisplayState.DATA) }
  var selectedMonthIndex by remember { mutableIntStateOf(5) }
  var visitFilter by remember { mutableStateOf("All") }
  var visitsEmptyPreview by remember { mutableStateOf(false) }
  var activitiesEmptyPreview by remember { mutableStateOf(false) }
  var avatarMenuExpanded by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      Surface(color = AirPropSurface, modifier = Modifier.fillMaxWidth()) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .weight(1f)
                .clickable(onClick = onNavigateToCompanyProfile),
            ) {
              AirPropLogoBox(size = 34.dp, cornerRadius = 9.dp)
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text("AirProp", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                Text(
                  text = profile?.companyName ?: "Harborview Realty",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
              }
            }

            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onNavigateToNotifications)
                .testTag("dashboard_notifications_button"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(shape = CircleShape, color = AirPropSurface, border = BorderStroke(1.dp, AirPropBorder), modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Outlined.NotificationsNone, contentDescription = "Notifications", tint = AirPropNavy, modifier = Modifier.size(18.dp))
                }
              }
              if (unreadNotificationCount > 0) {
                Box(
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(AirPropRequiredRed),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(unreadNotificationCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.width(6.dp))
            Box {
              Surface(
                onClick = { avatarMenuExpanded = true },
                shape = CircleShape,
                color = AirPropNavy,
                border = BorderStroke(1.5.dp, AirPropBorder),
                modifier = Modifier.size(38.dp).testTag("dashboard_avatar_menu_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text("AM", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
              }

              DropdownMenu(
                expanded = avatarMenuExpanded,
                onDismissRequest = { avatarMenuExpanded = false },
                modifier = Modifier.background(AirPropSurface),
              ) {
                DropdownMenuItem(text = { Text("Company Profile") }, onClick = { avatarMenuExpanded = false; onNavigateToCompanyProfile() })
                DropdownMenuItem(text = { Text("Leads Directory") }, onClick = { avatarMenuExpanded = false; onNavigateToLeadsList() })
                DropdownMenuItem(text = { Text("Properties Directory") }, onClick = { avatarMenuExpanded = false; onNavigateToPropertiesList() })
                DropdownMenuItem(text = { Text("Buyer Matching") }, onClick = { avatarMenuExpanded = false; onNavigateToBuyerMatching() })
                DropdownMenuItem(text = { Text("Site Visits") }, onClick = { avatarMenuExpanded = false; onNavigateToSiteVisitsList() })
                DropdownMenuItem(text = { Text("Transactions") }, onClick = { avatarMenuExpanded = false; onNavigateToTransactions() })
                DropdownMenuItem(text = { Text("Commission Approval") }, onClick = { avatarMenuExpanded = false; onNavigateToCommissionApproval() })
                DropdownMenuItem(text = { Text("Commission Payout") }, onClick = { avatarMenuExpanded = false; onNavigateToCommissionPayout() })
                DropdownMenuItem(text = { Text("Notifications") }, onClick = { avatarMenuExpanded = false; onNavigateToNotifications() })
                DropdownMenuItem(text = { Text("Notification Preferences") }, onClick = { avatarMenuExpanded = false; onNavigateToNotificationPreferences() })
                DropdownMenuItem(text = { Text("Buyers") }, onClick = { avatarMenuExpanded = false; onNavigateToBuyers() })
                DropdownMenuItem(text = { Text("Sellers") }, onClick = { avatarMenuExpanded = false; onNavigateToSellers() })
                DropdownMenuItem(text = { Text("Channel Partners") }, onClick = { avatarMenuExpanded = false; onNavigateToChannelPartners() })
                DropdownMenuItem(text = { Text("Agent Discovery") }, onClick = { avatarMenuExpanded = false; onNavigateToAgentDiscovery() })
                DropdownMenuItem(text = { Text("Company Relationships") }, onClick = { avatarMenuExpanded = false; onNavigateToCompanyRelationships() })
                DropdownMenuItem(text = { Text("Invitations") }, onClick = { avatarMenuExpanded = false; onNavigateToInvitations() })
                DropdownMenuItem(text = { Text("Business Analytics") }, onClick = { avatarMenuExpanded = false; onNavigateToAnalytics() })
                DropdownMenuItem(text = { Text("Lead Conversion Report") }, onClick = { avatarMenuExpanded = false; onNavigateToLeadConversion() })
                DropdownMenuItem(text = { Text("Property Inventory Report") }, onClick = { avatarMenuExpanded = false; onNavigateToPropertyInventory() })
                DropdownMenuItem(text = { Text("Company Workspace Setup") }, onClick = { avatarMenuExpanded = false; onNavigateToCompanySetup() })
                HorizontalDivider(color = AirPropBorder)
                DropdownMenuItem(text = { Text("Sign Out") }, onClick = { avatarMenuExpanded = false; onSignOut() })
              }
            }
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.DASHBOARD,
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
          // Greeting Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              val firstName = (profile?.adminName ?: "Arjun Mehta").substringBefore(" ")
              Text("Good Morning, $firstName!", style = MaterialTheme.typography.headlineMedium, color = AirPropNavy)
              Spacer(modifier = Modifier.height(2.dp))
              Text("${AirPropDateTime.formatTodayWithWeekday()} • Workspace Overview", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = AirPropSuccessBg,
              border = BorderStroke(1.dp, AirPropSuccessBorder),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(AirPropSuccessText))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Live", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropSuccessText)
              }
            }
          }

          // Date Range Selector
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

          // Quick Actions
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Quick Actions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Tap to start", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropPrimaryButton(
                text = "Add Lead",
                onClick = onNavigateToAddLead,
                leadingContent = { Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
                testTag = "dashboard_add_lead_button",
              )
              AirPropSecondaryButton(
                text = "Add Property",
                onClick = onNavigateToAddProperty,
                modifier = Modifier.weight(1f),
                testTag = "dashboard_add_property_button",
              )
            }
            AirPropSecondaryButton(
              text = "Schedule Site Visit",
              onClick = onNavigateToScheduleVisit,
              modifier = Modifier.fillMaxWidth(),
              testTag = "dashboard_schedule_visit_button",
            )
          }

          // Dashboard View State Card
          ViewStateToggleCard(
            title = "Dashboard View State",
            selectedState = viewState,
            onSelectState = { viewState = it },
          )

          if (viewState != ViewDisplayState.DATA) {
            ViewStatePlaceholderCard(state = viewState, onRetry = { viewState = ViewDisplayState.DATA })
          } else {
            val rangeLeads = leads.filter { AirPropDateTime.isWithinDateRange(it.createdAt, dateRange, today) }
            val rangeProperties = properties.filter { AirPropDateTime.isWithinDateRange(it.createdAt, dateRange, today) }
            val rangeVisits = siteVisits.filter { visit ->
              AirPropDateTime.parseDate(visit.visitDate)?.let { AirPropDateTime.isWithinDateRange(it, dateRange, today) } == true
            }

            BusinessOverviewGridSection(
              periodLabel = dateRange,
              totalLeads = rangeLeads.size,
              activeLeads = rangeLeads.count { it.pipelineStage !in listOf("Converted", "Lost") },
              totalProperties = rangeProperties.size,
              activeProperties = rangeProperties.count { it.availabilityStatus.equals("Available", ignoreCase = true) },
              scheduledVisits = rangeVisits.count { it.status.equals("Scheduled", ignoreCase = true) || it.status.equals("Rescheduled", ignoreCase = true) },
              completedVisits = rangeVisits.count { it.status.equals("Completed", ignoreCase = true) },
              onNavigatePartners = onNavigateToBuyers,
              onNavigateAgents = onNavigateToSellers,
              onNavigateAnalytics = onNavigateToAnalytics,
              onNavigateTransactions = onNavigateToTransactions,
            )

            AnalyticsChartsBundle(
              selectedMonthIndex = selectedMonthIndex,
              onSelectMonth = { selectedMonthIndex = it },
              onOpenLeadConversionReport = onNavigateToLeadConversion,
              onOpenPropertyInventoryReport = onNavigateToPropertyInventory,
              onOpenTransactions = onNavigateToTransactions,
            )

            // Upcoming Site Visits
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Upcoming Site Visits", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Text("Scheduled, completed & cancelled property tours", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }

              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  onClick = { visitsEmptyPreview = !visitsEmptyPreview },
                  shape = RoundedCornerShape(8.dp),
                  color = if (visitsEmptyPreview) AirPropNavy else AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = "Empty state",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (visitsEmptyPreview) Color.White else AirPropTextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
                Text(
                  text = "View All",
                  style = MaterialTheme.typography.labelMedium,
                  color = AirPropBlue,
                  modifier = Modifier.clickable(onClick = onNavigateToSiteVisitsList),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("All", "Scheduled", "Completed", "Cancelled").forEach { filter ->
                  val count = when (filter) {
                    "All" -> siteVisits.size
                    else -> siteVisits.count { it.status.equals(filter, ignoreCase = true) }
                  }
                  val active = visitFilter == filter
                  Surface(
                    onClick = { visitFilter = filter },
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) AirPropNavy else AirPropSurface,
                    border = if (active) null else BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Text(
                      text = "$filter ($count)",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (active) Color.White else AirPropTextSecondary,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                  }
                }
              }

              if (visitsEmptyPreview) {
                ViewStatePlaceholderCard(state = ViewDisplayState.EMPTY, onRetry = { visitsEmptyPreview = false })
              } else {
                val filteredVisits = if (visitFilter == "All") siteVisits else siteVisits.filter { it.status.equals(visitFilter, ignoreCase = true) }
                filteredVisits.take(4).forEach { visit ->
                  AirPropCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        val initials = visit.leadName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
                        InitialsAvatar(initials = initials, bgColor = AirPropBlueTint.copy(alpha = 1f), size = 40.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                          Text(visit.leadName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                          Text(visit.propertyTitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                        }
                      }
                      StatusPill(
                        text = "• ${visit.status}",
                        styleType = if (visit.status == "Completed") "verified" else "pending",
                      )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text("${AirPropDateTime.formatDateOrOriginal(visit.visitDate)} • ${visit.visitTime}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                      Text(visit.assignedAgent, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                      Surface(
                        onClick = { onNavigateToSiteVisitDetails(visit.id) },
                        shape = RoundedCornerShape(8.dp),
                        color = AirPropSurface,
                        border = BorderStroke(1.dp, AirPropBorder),
                      ) {
                        Text(
                          text = "View Details",
                          style = MaterialTheme.typography.labelMedium,
                          color = AirPropNavy,
                          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            // Recent Activities
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Recent Activities", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Latest leads, listings, visits & deal conversions", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  onClick = { activitiesEmptyPreview = !activitiesEmptyPreview },
                  shape = RoundedCornerShape(8.dp),
                  color = if (activitiesEmptyPreview) AirPropNavy else AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = "Empty state",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activitiesEmptyPreview) Color.White else AirPropTextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
                Text("View All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable(onClick = onNavigateToAnalytics))
              }

              if (activitiesEmptyPreview) {
                ViewStatePlaceholderCard(state = ViewDisplayState.EMPTY, onRetry = { activitiesEmptyPreview = false })
              } else {
                ActivityRowCard("RK", Color(0xFFDBEAFE), "New Lead Added", "${AirPropDateTime.formatDate(today.minusDays(1))} • 10:48 AM", "Added Marcus Vance for 480 Pine St Penthouse", "By Rahul Kumar")
                ActivityRowCard("ER", Color(0xFFD1FAE5), "Property Added", "${AirPropDateTime.formatDate(today.minusDays(1))} • 10:15 AM", "Published Oakridge Villas Unit 4B (\$1.25M)", "By Elena Rostova")
                ActivityRowCard("SL", Color(0xFFFEF3C7), "Site Visit Scheduled", "${AirPropDateTime.formatDate(today.minusDays(1))} • 9:30 AM", "Booked viewing with Sophia Chen for The Meridian Loft 12A", "By Sara Lin")
              }
            }

            // Recent Leads
            AirPropCard(contentPadding = PaddingValues(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Recent Leads", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Text("Latest buyer & seller inquiries", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Text("View All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable(onClick = onNavigateToLeadsList))
              }
              Spacer(modifier = Modifier.height(10.dp))
              leads.take(3).forEachIndexed { idx, lead ->
                if (idx > 0) HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 8.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToLeadDetails(lead.id) }
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  val initials = lead.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
                  InitialsAvatar(initials = initials, bgColor = AirPropCanvas, size = 38.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(lead.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                    Text("${lead.leadSource} • ${lead.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }
                  StatusPill(
                    text = lead.pipelineStage,
                    styleType = when (lead.pipelineStage.lowercase()) {
                      "converted" -> "verified"
                      "qualified" -> "pending"
                      else -> "default"
                    },
                  )
                }
              }
            }

            // Recent Properties
            AirPropCard(contentPadding = PaddingValues(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Recent Properties", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
                  Text("Newly listed & updated inventory", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                Text("View All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable(onClick = onNavigateToPropertiesList))
              }
              Spacer(modifier = Modifier.height(10.dp))
              properties.take(3).forEachIndexed { idx, prop ->
                if (idx > 0) HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 8.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToPropertyDetails(prop.id) }
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(prop.title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                    Text("${prop.neighborhood} • ${prop.priceDisplay}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }
                  StatusPill(
                    text = prop.availabilityStatus,
                    styleType = when (prop.availabilityStatus.lowercase()) {
                      "available" -> "verified"
                      "reserved" -> "pending"
                      else -> "default"
                    },
                  )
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

@Composable
private fun ActivityRowCard(
  initials: String,
  avatarBg: Color,
  badge: String,
  timeLabel: String,
  description: String,
  author: String,
) {
  AirPropCard(contentPadding = PaddingValues(14.dp)) {
    Row(verticalAlignment = Alignment.Top) {
      InitialsAvatar(initials = initials, bgColor = avatarBg, size = 38.dp)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(shape = RoundedCornerShape(999.dp), color = AirPropBlueTint) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = AirPropBlue,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(description, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = AirPropNavy)
        Spacer(modifier = Modifier.height(3.dp))
        Text(author, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
    }
  }
}
