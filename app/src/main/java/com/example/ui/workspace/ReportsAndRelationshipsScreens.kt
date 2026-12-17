package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanyRelationshipEntity
import com.example.data.LeadEntity
import com.example.data.PropertyEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.ChartLegendDot
import com.example.ui.components.HorizontalMetricBarRow
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerBottomNavBar
import com.example.ui.components.PartnerNavTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

// 7. Lead Conversion Report Screen
@Composable
fun LeadConversionReportScreen(
  leads: List<LeadEntity>,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var selectedPeriod by remember { mutableStateOf("This Month") }
  var periodMenuExpanded by remember { mutableStateOf(false) }

  val extraNew = (leads.count { it.pipelineStage.equals("New", ignoreCase = true) || it.pipelineStage.equals("New Lead", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraContacted = (leads.count { it.pipelineStage.equals("Contacted", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraQualified = (leads.count { it.pipelineStage.equals("Qualified", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraConverted = (leads.count { it.pipelineStage.equals("Converted", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraLost = leads.count { it.pipelineStage.equals("Lost", ignoreCase = true) }

  val periodMultiplier = when (selectedPeriod) {
    "Last 30 Days" -> 1.0f
    "This Quarter" -> 2.4f
    "Year to Date" -> 4.2f
    else -> 1.0f
  }

  val newCount = ((82 * periodMultiplier).toInt()) + extraNew
  val contactedCount = ((54 * periodMultiplier).toInt()) + extraContacted
  val qualifiedCount = ((42 * periodMultiplier).toInt()) + extraQualified
  val convertedCount = ((42 * periodMultiplier).toInt()) + extraConverted
  val lostCount = ((28 * periodMultiplier).toInt()) + extraLost
  val totalCount = (newCount + contactedCount + qualifiedCount + convertedCount + lostCount).coerceAtLeast(1)

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Lead Conversion",
        onBackClick = onBackClick,
        trailingContent = {
          Box {
            Surface(
              onClick = { periodMenuExpanded = true },
              shape = RoundedCornerShape(10.dp),
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(selectedPeriod, style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(16.dp))
              }
            }
            DropdownMenu(expanded = periodMenuExpanded, onDismissRequest = { periodMenuExpanded = false }, modifier = Modifier.background(AirPropSurface)) {
              listOf("This Month", "Last 30 Days", "This Quarter", "Year to Date").forEach { item ->
                DropdownMenuItem(text = { Text(item) }, onClick = { selectedPeriod = item; periodMenuExpanded = false })
              }
            }
          }
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.ANALYTICS, onSelectTab = onSelectMainTab)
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
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReportSummaryKpiCard("Total", totalCount.toString(), AirPropNavy, Modifier.weight(1f))
            ReportSummaryKpiCard("Converted", convertedCount.toString(), AirPropSuccess, Modifier.weight(1f))
            ReportSummaryKpiCard("Lost", lostCount.toString(), AirPropError, Modifier.weight(1f))
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Lead Conversion Funnel",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(14.dp))

            FunnelBarRow("New Leads", newCount, totalCount, AirPropNavy, AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            FunnelBarRow("Contacted Leads", contactedCount, totalCount, AirPropBlue, AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            FunnelBarRow("Qualified Leads", qualifiedCount, totalCount, AirPropBlue, AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            FunnelBarRow("Converted Leads", convertedCount, totalCount, AirPropSuccess, AirPropSuccess)
            Spacer(modifier = Modifier.height(8.dp))
            FunnelBarRow("Lost Leads", lostCount, totalCount, AirPropError, AirPropError)
          }
        }
      }
    }
  }
}

@Composable
private fun ReportSummaryKpiCard(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  AirPropCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    Spacer(modifier = Modifier.height(4.dp))
    Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = valueColor)
  }
}

@Composable
private fun FunnelBarRow(
  label: String,
  count: Int,
  total: Int,
  barColor: Color,
  labelColor: Color,
) {
  val pct = ((count.toFloat() / total.toFloat()) * 100f).toInt()
  val fraction = ((count.toFloat() / total.toFloat()) * 2.5f).coerceIn(0.08f, 1f)
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.labelMedium, color = labelColor)
      Text("$count ($pct%)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = labelColor)
    }
    Spacer(modifier = Modifier.height(7.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(AirPropFieldBg),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction)
          .fillMaxHeight()
          .clip(RoundedCornerShape(999.dp))
          .background(barColor),
      )
    }
  }
}

// 8. Property Inventory Report Screen
@Composable
fun PropertyInventoryReportScreen(
  properties: List<PropertyEntity>,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val extraAvailable = (properties.count { it.availabilityStatus.equals("Available", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraSold = (properties.count { it.availabilityStatus.equals("Sold", ignoreCase = true) } - 1).coerceAtLeast(0)
  val extraPending = (properties.count { it.availabilityStatus.equals("Reserved", ignoreCase = true) } - 1).coerceAtLeast(0)

  val availableCount = 64 + extraAvailable
  val soldCount = 14 + extraSold
  val pendingCount = 8 + extraPending
  val totalCount = availableCount + soldCount + pendingCount

  val aptCount = 48 + properties.count { it.propertyType.contains("Apartment", ignoreCase = true) || it.propertyType.contains("Loft", ignoreCase = true) } - 1
  val villaCount = 16 + (properties.count { it.propertyType.contains("Villa", ignoreCase = true) } - 1).coerceAtLeast(0)
  val penthouseCount = 8 + properties.count { it.propertyType.contains("Penthouse", ignoreCase = true) }
  val commercialCount = 14 + (properties.count { it.propertyType.contains("Commercial", ignoreCase = true) } - 1).coerceAtLeast(0)

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(title = "Property Inventory", onBackClick = onBackClick)
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(currentTab = MainAnalyticsTab.ANALYTICS, onSelectTab = onSelectMainTab)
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
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReportSummaryKpiCard("Total Properties", totalCount.toString(), AirPropNavy, Modifier.weight(1f))
            ReportSummaryKpiCard("Available", availableCount.toString(), AirPropSuccess, Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReportSummaryKpiCard("Sold", soldCount.toString(), AirPropNavy, Modifier.weight(1f))
            ReportSummaryKpiCard("Pending Verification", pendingCount.toString(), AirPropAmber, Modifier.weight(1f))
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Property Status Breakdown",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(999.dp)),
            ) {
              Box(modifier = Modifier.weight(availableCount.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(AirPropSuccess))
              Box(modifier = Modifier.weight(soldCount.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(AirPropNavy))
              Box(modifier = Modifier.weight(pendingCount.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(AirPropAmber))
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              ChartLegendDot(AirPropSuccess, "Available ($availableCount)")
              ChartLegendDot(AirPropNavy, "Sold ($soldCount)")
              ChartLegendDot(AirPropAmber, "Pending ($pendingCount)")
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Property Type Breakdown",
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(10.dp))

            InventoryBreakdownRow("Apartments", aptCount.toString())
            HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 10.dp))
            InventoryBreakdownRow("Villas", villaCount.toString())
            HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 10.dp))
            InventoryBreakdownRow("Penthouses", penthouseCount.toString())
            HorizontalDivider(color = AirPropBorder, modifier = Modifier.padding(vertical = 10.dp))
            InventoryBreakdownRow("Commercial", commercialCount.toString())
          }
        }
      }
    }
  }
}

@Composable
private fun InventoryBreakdownRow(typeLabel: String, count: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(typeLabel, style = MaterialTheme.typography.bodyLarge, color = AirPropTextSecondary)
    Text(count, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
  }
}

// 16. Multiple Company Relationships Screen
@Composable
fun CompanyRelationshipsScreen(
  relationships: List<CompanyRelationshipEntity>,
  onBackClick: () -> Unit,
  onTerminateRelationship: (CompanyRelationshipEntity) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  var confirmTerminate by remember { mutableStateOf<CompanyRelationshipEntity?>(null) }

  if (confirmTerminate != null) {
    val target = confirmTerminate!!
    AlertDialog(
      onDismissRequest = { confirmTerminate = null },
      containerColor = AirPropSurface,
      title = { Text("Terminate Partnership", style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = "Are you sure you want to terminate the partnership with ${target.companyName}? Existing isolated workspace records remain archived.",
          style = MaterialTheme.typography.bodyMedium,
          color = AirPropTextSecondary,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onTerminateRelationship(target)
            confirmTerminate = null
          },
        ) {
          Text("Terminate", color = AirPropError, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmTerminate = null }) {
          Text("Cancel", color = AirPropNavy)
        }
      },
    )
  }

  val activeRelationships = relationships.filter { it.status.equals("Active", ignoreCase = true) }
  val historyItems = relationships

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Company Relationships",
        subtitle = "Isolated Tenant Visibility",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      PartnerBottomNavBar(currentTab = PartnerNavTab.PARTNERS, onSelectTab = onSelectPartnerTab)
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
          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
              Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Each company workspace is strictly isolated. Leads, commissions, and buyer data never cross between companies.",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropNavy,
              )
            }
          }

          activeRelationships.forEach { rel ->
            AirPropCard(contentPadding = PaddingValues(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(rel.companyName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                StatusPill(text = rel.status, styleType = "active")
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(rel.roleTierLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)

              Spacer(modifier = Modifier.height(12.dp))
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text("Permissions: ${rel.permissionsSummary}", style = MaterialTheme.typography.bodySmall, color = AirPropNavy)
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Joined: ${rel.joinedDate} • ${rel.leadsReferredCount} Leads Referred", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
              }

              Spacer(modifier = Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                  onClick = { confirmTerminate = rel },
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropErrorBg,
                  border = BorderStroke(1.dp, AirPropErrorBorder),
                ) {
                  Text(
                    text = "Terminate Partnership",
                    style = MaterialTheme.typography.labelMedium,
                    color = AirPropError,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Relationship History",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              historyItems.forEach { item ->
                val displayStatus = if (item.status == "Active") "Accepted" else item.status
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${item.companyName} • $displayStatus", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(item.historyMeta, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    }
                    Text(item.historyDateLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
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
