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
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CommunicationRecordEntity
import com.example.data.SellerEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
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
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import coil.compose.AsyncImage
import com.example.util.AirPropDateTime
import com.example.util.rememberCurrentDate

// 12. Seller Listing Screen
@Composable
fun SellerListingScreen(
  sellers: List<SellerEntity>,
  onBackClick: () -> Unit,
  onOpenBuyers: () -> Unit,
  onAddSellerClick: () -> Unit,
  onViewProfile: (Int) -> Unit,
  onOpenCommLog: (Int) -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var typeFilter by remember { mutableStateOf("All Property Types") }

  val filteredSellers = remember(sellers, searchQuery, statusFilter, typeFilter) {
    sellers.filter { s ->
      val q = searchQuery.trim()
      val matchesSearch = q.isBlank() ||
        s.fullName.contains(q, ignoreCase = true) ||
        s.phone.contains(q, ignoreCase = true) ||
        s.email.contains(q, ignoreCase = true) ||
        s.city.contains(q, ignoreCase = true)
      val matchesStatus = statusFilter == "All Statuses" || s.verificationStatus.equals(statusFilter, ignoreCase = true)
      val matchesType = typeFilter == "All Property Types" || s.category.equals(typeFilter, ignoreCase = true)
      matchesSearch && matchesStatus && matchesType
    }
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
            Spacer(modifier = Modifier.width(12.dp))
            Text("Sellers", style = MaterialTheme.typography.titleLarge, color = AirPropNavy, modifier = Modifier.weight(1f))
            HeaderPillAction(text = "Buyers", onClick = onOpenBuyers)
            Spacer(modifier = Modifier.width(8.dp))
            HeaderPillAction(
              text = "Add",
              onClick = onAddSellerClick,
              isPrimary = true,
              leadingIcon = { Icon(Icons.Outlined.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp)) },
            )
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.SELLERS, onSelectTab = onSelectClientTab)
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
            onQueryChange = { searchQuery = it },
            placeholder = "Search seller, phone, property...",
            testTag = "sellers_search_input",
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactFilterDropdown(
              value = statusFilter,
              options = listOf("All Statuses", "Verified", "Pending", "Inactive"),
              onSelected = { statusFilter = it },
              modifier = Modifier.weight(1f),
            )
            CompactFilterDropdown(
              value = typeFilter,
              options = listOf("All Property Types", "Residential", "Commercial"),
              onSelected = { typeFilter = it },
              modifier = Modifier.weight(1f),
            )
          }

          filteredSellers.forEach { seller ->
            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(seller.fullName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                  Text("${seller.listedPropertiesCount} Listed Properties • ${seller.category}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                }
                StatusPill(text = seller.verificationStatus, styleType = seller.verificationStatus)
              }

              Spacer(modifier = Modifier.height(10.dp))
              HorizontalDivider(color = AirPropBorder)
              Spacer(modifier = Modifier.height(10.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(seller.phone, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                Text("Agent: ${seller.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              Spacer(modifier = Modifier.height(3.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(seller.email, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text("${seller.inquiriesCount} Inquiries", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = AirPropNavy)
              }

              Spacer(modifier = Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  onClick = { onViewProfile(seller.id) },
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropSurface,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.weight(1f).height(40.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("View Profile", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
                  }
                }

                Button(
                  onClick = { onOpenCommLog(seller.id) },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = AirPropBlue, contentColor = Color.White),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.weight(1f).height(40.dp),
                ) {
                  Text("Comm Log", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }
  }
}

// 13. Seller Profile Screen
@Composable
fun SellerProfileScreen(
  seller: SellerEntity?,
  commRecords: List<CommunicationRecordEntity>,
  onBackClick: () -> Unit,
  onEditClick: (SellerEntity) -> Unit,
  onViewAllCommClick: (Int) -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  val today = rememberCurrentDate()
  if (seller == null) return

  val sellerComms = commRecords.filter { it.entityType == "Seller" && it.entityId == seller.id }
  val initials = seller.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("").ifBlank { "SL" }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Seller Profile",
        subtitle = "Seller ${seller.sellerCode}",
        onBackClick = onBackClick,
        trailingContent = {
          HeaderPillAction(text = "Edit", onClick = { onEditClick(seller) })
        },
      )
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.SELLERS, onSelectTab = onSelectClientTab)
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
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              InitialsAvatar(initials = initials, bgColor = AirPropNavy, size = 48.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(seller.fullName, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
                Text("Property Owner • Assigned: ${seller.assignedAgent}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              StatusPill(text = seller.verificationStatus, styleType = seller.verificationStatus)
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = AirPropBorder)
            Spacer(modifier = Modifier.height(8.dp))

            SellerKeyValueRow("Phone", seller.phone)
            SellerKeyValueRow("Email", seller.email)
            SellerKeyValueRow("City", seller.city)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Listed Properties (${seller.listedPropertiesCount})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))

            ListedPropertyCardRow(
              title = "The Meridian Loft 12A",
              meta = "Bandra West • ₹3.25 Cr",
              statusText = "Verified • 9 Site Visits",
              isVilla = false,
            )
            Spacer(modifier = Modifier.height(10.dp))
            ListedPropertyCardRow(
              title = "Oakridge Garden Villa",
              meta = "Juhu • ₹7.80 Cr",
              statusText = "Verified • 5 Site Visits",
              isVilla = true,
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Communication & Deals", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text("View All", style = MaterialTheme.typography.labelMedium, color = AirPropBlue, modifier = Modifier.clickable { onViewAllCommClick(seller.id) })
            }
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              if (sellerComms.isNotEmpty()) {
                sellerComms.take(2).forEach { rec ->
                  ActivityPreviewBox(title = rec.commType, detail = rec.summary, date = AirPropDateTime.formatDateOrOriginal(rec.dateLabel))
                }
              } else {
                ActivityPreviewBox("Offer Review Call", "Discussed ₹3.15 Cr offer from Ananya Sharma", AirPropDateTime.formatDate(today.minusDays(10)))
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
private fun SellerKeyValueRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy, textAlign = TextAlign.End)
  }
}

@Composable
private fun ListedPropertyCardRow(
  title: String,
  meta: String,
  statusText: String,
  isVilla: Boolean,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
      PropertyIllustrationThumbnail(isVilla = isVilla)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
        Text(meta, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        Text(statusText, style = MaterialTheme.typography.labelMedium, color = AirPropSuccessText)
      }
    }
  }
}

// 14. Create / Edit Seller Screen
@Composable
fun EditSellerScreen(
  formState: EditSellerFormState,
  onUpdate: ((EditSellerFormState) -> EditSellerFormState) -> Unit,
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
      PartnerSubPageTopBar(title = "Create / Edit Seller", onBackClick = onCancelClick)
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = ClientNavTab.SELLERS, onSelectTab = onSelectClientTab)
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
                  contentDescription = "Seller profile photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(64.dp).clip(CircleShape),
                )
              } else {
                InitialsAvatar(
                  initials = formState.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString(""),
                  bgColor = AirPropNavy,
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
              label = "Seller / Owner Name",
              placeholder = "e.g. Vikram Singhania",
              required = true,
              testTag = "edit_seller_name_input",
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.phone,
              onValueChange = { v -> onUpdate { it.copy(phone = v) } },
              label = "Phone Number (+91)",
              placeholder = "+91 98209 33100",
              required = true,
              keyboardType = KeyboardType.Phone,
            )
            Spacer(modifier = Modifier.height(14.dp))
            AirPropTextField(
              value = formState.email,
              onValueChange = { v -> onUpdate { it.copy(email = v) } },
              label = "Email Address",
              placeholder = "vikram.s@singhania.in",
              required = true,
              keyboardType = KeyboardType.Email,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.city,
                onValueChange = { v -> onUpdate { it.copy(city = v) } },
                label = "City",
                placeholder = "Mumbai",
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
              value = formState.mandateNotes,
              onValueChange = { v -> onUpdate { it.copy(mandateNotes = v) } },
              label = "Ownership & Mandate Notes",
              placeholder = "Exclusive 90-day mandate for The Meridian Loft 12A.",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              AirPropSecondaryButton(text = "Cancel", onClick = onCancelClick, modifier = Modifier.weight(1f))
              AirPropPrimaryButton(
                text = "Save Seller",
                onClick = onSaveClick,
                modifier = Modifier.weight(1f),
                testTag = "save_seller_button",
              )
            }
          }
        }
      }
    }
  }
}

// 15. Communication History / Log Screen
@Composable
fun CommunicationLogScreen(
  entityType: String,
  entityId: Int,
  entityName: String,
  entityCode: String,
  records: List<CommunicationRecordEntity>,
  formState: CommunicationFormState,
  onUpdateForm: ((CommunicationFormState) -> CommunicationFormState) -> Unit,
  onAddRecord: (String, Int) -> Unit,
  onBackClick: () -> Unit,
  onSelectClientTab: (ClientNavTab) -> Unit,
) {
  val today = rememberCurrentDate()
  var selectedFilter by remember { mutableStateOf("All") }

  val entityRecords = records.filter { it.entityType.equals(entityType, ignoreCase = true) && it.entityId == entityId }
  val filtered = when (selectedFilter) {
    "Calls" -> entityRecords.filter { it.commType.contains("Call", ignoreCase = true) }
    "Meetings" -> entityRecords.filter { it.commType.contains("Meeting", ignoreCase = true) }
    "Messages" -> entityRecords.filter { it.commType.contains("Message", ignoreCase = true) }
    "Emails" -> entityRecords.filter { it.commType.contains("Email", ignoreCase = true) }
    else -> entityRecords
  }

  val activeTab = if (entityType.equals("Seller", ignoreCase = true)) ClientNavTab.SELLERS else ClientNavTab.BUYERS

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Communication Log",
        subtitle = "$entityName • $entityType $entityCode",
        onBackClick = onBackClick,
      )
    },
    bottomBar = {
      ClientBottomNavBar(currentTab = activeTab, onSelectTab = onSelectClientTab)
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
          AnimatedVisibility(visible = formState.errorMessage != null) {
            ErrorBanner(formState.errorMessage ?: "")
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Log Communication", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CompactFilterDropdown(
                value = formState.type,
                options = listOf("Phone Call", "Meeting", "Message", "Email"),
                onSelected = { v -> onUpdateForm { it.copy(type = v) } },
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                onValueChange = { v -> onUpdateForm { it.copy(date = v) } },
                label = "",
                value = formState.date.ifBlank { AirPropDateTime.formatDate(today) },
                placeholder = AirPropDateTime.formatDate(today),
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            AirPropTextField(
              value = formState.summary,
              onValueChange = { v -> onUpdateForm { it.copy(summary = v) } },
              label = "",
              placeholder = "Add call summary or follow-up notes...",
              singleLine = false,
              minLines = 3,
              testTag = "comm_summary_input",
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropPrimaryButton(
              text = "Add Record",
              onClick = { onAddRecord(entityType, entityId) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "comm_add_record_button",
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Calls", "Meetings", "Messages", "Emails").forEach { filter ->
              val active = selectedFilter == filter
              Surface(
                onClick = { selectedFilter = filter },
                shape = RoundedCornerShape(999.dp),
                color = if (active) AirPropNavy else AirPropSurface,
                border = if (active) null else BorderStroke(1.dp, AirPropBorder),
              ) {
                Text(
                  text = filter,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (active) Color.White else AirPropTextSecondary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
          }

          filtered.forEach { rec ->
            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                StatusPill(text = rec.commType, styleType = rec.commType)
                Text(rec.dateLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(rec.summary, style = MaterialTheme.typography.bodyLarge, color = AirPropNavy)
              Spacer(modifier = Modifier.height(6.dp))
              val footer = if (rec.nextFollowUpHint.isNotBlank()) {
                "By ${rec.loggedBy} • ${rec.nextFollowUpHint}"
              } else {
                "By ${rec.loggedBy}"
              }
              Text(footer, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }
  }
}
