package com.example.ui.workspace

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChannelPartnerEntity
import com.example.data.InvitationEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.InitialsAvatar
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
import com.example.ui.theme.AirPropFieldBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextPlaceholder
import com.example.ui.theme.AirPropTextSecondary
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

// 1. Channel Partner Listing Screen
@Composable
fun ChannelPartnersScreen(
  partners: List<ChannelPartnerEntity>,
  invitationsCount: Int,
  onBackClick: () -> Unit,
  onOpenByoInvite: () -> Unit,
  onOpenInvitations: () -> Unit,
  onOpenPartnerProfile: (Int) -> Unit,
  onOpenPartnerVerification: (Int) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedStatusFilter by remember { mutableStateOf("All") }
  var selectedTypeFilter by remember { mutableStateOf("All Types") }
  var selectedInviteFilter by remember { mutableStateOf("All Invitations") }
  var currentPage by remember { mutableIntStateOf(1) }

  val filteredPartners = partners.filter { p ->
    val matchesSearch = searchQuery.isBlank() ||
      p.fullName.contains(searchQuery, ignoreCase = true) ||
      p.companyOrTagline.contains(searchQuery, ignoreCase = true) ||
      p.email.contains(searchQuery, ignoreCase = true)
    val matchesStatus = when (selectedStatusFilter) {
      "All" -> true
      else -> p.verificationStatus.equals(selectedStatusFilter, ignoreCase = true)
    }
    val matchesType = selectedTypeFilter == "All Types" || p.partnerType.equals(selectedTypeFilter, ignoreCase = true)
    val matchesInvite = selectedInviteFilter == "All Invitations" || p.inviteStatus.equals(selectedInviteFilter, ignoreCase = true)
    matchesSearch && matchesStatus && matchesType && matchesInvite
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
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(19.dp))
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            AirPropLogoBox(size = 32.dp, cornerRadius = 8.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Channel Partners", style = MaterialTheme.typography.titleLarge, color = AirPropNavy, modifier = Modifier.weight(1f))
            Button(
              onClick = onOpenByoInvite,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier.height(38.dp).testTag("partners_add_button"),
            ) {
              Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Add", style = MaterialTheme.typography.labelMedium)
            }
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Search Bar
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropFieldBorder),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Search, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(19.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                  Text("Search partner, company, email...", style = MaterialTheme.typography.bodyLarge, color = AirPropTextPlaceholder)
                }
                BasicTextField(
                  value = searchQuery,
                  onValueChange = { searchQuery = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodyLarge.copy(color = AirPropTextBody),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }

          // Admin Banner Card
          AirPropCard(contentPadding = PaddingValues(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Harborview Realty • Admin", style = MaterialTheme.typography.labelMedium, color = AirPropNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                  onClick = onOpenInvitations,
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = "Invites ($invitationsCount)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AirPropNavy,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  )
                }
                Surface(
                  onClick = onOpenByoInvite,
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBlue),
                ) {
                  Text(
                    text = "Invite",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AirPropBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          // Filter Chips
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val filters = listOf(
              "All" to partners.size,
              "Verified" to partners.count { it.verificationStatus == "Verified" },
              "Pending" to partners.count { it.verificationStatus == "Pending" },
              "Requires Info" to partners.count { it.verificationStatus == "Requires Info" },
            )
            filters.forEach { (label, count) ->
              val active = selectedStatusFilter == label
              Surface(
                onClick = { selectedStatusFilter = label },
                shape = RoundedCornerShape(999.dp),
                color = if (active) AirPropNavy else AirPropSurface,
                border = if (active) null else BorderStroke(1.dp, AirPropBorder),
              ) {
                Text(
                  text = "$label ($count)",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) Color.White else AirPropTextSecondary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
          }

          // Dropdown Filters
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropDropdownField(
              value = selectedTypeFilter,
              options = listOf("All Types", "BYO Channel Partner", "Independent Agent"),
              onOptionSelected = { selectedTypeFilter = it },
              label = "",
              placeholder = "All Types",
              modifier = Modifier.weight(1f),
            )
            AirPropDropdownField(
              value = selectedInviteFilter,
              options = listOf("All Invitations", "Accepted", "Pending", "Rejected"),
              onOptionSelected = { selectedInviteFilter = it },
              label = "",
              placeholder = "All Invitations",
              modifier = Modifier.weight(1f),
            )
          }

          // Partner Cards
          filteredPartners.forEach { partner ->
            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                InitialsAvatar(initials = partner.initials, bgColor = Color(partner.avatarColorHex), size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(partner.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text(partner.companyOrTagline, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                StatusPill(text = partner.verificationStatus)
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(partner.phone, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                Text(partner.associatedCompaniesSummary, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(partner.email, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(partner.joinedDate, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                StatusPill(
                  text = "Invite: ${partner.inviteStatus}",
                  styleType = partner.inviteStatus,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  if (partner.verificationStatus != "Requires Info") {
                    Surface(
                      onClick = { onOpenPartnerProfile(partner.id) },
                      shape = RoundedCornerShape(8.dp),
                      color = AirPropSurface,
                      border = BorderStroke(1.dp, AirPropBorder),
                    ) {
                      Text(
                        text = if (partner.inviteStatus == "Pending") "Invite" else "Profile",
                        style = MaterialTheme.typography.labelMedium,
                        color = AirPropNavy,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                      )
                    }
                  }

                  val primaryActionLabel = when {
                    partner.verificationStatus == "Requires Info" -> "Review Docs"
                    partner.partnerType == "Independent Agent" -> "Companies"
                    else -> "Verify"
                  }
                  Button(
                    onClick = {
                      if (primaryActionLabel == "Companies") {
                        onOpenPartnerProfile(partner.id)
                      } else {
                        onOpenPartnerVerification(partner.id)
                      }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                    modifier = Modifier.height(34.dp),
                  ) {
                    Text(primaryActionLabel, style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }

          // Pagination Row
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Showing ${filteredPartners.size} of ${partners.size} partners",
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              Surface(
                onClick = { if (currentPage > 1) currentPage-- },
                shape = RoundedCornerShape(8.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
              ) {
                Text("Prev", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
              Surface(shape = RoundedCornerShape(8.dp), color = AirPropNavy) {
                Text(currentPage.toString(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
              }
              Surface(
                onClick = { currentPage++ },
                shape = RoundedCornerShape(8.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
              ) {
                Text("Next", style = MaterialTheme.typography.labelSmall, color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }
  }
}

// 2. Channel Partner Profile Screen
@Composable
fun PartnerProfileScreen(
  partner: ChannelPartnerEntity?,
  onBackClick: () -> Unit,
  onToggleDeactivate: (ChannelPartnerEntity) -> Unit,
  onOpenVerification: (Int) -> Unit,
  onOpenInvitations: () -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
  onOpenRelationships: () -> Unit = onOpenInvitations,
) {
  val today = rememberCurrentDate()
  if (partner == null) return

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Partner Profile",
        subtitle = "Partner ${partner.partnerCode}",
        onBackClick = onBackClick,
        trailingContent = {
          Surface(
            onClick = { onToggleDeactivate(partner) },
            shape = RoundedCornerShape(10.dp),
            color = AirPropErrorBg,
            border = BorderStroke(1.dp, AirPropErrorBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Block, contentDescription = null, tint = AirPropError, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = if (partner.isActive) "Deactivate" else "Reactivate",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropError,
              )
            }
          }
        },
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
          .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              InitialsAvatar(initials = partner.initials, bgColor = Color(partner.avatarColorHex), size = 50.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(partner.fullName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                Text(partner.role, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              StatusPill(text = if (partner.isActive) partner.verificationStatus else "Inactive")
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(10.dp))

            ProfileKeyValueRow("Partner Type", partner.partnerType)
            ProfileKeyValueRow("Phone", partner.phone)
            ProfileKeyValueRow("Email", partner.email)
            ProfileKeyValueRow("RERA ID", partner.reraId)
            ProfileKeyValueRow("City", partner.city)

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropSecondaryButton(
                text = "Verification",
                onClick = { onOpenVerification(partner.id) },
                modifier = Modifier.weight(1f),
              )
              AirPropPrimaryButton(
                text = "Relationships",
                onClick = onOpenRelationships,
                modifier = Modifier.weight(1f),
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Associated Companies", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Manage All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable(onClick = onOpenRelationships))
            }
            Spacer(modifier = Modifier.height(12.dp))

            AssociatedCompanyBox(
              name = "Harborview Realty",
              meta = "Senior Channel Partner • Joined ${partner.joinedDate}",
              highlight = "2.0% Commission Tier • 14 Leads Referred",
            )
            Spacer(modifier = Modifier.height(10.dp))
            AssociatedCompanyBox(
              name = "Crestline Advisors",
              meta = "Isolated Tenant Scope • Joined ${AirPropDateTime.formatDate(today.minusDays(76))}",
              highlight = null,
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Activity & Invitation History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Invitations", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable(onClick = onOpenInvitations))
            }
            Spacer(modifier = Modifier.height(12.dp))

            TimelineBox("Referred Lead: Ananya Sharma", "Assigned to Rahul Kumar • The Meridian Loft 12A", AirPropDateTime.formatDate(today.minusDays(10)))
            Spacer(modifier = Modifier.height(10.dp))
            TimelineBox("RERA & GSTIN Approved", "Verified by Arjun Mehta (Company Admin)", AirPropDateTime.formatDate(today.minusDays(29)))
            Spacer(modifier = Modifier.height(10.dp))
            TimelineBox("BYO Invitation Accepted", "Joined Harborview Realty workspace", AirPropDateTime.formatDate(today.minusDays(31)))
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileKeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
  }
}

@Composable
private fun AssociatedCompanyBox(name: String, meta: String, highlight: String?) {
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
        Text(name, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        StatusPill(text = "Active", styleType = "active")
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(meta, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      if (highlight != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(highlight, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropBlue)
      }
    }
  }
}

@Composable
private fun TimelineBox(title: String, subtitle: String, date: String) {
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
        Text(title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        Text(date, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      Spacer(modifier = Modifier.height(3.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    }
  }
}

// 3. Invite BYO Partner Screen
@Composable
fun InviteByoPartnerScreen(
  formState: ByoInviteFormState,
  onUpdate: ((ByoInviteFormState) -> ByoInviteFormState) -> Unit,
  onSendInvite: () -> Unit,
  onCancelClick: () -> Unit,
  onOpenStatus: () -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Invite BYO Partner",
        subtitle = "Harborview Realty",
        onBackClick = onCancelClick,
        trailingContent = {
          Surface(
            onClick = onOpenStatus,
            shape = RoundedCornerShape(8.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
          ) {
            Text("Status", style = MaterialTheme.typography.labelMedium, color = AirPropNavy, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
          }
        },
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
          .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
          AnimatedVisibility(visible = formState.errorMessage != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropErrorBg,
              border = BorderStroke(1.dp, AirPropErrorBorder),
              modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(formState.errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = AirPropError)
              }
            }
          }

          AirPropCard {
            AirPropTextField(
              value = formState.fullName,
              onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
              label = "Partner Full Name",
              placeholder = "e.g. Siddharth Kulkarni",
              required = true,
              testTag = "byo_partner_name_input",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.email,
              onValueChange = { v -> onUpdate { it.copy(email = v) } },
              label = "Business Email",
              placeholder = "partner@agency.in",
              required = true,
              keyboardType = KeyboardType.Email,
              testTag = "byo_partner_email_input",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.phone,
              onValueChange = { v -> onUpdate { it.copy(phone = v) } },
              label = "Contact Number (+91)",
              placeholder = "+91 98204 11290",
              required = true,
              keyboardType = KeyboardType.Phone,
              testTag = "byo_partner_phone_input",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropDropdownField(
              value = formState.role,
              options = listOf("Lead Referral Partner", "Senior Partner", "Authorized Channel Partner"),
              onOptionSelected = { v -> onUpdate { it.copy(role = v) } },
              label = "Partnership Role",
              placeholder = "Select role",
              required = true,
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.message,
              onValueChange = { v -> onUpdate { it.copy(message = v) } },
              label = "Optional Invitation Message",
              placeholder = "Invite message, commission tier, or project notes...",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropSecondaryButton(text = "Cancel", onClick = onCancelClick, modifier = Modifier.weight(1f))
              AirPropPrimaryButton(
                text = "Send Invite",
                onClick = onSendInvite,
                leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f),
                testTag = "byo_send_invite_button",
              )
            }
          }
        }
      }
    }
  }
}

// 4. Invitation Status Management Screen
@Composable
fun InvitationStatusScreen(
  invitations: List<InvitationEntity>,
  onBackClick: () -> Unit,
  onNewInviteClick: () -> Unit,
  onResendInvitation: (InvitationEntity) -> Unit,
  onCancelInvitation: (InvitationEntity) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  var selectedFilter by remember { mutableStateOf("All") }
  var previewInvite by remember { mutableStateOf<InvitationEntity?>(null) }

  if (previewInvite != null) {
    val inv = previewInvite!!
    AlertDialog(
      onDismissRequest = { previewInvite = null },
      containerColor = AirPropSurface,
      title = { Text("Invitation Preview", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Recipient: ${inv.recipientName}", style = MaterialTheme.typography.titleMedium)
          Text("Role: ${inv.partnershipRole}", style = MaterialTheme.typography.bodyMedium)
          Text("Commission: ${inv.commissionPercent}", style = MaterialTheme.typography.bodyMedium)
          Text("Projects: ${inv.assignedProjectScope}", style = MaterialTheme.typography.bodyMedium)
          if (inv.invitationNote.isNotBlank()) {
            Text("Note: ${inv.invitationNote}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { previewInvite = null }) {
          Text("Close", color = AirPropBlue)
        }
      },
    )
  }

  val filteredInvitations = if (selectedFilter == "All") {
    invitations
  } else {
    invitations.filter { it.status.equals(selectedFilter, ignoreCase = true) }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Invitations",
        subtitle = "Sent, accepted & expired",
        onBackClick = onBackClick,
        trailingContent = {
          Button(
            onClick = onNewInviteClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.height(38.dp),
          ) {
            Text("New Invite", style = MaterialTheme.typography.labelMedium)
          }
        },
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Pending", "Accepted", "Rejected", "Expired").forEach { filter ->
              val label = if (filter == "All") "All (${invitations.size})" else filter
              val active = selectedFilter == filter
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
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
          }

          filteredInvitations.forEach { inv ->
            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(inv.recipientName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text(inv.companyOrRole, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                StatusPill(text = inv.status)
              }

              Spacer(modifier = Modifier.height(10.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sent: ${inv.sentDate}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                Text(inv.statusDateLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }

              if (inv.status == "Pending" || inv.status == "Rejected" || inv.status == "Expired") {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = AirPropBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (inv.status == "Pending") {
                    Surface(
                      onClick = { previewInvite = inv },
                      shape = RoundedCornerShape(8.dp),
                      color = AirPropSurface,
                      border = BorderStroke(1.dp, AirPropBorder),
                    ) {
                      Text("Preview", style = MaterialTheme.typography.labelMedium, color = AirPropNavy, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                      onClick = { onResendInvitation(inv) },
                      shape = RoundedCornerShape(8.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                      modifier = Modifier.height(34.dp),
                    ) {
                      Text("Resend", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                      onClick = { onCancelInvitation(inv) },
                      shape = RoundedCornerShape(8.dp),
                      color = AirPropErrorBg,
                      border = BorderStroke(1.dp, AirPropErrorBorder),
                    ) {
                      Text("Cancel", style = MaterialTheme.typography.labelMedium, color = AirPropError, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                  } else {
                    Button(
                      onClick = { onResendInvitation(inv) },
                      shape = RoundedCornerShape(8.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
                      modifier = Modifier.height(34.dp),
                    ) {
                      Text("Resend Invite", style = MaterialTheme.typography.labelMedium)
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
