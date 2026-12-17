package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

enum class MainAnalyticsTab(val label: String) {
  DASHBOARD("Dashboard"),
  LEADS("Leads"),
  PROPERTIES("Properties"),
  SITE_VISITS("Site Visits"),
  ANALYTICS("Analytics"),
}

enum class PartnerNavTab(val label: String) {
  DASHBOARD("Dashboard"),
  PARTNERS("Partners"),
  BUYERS("Buyers"),
  AGENTS("Agents"),
}

val AirPropAmber = Color(0xFFB45309)
val AirPropAmberBg = Color(0xFFFEF3C7)
val AirPropAmberBorder = Color(0xFFFDE68A)
val AirPropGoldAccent = Color(0xFFB37B16)

@Composable
fun StatusPill(
  text: String,
  styleType: String = text,
  modifier: Modifier = Modifier,
) {
  val (bg, border, fg) = when (styleType.lowercase()) {
    "verified", "accepted", "clear", "active", "selected", "100% complete", "live",
    "qualified", "converted", "completed", "meeting",
    "available", "deal closed", "approved", "paid" ->
      Triple(AirPropSuccessBg, AirPropSuccessBorder, AirPropSuccessText)
    "pending", "review", "invite: pending", "negotiation", "upcoming", "scheduled",
    "reserved", "rescheduled", "pending approval", "documentation", "pending payout", "processing" ->
      Triple(AirPropAmberBg, AirPropAmberBorder, AirPropAmber)
    "site visit", "site visit scheduled", "phone call", "email", "message", "contacted", "interested",
    "rented", "agreement & token" ->
      Triple(Color(0xFFEEF4FC), Color(0xFFBFDBFE), AirPropBlue)
    "requires info", "rejected", "deactivate", "overdue", "lost", "terminated",
    "cancelled", "deal cancelled" ->
      Triple(AirPropErrorBg, AirPropErrorBorder, AirPropError)
    else ->
      Triple(AirPropFieldBg, AirPropBorder, AirPropTextSecondary)
  }

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun InitialsAvatar(
  initials: String,
  bgColor: Color,
  size: Dp = 44.dp,
) {
  val textColor = if (bgColor == Color(0xFFF3E8D2) || bgColor == Color(0xFFFCE8E6)) {
    AirPropNavy
  } else {
    Color.White
  }

  Box(
    modifier = Modifier
      .size(size)
      .clip(CircleShape)
      .background(bgColor),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = textColor,
    )
  }
}

@Composable
fun MainAnalyticsBottomNavBar(
  currentTab: MainAnalyticsTab,
  onSelectTab: (MainAnalyticsTab) -> Unit,
) {
  Surface(
    color = AirPropSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MainAnalyticsTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val icon = when (tab) {
            MainAnalyticsTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
            MainAnalyticsTab.LEADS -> if (selected) Icons.Filled.PersonSearch else Icons.Outlined.PersonSearch
            MainAnalyticsTab.PROPERTIES -> if (selected) Icons.Filled.Apartment else Icons.Outlined.Apartment
            MainAnalyticsTab.SITE_VISITS -> if (selected) Icons.Filled.CalendarToday else Icons.Outlined.CalendarToday
            MainAnalyticsTab.ANALYTICS -> if (selected) Icons.Filled.Assessment else Icons.Outlined.Assessment
          }
          val tint = if (selected) AirPropNavy else AirPropTextSecondary

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTab(tab) }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp)
              .testTag("main_nav_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
              ),
              color = tint,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PartnerBottomNavBar(
  currentTab: PartnerNavTab,
  onSelectTab: (PartnerNavTab) -> Unit,
) {
  Surface(
    color = AirPropSurface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PartnerNavTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val icon = when (tab) {
            PartnerNavTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
            PartnerNavTab.PARTNERS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
            PartnerNavTab.BUYERS -> if (selected) Icons.Filled.PersonSearch else Icons.Outlined.PersonSearch
            PartnerNavTab.AGENTS -> if (selected) Icons.Filled.Public else Icons.Outlined.Public
          }
          val tint = if (selected) AirPropNavy else AirPropTextSecondary

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelectTab(tab) }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp)
              .testTag("partner_nav_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
              ),
              color = tint,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PartnerSubPageTopBar(
  title: String,
  subtitle: String? = null,
  onBackClick: () -> Unit,
  trailingContent: (@Composable () -> Unit)? = null,
) {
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
          modifier = Modifier.size(44.dp).testTag("partner_top_back_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = AirPropNavy,
              modifier = Modifier.size(19.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AirPropNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!subtitle.isNullOrBlank()) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (trailingContent != null) {
          Spacer(modifier = Modifier.width(8.dp))
          trailingContent()
        }
      }
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
    }
  }
}

@Composable
fun ChartLegendDot(
  color: Color,
  label: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = AirPropNavy,
    )
  }
}

@Composable
fun HorizontalMetricBarRow(
  label: String,
  countText: String,
  percentText: String,
  fraction: Float,
  barColor: Color,
) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = AirPropNavy,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = countText,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = percentText,
          style = MaterialTheme.typography.bodySmall,
          color = AirPropTextSecondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(AirPropCanvas),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(999.dp))
          .background(barColor),
      )
    }
  }
}

data class MonthlyLeadPoint(
  val month: String,
  val totalLeads: Int,
  val activeLeads: Int,
  val convertedLeads: Int,
)

@Composable
fun MonthlyLeadGenerationCard(
  selectedMonthIndex: Int,
  onSelectMonth: (Int) -> Unit,
  points: List<MonthlyLeadPoint>,
) {
  val selectedPoint = points.getOrElse(selectedMonthIndex) { points.last() }
  val totalSum = points.sumOf { it.totalLeads }
  val activeSum = points.sumOf { it.activeLeads }
  val convSum = points.sumOf { it.convertedLeads }

  AirPropCard(contentPadding = PaddingValues(16.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Monthly Lead Generation",
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "New, active & converted leads over last 6 months",
          style = MaterialTheme.typography.bodySmall,
          color = AirPropTextSecondary,
        )
      }
      StatusPill(text = "$totalSum total", styleType = "verified")
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      ChartLegendDot(AirPropBlue, "Total Leads ($totalSum)")
      ChartLegendDot(AirPropNavy, "Active ($activeSum)")
    }
    Spacer(modifier = Modifier.height(6.dp))
    ChartLegendDot(AirPropSuccess, "Converted ($convSum)")

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Tap a month for details",
        style = MaterialTheme.typography.bodySmall,
        color = AirPropTextSecondary,
      )
      Text(
        text = "${selectedPoint.month}: ${selectedPoint.totalLeads} leads • ${selectedPoint.activeLeads} active • ${selectedPoint.convertedLeads} conv",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = AirPropNavy,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    val maxVal = (points.maxOfOrNull { it.totalLeads } ?: 30).coerceAtLeast(30).toFloat()

    Row(
      modifier = Modifier.fillMaxWidth().height(124.dp),
      verticalAlignment = Alignment.Bottom,
    ) {
      Column(
        modifier = Modifier.height(100.dp).padding(end = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("30", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
        Text("15", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
        Text("0", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary)
      }

      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        points.forEachIndexed { idx, pt ->
          val isSelected = idx == selectedMonthIndex
          Surface(
            onClick = { onSelectMonth(idx) },
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) AirPropFieldBg else Color.Transparent,
            border = if (isSelected) BorderStroke(1.5.dp, AirPropBlue) else null,
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 6.dp, horizontal = 3.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = pt.totalLeads.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSelected) AirPropNavy else AirPropTextSecondary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.height(74.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                Box(
                  modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight((pt.totalLeads / maxVal).coerceIn(0.1f, 1f))
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(AirPropBlue),
                )
                Box(
                  modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight((pt.activeLeads / maxVal).coerceIn(0.08f, 1f))
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(AirPropNavy),
                )
                Box(
                  modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight((pt.convertedLeads / maxVal).coerceIn(0.06f, 1f))
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(AirPropSuccess),
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              Text(
                text = pt.month,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSelected) AirPropNavy else AirPropTextSecondary,
              )
            }
          }
        }
      }
    }
  }
}
