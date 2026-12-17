package com.example.ui.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NotificationEntity
import com.example.data.NotificationPreferencesState
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueBorder
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextSecondary

// Screen 19: Notification Centre
@Composable
fun NotificationCentreScreen(
  notifications: List<NotificationEntity>,
  onBackClick: () -> Unit,
  onOpenPreferences: () -> Unit,
  onOpenDetails: (NotificationEntity) -> Unit,
  onMarkRead: (NotificationEntity) -> Unit,
  onMarkAllRead: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var selectedCategory by remember { mutableStateOf("All Categories") }
  var categoryMenuExpanded by remember { mutableStateOf(false) }

  val categories = remember {
    listOf(
      "All Categories",
      "Lead Assignment",
      "Commission Approval",
      "Site Visit Reminder",
      "Follow-up Reminder",
      "Transaction Update",
      "Invitation",
    )
  }

  val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
  val filtered = remember(notifications, selectedCategory) {
    if (selectedCategory == "All Categories") notifications
    else notifications.filter { it.category.equals(selectedCategory, ignoreCase = true) }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Notifications",
        onBackClick = onBackClick,
        trailingContent = {
          Surface(
            onClick = onOpenPreferences,
            shape = CircleShape,
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
            modifier = Modifier.size(40.dp).testTag("notification_preferences_btn"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "Notification Preferences",
                tint = AirPropNavy,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.DASHBOARD,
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
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "$unreadCount Unread Notifications",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AirPropNavy,
              )
              Text(
                text = "Mark All as Read",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AirPropBlue,
                modifier = Modifier
                  .clickable(enabled = unreadCount > 0, onClick = onMarkAllRead)
                  .testTag("mark_all_read_btn"),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.weight(1f)) {
                Surface(
                  onClick = { categoryMenuExpanded = true },
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth().height(42.dp).testTag("notif_category_dropdown"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = selectedCategory,
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                      color = AirPropNavy,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                      imageVector = Icons.Outlined.KeyboardArrowDown,
                      contentDescription = "Select category",
                      tint = AirPropTextSecondary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                DropdownMenu(
                  expanded = categoryMenuExpanded,
                  onDismissRequest = { categoryMenuExpanded = false },
                  modifier = Modifier.background(AirPropSurface),
                ) {
                  categories.forEach { cat ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = cat,
                          color = if (cat == selectedCategory) AirPropBlue else AirPropNavy,
                          fontWeight = if (cat == selectedCategory) FontWeight.SemiBold else FontWeight.Normal,
                        )
                      },
                      onClick = {
                        selectedCategory = cat
                        categoryMenuExpanded = false
                      },
                    )
                  }
                }
              }

              Surface(
                onClick = { selectedCategory = "All Categories" },
                shape = RoundedCornerShape(10.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.size(42.dp).testTag("notif_refresh_btn"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh notifications",
                    tint = AirPropNavy,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          if (filtered.isEmpty()) {
            AirPropCard(contentPadding = PaddingValues(20.dp)) {
              Text(
                text = "No notifications in this category.",
                style = MaterialTheme.typography.bodyMedium,
                color = AirPropTextSecondary,
              )
            }
          } else {
            filtered.forEach { item ->
              NotificationRowCard(
                notification = item,
                onClick = { onOpenDetails(item) },
                onMarkRead = { onMarkRead(item) },
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun NotificationRowCard(
  notification: NotificationEntity,
  onClick: () -> Unit,
  onMarkRead: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropBorder),
    shadowElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("notification_card_${notification.id}"),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      if (!notification.isRead) {
        Box(
          modifier = Modifier
            .width(4.dp)
            .fillMaxHeight()
            .background(AirPropBlue),
        )
      }
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 14.dp, vertical = 14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            if (!notification.isRead) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(AirPropBlue),
              )
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
              text = notification.category,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (!notification.isRead) FontWeight.SemiBold else FontWeight.Medium,
              ),
              color = if (!notification.isRead) AirPropBlue else AirPropTextSecondary,
            )
          }

          if (!notification.isRead) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = AirPropBlueTint,
              border = BorderStroke(1.dp, AirPropBlueBorder),
            ) {
              Text(
                text = "Unread",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AirPropBlue,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
          } else {
            Text(
              text = "Read",
              style = MaterialTheme.typography.labelSmall,
              color = AirPropTextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = notification.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = notification.summary,
          style = MaterialTheme.typography.bodySmall,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = notification.timeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = AirPropTextSecondary,
          )
          if (!notification.isRead) {
            Text(
              text = "Mark as Read",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = AirPropBlue,
              modifier = Modifier
                .clickable(onClick = onMarkRead)
                .testTag("mark_read_${notification.id}"),
            )
          } else {
            Text(
              text = "Details",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = AirPropBlue,
              modifier = Modifier.clickable(onClick = onClick),
            )
          }
        }
      }
    }
  }
}

// Screen 20: Notification Details
@Composable
fun NotificationDetailsScreen(
  notification: NotificationEntity?,
  onBackClick: () -> Unit,
  onClearNotification: (Int) -> Unit,
  onViewDetailsTarget: (NotificationEntity) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Notification Details",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.DASHBOARD,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (notification == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Notification not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val pillStyle = when (notification.category.lowercase()) {
      "commission approval", "follow-up reminder" -> "pending"
      "invitation" -> "verified"
      else -> "contacted"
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
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              StatusPill(text = notification.category, styleType = pillStyle)
              Text(
                text = notification.timeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = notification.title,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = notification.detailBody,
              style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
              color = AirPropTextBody,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailInfoRow("Related Transaction", notification.relatedTransactionCode.ifBlank { "—" })
                DetailInfoRow("Related Property", notification.relatedPropertyTitle.ifBlank { "—" })
                DetailInfoRow("Related Lead / Buyer", notification.relatedLeadBuyer.ifBlank { "—" })
                DetailInfoRow("Assigned Employee", notification.assignedEmployee.ifBlank { "—" })
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AirPropSecondaryButton(
                text = "Clear Notification",
                onClick = { onClearNotification(notification.id) },
                modifier = Modifier.weight(1f),
                testTag = "notif_clear_btn",
              )
              AirPropPrimaryButton(
                text = "View Details",
                onClick = { onViewDetailsTarget(notification) },
                modifier = Modifier.weight(1f),
                testTag = "notif_view_details_btn",
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = AirPropNavy,
    )
  }
}

// Screen 21: Notification Preferences
@Composable
fun NotificationPreferencesScreen(
  prefsState: NotificationPreferencesState,
  onSavePreferences: (NotificationPreferencesState) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var draft by remember { mutableStateOf(prefsState) }
  LaunchedEffect(prefsState) {
    draft = prefsState
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Notification Preferences",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.DASHBOARD,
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
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Delivery Channels",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            PreferenceCheckboxRow(
              title = "Push Notifications",
              subtitle = "Real-time mobile alerts",
              checked = draft.pushEnabled,
              onCheckedChange = { draft = draft.copy(pushEnabled = it) },
              testTag = "pref_push_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Email Notifications",
              subtitle = "Daily digest & critical alerts",
              checked = draft.emailEnabled,
              onCheckedChange = { draft = draft.copy(emailEnabled = it) },
              testTag = "pref_email_checkbox",
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text(
              text = "Alert Categories",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            PreferenceCheckboxRow(
              title = "Lead Assignment Alerts",
              checked = draft.leadAssignmentAlerts,
              onCheckedChange = { draft = draft.copy(leadAssignmentAlerts = it) },
              testTag = "pref_lead_assignment_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Invitation Alerts",
              checked = draft.invitationAlerts,
              onCheckedChange = { draft = draft.copy(invitationAlerts = it) },
              testTag = "pref_invitation_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Site Visit Reminders",
              checked = draft.siteVisitReminders,
              onCheckedChange = { draft = draft.copy(siteVisitReminders = it) },
              testTag = "pref_site_visit_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Follow-up Reminders",
              checked = draft.followUpReminders,
              onCheckedChange = { draft = draft.copy(followUpReminders = it) },
              testTag = "pref_follow_up_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Transaction Updates",
              checked = draft.transactionUpdates,
              onCheckedChange = { draft = draft.copy(transactionUpdates = it) },
              testTag = "pref_transaction_checkbox",
            )
            HorizontalDivider(color = AirPropBorder)
            PreferenceCheckboxRow(
              title = "Commission Updates",
              checked = draft.commissionUpdates,
              onCheckedChange = { draft = draft.copy(commissionUpdates = it) },
              testTag = "pref_commission_checkbox",
            )
          }

          AirPropPrimaryButton(
            text = "Save Preferences",
            onClick = { onSavePreferences(draft) },
            modifier = Modifier.fillMaxWidth(),
            testTag = "save_notif_prefs_btn",
          )

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun PreferenceCheckboxRow(
  title: String,
  subtitle: String? = null,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
        color = AirPropNavy,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = AirPropTextSecondary,
        )
      }
    }
    Checkbox(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = CheckboxDefaults.colors(
        checkedColor = AirPropBlue,
        uncheckedColor = AirPropBorder,
        checkmarkColor = Color.White,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}
