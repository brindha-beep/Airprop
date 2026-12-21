package com.example.ui.workspace

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BuyerEntity
import com.example.data.CommunicationRecordEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSearchField
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.ClientBottomNavBar
import com.example.ui.components.ClientNavTab
import com.example.ui.components.HeaderPillAction
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.PropertyIllustrationThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import coil.compose.AsyncImage
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate
import kotlin.math.ceil

private enum class BuyerPreviewState(val label: String) {
  ALL("All Buyers"),
  LOADING("Loading"),
  EMPTY("Empty"),
  NO_RESULTS("No Results"),
  ERROR("Error"),
}

// 9. Buyer Listing Screen
@Composable
fun BuyerListingScreen(
  buyers: List<BuyerEntity>,
  onBackClick: () -> Unit,
  onOpenSellers: () -> Unit,
  onAddBuyerClick: () -> Unit,
  onViewProfile: (Int) -> Unit,
  onOpenCommLog: (Int) -> Unit,
  onEditBuyer: (BuyerEntity) -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var previewState by remember { mutableStateOf(BuyerPreviewState.ALL) }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var typeFilter by remember { mutableStateOf("All Property Types") }
  var currentPage by remember { mutableIntStateOf(1) }

  val filteredBuyers = remember(buyers, searchQuery, statusFilter, typeFilter) {
    buyers.filter { b ->
      val q = searchQuery.trim()
      val matchesSearch = q.isBlank() ||
        b.fullName.contains(q, ignoreCase = true) ||
        b.phone.contains(q, ignoreCase = true) ||
        b.preferredLocations.contains(q, ignoreCase = true) ||
        b.email.contains(q, ignoreCase = true)
      val matchesStatus = statusFilter == "All Statuses" || b.status.equals(statusFilter, ignoreCase = true)
      val matchesType = typeFilter == "All Property Types" || b.propertyType.equals(typeFilter, ignoreCase = true)
      matchesSearch && matchesStatus && matchesType
    }
  }

  val pageSize = 5
  val totalPages = ceil(filteredBuyers.size.coerceAtLeast(1) / pageSize.toDouble()).toInt().coerceAtLeast(1)
  val safePage = currentPage.coerceIn(1, totalPages)
  val pagedBuyers = filteredBuyers.drop((safePage - 1) * pageSize).take(pageSize)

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
            Text("Buyers", style = MaterialTheme.typography.titleLarge, color = AirPropNavy, modifier = Modifier.weight(1f))
            HeaderPillAction(text = "Sellers", onClick = onOpenSellers)
            Spacer(modifier = Modifier.width(8.dp))
            HeaderPillAction(
              text = "Add",
              onClick = onAddBuyerClick,
              isPrimary = true,
              leadingIcon = { Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp)) },
            )
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.BUYERS, onSelectTab = onSelectClientTab)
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
            onQueryChange = { searchQuery = it; currentPage = 1 },
            placeholder = "Search buyer, phone, location...",
            testTag = "buyers_search_input",
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            BuyerPreviewState.entries.forEach { state ->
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

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactFilterDropdown(
              value = statusFilter,
              options = listOf("All Statuses", "Active", "Inactive"),
              onSelected = { statusFilter = it; currentPage = 1 },
              modifier = Modifier.weight(1f),
            )
            CompactFilterDropdown(
              value = typeFilter,
              options = listOf("All Property Types", "3 BHK Apartment", "Villa", "Commercial", "Penthouse"),
              onSelected = { typeFilter = it; currentPage = 1 },
              modifier = Modifier.weight(1f),
            )
          }

          when {
            previewState == BuyerPreviewState.LOADING -> {
              BuyerPlaceholderCard(isLoading = true, title = "Loading buyers…", subtitle = "Syncing buyer mandates and preferences.", action = "Show Buyers") {
                previewState = BuyerPreviewState.ALL
              }
            }
            previewState == BuyerPreviewState.ERROR -> {
              BuyerPlaceholderCard(icon = Icons.Outlined.ErrorOutline, iconTint = AirPropError, title = "Failed to load buyers", subtitle = "Please check your connection and try again.", action = "Retry") {
                previewState = BuyerPreviewState.ALL
              }
            }
            previewState == BuyerPreviewState.EMPTY || buyers.isEmpty() -> {
              BuyerPlaceholderCard(icon = Icons.Outlined.Inbox, title = "No buyers registered", subtitle = "Add your first buyer client to track visits and offers.", action = "Add Buyer") {
                onAddBuyerClick()
              }
            }
            previewState == BuyerPreviewState.NO_RESULTS || pagedBuyers.isEmpty() -> {
              BuyerPlaceholderCard(icon = Icons.Outlined.SearchOff, title = "No matching buyers", subtitle = "Clear search or status filters to see all buyers.", action = "Reset Filters") {
                searchQuery = ""
                statusFilter = "All Statuses"
                typeFilter = "All Property Types"
                previewState = BuyerPreviewState.ALL
              }
            }
            else -> {
              pagedBuyers.forEach { buyer ->
                val isActive = buyer.status.equals("Active", ignoreCase = true)
                AirPropCard(contentPadding = PaddingValues(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(buyer.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                      Text("${buyer.propertyType} • ${buyer.preferredLocations}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    }
                    StatusPill(text = buyer.status, styleType = buyer.status)
                  }

                  Spacer(modifier = Modifier.height(10.dp))
                  HorizontalDivider(color = AirPropBorder)
                  Spacer(modifier = Modifier.height(10.dp))

                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(buyer.phone, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text("${buyer.budgetMin} – ${buyer.budgetMax}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
                  }
                  Spacer(modifier = Modifier.height(3.dp))
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(buyer.email, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("Agent: ${buyer.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  }

                  Spacer(modifier = Modifier.height(12.dp))
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                      onClick = { onViewProfile(buyer.id) },
                      shape = RoundedCornerShape(10.dp),
                      color = AirPropSurface,
                      border = BorderStroke(1.dp, AirPropBorder),
                      modifier = Modifier.weight(1f).height(40.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text("View Profile", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                      }
                    }

                    if (isActive) {
                      Button(
                        onClick = { onOpenCommLog(buyer.id) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f).height(40.dp),
                      ) {
                        Text("Comm Log", style = MaterialTheme.typography.labelMedium)
                      }
                    } else {
                      Surface(
                        onClick = { onEditBuyer(buyer) },
                        shape = RoundedCornerShape(10.dp),
                        color = AirPropSurface,
                        border = BorderStroke(1.dp, AirPropBorder),
                        modifier = Modifier.weight(1f).height(40.dp),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Text("Edit", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                        }
                      }
                    }
                  }
                }
              }

              // Pagination Footer
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Showing ${pagedBuyers.size} of ${filteredBuyers.size} buyers",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    onClick = { if (safePage > 1) currentPage = safePage - 1 },
                    shape = RoundedCornerShape(8.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Text("Prev", style = MaterialTheme.typography.labelSmall, color = AirPropTextSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                  }
                  Surface(shape = RoundedCornerShape(8.dp), color = AirPropNavy) {
                    Text(safePage.toString(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                  }
                  Surface(
                    onClick = { if (safePage < totalPages) currentPage = safePage + 1 },
                    shape = RoundedCornerShape(8.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Text("Next", style = MaterialTheme.typography.labelSmall, color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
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
private fun BuyerPlaceholderCard(
  isLoading: Boolean = false,
  icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Outlined.Inbox,
  iconTint: Color = AirPropTextSecondary,
  title: String,
  subtitle: String,
  action: String,
  onAction: () -> Unit,
) {
  AirPropCard(contentPadding = PaddingValues(26.dp)) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
      if (isLoading) {
        CircularProgressIndicator(color = AirPropBlue, modifier = Modifier.size(32.dp))
      } else {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(34.dp))
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
      Spacer(modifier = Modifier.height(4.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, textAlign = TextAlign.Center)
      Spacer(modifier = Modifier.height(14.dp))
      AirPropPrimaryButton(text = action, onClick = onAction)
    }
  }
}

// 10. Buyer Profile Screen
@Composable
fun BuyerProfileScreen(
  buyer: BuyerEntity?,
  commRecords: List<CommunicationRecordEntity>,
  onBackClick: () -> Unit,
  onEditClick: (BuyerEntity) -> Unit,
  onAddNote: (BuyerEntity, String) -> Unit,
  onScheduleVisitClick: () -> Unit,
  onFullHistoryClick: (Int) -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  val today = rememberCurrentDate()
  if (buyer == null) return
  var showAddNoteDialog by remember { mutableStateOf(false) }
  var noteInput by remember { mutableStateOf("") }

  if (showAddNoteDialog) {
    AlertDialog(
      onDismissRequest = { showAddNoteDialog = false },
      containerColor = AirPropSurface,
      title = { Text("Add Buyer Note", style = MaterialTheme.typography.titleLarge) },
      text = {
        AirPropTextField(
          value = noteInput,
          onValueChange = { noteInput = it },
          label = "Note",
          placeholder = "Enter discussion or requirement update...",
          singleLine = false,
          minLines = 3,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (noteInput.isNotBlank()) {
              onAddNote(buyer, noteInput)
              noteInput = ""
              showAddNoteDialog = false
            }
          },
        ) {
          Text("Save Note", color = AirPropBlue, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddNoteDialog = false }) {
          Text("Cancel", color = AirPropNavy)
        }
      },
    )
  }

  val buyerComms = commRecords.filter { it.entityType == "Buyer" && it.entityId == buyer.id }
  val initials = buyer.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "BY" }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Buyer Profile",
        subtitle = "Buyer ${buyer.buyerCode}",
        onBackClick = onBackClick,
        trailingContent = {
          HeaderPillAction(
            text = "Edit",
            onClick = { onEditClick(buyer) },
            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(15.dp)) },
          )
        },
      )
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.BUYERS, onSelectTab = onSelectClientTab)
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
          // Summary Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              InitialsAvatar(initials = initials, bgColor = AirPropBlue, size = 48.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(buyer.fullName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                Text("Assigned: ${buyer.assignedAgent} • ${buyer.status} Buyer", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              StatusPill(text = buyer.status, styleType = buyer.status)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(8.dp))

            BuyerKeyValueRow("Phone", buyer.phone)
            BuyerKeyValueRow("Email", buyer.email)
            BuyerKeyValueRow("Budget Range", "${buyer.budgetMin} – ${buyer.budgetMax}")
            BuyerKeyValueRow("Preferred Locations", buyer.preferredLocations)
            BuyerKeyValueRow("Requirement", buyer.requirementSummary)

            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropSecondaryButton(text = "Add Note", onClick = { showAddNoteDialog = true }, modifier = Modifier.weight(1f))
              AirPropPrimaryButton(text = "Schedule Visit", onClick = onScheduleVisitClick, modifier = Modifier.weight(1f))
            }
          }

          // Interested Properties Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Interested Properties", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropFieldBg,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PropertyIllustrationThumbnail(isVilla = buyer.interestedPropertyTitle.contains("Villa", ignoreCase = true))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(buyer.interestedPropertyTitle, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text(buyer.interestedPropertyMeta, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(buyer.interestedPropertyStatus, style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
                }
              }
            }
          }

          // Recent Activity Card
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Recent Activity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("Full History", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable { onFullHistoryClick(buyer.id) })
            }
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              if (buyerComms.isNotEmpty()) {
                buyerComms.take(3).forEach { rec ->
                  ActivityPreviewBox(title = rec.commType, detail = rec.summary, date = AirPropDateTime.formatDateOrOriginal(rec.dateLabel))
                }
              } else {
                ActivityPreviewBox("Site Visit Completed", "${buyer.interestedPropertyTitle} • Positive feedback on layout", AirPropDateTime.formatDate(today.minusDays(11)))
                ActivityPreviewBox("Follow-up Call", "By ${buyer.assignedAgent} • Shared floor plan & payment schedule", AirPropDateTime.formatDate(today.minusDays(13)))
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
private fun BuyerKeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy, textAlign = TextAlign.End)
  }
}

@Composable
fun ActivityPreviewBox(title: String, detail: String, date: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
        Text(date, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      }
      Spacer(modifier = Modifier.height(3.dp))
      Text(detail, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
    }
  }
}

// 11. Create / Edit Buyer Screen
@Composable
fun EditBuyerScreen(
  formState: EditBuyerFormState,
  onUpdate: ((EditBuyerFormState) -> EditBuyerFormState) -> Unit,
  onSaveClick: () -> Unit,
  onCancelClick: () -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) onUpdate { it.copy(profilePhotoUri = uri.toString()) }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(title = "Create / Edit Buyer", onBackClick = onCancelClick)
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.BUYERS, onSelectTab = onSelectClientTab)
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
            Box(modifier = Modifier.padding(bottom = 12.dp)) {
              ErrorBanner(formState.errorMessage ?: "")
            }
          }

          AirPropCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (formState.profilePhotoUri.isNotBlank()) {
                AsyncImage(
                  model = formState.profilePhotoUri,
                  contentDescription = "Buyer profile photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(64.dp).clip(CircleShape),
                )
              } else {
                InitialsAvatar(
                  initials = formState.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString(""),
                  bgColor = AirPropBlue,
                  size = 64.dp,
                )
              }
              AirPropSecondaryButton(
                text = "Change Profile Photo",
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.fullName,
              onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
              label = "Full Name",
              placeholder = "e.g. Ananya Sharma",
              required = true,
              testTag = "edit_buyer_name_input",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.phone,
              onValueChange = { v -> onUpdate { it.copy(phone = v) } },
              label = "Phone Number (+91)",
              placeholder = "+91 98201 55410",
              required = true,
              keyboardType = KeyboardType.Phone,
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.email,
              onValueChange = { v -> onUpdate { it.copy(email = v) } },
              label = "Email Address",
              placeholder = "ananya.sharma@mail.in",
              required = true,
              keyboardType = KeyboardType.Email,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.budgetMin,
                onValueChange = { v -> onUpdate { it.copy(budgetMin = v) } },
                label = "Budget Min (₹)",
                placeholder = "₹2.8 Cr",
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.budgetMax,
                onValueChange = { v -> onUpdate { it.copy(budgetMax = v) } },
                label = "Budget Max (₹)",
                placeholder = "₹3.5 Cr",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.preferredLocations,
              onValueChange = { v -> onUpdate { it.copy(preferredLocations = v) } },
              label = "Preferred Locations",
              placeholder = "Bandra West, Khar West",
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.propertyType,
                options = listOf("3 BHK Apartment", "2 BHK Apartment", "Villa", "Penthouse", "Commercial"),
                onOptionSelected = { v -> onUpdate { it.copy(propertyType = v) } },
                label = "Property Type",
                placeholder = "Select type",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.assignedAgent,
                options = listOf("Rahul Kumar", "Priya Nair", "Sara Lin", "Alex Mercer"),
                onOptionSelected = { v -> onUpdate { it.copy(assignedAgent = v) } },
                label = "Assigned Agent",
                placeholder = "Select agent",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.notes,
              onValueChange = { v -> onUpdate { it.copy(notes = v) } },
              label = "Notes",
              placeholder = "Prefers higher floor with 2 covered parking slots.",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropSecondaryButton(text = "Cancel", onClick = onCancelClick, modifier = Modifier.weight(1f))
              AirPropPrimaryButton(
                text = "Save Buyer",
                onClick = onSaveClick,
                modifier = Modifier.weight(1f),
                testTag = "save_buyer_button",
              )
            }
          }
        }
      }
    }
  }
}
