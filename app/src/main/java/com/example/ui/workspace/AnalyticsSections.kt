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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AirPropAmberBg
import com.example.ui.components.AirPropAmberBorder
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropGoldAccent
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.ChartLegendDot
import com.example.ui.components.HorizontalMetricBarRow
import com.example.ui.components.MonthlyLeadGenerationCard
import com.example.ui.components.MonthlyLeadPoint
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

enum class ViewDisplayState(val label: String) {
  DATA("Data"),
  LOADING("Loading"),
  EMPTY("Empty"),
  ERROR("Error"),
}

@Composable
fun ViewStateToggleCard(
  title: String,
  selectedState: ViewDisplayState,
  onSelectState: (ViewDisplayState) -> Unit,
) {
  AirPropCard(contentPadding = PaddingValues(14.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = AirPropTextSecondary,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ViewDisplayState.entries.forEach { state ->
        val active = state == selectedState
        Surface(
          onClick = { onSelectState(state) },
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
  }
}

@Composable
fun ViewStatePlaceholderCard(
  state: ViewDisplayState,
  onRetry: () -> Unit,
) {
  AirPropCard(contentPadding = PaddingValues(28.dp)) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      when (state) {
        ViewDisplayState.LOADING -> {
          CircularProgressIndicator(color = AirPropBlue, modifier = Modifier.size(32.dp))
          Spacer(modifier = Modifier.height(12.dp))
          Text("Loading workspace metrics…", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
          Text("Syncing leads, inventory, and deal pipelines.", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        ViewDisplayState.EMPTY -> {
          Icon(Icons.Outlined.Inbox, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(34.dp))
          Spacer(modifier = Modifier.height(10.dp))
          Text("No records for selected filters", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Adjust your date range or filters to view matching metrics.",
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            textAlign = TextAlign.Center,
          )
        }
        ViewDisplayState.ERROR -> {
          Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(34.dp))
          Spacer(modifier = Modifier.height(10.dp))
          Text("Unable to load analytics", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "A temporary error occurred while refreshing metrics.",
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(14.dp))
          AirPropPrimaryButton(text = "Retry", onClick = onRetry)
        }
        ViewDisplayState.DATA -> Unit
      }
    }
  }
}

@Composable
fun BusinessOverviewGridSection(
  periodLabel: String,
  totalLeads: Int,
  activeLeads: Int,
  totalProperties: Int,
  activeProperties: Int,
  scheduledVisits: Int,
  completedVisits: Int,
  onNavigatePartners: () -> Unit = {},
  onNavigateAgents: () -> Unit = {},
  onNavigateAnalytics: () -> Unit = {},
  onNavigateTransactions: () -> Unit = onNavigateAnalytics,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Business Overview", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
      Text(periodLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      KpiTile(Icons.Outlined.PersonSearch, "+14%", true, totalLeads.toString(), "Total Leads", Modifier.weight(1f))
      KpiTile(Icons.Outlined.Bolt, "58%", false, activeLeads.toString(), "Active Leads", Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      KpiTile(Icons.Outlined.Apartment, "+6%", true, totalProperties.toString(), "Total Properties", Modifier.weight(1f))
      KpiTile(Icons.Outlined.HomeWork, "Available", true, activeProperties.toString(), "Active Properties", Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      KpiTile(Icons.Outlined.CalendarToday, "Upcoming", false, scheduledVisits.toString(), "Scheduled Site Visits", Modifier.weight(1f), isBlueBadge = true)
      KpiTile(Icons.Outlined.CheckCircle, "78%", true, completedVisits.toString(), "Completed Site Visits", Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      KpiTile(Icons.Outlined.PersonOutline, "Verified", true, "64", "Total Buyers", Modifier.weight(1f), onClick = onNavigatePartners)
      KpiTile(Icons.Outlined.Domain, "Owners", false, "28", "Total Sellers", Modifier.weight(1f), onClick = onNavigateAgents)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      KpiTile(Icons.Outlined.Handshake, "+12%", true, "12", "Total Transactions", Modifier.weight(1f), onClick = onNavigateTransactions)
      KpiTile(
        icon = Icons.Outlined.Payments,
        badge = "+18%",
        isGreenBadge = true,
        value = "₹48,00,000",
        label = "Revenue / Commission",
        subtitle = "Comm: ₹4,80,000",
        modifier = Modifier.weight(1f),
        onClick = onNavigateTransactions,
      )
    }
  }
}

@Composable
private fun KpiTile(
  icon: ImageVector,
  badge: String,
  isGreenBadge: Boolean,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  isBlueBadge: Boolean = false,
  onClick: () -> Unit = {},
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = AirPropCanvas, modifier = Modifier.size(30.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
          }
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = when {
            isGreenBadge -> AirPropSuccessBg
            isBlueBadge -> AirPropBlueTint
            else -> AirPropCanvas
          },
          border = BorderStroke(
            1.dp,
            when {
              isGreenBadge -> AirPropSuccessBorder
              else -> AirPropBorder
            },
          ),
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = when {
              isGreenBadge -> AirPropSuccessText
              isBlueBadge -> AirPropBlue
              else -> AirPropTextSecondary
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium.copy(
          fontSize = if (value.length > 6) 20.sp else 24.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = AirPropNavy,
        maxLines = 1,
      )
      if (subtitle != null) {
        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(text = label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1)
    }
  }
}

@Composable
fun AnalyticsChartsBundle(
  selectedMonthIndex: Int,
  onSelectMonth: (Int) -> Unit,
  onOpenLeadConversionReport: () -> Unit = {},
  onOpenPropertyInventoryReport: () -> Unit = {},
  onOpenTransactions: () -> Unit = {},
) {
  val today = rememberCurrentDate()
  val monthValues = listOf(16 to 10, 19 to 12, 21 to 13, 20 to 11, 24 to 12, 28 to 16)
  val monthlyPoints = monthValues.mapIndexed { index, (leads, conversions) ->
    val month = today.minusMonths((monthValues.lastIndex - index).toLong())
    MonthlyLeadPoint(AirPropDateTime.formatShortMonth(month), leads, conversions, index + 2)
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    MonthlyLeadGenerationCard(
      selectedMonthIndex = selectedMonthIndex,
      onSelectMonth = onSelectMonth,
      points = monthlyPoints,
    )

    // Lead Status Distribution
    AirPropCard(
      contentPadding = PaddingValues(16.dp),
      modifier = Modifier.clickable(onClick = onOpenLeadConversionReport),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Lead Status Distribution", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
          Text("128 leads across New, Contacted, Qualified, Converted & Lost", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        Surface(shape = RoundedCornerShape(999.dp), color = AirPropCanvas, border = BorderStroke(1.dp, AirPropBorder)) {
          Text("74 Active Leads", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartLegendDot(AirPropBlue, "New")
        ChartLegendDot(AirPropNavy, "Contacted")
        ChartLegendDot(AirPropGoldAccent, "Qualified")
        ChartLegendDot(AirPropSuccess, "Converted")
      }
      Spacer(modifier = Modifier.height(4.dp))
      ChartLegendDot(AirPropError, "Lost")
      Spacer(modifier = Modifier.height(10.dp))

      HorizontalMetricBarRow("New", "40", "(31%)", 0.31f, AirPropBlue)
      HorizontalMetricBarRow("Contacted", "34", "(27%)", 0.27f, AirPropNavy)
      HorizontalMetricBarRow("Qualified", "22", "(17%)", 0.17f, AirPropGoldAccent)
      HorizontalMetricBarRow("Converted", "20", "(16%)", 0.16f, AirPropSuccess)
      HorizontalMetricBarRow("Lost", "12", "(9%)", 0.09f, AirPropError)
    }

    // Property Inventory Overview
    AirPropCard(
      contentPadding = PaddingValues(16.dp),
      modifier = Modifier.clickable(onClick = onOpenPropertyInventoryReport),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Property Inventory Overview", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
          Text("Portfolio breakdown across Available, Reserved, Sold & Rented units", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        Surface(shape = RoundedCornerShape(999.dp), color = AirPropCanvas, border = BorderStroke(1.dp, AirPropBorder)) {
          Text("86 total", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)),
      ) {
        Box(modifier = Modifier.weight(0.56f).fillMaxHeight().background(AirPropBlue))
        Box(modifier = Modifier.weight(0.07f).fillMaxHeight().background(AirPropGoldAccent))
        Box(modifier = Modifier.weight(0.26f).fillMaxHeight().background(AirPropSuccess))
        Box(modifier = Modifier.weight(0.12f).fillMaxHeight().background(AirPropNavy))
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartLegendDot(AirPropBlue, "Available 48 (56%)")
        ChartLegendDot(AirPropGoldAccent, "Reserved 6 (7%)")
      }
      Spacer(modifier = Modifier.height(4.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartLegendDot(AirPropSuccess, "Sold 22 (26%)")
        ChartLegendDot(AirPropNavy, "Rented 10 (12%)")
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        InventoryMiniTile("Available", "48", Icons.Outlined.HomeWork, AirPropBlueTint, AirPropBlue, Modifier.weight(1f))
        InventoryMiniTile("Reserved", "6", Icons.Outlined.BookmarkBorder, AirPropAmberBg, AirPropGoldAccent, Modifier.weight(1f))
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        InventoryMiniTile("Sold", "22", Icons.Outlined.LocalOffer, AirPropSuccessBg, AirPropSuccess, Modifier.weight(1f))
        InventoryMiniTile("Rented", "10", Icons.Outlined.Key, AirPropCanvas, AirPropNavy, Modifier.weight(1f))
      }
    }

    // Site Visit Performance
    AirPropCard(contentPadding = PaddingValues(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Site Visit Performance", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
          Text("38 total site visits across Scheduled, Completed, Rescheduled & Cancelled", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        StatusPill(text = "78% completion", styleType = "verified")
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartLegendDot(AirPropBlue, "Scheduled")
        ChartLegendDot(AirPropSuccess, "Completed")
        ChartLegendDot(AirPropGoldAccent, "Rescheduled")
      }
      Spacer(modifier = Modifier.height(4.dp))
      ChartLegendDot(AirPropError, "Cancelled")
      Spacer(modifier = Modifier.height(10.dp))

      HorizontalMetricBarRow("Scheduled", "18", "(47%)", 0.47f, AirPropBlue)
      HorizontalMetricBarRow("Completed", "14", "(37%)", 0.37f, AirPropSuccess)
      HorizontalMetricBarRow("Rescheduled", "4", "(11%)", 0.11f, AirPropGoldAccent)
      HorizontalMetricBarRow("Cancelled", "2", "(5%)", 0.05f, AirPropError)
    }

    // Transaction Performance
    AirPropCard(
      contentPadding = PaddingValues(16.dp),
      modifier = Modifier.clickable(onClick = onOpenTransactions),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Transaction Performance", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = AirPropNavy)
          Text("Deal stage progression & closed volume in ₹", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        }
        Surface(shape = RoundedCornerShape(999.dp), color = AirPropCanvas, border = BorderStroke(1.dp, AirPropBorder)) {
          Text("₹48,00,000", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ChartLegendDot(AirPropBlue, "Initial Discussion")
        ChartLegendDot(AirPropGoldAccent, "Negotiation")
        ChartLegendDot(AirPropNavy, "Agreement")
      }
      Spacer(modifier = Modifier.height(4.dp))
      ChartLegendDot(AirPropSuccess, "Closed")
      Spacer(modifier = Modifier.height(10.dp))

      HorizontalMetricBarRow("Initial Discussion", "16", "(36%)", 0.36f, AirPropBlue)
      HorizontalMetricBarRow("Negotiation", "10", "(22%)", 0.22f, AirPropGoldAccent)
      HorizontalMetricBarRow("Agreement", "7", "(16%)", 0.16f, AirPropNavy)
      HorizontalMetricBarRow("Closed Deals", "12", "(27%)", 0.27f, AirPropSuccess)
    }
  }
}

@Composable
private fun InventoryMiniTile(
  label: String,
  value: String,
  icon: ImageVector,
  iconBg: Color,
  iconTint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), color = AirPropNavy)
      }
      Surface(shape = RoundedCornerShape(999.dp), color = iconBg, modifier = Modifier.size(32.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}
