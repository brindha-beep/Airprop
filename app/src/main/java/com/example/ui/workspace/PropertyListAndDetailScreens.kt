package com.example.ui.workspace

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.AddHomeWork
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.PropertyActivityEntity
import com.example.data.PropertyDocumentEntity
import com.example.data.PropertyEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropAmberBg
import com.example.ui.components.AirPropAmberBorder
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSearchField
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.HeaderPillAction
import com.example.ui.components.ImageViewerDialog
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.PropertyHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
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
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextSecondary

// Screen 1: Property Listing
@Composable
fun PropertyListingScreen(
  properties: List<PropertyEntity>,
  onBackClick: () -> Unit,
  onAddPropertyClick: () -> Unit,
  onOpenSearchFilters: () -> Unit,
  onOpenBuyerMatching: () -> Unit,
  onOpenVerificationQueue: (Int) -> Unit,
  onPropertyClick: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All Statuses") }
  var typeFilter by remember { mutableStateOf("All Types") }
  var sortOrder by remember { mutableStateOf("Date: Newest") }

  val filteredProperties = remember(properties, searchQuery, statusFilter, typeFilter, sortOrder) {
    val q = searchQuery.trim().lowercase()
    val list = properties.filter { p ->
      val matchesQ = q.isEmpty() ||
        p.title.lowercase().contains(q) ||
        p.neighborhood.lowercase().contains(q) ||
        p.ownerName.lowercase().contains(q) ||
        p.propertyCode.lowercase().contains(q)
      val matchesStatus = statusFilter == "All Statuses" || p.availabilityStatus.equals(statusFilter, ignoreCase = true)
      val matchesType = typeFilter == "All Types" || p.propertyType.equals(typeFilter, ignoreCase = true)
      matchesQ && matchesStatus && matchesType
    }
    when (sortOrder) {
      "Date: Oldest" -> list.sortedBy { it.createdAt }
      "Title A–Z" -> list.sortedBy { it.title }
      else -> list.sortedByDescending { it.createdAt }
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
              modifier = Modifier.size(40.dp).testTag("property_list_back"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            AirPropLogoBox(size = 30.dp, cornerRadius = 8.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Properties",
              style = MaterialTheme.typography.titleLarge,
              color = AirPropNavy,
              modifier = Modifier.weight(1f),
              maxLines = 1,
            )
            HeaderPillAction(
              text = "Add Property",
              onClick = onAddPropertyClick,
              isPrimary = true,
              leadingIcon = {
                Icon(Icons.Outlined.AddHomeWork, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              },
              modifier = Modifier.testTag("property_list_add_btn"),
            )
          }
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
        }
      }
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.PROPERTIES,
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
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AirPropSearchField(
              query = searchQuery,
              onQueryChange = { searchQuery = it },
              placeholder = "Search title, location, owner...",
              modifier = Modifier.weight(1f),
              testTag = "property_search_input",
            )
            Surface(
              onClick = onOpenSearchFilters,
              shape = RoundedCornerShape(12.dp),
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.size(48.dp).testTag("property_filter_shortcut_btn"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Tune, contentDescription = "Search and Filters", tint = AirPropNavy, modifier = Modifier.size(20.dp))
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickShortcutCard(
              icon = Icons.Outlined.ManageSearch,
              title = "Search & Filters",
              subtitle = "BHK, budget, area",
              onClick = onOpenSearchFilters,
              modifier = Modifier.weight(1f).testTag("property_card_search_filters"),
            )
            QuickShortcutCard(
              icon = Icons.Outlined.Handshake,
              title = "Buyer Matching",
              subtitle = "Match requirements",
              onClick = onOpenBuyerMatching,
              modifier = Modifier.weight(1f).testTag("property_card_buyer_matching"),
            )
          }

          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FilterList, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filter & Sort", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.clickable { statusFilter = statusFilter },
                ) {
                  Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = AirPropBlue, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(3.dp))
                  Text("Refresh", style = MaterialTheme.typography.labelSmall, color = AirPropBlue)
                }
                Text(
                  text = "Reset",
                  style = MaterialTheme.typography.labelSmall,
                  color = AirPropTextSecondary,
                  modifier = Modifier.clickable {
                    searchQuery = ""
                    statusFilter = "All Statuses"
                    typeFilter = "All Types"
                    sortOrder = "Date: Newest"
                  },
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SmallDropdownChip(
                value = statusFilter,
                options = listOf("All Statuses", "Available", "Reserved", "Sold", "Rented"),
                onSelected = { statusFilter = it },
              )
              SmallDropdownChip(
                value = typeFilter,
                options = listOf("All Types", "Apartment", "Villa", "Penthouse", "Commercial"),
                onSelected = { typeFilter = it },
              )
              SmallDropdownChip(
                value = sortOrder,
                options = listOf("Date: Newest", "Date: Oldest", "Title A–Z"),
                onSelected = { sortOrder = it },
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Showing ${filteredProperties.size} properties",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
              val targetPropId = properties.firstOrNull { !it.verificationStatus.equals("Verified", ignoreCase = true) }?.id
                ?: properties.firstOrNull()?.id ?: 1
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenVerificationQueue(targetPropId) },
              ) {
                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Verification Queue", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
              }
            }
          }

          filteredProperties.forEach { prop ->
            AirPropCard(
              contentPadding = PaddingValues(12.dp),
              modifier = Modifier
                .clickable { onPropertyClick(prop.id) }
                .testTag("property_card_${prop.id}"),
            ) {
              val firstPhoto = prop.photoUrisCsv.split(",").firstOrNull { it.isNotBlank() } ?: ""
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(136.dp),
              ) {
                PropertyHeroBanner(
                  propertyType = prop.propertyType,
                  photoUri = firstPhoto,
                  modifier = Modifier.fillMaxSize(),
                )
                Row(
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  StatusPill(text = prop.availabilityStatus, styleType = prop.availabilityStatus)
                  StatusPill(text = prop.verificationStatus, styleType = prop.verificationStatus)
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropNavy.copy(alpha = 0.88f),
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                ) {
                  Text(
                    text = prop.priceCrShort.ifBlank { prop.priceDisplay },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Text(prop.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Spacer(modifier = Modifier.height(3.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(prop.neighborhood, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaChip(prop.propertyType)
                MetaChip("${prop.bedrooms} • ${prop.areaSqFt}")
              }
              Spacer(modifier = Modifier.height(8.dp))
              HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Owner: ${prop.ownerName}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                Text("Agent: ${prop.assignedAgent}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = AirPropNavy)
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 2: Property Details
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailsScreen(
  property: PropertyEntity?,
  documents: List<PropertyDocumentEntity>,
  activities: List<PropertyActivityEntity>,
  onBackClick: () -> Unit,
  onEditClick: (PropertyEntity) -> Unit,
  onOpenVerification: (Int) -> Unit,
  onOpenBuyerMatching: () -> Unit,
  onScheduleVisit: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var showFullScreenPhoto by remember { mutableStateOf(false) }
  var selectedThumbIdx by remember { mutableIntStateOf(0) }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Property Details",
        onBackClick = onBackClick,
        trailingContent = {
          if (property != null) {
            HeaderPillAction(
              text = "Edit",
              onClick = { onEditClick(property) },
              isPrimary = true,
              leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp)) },
              modifier = Modifier.testTag("property_details_edit_btn"),
            )
          }
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.PROPERTIES,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (property == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("Property not found.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val propDocs = documents.filter { it.propertyId == property.id }.ifEmpty { documents.take(4) }
    val propActs = activities.filter { it.propertyId == property.id }.ifEmpty { activities }
    val photos = property.photoUrisCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    if (showFullScreenPhoto && photos.isNotEmpty()) {
      ImageViewerDialog(
        images = photos,
        initialIndex = selectedThumbIdx,
        title = property.title,
        onDismiss = { showFullScreenPhoto = false },
      )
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Gallery Hero Card
          AirPropCard(contentPadding = PaddingValues(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
              PropertyHeroBanner(
                propertyType = property.propertyType,
                photoUri = photos.getOrNull(selectedThumbIdx) ?: "",
                modifier = Modifier.fillMaxSize(),
              )
              Row(
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                StatusPill(text = property.availabilityStatus, styleType = property.availabilityStatus)
                StatusPill(text = property.verificationStatus, styleType = property.verificationStatus)
              }
              if (photos.isNotEmpty()) {
                Surface(
                  onClick = { showFullScreenPhoto = true },
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropNavy.copy(alpha = 0.85f),
                  modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                ) {
                  Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Fullscreen, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Full Screen", style = MaterialTheme.typography.labelSmall, color = Color.White)
                  }
                }
                Surface(
                  onClick = { showFullScreenPhoto = true },
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropNavy.copy(alpha = 0.82f),
                  modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                ) {
                  Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Zoom", style = MaterialTheme.typography.labelSmall, color = Color.White)
                  }
                }
              }
              if (photos.isNotEmpty()) Surface(
                shape = RoundedCornerShape(8.dp),
                color = AirPropNavy.copy(alpha = 0.82f),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
              ) {
                Text(
                  text = "${selectedThumbIdx + 1} / ${photos.size}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              for (idx in photos.indices) {
                val active = idx == selectedThumbIdx
                Surface(
                  onClick = { selectedThumbIdx = idx },
                  shape = RoundedCornerShape(8.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(if (active) 1.6.dp else 1.dp, if (active) AirPropBlue else AirPropBorder),
                  modifier = Modifier.weight(1f).height(44.dp),
                ) {
                  AsyncImage(
                    model = photos[idx],
                    contentDescription = "Property photo ${idx + 1}",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
              }
            }
            if (photos.isEmpty()) {
              Text(
                "No original property photos have been uploaded.",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
                modifier = Modifier.padding(top = 4.dp),
              )
            }
          }

          // Property Summary & Quick Links
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("ID: ${property.propertyCode}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AirPropBlue)
                Spacer(modifier = Modifier.height(3.dp))
                Text(property.title, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(property.priceCrShort.ifBlank { property.priceDisplay }, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
                Text(property.pricePerSqFt, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
              Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(15.dp).padding(top = 2.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(property.address.ifBlank { property.neighborhood }, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ActionPillButton(
                icon = Icons.Outlined.Schedule,
                text = "Verification: ${property.verificationStatus}",
                onClick = { onOpenVerification(property.id) },
                tint = if (property.verificationStatus == "Verified") AirPropSuccessText else AirPropAmber,
              )
              ActionPillButton(
                icon = Icons.Outlined.Sell,
                text = "Match Buyers",
                onClick = onOpenBuyerMatching,
                tint = AirPropBlue,
              )
              ActionPillButton(
                icon = Icons.Outlined.CalendarToday,
                text = "Schedule Visit",
                onClick = { onScheduleVisit(property.id) },
                tint = AirPropNavy,
              )
            }
          }

          // Type & Specifications
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.Straighten, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Type & Specifications", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              SpecGridTile("Property Type", property.propertyType, Modifier.weight(1f))
              SpecGridTile("Configuration", "${property.bedrooms} + Study", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              SpecGridTile("Carpet Area", property.areaSqFt, Modifier.weight(1f))
              SpecGridTile("Floor", property.floorLabel, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              SpecGridTile("Facing", property.facing, Modifier.weight(1f))
              SpecGridTile("Parking & Furnishing", property.parkingLabel, Modifier.weight(1f))
            }
          }

          // Ownership & Assignment
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.Badge, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Ownership & Assignment", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            }
            Spacer(modifier = Modifier.height(10.dp))
            KeyValRow("Ownership Type", property.ownershipType)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Property Source", property.propertySource)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Owner Name", property.ownerName)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Owner Contact", property.ownerContact, valueColor = AirPropBlue)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Owner Email", property.ownerEmail)
            HorizontalDivider(color = AirPropBorder)
            KeyValRow("Assigned Employee", "${property.assignedAgent} (Senior RM)")
          }

          // Available Documents
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Available Documents", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              }
              Text(
                text = "Manage",
                style = MaterialTheme.typography.labelMedium,
                color = AirPropBlue,
                modifier = Modifier.clickable { onOpenVerification(property.id) },
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            propDocs.forEach { doc ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = AirPropFieldBg,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Outlined.Description, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(17.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(doc.fileName, style = MaterialTheme.typography.bodyMedium, color = AirPropNavy, modifier = Modifier.weight(1f))
                  StatusPill(text = doc.status, styleType = doc.status)
                }
              }
            }
          }

          // Activity & Change History
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.History, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Activity & Change History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            }
            Spacer(modifier = Modifier.height(12.dp))
            propActs.forEach { act ->
              val dotColor = when (act.dotColorType) {
                "green" -> AirPropSuccess
                "blue" -> AirPropBlue
                else -> AirPropTextSecondary
              }
              Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                Box(
                  modifier = Modifier
                    .padding(top = 5.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(act.title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  Text(act.subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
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

// Screen 3: Edit Property
@Composable
fun EditPropertyScreen(
  property: PropertyEntity?,
  formState: EditPropertyFormState,
  onUpdate: ((EditPropertyFormState) -> EditPropertyFormState) -> Unit,
  onAddPhotoUri: (String) -> Unit,
  onSaveClick: (PropertyEntity) -> Unit,
  onCancelClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
  isSaving: Boolean = false,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onAddPhotoUri(uri.toString())
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Edit Property",
        onBackClick = onCancelClick,
        trailingContent = {
          StatusPill(text = formState.propertyCode.ifBlank { "PROP-MUM-1042" }, styleType = "default")
        },
      )
    },
    bottomBar = {
      MainAnalyticsBottomNavBar(
        currentTab = MainAnalyticsTab.PROPERTIES,
        onSelectTab = onSelectMainTab,
      )
    },
  ) { innerPadding ->
    if (property == null) {
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
        Text("No property selected.", color = AirPropTextSecondary)
      }
      return@Scaffold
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (!formState.errorMessage.isNullOrBlank()) {
            ErrorBanner(formState.errorMessage)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Basic Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.title,
              onValueChange = { v -> onUpdate { it.copy(title = v) } },
              label = "Property Name",
              placeholder = "The Meridian Loft — Unit 14B",
              required = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.description,
              onValueChange = { v -> onUpdate { it.copy(description = v) } },
              label = "Description",
              placeholder = "Describe highlights, view, amenities...",
              singleLine = false,
              minLines = 3,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.propertyType,
                options = listOf("Apartment", "Villa", "Penthouse", "Commercial", "Plot"),
                onOptionSelected = { v -> onUpdate { it.copy(propertyType = v) } },
                label = "Property Type",
                placeholder = "Apartment",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.listingStatus,
                options = listOf("Available", "Reserved", "Sold", "Rented"),
                onOptionSelected = { v -> onUpdate { it.copy(listingStatus = v) } },
                label = "Listing Status",
                placeholder = "Available",
                modifier = Modifier.weight(1f),
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Location & Pricing", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.localityCity,
              onValueChange = { v -> onUpdate { it.copy(localityCity = v) } },
              label = "Locality / City",
              placeholder = "Bandra West, Mumbai",
              required = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.fullAddress,
              onValueChange = { v -> onUpdate { it.copy(fullAddress = v) } },
              label = "Full Address",
              placeholder = "14B, Pali Hill Road, Bandra West, Mumbai",
              required = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            AirPropTextField(
              value = formState.askingPrice,
              onValueChange = { v -> onUpdate { it.copy(askingPrice = v) } },
              label = "Asking Price (₹ INR)",
              placeholder = "3,45,00,000",
              leadingTextPrefix = "₹",
              keyboardType = KeyboardType.Number,
              required = true,
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Area & Specifications", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.carpetArea,
                onValueChange = { v -> onUpdate { it.copy(carpetArea = v) } },
                label = "Carpet Area (sq.ft)",
                placeholder = "1850",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.configuration,
                options = listOf("2 BHK", "3 BHK", "4 BHK", "Grade-A"),
                onOptionSelected = { v -> onUpdate { it.copy(configuration = v) } },
                label = "Configuration",
                placeholder = "3 BHK",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.floorLabel,
                onValueChange = { v -> onUpdate { it.copy(floorLabel = v) } },
                label = "Floor",
                placeholder = "14th of 22",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.furnishing,
                options = listOf("Semi-Furnished", "Fully Furnished", "Unfurnished"),
                onOptionSelected = { v -> onUpdate { it.copy(furnishing = v) } },
                label = "Furnishing",
                placeholder = "Semi-Furnished",
                modifier = Modifier.weight(1f),
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Ownership & Source", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = formState.ownershipType,
                options = listOf("Freehold", "Leasehold", "Co-operative Society"),
                onOptionSelected = { v -> onUpdate { it.copy(ownershipType = v) } },
                label = "Ownership Type",
                placeholder = "Freehold",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = formState.propertySource,
                options = listOf("Direct Owner", "Channel Partner", "Builder Inventory", "Corporate Mandate"),
                onOptionSelected = { v -> onUpdate { it.copy(propertySource = v) } },
                label = "Property Source",
                placeholder = "Direct Owner",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropTextField(
                value = formState.ownerName,
                onValueChange = { v -> onUpdate { it.copy(ownerName = v) } },
                label = "Owner Name",
                placeholder = "Rajeshwar Kulkarni",
                modifier = Modifier.weight(1f),
              )
              AirPropTextField(
                value = formState.ownerPhone,
                onValueChange = { v -> onUpdate { it.copy(ownerPhone = v) } },
                label = "Owner Phone",
                placeholder = "+91 98204 51120",
                keyboardType = KeyboardType.Phone,
                modifier = Modifier.weight(1f),
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Property Photos", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              for (i in 0 until 2) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.weight(1f).height(64.dp),
                ) {
                  val uri = formState.photoUris.getOrNull(i)
                  if (uri != null) {
                    AsyncImage(model = uri, contentDescription = "Property photo", modifier = Modifier.fillMaxSize())
                  } else {
                    PropertyHeroBanner(propertyType = formState.propertyType, modifier = Modifier.fillMaxSize())
                  }
                }
              }
              Surface(
                onClick = {
                  photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(10.dp),
                color = AirPropBlueTint,
                border = BorderStroke(1.dp, AirPropBlue.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f).height(64.dp),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  verticalArrangement = Arrangement.Center,
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Add Photo", tint = AirPropBlue, modifier = Modifier.size(20.dp))
                  Text("Add Photo", style = MaterialTheme.typography.labelSmall, color = AirPropBlue)
                }
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("${maxOf(2, formState.photoUris.size)} photos attached", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Text("Property Documents", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Title Deed", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            Spacer(modifier = Modifier.height(6.dp))
            BrowseUploadRow(
              label = "Upload Title Deed",
              onBrowseClick = {
                onUpdate { it.copy(titleDeedFileName = "Title_Deed_Verified_${property.propertyCode}.pdf") }
              },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("${formState.titleDeedFileName} linked", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)

            Spacer(modifier = Modifier.height(12.dp))
            Text("RERA & Floor Plan", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            Spacer(modifier = Modifier.height(6.dp))
            BrowseUploadRow(
              label = "Upload RERA or Floor Plan",
              onBrowseClick = {
                onUpdate { it.copy(reraPlanCountLabel = "4 existing documents linked") }
              },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(formState.reraPlanCountLabel, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AirPropSecondaryButton(
              text = "Cancel",
              onClick = onCancelClick,
              modifier = Modifier.weight(0.42f),
            )
            AirPropPrimaryButton(
              text = if (isSaving) "Uploading & Saving..." else "Save Changes",
              enabled = !isSaving,
              onClick = { onSaveClick(property) },
              leadingContent = if (isSaving) {
                {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                  )
                }
              } else {
                null
              },
              modifier = Modifier.weight(0.58f),
              testTag = "edit_property_save_btn",
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
internal fun QuickShortcutCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(shape = RoundedCornerShape(8.dp), color = AirPropBlueTint, modifier = Modifier.size(32.dp)) {
        Box(contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
internal fun SmallDropdownChip(
  value: String,
  options: List<String>,
  onSelected: (String) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(10.dp),
      color = AirPropSurface,
      border = BorderStroke(1.dp, AirPropBorder),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(value, style = MaterialTheme.typography.labelMedium, color = AirPropNavy, maxLines = 1)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(16.dp))
      }
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(AirPropSurface)) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option, color = if (option == value) AirPropBlue else AirPropTextBody) },
          onClick = { onSelected(option); expanded = false },
        )
      }
    }
  }
}

@Composable
internal fun MetaChip(text: String) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = AirPropNavy,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
internal fun ActionPillButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
  onClick: () -> Unit,
  tint: Color,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = AirPropSurface,
    border = BorderStroke(1.dp, AirPropBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
      Spacer(modifier = Modifier.width(5.dp))
      Text(text, style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
    }
  }
}

@Composable
internal fun SpecGridTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(label, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
      Spacer(modifier = Modifier.height(3.dp))
      Text(value, style = MaterialTheme.typography.labelLarge, color = AirPropNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
internal fun KeyValRow(
  label: String,
  value: String,
  valueColor: Color = AirPropNavy,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary, modifier = Modifier.weight(0.45f))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = valueColor,
      modifier = Modifier.weight(0.55f),
      textAlign = androidx.compose.ui.text.style.TextAlign.End,
    )
  }
}

@Composable
internal fun BrowseUploadRow(
  label: String,
  onBrowseClick: () -> Unit,
) {
  Surface(
    onClick = onBrowseClick,
    shape = RoundedCornerShape(10.dp),
    color = AirPropFieldBg,
    border = BorderStroke(1.dp, AirPropBorder),
    modifier = Modifier.fillMaxWidth().height(48.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = AirPropTextSecondary, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropNavy, modifier = Modifier.weight(1f))
      Text("Browse", style = MaterialTheme.typography.labelLarge, color = AirPropBlue)
    }
  }
}
