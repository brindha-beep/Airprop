package com.example.ui.workspace

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ChannelPartnerEntity
import com.example.data.IndependentAgentEntity
import com.example.data.VerificationDocumentEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropAmberBg
import com.example.ui.components.AirPropAmberBorder
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PartnerBottomNavBar
import com.example.ui.components.PartnerNavTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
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

// 5. Partner Verification Screen
@Composable
fun PartnerVerificationScreen(
  partner: ChannelPartnerEntity?,
  documents: List<VerificationDocumentEntity>,
  onBackClick: () -> Unit,
  onUploadDoc: (String, String) -> Unit,
  onDecisionSubmit: (ChannelPartnerEntity, String, String) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  val today = rememberCurrentDate()
  if (partner == null) return
  var selectedStage by remember(partner) { mutableStateOf(partner.verificationStatus) }
  var remarks by remember { mutableStateOf("RERA & PAN verified. Please upload a clearer GSTIN certificate copy.") }

  val docPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUploadDoc(partner.partnerCode, "Updated KYC Document")
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Partner Verification",
        subtitle = "${partner.fullName} • ${partner.partnerCode}",
        onBackClick = onBackClick,
        trailingContent = {
          StatusPill(text = selectedStage)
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
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("Pending", "Verified", "Requires Info", "Rejected").forEach { stage ->
              val active = selectedStage == stage
              Surface(
                onClick = { selectedStage = stage },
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

          // KYC & RERA Documents Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("KYC & RERA Documents", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Surface(
                onClick = {
                  docPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(8.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBlue),
              ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Outlined.FileUpload, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Upload", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropBlue)
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))

            documents.forEachIndexed { idx, doc ->
              if (idx > 0) Spacer(modifier = Modifier.height(10.dp))
              val icon = when {
                doc.docTitle.contains("PAN") -> Icons.Outlined.Badge
                doc.docTitle.contains("GSTIN") -> Icons.Outlined.ReceiptLong
                else -> Icons.Outlined.Description
              }
              val iconTint = if (doc.docStatus == "Review") AirPropAmber else AirPropBlue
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
                  Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(doc.docTitle, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                    Text(doc.docMeta, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }
                  StatusPill(text = doc.docStatus)
                }
              }
            }
          }

          // Reviewer Decision & Remarks Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Reviewer Decision & Remarks", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = remarks,
              onValueChange = { remarks = it },
              label = "Reviewer Remarks",
              placeholder = "Add verification remarks...",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                onClick = {
                  selectedStage = "Rejected"
                  onDecisionSubmit(partner, "Rejected", remarks)
                },
                shape = RoundedCornerShape(10.dp),
                color = AirPropErrorBg,
                border = BorderStroke(1.dp, AirPropErrorBorder),
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text("Reject", style = MaterialTheme.typography.labelMedium, color = AirPropError)
                }
              }
              Surface(
                onClick = {
                  selectedStage = "Requires Info"
                  onDecisionSubmit(partner, "Requires Info", remarks)
                },
                shape = RoundedCornerShape(10.dp),
                color = AirPropAmberBg,
                border = BorderStroke(1.dp, AirPropAmberBorder),
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text("Need Info", style = MaterialTheme.typography.labelMedium, color = AirPropAmber)
                }
              }
              Button(
                onClick = {
                  selectedStage = "Verified"
                  onDecisionSubmit(partner, "Verified", remarks)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Text("Verify", style = MaterialTheme.typography.labelMedium)
              }
            }
          }

          // Verification History Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Verification History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            HistoryMiniBox("Requires Additional Info", "By Arjun Mehta • GSTIN copy unclear", AirPropDateTime.formatDate(today.minusDays(12)))
            Spacer(modifier = Modifier.height(10.dp))
            HistoryMiniBox("Documents Submitted", "Uploaded by ${partner.fullName}", AirPropDateTime.formatDate(today.minusDays(13)))
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryMiniBox(title: String, subtitle: String, date: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        Text(date, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      Spacer(modifier = Modifier.height(3.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    }
  }
}

// 6. Agent Discovery Screen
@Composable
fun AgentDiscoveryScreen(
  agents: List<IndependentAgentEntity>,
  onBackClick: () -> Unit,
  onRegisterClick: () -> Unit,
  onViewProfile: (Int) -> Unit,
  onInviteToCompany: (Int) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var specializationFilter by remember { mutableStateOf("All Specializations") }
  var availabilityFilter by remember { mutableStateOf("All Availability") }

  val specializationOptions = remember(agents) {
    (listOf("All Specializations", "Luxury Residential", "Commercial Leasing", "Plots & Land") +
      agents.map { it.specialization }).distinct()
  }
  val availabilityOptions = remember(agents) {
    (listOf("All Availability", "Available", "Part-time") +
      agents.map { it.availability }).distinct()
  }

  val filteredAgents = remember(agents, searchQuery, specializationFilter, availabilityFilter) {
    val query = searchQuery.trim()
    agents.filter { agent ->
      val isMumbaiArea = agent.serviceAreas.contains("Worli", ignoreCase = true) ||
        agent.serviceAreas.contains("Bandra", ignoreCase = true) ||
        agent.serviceAreas.contains("BKC", ignoreCase = true)
      val matchesSearch = query.isBlank() ||
        agent.fullName.contains(query, ignoreCase = true) ||
        agent.serviceAreas.contains(query, ignoreCase = true) ||
        agent.specialization.contains(query, ignoreCase = true) ||
        agent.agentCode.contains(query, ignoreCase = true) ||
        (isMumbaiArea && "mumbai".contains(query, ignoreCase = true))
      val matchesSpec = specializationFilter == "All Specializations" ||
        agent.specialization.equals(specializationFilter, ignoreCase = true)
      val matchesAvail = availabilityFilter == "All Availability" ||
        agent.availability.equals(availabilityFilter, ignoreCase = true)
      matchesSearch && matchesSpec && matchesAvail
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Agent Discovery",
        onBackClick = onBackClick,
        trailingContent = {
          Surface(
            onClick = onRegisterClick,
            shape = RoundedCornerShape(8.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
            modifier = Modifier.height(40.dp).testTag("agent_discovery_register_button"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
              Text("Register", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            }
          }
        },
      )
    },
    bottomBar = {
      PartnerBottomNavBar(currentTab = PartnerNavTab.AGENTS, onSelectTab = onSelectPartnerTab)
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
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropFieldBorder),
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.Search, contentDescription = "Search agents", tint = AirPropTextSecondary, modifier = Modifier.size(19.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                  Text("Search agent name or city...", style = MaterialTheme.typography.bodyLarge, color = AirPropTextPlaceholder)
                }
                BasicTextField(
                  value = searchQuery,
                  onValueChange = { searchQuery = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodyLarge.copy(color = AirPropTextBody),
                  modifier = Modifier.fillMaxWidth().testTag("agent_discovery_search_input"),
                )
              }
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { searchQuery = "" },
                  modifier = Modifier.size(32.dp).testTag("agent_discovery_clear_search"),
                ) {
                  Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = AirPropTextSecondary, modifier = Modifier.size(17.dp))
                }
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AgentFilterDropdown(
              value = specializationFilter,
              options = specializationOptions,
              onOptionSelected = { specializationFilter = it },
              modifier = Modifier.weight(1f),
              testTag = "agent_filter_specialization",
            )
            AgentFilterDropdown(
              value = availabilityFilter,
              options = availabilityOptions,
              onOptionSelected = { availabilityFilter = it },
              modifier = Modifier.weight(1f),
              testTag = "agent_filter_availability",
            )
          }

          if (filteredAgents.isEmpty()) {
            AirPropCard(contentPadding = PaddingValues(20.dp)) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(28.dp))
                Text("No matching agents found", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Text(
                  text = "Try adjusting your search or filter selections.",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                  onClick = {
                    searchQuery = ""
                    specializationFilter = "All Specializations"
                    availabilityFilter = "All Availability"
                  },
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.height(44.dp).testTag("agent_discovery_reset_filters"),
                ) {
                  Text("Clear Filters", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                }
              }
            }
          } else {
            filteredAgents.forEach { agent ->
              AirPropCard(contentPadding = PaddingValues(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  InitialsAvatar(initials = agent.initials, bgColor = Color(agent.avatarColorHex), size = 44.dp)
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(agent.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                    Text("${agent.serviceAreas} • ${agent.experienceLabel}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }
                  StatusPill(text = agent.verificationStatus)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(agent.specialization, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
                  Text(
                    text = agent.availability,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (agent.availability == "Available") AirPropBlue else AirPropTextSecondary,
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedButton(
                    onClick = { onViewProfile(agent.id) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AirPropBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = AirPropSurface, contentColor = AirPropNavy),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("agent_view_profile_${agent.id}"),
                  ) {
                    Text("View Profile", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  Button(
                    onClick = { onInviteToCompany(agent.id) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("agent_invite_company_${agent.id}"),
                  ) {
                    Text("Invite to Company", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

@Composable
private fun AgentFilterDropdown(
  value: String,
  options: List<String>,
  onOptionSelected: (String) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "",
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(10.dp),
      color = AirPropSurface,
      border = BorderStroke(1.2.dp, AirPropFieldBorder),
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
          color = AirPropNavy,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Outlined.KeyboardArrowDown,
          contentDescription = "Select $value",
          tint = AirPropTextSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.background(AirPropSurface),
    ) {
      options.forEach { option ->
        DropdownMenuItem(
          text = {
            Text(
              text = option,
              style = MaterialTheme.typography.bodyMedium,
              color = if (option == value) AirPropBlue else AirPropTextBody,
            )
          },
          onClick = {
            onOptionSelected(option)
            expanded = false
          },
        )
      }
    }
  }
}

// 7. Independent Agent Profile Screen
@Composable
fun IndependentAgentProfileScreen(
  agent: IndependentAgentEntity?,
  onBackClick: () -> Unit,
  onInviteClick: (Int) -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  val today = rememberCurrentDate()
  if (agent == null) return

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Agent Profile",
        subtitle = "${agent.verificationStatus} Independent Agent",
        onBackClick = onBackClick,
        trailingContent = {
          Button(
            onClick = { onInviteClick(agent.id) },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.height(38.dp),
          ) {
            Text("Invite", style = MaterialTheme.typography.labelMedium)
          }
        },
      )
    },
    bottomBar = {
      PartnerBottomNavBar(currentTab = PartnerNavTab.AGENTS, onSelectTab = onSelectPartnerTab)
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
              InitialsAvatar(initials = agent.initials, bgColor = Color(agent.avatarColorHex), size = 50.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(agent.fullName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                Text("${agent.specialization} • ${agent.experienceLabel}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              StatusPill(text = agent.verificationStatus)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              StatTile(agent.companiesCount.toString(), "Companies", AirPropNavy, Modifier.weight(1f))
              StatTile(agent.closedDealsCount.toString(), "Closed Deals", AirPropNavy, Modifier.weight(1f))
              StatTile(agent.availability, "Status", AirPropBlue, Modifier.weight(1f), smallValue = true)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(10.dp))

            AgentKeyValueRow("Service Areas", agent.serviceAreas)
            AgentKeyValueRow("RERA ID", agent.reraId)
            AgentKeyValueRow("Phone", agent.phone)

            Spacer(modifier = Modifier.height(14.dp))
            AirPropPrimaryButton(
              text = "Invite to Company",
              onClick = { onInviteClick(agent.id) },
              leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp)) },
              modifier = Modifier.fillMaxWidth(),
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Company Partnerships", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("View All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
            }
            Spacer(modifier = Modifier.height(12.dp))
            PartnershipMiniBox("Harborview Realty", "Since ${AirPropDateTime.formatDate(today.minusDays(18))} • 12 Deals")
            Spacer(modifier = Modifier.height(10.dp))
            PartnershipMiniBox("Crestline Advisors", "Since ${AirPropDateTime.formatDate(today.minusDays(127))} • 9 Deals")
          }
        }
      }
    }
  }
}

@Composable
private fun StatTile(
  value: String,
  label: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
  smallValue: Boolean = false,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = value,
        style = if (smallValue) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.titleLarge,
        color = valueColor,
        maxLines = 1,
      )
      Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1)
    }
  }
}

@Composable
private fun AgentKeyValueRow(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
  }
}

@Composable
private fun PartnershipMiniBox(company: String, subtitle: String) {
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
      Column {
        Text(company, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      StatusPill(text = "Active", styleType = "active")
    }
  }
}

// 8. Company Partnership Invitation Screen
@Composable
fun CompanyPartnershipInviteScreen(
  agent: IndependentAgentEntity?,
  formState: PartnershipInviteFormState,
  onUpdate: ((PartnershipInviteFormState) -> PartnershipInviteFormState) -> Unit,
  onSendInvite: (IndependentAgentEntity) -> Unit,
  onCancelClick: () -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  if (agent == null) return

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Partnership Invite",
        subtitle = "Harborview Realty → ${agent.fullName}",
        onBackClick = onCancelClick,
      )
    },
    bottomBar = {
      PartnerBottomNavBar(currentTab = PartnerNavTab.AGENTS, onSelectTab = onSelectPartnerTab)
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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              InitialsAvatar(initials = agent.initials, bgColor = Color(agent.avatarColorHex), size = 44.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(agent.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Text("Independent Agent • Mumbai", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              StatusPill(text = agent.verificationStatus)
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropDropdownField(
              value = formState.role,
              options = listOf("Authorized Channel Partner", "Senior Partner", "Lead Referral Partner"),
              onOptionSelected = { v -> onUpdate { it.copy(role = v) } },
              label = "Partnership Role",
              placeholder = "Select role",
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropTextField(
                value = formState.commissionPercent,
                onValueChange = { v -> onUpdate { it.copy(commissionPercent = v) } },
                label = "Commission (%)",
                placeholder = "2.0%",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.inviteExpiry,
                options = listOf("7 Days", "14 Days", "30 Days"),
                onOptionSelected = { v -> onUpdate { it.copy(inviteExpiry = v) } },
                label = "Invite Expiry",
                placeholder = "7 Days",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.projectScope,
              onValueChange = { v -> onUpdate { it.copy(projectScope = v) } },
              label = "Assigned Project Scope",
              placeholder = "The Meridian Loft, Harborview Crest",
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.note,
              onValueChange = { v -> onUpdate { it.copy(note = v) } },
              label = "Invitation Note",
              placeholder = "Add collaboration message...",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropSecondaryButton(text = "Cancel", onClick = onCancelClick, modifier = Modifier.weight(1f))
              AirPropPrimaryButton(
                text = "Send Invite",
                onClick = { onSendInvite(agent) },
                leadingContent = { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

// 9. Independent Agent Registration Screen
@Composable
fun AgentRegistrationScreen(
  formState: AgentRegistrationFormState,
  onUpdate: ((AgentRegistrationFormState) -> AgentRegistrationFormState) -> Unit,
  onSubmitRegistration: () -> Unit,
  onBackClick: () -> Unit,
  onSelectPartnerTab: (PartnerNavTab) -> Unit,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUpdate { it.copy(photoUri = uri.toString()) }
    }
  }

  val docPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUpdate { it.copy(attachedDocName = "RERA_PAN_KYC.jpg") }
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Agent Registration",
        subtitle = "Independent Agent Onboarding",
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
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
          AnimatedVisibility(visible = formState.errorMessage != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropErrorBg,
              border = BorderStroke(1.dp, AirPropErrorBorder),
              modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(formState.errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = AirPropError)
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(shape = CircleShape, color = AirPropNavy, border = BorderStroke(1.5.dp, AirPropBorder), modifier = Modifier.size(60.dp)) {
                if (formState.photoUri.isNotBlank()) {
                  AsyncImage(
                    model = formState.photoUri,
                    contentDescription = "Agent profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                  )
                } else {
                  Box(contentAlignment = Alignment.Center) {
                    Text("VN", color = Color.White, style = MaterialTheme.typography.titleLarge)
                  }
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column {
                Text("Profile Photo", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  onClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                ) {
                  Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Photo", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.fullName,
              onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
              label = "Full Name",
              placeholder = "e.g. Vikramaditya Nair",
              required = true,
              testTag = "agent_reg_name_input",
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropTextField(
                value = formState.phone,
                onValueChange = { v -> onUpdate { it.copy(phone = v) } },
                label = "Phone (+91)",
                placeholder = "+91 98200 11223",
                required = true,
                keyboardType = KeyboardType.Phone,
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.experience,
                options = listOf("1–3 Years", "4–7 Years", "8+ Years"),
                onOptionSelected = { v -> onUpdate { it.copy(experience = v) } },
                label = "Experience",
                placeholder = "4–7 Years",
                required = true,
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))

            AirPropTextField(
              value = formState.serviceAreas,
              onValueChange = { v -> onUpdate { it.copy(serviceAreas = v) } },
              label = "Service Areas",
              placeholder = "Bandra West, Worli, BKC",
              required = true,
            )
            Spacer(modifier = Modifier.height(14.dp))

            AirPropDropdownField(
              value = formState.specialization,
              options = listOf("Luxury Residential", "Commercial Leasing", "Plots & Land"),
              onOptionSelected = { v -> onUpdate { it.copy(specialization = v) } },
              label = "Specialization",
              placeholder = "Select specialization",
              required = true,
            )
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("RERA & PAN Documents", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text(
                    text = formState.attachedDocName.ifBlank { "PDF or JPG up to 5 MB" },
                    style = MaterialTheme.typography.bodySmall,
                    color = AirPropTextSecondary,
                  )
                }
                Surface(
                  onClick = {
                    docPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBlue),
                ) {
                  Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Attach", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              verticalAlignment = Alignment.Top,
              modifier = Modifier.clickable { onUpdate { it.copy(consentAccepted = !it.consentAccepted) } },
            ) {
              Checkbox(
                checked = formState.consentAccepted,
                onCheckedChange = { checked -> onUpdate { it.copy(consentAccepted = checked) } },
                colors = CheckboxDefaults.colors(checkedColor = AirPropBlue),
              )
              Text(
                text = "I consent to AirProp verifying my RERA registration and sharing my public agent profile with partner companies.",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
                modifier = Modifier.padding(top = 10.dp),
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            AirPropPrimaryButton(
              text = "Submit Registration",
              onClick = onSubmitRegistration,
              leadingContent = { Icon(Icons.Outlined.PersonAddAlt, contentDescription = null, modifier = Modifier.size(18.dp)) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "submit_agent_registration_button",
            )
          }
        }
      }
    }
  }
}
