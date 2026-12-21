package com.example.ui.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AirPropAuthHeader
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropFieldLabel
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.util.AirPropDateTime
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

@Composable
fun CompanySetupScreen(
  uiState: WorkspaceOnboardingUiState,
  onUpdate: ((WorkspaceOnboardingUiState) -> WorkspaceOnboardingUiState) -> Unit,
  onContinueClick: () -> Unit,
  onBackClick: () -> Unit,
) {
  val logoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUpdate { it.copy(logoUri = uri.toString()) }
    }
  }

  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AirPropAuthHeader(
        onBackClick = onBackClick,
        badgeText = "Step 1 of 6",
        progressFraction = 1f / 6f,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.create_workspace_title),
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.create_workspace_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedVisibility(visible = uiState.companyError != null) {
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
                text = uiState.companyError ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropError,
              )
            }
          }
        }

        AirPropTextField(
          value = uiState.companyName,
          onValueChange = { v -> onUpdate { it.copy(companyName = v) } },
          label = stringResource(R.string.company_name),
          placeholder = "Harborview Realty",
          required = true,
          leadingIcon = Icons.Outlined.Business,
          testTag = "company_name_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropDropdownField(
          value = uiState.businessType,
          options = listOf(
            "Real Estate Brokerage",
            "Property Developer",
            "Property Management",
            "Commercial Advisory",
          ),
          onOptionSelected = { v -> onUpdate { it.copy(businessType = v) } },
          label = stringResource(R.string.business_type),
          placeholder = "Select business type",
          required = true,
          leadingIcon = Icons.Outlined.WorkOutline,
          testTag = "business_type_dropdown",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.companyEmail,
          onValueChange = { v -> onUpdate { it.copy(companyEmail = v) } },
          label = stringResource(R.string.company_email),
          placeholder = "hello@harborviewrealty.com",
          required = true,
          leadingIcon = Icons.Outlined.Email,
          keyboardType = KeyboardType.Email,
          testTag = "company_email_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.contactNumber,
          onValueChange = { v -> onUpdate { it.copy(contactNumber = v) } },
          label = stringResource(R.string.contact_number),
          placeholder = "98200 12345",
          required = true,
          leadingTextPrefix = "+91",
          keyboardType = KeyboardType.Phone,
          testTag = "company_phone_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.businessAddress,
          onValueChange = { v -> onUpdate { it.copy(businessAddress = v) } },
          label = stringResource(R.string.business_address),
          placeholder = "Bandra Kurla Complex, Trade Tower 402",
          required = true,
          leadingIcon = Icons.Outlined.LocationOn,
          testTag = "company_address_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropTextField(
            value = uiState.city,
            onValueChange = { v -> onUpdate { it.copy(city = v) } },
            label = stringResource(R.string.city),
            placeholder = "Mumbai",
            required = true,
            modifier = Modifier.weight(1f),
            testTag = "company_city_input",
          )
          AirPropTextField(
            value = uiState.state,
            onValueChange = { v -> onUpdate { it.copy(state = v) } },
            label = stringResource(R.string.state),
            placeholder = "Maharashtra",
            required = true,
            modifier = Modifier.weight(1f),
            testTag = "company_state_input",
          )
        }
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.pinCode,
          onValueChange = { v -> onUpdate { it.copy(pinCode = v) } },
          label = stringResource(R.string.pin_code),
          placeholder = "400051",
          required = true,
          keyboardType = KeyboardType.Number,
          testTag = "company_pin_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropFieldLabel(label = stringResource(R.string.company_logo_upload))
        Spacer(modifier = Modifier.height(6.dp))

        Surface(
          onClick = {
            logoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
          },
          shape = RoundedCornerShape(12.dp),
          color = AirPropSurface,
          border = BorderStroke(1.2.dp, AirPropBorder),
          modifier = Modifier.fillMaxWidth().testTag("company_logo_upload_card"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = AirPropCanvas,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.size(48.dp),
            ) {
              if (uiState.logoUri.isNotBlank()) {
                AsyncImage(
                  model = uiState.logoUri,
                  contentDescription = "Selected company logo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                )
              } else {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = "Upload logo",
                    tint = AirPropNavy,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (uiState.logoUri.isNotBlank()) "Logo selected" else stringResource(R.string.upload_company_logo),
                style = MaterialTheme.typography.titleMedium,
                color = AirPropNavy,
              )
              Text(
                text = stringResource(R.string.logo_hint),
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
            }
            Icon(
              imageVector = Icons.Outlined.FileUpload,
              contentDescription = null,
              tint = AirPropBlue,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        AirPropPrimaryButton(
          text = stringResource(R.string.continue_label),
          onClick = onContinueClick,
          trailingContent = {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "company_setup_continue_button",
        )

        Spacer(modifier = Modifier.height(22.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text(
            text = stringResource(R.string.copyright_footer, AirPropDateTime.currentYear()),
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            modifier = Modifier.padding(bottom = 18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun AdminSetupScreen(
  uiState: WorkspaceOnboardingUiState,
  onUpdate: ((WorkspaceOnboardingUiState) -> WorkspaceOnboardingUiState) -> Unit,
  onContinueClick: () -> Unit,
  onPreviousClick: () -> Unit,
) {
  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AirPropAuthHeader(
        onBackClick = onPreviousClick,
        badgeText = "Step 2 of 6",
        progressFraction = 2f / 6f,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.create_admin_title),
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.create_admin_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedVisibility(visible = uiState.adminError != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropErrorBg,
            border = BorderStroke(1.dp, AirPropErrorBorder),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp).testTag("admin_error_banner"),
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
                text = uiState.adminError ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropError,
              )
            }
          }
        }

        AirPropTextField(
          value = uiState.adminFullName,
          onValueChange = { v -> onUpdate { it.copy(adminFullName = v) } },
          label = stringResource(R.string.full_name),
          placeholder = "Elena Rostova",
          required = true,
          leadingIcon = Icons.Outlined.Person,
          testTag = "admin_full_name_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.adminEmail,
          onValueChange = { v -> onUpdate { it.copy(adminEmail = v) } },
          label = stringResource(R.string.admin_email),
          placeholder = "elena@harborviewrealty.com",
          required = true,
          leadingIcon = Icons.Outlined.Email,
          keyboardType = KeyboardType.Email,
          testTag = "admin_email_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.adminPassword,
          onValueChange = { v -> onUpdate { it.copy(adminPassword = v) } },
          label = stringResource(R.string.password),
          placeholder = stringResource(R.string.create_strong_password),
          required = true,
          leadingIcon = Icons.Outlined.Lock,
          isPassword = true,
          testTag = "admin_password_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropCard(contentPadding = PaddingValues(14.dp)) {
          Text(
            text = stringResource(R.string.password_requirements),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = AirPropNavy,
          )
          Spacer(modifier = Modifier.height(8.dp))
          PasswordRequirementItem("At least 8 characters", uiState.adminHas8Chars)
          PasswordRequirementItem("One uppercase letter (A–Z)", uiState.adminHasUpper)
          PasswordRequirementItem("One number (0–9)", uiState.adminHasDigit)
          PasswordRequirementItem("One special character (!@#$%)", uiState.adminHasSpecial)
        }

        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.adminConfirmPassword,
          onValueChange = { v -> onUpdate { it.copy(adminConfirmPassword = v) } },
          label = stringResource(R.string.confirm_password),
          placeholder = stringResource(R.string.reenter_password),
          required = true,
          leadingIcon = Icons.Outlined.Lock,
          isPassword = true,
          testTag = "admin_confirm_password_input",
        )

        Spacer(modifier = Modifier.height(22.dp))

        AirPropPrimaryButton(
          text = stringResource(R.string.continue_label),
          onClick = onContinueClick,
          trailingContent = {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "admin_continue_button",
        )
        Spacer(modifier = Modifier.height(10.dp))
        AirPropSecondaryButton(
          text = stringResource(R.string.previous),
          onClick = onPreviousClick,
          modifier = Modifier.fillMaxWidth(),
          testTag = "admin_previous_button",
        )

        Spacer(modifier = Modifier.height(22.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text(
            text = stringResource(R.string.copyright_footer, AirPropDateTime.currentYear()),
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            modifier = Modifier.padding(bottom = 18.dp),
          )
        }
      }
    }
  }
}
