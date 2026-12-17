package com.example.ui.workspace

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BuyerEntity
import com.example.data.PropertyDocumentEntity
import com.example.data.PropertyEntity
import com.example.ui.components.AirPropAmber
import com.example.ui.components.AirPropAmberBg
import com.example.ui.components.AirPropAmberBorder
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.MainAnalyticsBottomNavBar
import com.example.ui.components.MainAnalyticsTab
import com.example.ui.components.PartnerSubPageTopBar
import com.example.ui.components.PropertyHeroBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

// Screen 4: Property Search & Filters
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertySearchFiltersScreen(
  properties: List<PropertyEntity>,
  onBackClick: () -> Unit,
  onOpenFullList: () -> Unit,
  onOpenPropertyDetails: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  var keyword by remember { mutableStateOf("") }
  var locationQuery by remember { mutableStateOf("") }
  var showMapPresets by remember { mutableStateOf(false) }
  var propertyType by remember { mutableStateOf("Any Type") }
  var priceRange by remember { mutableStateOf("Any Budget") }
  var bhkConfig by remember { mutableStateOf("Any") }
  var propertyStatus by remember { mutableStateOf("All Statuses") }
  var availability by remember { mutableStateOf("Any Time") }

  val filtered = remember(properties, keyword, locationQuery, propertyType, priceRange, bhkConfig, propertyStatus, availability) {
    val k = keyword.trim().lowercase()
    val loc = locationQuery.trim().lowercase()
    properties.filter { p ->
      val matchKey = k.isEmpty() || p.title.lowercase().contains(k) || p.description.lowercase().contains(k) || p.neighborhood.lowercase().contains(k)
      val matchLoc = loc.isEmpty() || p.neighborhood.lowercase().contains(loc) || p.city.lowercase().contains(loc) || p.address.lowercase().contains(loc)
      val matchType = propertyType == "Any Type" || p.propertyType.equals(propertyType, ignoreCase = true)
      val matchBhk = bhkConfig == "Any" ||
        (bhkConfig == "Commercial" && p.propertyType.equals("Commercial", ignoreCase = true)) ||
        p.bedrooms.contains(bhkConfig, ignoreCase = true)
      val matchStatus = propertyStatus == "All Statuses" || p.availabilityStatus.equals(propertyStatus, ignoreCase = true)
      val matchAvail = availability == "Any Time" || p.availabilityWindow.equals(availability, ignoreCase = true)
      val matchBudget = when (priceRange) {
        "Under ₹3 Cr" -> p.priceCrShort.contains("2.") || p.priceCrShort.contains("1.")
        "₹3 Cr – ₹5 Cr" -> p.priceCrShort.contains("3.") || p.priceCrShort.contains("4.")
        "Above ₹5 Cr" -> p.priceCrShort.contains("6.") || p.priceCrShort.contains("5.")
        else -> true
      }
      matchKey && matchLoc && matchType && matchBhk && matchStatus && matchAvail && matchBudget
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Search & Filters",
        onBackClick = onBackClick,
        trailingContent = {
          Text(
            text = "Clear All",
            style = MaterialTheme.typography.labelLarge,
            color = AirPropBlue,
            modifier = Modifier
              .clickable {
                keyword = ""
                locationQuery = ""
                propertyType = "Any Type"
                priceRange = "Any Budget"
                bhkConfig = "Any"
                propertyStatus = "All Statuses"
                availability = "Any Time"
              }
              .padding(6.dp),
          )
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
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropTextField(
              value = keyword,
              onValueChange = { keyword = it },
              label = "Keyword or Project Name",
              placeholder = "e.g. Meridian, Worli, Villa...",
              leadingIcon = Icons.Outlined.Search,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Location", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { showMapPresets = !showMapPresets },
              ) {
                Icon(Icons.Outlined.Map, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Choose on Map", style = MaterialTheme.typography.labelMedium, color = AirPropBlue)
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            AirPropTextField(
              value = locationQuery,
              onValueChange = { locationQuery = it },
              label = "",
              placeholder = "Search location (e.g. Bandra, Worli)",
              leadingIcon = Icons.Outlined.LocationOn,
            )
            if (showMapPresets) {
              Spacer(modifier = Modifier.height(8.dp))
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Bandra West", "Worli", "Indiranagar", "Gurugram").forEach { zone ->
                  Surface(
                    onClick = { locationQuery = zone; showMapPresets = false },
                    shape = RoundedCornerShape(999.dp),
                    color = AirPropFieldBg,
                    border = BorderStroke(1.dp, AirPropBorder),
                  ) {
                    Text(zone, style = MaterialTheme.typography.labelSmall, color = AirPropNavy, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                  }
                }
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = propertyType,
                options = listOf("Any Type", "Apartment", "Villa", "Penthouse", "Commercial"),
                onOptionSelected = { propertyType = it },
                label = "Property Type",
                placeholder = "Any Type",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = priceRange,
                options = listOf("Any Budget", "Under ₹3 Cr", "₹3 Cr – ₹5 Cr", "Above ₹5 Cr"),
                onOptionSelected = { priceRange = it },
                label = "Price Range (₹)",
                placeholder = "Any Budget",
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("BHK Configuration", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("Any", "2 BHK", "3 BHK", "4 BHK", "Commercial").forEach { chip ->
                val selected = chip == bhkConfig
                Surface(
                  onClick = { bhkConfig = chip },
                  shape = RoundedCornerShape(999.dp),
                  color = if (selected) AirPropNavy else AirPropSurface,
                  border = if (selected) null else BorderStroke(1.dp, AirPropBorder),
                ) {
                  Text(
                    text = chip,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) Color.White else AirPropNavy,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              AirPropDropdownField(
                value = propertyStatus,
                options = listOf("All Statuses", "Available", "Reserved", "Sold", "Rented"),
                onOptionSelected = { propertyStatus = it },
                label = "Property Status",
                placeholder = "All Statuses",
                modifier = Modifier.weight(1f),
              )
              AirPropDropdownField(
                value = availability,
                options = listOf("Any Time", "Immediate", "Within 30 Days", "Leased"),
                onOptionSelected = { availability = it },
                label = "Availability",
                placeholder = "Any Time",
                modifier = Modifier.weight(1f),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${filtered.size} Matching Properties",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = AirPropNavy,
            )
            Text(
              text = "Open Full List",
              style = MaterialTheme.typography.labelLarge,
              color = AirPropBlue,
              modifier = Modifier.clickable(onClick = onOpenFullList),
            )
          }

          filtered.forEach { prop ->
            AirPropCard(
              contentPadding = PaddingValues(12.dp),
              modifier = Modifier.clickable { onOpenPropertyDetails(prop.id) },
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(64.dp)) {
                  PropertyHeroBanner(
                    propertyType = prop.propertyType,
                    photoUri = prop.photoUrisCsv.split(",").firstOrNull { it.isNotBlank() } ?: "",
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(prop.title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${prop.neighborhood.substringBefore(",")} • ${prop.bedrooms} • ${prop.availabilityWindow}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AirPropTextSecondary,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "${prop.priceCrShort.ifBlank { prop.priceDisplay }} • ${prop.availabilityStatus}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = AirPropBlue,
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

// Screen 5: Property Verification
@Composable
fun PropertyVerificationScreen(
  property: PropertyEntity?,
  documents: List<PropertyDocumentEntity>,
  verificationNotes: String,
  onNotesChange: (String) -> Unit,
  onUploadDocument: (PropertyDocumentEntity, PropertyEntity) -> Unit,
  onUploadVerificationPhoto: (PropertyEntity) -> Unit,
  onEditPropertyClick: (PropertyEntity) -> Unit,
  onSubmitVerification: (PropertyEntity, List<PropertyDocumentEntity>) -> Unit,
  onBackClick: () -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val docPhotoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null && property != null) {
      onUploadVerificationPhoto(property)
    }
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Property Verification",
        onBackClick = onBackClick,
        trailingContent = {
          if (property != null) {
            StatusPill(text = property.verificationStatus, styleType = property.verificationStatus)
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
        Text("No property selected.", color = AirPropTextSecondary)
      }
      return@Scaffold
    }

    val propDocs = documents.filter { it.propertyId == property.id }.ifEmpty { documents.take(4) }
    val verifiedCount = propDocs.count { it.status.equals("Verified", ignoreCase = true) }
    val isAllVerified = property.verificationStatus.equals("Verified", ignoreCase = true)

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
            color = if (isAllVerified) AirPropSuccessBg else AirPropAmberBg,
            border = BorderStroke(1.dp, if (isAllVerified) AirPropSuccessBorder else AirPropAmberBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (isAllVerified) Icons.Outlined.VerifiedUser else Icons.Outlined.Schedule,
                contentDescription = null,
                tint = if (isAllVerified) AirPropSuccessText else AirPropAmber,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isAllVerified) {
                  "All required documents and verification photos are approved."
                } else {
                  "Please upload valid photos for all ${propDocs.size} required documents."
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isAllVerified) AirPropSuccessText else AirPropAmber,
              )
            }
          }

          AirPropCard(contentPadding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(56.dp)) {
                PropertyHeroBanner(propertyType = property.propertyType, modifier = Modifier.fillMaxSize())
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("ID: ${property.propertyCode}", style = MaterialTheme.typography.labelSmall, color = AirPropBlue)
                  Text(
                    text = "Edit Property",
                    style = MaterialTheme.typography.labelMedium,
                    color = AirPropBlue,
                    modifier = Modifier.clickable { onEditPropertyClick(property) },
                  )
                }
                Text(property.title, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Text("${property.neighborhood} • ${property.priceCrShort.ifBlank { property.priceDisplay }}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Linked Property Photos", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(28.dp)) { PropertyHeroBanner(property.propertyType, modifier = Modifier.fillMaxSize()) }
                Box(modifier = Modifier.size(28.dp)) { PropertyHeroBanner(property.propertyType, modifier = Modifier.fillMaxSize()) }
              }
            }
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Verification Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              StatusPill(text = property.verificationStatus, styleType = property.verificationStatus)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Automatically updates to Verified when all required document photos are uploaded and valid.",
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Document Verification", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                  text = "$verifiedCount / ${propDocs.size} Verified",
                  styleType = if (verifiedCount == propDocs.size && propDocs.isNotEmpty()) "verified" else "pending",
                )
                Surface(
                  onClick = {
                    propDocs.firstOrNull { !it.status.equals("Verified", ignoreCase = true) }?.let { onUploadDocument(it, property) }
                  },
                  shape = CircleShape,
                  color = AirPropBlue,
                  modifier = Modifier.size(28.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Add, contentDescription = "Verify next", tint = Color.White, modifier = Modifier.size(16.dp))
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))

            propDocs.forEach { doc ->
              val docVerified = doc.status.equals("Verified", ignoreCase = true)
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(doc.title, style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      StatusPill(text = doc.status, styleType = doc.status)
                      Text(doc.fileName, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = if (docVerified) "Photo attached & verified" else "No photo uploaded — upload a valid photo to verify.",
                      style = MaterialTheme.typography.bodySmall,
                      color = if (docVerified) AirPropSuccessText else AirPropAmber,
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Button(
                    onClick = { onUploadDocument(doc, property) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (docVerified) AirPropSuccessBg else AirPropBlue,
                      contentColor = if (docVerified) AirPropSuccessText else Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                  ) {
                    Icon(
                      imageVector = if (docVerified) Icons.Outlined.Check else Icons.Outlined.CloudUpload,
                      contentDescription = null,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (docVerified) "Done" else "Upload", style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Property Verification Photo *", style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
              StatusPill(
                text = if (property.verificationPhotoAttached) "Attached" else "Pending",
                styleType = if (property.verificationPhotoAttached) "verified" else "pending",
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            BrowseUploadRow(
              label = if (property.verificationPhotoAttached) "Verification Photo Attached" else "Upload Required Verification Photo",
              onBrowseClick = {
                docPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                onUploadVerificationPhoto(property)
              },
            )
          }

          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Verification Notes / Rejection Reason", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
              Text(
                text = if (property.verificationPhotoAttached) "Photo ready" else "Awaiting photo",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            AirPropTextField(
              value = verificationNotes,
              onValueChange = onNotesChange,
              label = "",
              placeholder = "Add compliance remarks, photo review notes, or rejection reason...",
              singleLine = false,
              minLines = 3,
            )
          }

          AirPropPrimaryButton(
            text = "Update Verification Status",
            onClick = { onSubmitVerification(property, propDocs) },
            modifier = Modifier.fillMaxWidth(),
            testTag = "property_verification_submit_btn",
          )

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

// Screen 6: Buyer Requirement & Property Matching
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyerRequirementMatchingScreen(
  buyers: List<BuyerEntity>,
  properties: List<PropertyEntity>,
  onBackClick: () -> Unit,
  onAllLeadsClick: () -> Unit,
  onViewPropertyDetails: (Int) -> Unit,
  onScheduleVisitForProperty: (Int) -> Unit,
  onSelectMainTab: (MainAnalyticsTab) -> Unit,
) {
  val buyerOptions = remember(buyers) {
    if (buyers.isEmpty()) listOf("Ananya Sharma (Lead • Qualified)")
    else buyers.map { "${it.fullName} (Lead • ${it.status})" }
  }
  var selectedBuyerLabel by remember(buyerOptions) { mutableStateOf(buyerOptions.first()) }
  val selectedBuyer = remember(buyers, selectedBuyerLabel) {
    val name = selectedBuyerLabel.substringBefore(" (")
    buyers.firstOrNull { it.fullName.equals(name, ignoreCase = true) } ?: buyers.firstOrNull()
  }

  Scaffold(
    topBar = {
      PartnerSubPageTopBar(
        title = "Buyer Matching",
        onBackClick = onBackClick,
        trailingContent = {
          Text(
            text = "All Leads",
            style = MaterialTheme.typography.labelLarge,
            color = AirPropBlue,
            modifier = Modifier.clickable(onClick = onAllLeadsClick).padding(6.dp),
          )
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
          AirPropCard(contentPadding = PaddingValues(16.dp)) {
            AirPropDropdownField(
              value = selectedBuyerLabel,
              options = buyerOptions,
              onOptionSelected = { selectedBuyerLabel = it },
              label = "Select Existing Buyer",
              placeholder = "Choose buyer...",
            )
            Spacer(modifier = Modifier.height(12.dp))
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
                  Text("Buyer Requirements", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  StatusPill(text = "Budget: Up to ${selectedBuyer?.budgetMax ?: "₹3.75 Cr"}", styleType = "phone call")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Preferred Location", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(selectedBuyer?.preferredLocations ?: "Bandra West, Mumbai", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Property Type", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text(selectedBuyer?.propertyType?.substringAfter("BHK ")?.ifBlank { "Apartment" } ?: "Apartment", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("BHK Requirement", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text("3 BHK", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Min Carpet Area", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                    Text("1,700 sq.ft", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Matching Properties", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Text("${properties.size} properties evaluated", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          properties.forEach { prop ->
            val prefLoc = (selectedBuyer?.preferredLocations ?: "Bandra West").lowercase()
            val locTokens = prefLoc.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val matchLoc = locTokens.any { prop.neighborhood.lowercase().contains(it) || prop.address.lowercase().contains(it) }
            val prefType = (selectedBuyer?.propertyType ?: "Apartment").lowercase()
            val matchType = prefType.contains(prop.propertyType.lowercase())
            val matchBhk = prop.bedrooms.contains("3", ignoreCase = true) || prefType.contains(prop.bedrooms.lowercase())
            val propArea = prop.areaSqFt.filter { it.isDigit() }.toIntOrNull() ?: 1850
            val matchArea = propArea >= 1700
            val propCr = prop.priceCrShort.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 3.45
            val matchBudget = propCr <= 3.8
            val checks = listOf(
              "Budget" to matchBudget,
              "Location" to matchLoc,
              "Type" to matchType,
              "BHK" to matchBhk,
              "Area" to matchArea,
            )
            val passedCount = checks.count { it.second }
            val pct = (passedCount * 100) / 5

            AirPropCard(contentPadding = PaddingValues(14.dp)) {
              Row(verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.size(58.dp)) {
                  PropertyHeroBanner(propertyType = prop.propertyType, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = prop.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = AirPropNavy,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPill(
                      text = "$pct% ($passedCount/5)",
                      styleType = if (passedCount >= 4) "verified" else "default",
                    )
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(prop.neighborhood, style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "${prop.priceCrShort.ifBlank { prop.priceDisplay }} • ${prop.bedrooms} • ${prop.areaSqFt}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AirPropBlue,
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                checks.forEach { (label, matched) ->
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (matched) AirPropSuccessBg else AirPropFieldBg,
                    border = BorderStroke(1.dp, if (matched) AirPropSuccessBorder else AirPropBorder),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = if (matched) "✓ $label" else "• $label",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (matched) AirPropSuccessText else AirPropTextSecondary,
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AirPropPrimaryButton(
                  text = "View Details",
                  onClick = { onViewPropertyDetails(prop.id) },
                  modifier = Modifier.weight(1f),
                )
                AirPropSecondaryButton(
                  text = "Schedule Visit",
                  onClick = { onScheduleVisitForProperty(prop.id) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}
