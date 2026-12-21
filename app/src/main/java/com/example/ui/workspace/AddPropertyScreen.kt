package com.example.ui.workspace

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropBottomNavBar
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropCardHeader
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropFieldLabel
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropRadioCard
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropStepperCard
import com.example.ui.components.AirPropTextField
import com.example.ui.components.AirPropWorkspaceTopBar
import com.example.ui.components.WorkspaceTab
import com.example.ui.theme.AirPropBlueBorder
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropFieldBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropRequiredRed
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextPlaceholder
import com.example.ui.theme.AirPropTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPropertyScreen(
  formState: AddPropertyFormState,
  onUpdate: ((AddPropertyFormState) -> AddPropertyFormState) -> Unit,
  onNextOrSave: () -> Unit,
  onCancel: () -> Unit,
  onBackClick: () -> Unit,
  onSelectTab: (WorkspaceTab) -> Unit,
  isSaving: Boolean = false,
) {
  var tagsMenuExpanded by remember { mutableStateOf(false) }
  val availableTags = listOf("Sea View", "Ready to Move", "Corner Unit", "Furnished", "Private Terrace", "Smart Home")

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
  ) { uris: List<Uri> ->
    if (uris.isNotEmpty()) {
      onUpdate { state ->
        state.copy(photoUris = (state.photoUris + uris.map { it.toString() }).distinct())
      }
    }
  }

  Scaffold(
    topBar = {
      AirPropWorkspaceTopBar(
        title = stringResource(R.string.add_new_property),
        onBackClick = onBackClick,
        onAvatarClick = { onSelectTab(WorkspaceTab.MORE) },
      )
    },
    bottomBar = {
      AirPropBottomNavBar(
        currentTab = WorkspaceTab.PROPERTIES,
        onSelectTab = onSelectTab,
      )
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
          Text(
            text = stringResource(R.string.add_new_property),
            style = MaterialTheme.typography.headlineLarge,
            color = AirPropNavy,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Enter property details to create a new listing.",
            style = MaterialTheme.typography.bodyLarge,
            color = AirPropTextSecondary,
          )

          Spacer(modifier = Modifier.height(16.dp))

          AirPropStepperCard(
            currentStepIndex = formState.currentStep,
            steps = listOf("Listing", "Location", "Specs", "Photos", "Pricing"),
            onStepSelected = { step -> onUpdate { it.copy(currentStep = step) } },
          )

          Spacer(modifier = Modifier.height(16.dp))

          AnimatedVisibility(visible = formState.errorMessage != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = AirPropErrorBg,
              border = BorderStroke(1.dp, AirPropErrorBorder),
              modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.ErrorOutline,
                  contentDescription = null,
                  tint = AirPropError,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = formState.errorMessage ?: "",
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropError,
                )
              }
            }
          }

          when (formState.currentStep) {
            0 -> {
              AirPropCard {
                AirPropCardHeader(
                  icon = Icons.Outlined.Apartment,
                  title = "Listing Details",
                  trailingContent = {
                    Text(
                      text = stringResource(R.string.required_indicator),
                      style = MaterialTheme.typography.bodySmall,
                      color = AirPropRequiredRed,
                    )
                  },
                )

                AirPropTextField(
                  value = formState.title,
                  onValueChange = { v -> onUpdate { it.copy(title = v) } },
                  label = "Property Title",
                  placeholder = "e.g. Oakridge Villas Unit 4B",
                  required = true,
                  testTag = "property_title_input",
                )
                Spacer(modifier = Modifier.height(14.dp))

                AirPropDropdownField(
                  value = formState.propertyType,
                  options = listOf("Apartment", "Villa", "Loft", "Penthouse", "Commercial"),
                  onOptionSelected = { v -> onUpdate { it.copy(propertyType = v) } },
                  label = "Property Type",
                  placeholder = "Select property type",
                  required = true,
                  testTag = "property_type_dropdown",
                )
                Spacer(modifier = Modifier.height(14.dp))

                AirPropFieldLabel(label = "Listing Type", required = true)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  AirPropRadioCard(
                    label = "Sale",
                    selected = formState.listingType == "Sale",
                    onClick = { onUpdate { it.copy(listingType = "Sale") } },
                    modifier = Modifier.weight(1f),
                    testTag = "listing_type_sale",
                  )
                  AirPropRadioCard(
                    label = "Rent",
                    selected = formState.listingType == "Rent",
                    onClick = { onUpdate { it.copy(listingType = "Rent") } },
                    modifier = Modifier.weight(1f),
                    testTag = "listing_type_rent",
                  )
                }

                Spacer(modifier = Modifier.height(16.dp))

                AirPropFieldLabel(
                  label = "Property Tags",
                  trailingLabel = "${formState.tags.size} selected",
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AirPropSurface,
                    border = BorderStroke(1.2.dp, AirPropFieldBorder),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { tagsMenuExpanded = true }
                      .testTag("property_tags_box"),
                  ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                      if (formState.tags.isNotEmpty()) {
                        FlowRow(
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                          verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          formState.tags.forEach { tag ->
                            Surface(
                              shape = RoundedCornerShape(999.dp),
                              color = AirPropBlueTint,
                              border = BorderStroke(1.dp, AirPropBlueBorder),
                            ) {
                              Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                              ) {
                                Text(
                                  text = tag,
                                  style = MaterialTheme.typography.labelMedium,
                                  color = AirPropNavy,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                  imageVector = Icons.Default.Close,
                                  contentDescription = "Remove $tag",
                                  tint = AirPropNavy,
                                  modifier = Modifier
                                    .size(14.dp)
                                    .clickable {
                                      onUpdate { s -> s.copy(tags = s.tags - tag) }
                                    },
                                )
                              }
                            }
                          }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                      }

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = "Type or select tags...",
                          style = MaterialTheme.typography.bodyLarge,
                          color = AirPropTextPlaceholder,
                        )
                        Icon(
                          imageVector = Icons.Default.KeyboardArrowDown,
                          contentDescription = "Select tags",
                          tint = AirPropTextSecondary,
                        )
                      }
                    }
                  }

                  DropdownMenu(
                    expanded = tagsMenuExpanded,
                    onDismissRequest = { tagsMenuExpanded = false },
                    modifier = Modifier.background(AirPropSurface),
                  ) {
                    availableTags.forEach { tag ->
                      val added = tag in formState.tags
                      DropdownMenuItem(
                        text = {
                          Text(
                            text = if (added) "✓ $tag" else tag,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AirPropTextBody,
                          )
                        },
                        onClick = {
                          onUpdate { s ->
                            val next = if (added) s.tags - tag else s.tags + tag
                            s.copy(tags = next)
                          }
                          tagsMenuExpanded = false
                        },
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AirPropTextField(
                  value = formState.description,
                  onValueChange = { v -> onUpdate { it.copy(description = v) } },
                  label = "Description",
                  placeholder = "Describe layout highlights, natural light, floor level, and neighborhood...",
                  singleLine = false,
                  minLines = 3,
                  testTag = "property_description_input",
                )
              }
            }

            1 -> {
              AirPropCard {
                AirPropCardHeader(icon = Icons.Outlined.LocationOn, title = "Location")
                AirPropTextField(
                  value = formState.address,
                  onValueChange = { v -> onUpdate { it.copy(address = v) } },
                  label = "Street Address",
                  placeholder = "e.g. 88 Spear St, Unit 12A",
                  required = true,
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.neighborhood,
                  onValueChange = { v -> onUpdate { it.copy(neighborhood = v) } },
                  label = "Neighborhood / District",
                  placeholder = "Downtown Financial District",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.city,
                  onValueChange = { v -> onUpdate { it.copy(city = v) } },
                  label = "City",
                  placeholder = "San Francisco",
                )
              }
            }

            2 -> {
              AirPropCard {
                AirPropCardHeader(icon = Icons.Outlined.SquareFoot, title = "Property Specifications")
                AirPropTextField(
                  value = formState.bedrooms,
                  onValueChange = { v -> onUpdate { it.copy(bedrooms = v) } },
                  label = "Configuration / Bedrooms",
                  placeholder = "3 BHK",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.bathrooms,
                  onValueChange = { v -> onUpdate { it.copy(bathrooms = v) } },
                  label = "Bathrooms",
                  placeholder = "2",
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropTextField(
                  value = formState.areaSqFt,
                  onValueChange = { v -> onUpdate { it.copy(areaSqFt = v) } },
                  label = "Carpet / Built-up Area",
                  placeholder = "2,150 sq ft",
                )
              }
            }

            3 -> {
              AirPropCard {
                AirPropCardHeader(icon = Icons.Outlined.PhotoLibrary, title = "Property Photos")
                Surface(
                  onClick = {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                  },
                  shape = RoundedCornerShape(12.dp),
                  color = AirPropCanvas,
                  border = BorderStroke(1.2.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.AddPhotoAlternate,
                      contentDescription = "Add property photos",
                      tint = AirPropNavy,
                      modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = "Upload Property Photos",
                      style = MaterialTheme.typography.titleMedium,
                      color = AirPropNavy,
                    )
                    Text(
                      text = "Select up to 5 photos from gallery",
                      style = MaterialTheme.typography.bodySmall,
                      color = AirPropTextSecondary,
                    )
                  }
                }
                if (formState.photoUris.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(14.dp))
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    formState.photoUris.forEach { uri ->
                      AsyncImage(
                        model = uri,
                        contentDescription = "Property photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp)),
                      )
                    }
                  }
                }
              }
            }

            else -> {
              AirPropCard {
                AirPropCardHeader(icon = Icons.Outlined.AttachMoney, title = "Pricing & Availability")
                AirPropTextField(
                  value = formState.priceDisplay,
                  onValueChange = { v -> onUpdate { it.copy(priceDisplay = v) } },
                  label = "Asking Price",
                  placeholder = "$1,450,000",
                  required = true,
                )
                Spacer(modifier = Modifier.height(14.dp))
                AirPropDropdownField(
                  value = formState.availabilityStatus,
                  options = listOf("Available", "Under Offer", "Reserved", "Sold"),
                  onOptionSelected = { v -> onUpdate { it.copy(availabilityStatus = v) } },
                  label = "Availability Status",
                  placeholder = "Select status",
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AirPropSecondaryButton(
              text = if (formState.currentStep == 0) stringResource(R.string.cancel) else stringResource(R.string.previous),
              onClick = {
                if (formState.currentStep == 0) {
                  onCancel()
                } else {
                  onUpdate { it.copy(currentStep = it.currentStep - 1) }
                }
              },
              modifier = Modifier.weight(1f),
              testTag = "property_cancel_button",
            )
            AirPropPrimaryButton(
              text = when {
                isSaving -> "Uploading & Saving..."
                formState.currentStep < 4 -> stringResource(R.string.next_step)
                else -> "Save Property"
              },
              enabled = !isSaving,
              onClick = onNextOrSave,
              leadingContent = if (isSaving) {
                {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    strokeWidth = 2.dp,
                  )
                }
              } else {
                null
              },
              trailingContent = if (formState.currentStep < 4) {
                {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
              } else {
                null
              },
              modifier = Modifier.weight(1f),
              testTag = "property_next_button",
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
