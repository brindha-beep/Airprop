package com.example.ui.workspace

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContactMail
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BranchEntity
import com.example.data.CompanyProfileEntity
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropBottomNavBar
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropCardHeader
import com.example.ui.components.AirPropFieldLabel
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.components.AirPropWorkspaceTopBar
import com.example.ui.components.ImageViewerDialog
import com.example.ui.components.WorkspaceTab
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropFieldBg
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextBody
import com.example.ui.theme.AirPropTextSecondary

@Composable
fun CompanyProfileScreen(
  profile: CompanyProfileEntity?,
  branches: List<BranchEntity>,
  onUpdateProfile: (CompanyProfileEntity) -> Unit,
  onDeleteLogo: () -> Unit,
  isSavingProfile: Boolean = false,
  onAddBranch: (String, String, String) -> Unit,
  onBackClick: () -> Unit,
  onSelectTab: (WorkspaceTab) -> Unit,
  onLogout: () -> Unit,
) {
  if (profile == null) return

  var editingBusiness by remember { mutableStateOf(false) }
  var editingContact by remember { mutableStateOf(false) }
  var editingBranch by remember { mutableStateOf(false) }
  var editingAdmin by remember { mutableStateOf(false) }
  var editingWorkspace by remember { mutableStateOf(false) }
  var showAddBranchDialog by remember { mutableStateOf(false) }
  var showLogoutConfirmation by remember { mutableStateOf(false) }
  var showDeleteLogoConfirmation by remember { mutableStateOf(false) }
  var showLogoViewer by remember { mutableStateOf(false) }

  if (showLogoViewer && profile.logoUri.isNotBlank()) {
    ImageViewerDialog(
      images = listOf(profile.logoUri),
      initialIndex = 0,
      title = "${profile.companyName} logo",
      onDismiss = { showLogoViewer = false },
    )
  }

  if (showDeleteLogoConfirmation) {
    AlertDialog(
      onDismissRequest = { showDeleteLogoConfirmation = false },
      containerColor = AirPropSurface,
      title = { Text("Delete company logo?", style = MaterialTheme.typography.titleLarge) },
      text = { Text("The uploaded logo will be removed from this workspace and its stored image file deleted.") },
      confirmButton = {
        TextButton(
          enabled = !isSavingProfile,
          onClick = {
            showDeleteLogoConfirmation = false
            onDeleteLogo()
          },
        ) {
          Text("Delete Logo", color = AirPropError, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteLogoConfirmation = false }) {
          Text("Cancel", color = AirPropTextSecondary)
        }
      },
    )
  }

  // Editable copies synced when toggled
  var draftCompanyName by remember(profile, editingBusiness) { mutableStateOf(profile.companyName) }
  var draftBusinessType by remember(profile, editingBusiness) { mutableStateOf(profile.businessType) }
  var draftRegNumber by remember(profile, editingBusiness) { mutableStateOf(profile.registrationNumber) }
  var draftWebsite by remember(profile, editingBusiness) { mutableStateOf(profile.website) }
  var draftDescription by remember(profile, editingBusiness) { mutableStateOf(profile.companyDescription) }

  var draftEmail by remember(profile, editingContact) { mutableStateOf(profile.companyEmail) }
  var draftPhone by remember(profile, editingContact) { mutableStateOf(profile.phoneNumber) }
  var draftAltPhone by remember(profile, editingContact) { mutableStateOf(profile.alternatePhoneNumber) }
  var draftAddress by remember(profile, editingContact) { mutableStateOf(profile.officeAddress) }

  var draftAdminName by remember(profile, editingAdmin) { mutableStateOf(profile.adminName) }
  var draftAdminEmail by remember(profile, editingAdmin) { mutableStateOf(profile.adminEmail) }
  var draftAdminPhone by remember(profile, editingAdmin) { mutableStateOf(profile.adminPhone) }
  var draftAdminRole by remember(profile, editingAdmin) { mutableStateOf(profile.adminRole) }

  var draftWorkspaceName by remember(profile, editingWorkspace) { mutableStateOf(profile.workspaceName) }
  var draftAccountPlan by remember(profile, editingWorkspace) { mutableStateOf(profile.accountPlan) }

  val logoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      onUpdateProfile(profile.copy(logoUri = uri.toString()))
    }
  }

  if (showAddBranchDialog) {
    var branchName by remember { mutableStateOf("") }
    var branchAddress by remember { mutableStateOf("") }
    var branchContact by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { showAddBranchDialog = false },
      containerColor = AirPropSurface,
      title = { Text("Add New Branch", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = branchName,
            onValueChange = { branchName = it },
            label = { Text("Branch Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = branchAddress,
            onValueChange = { branchAddress = it },
            label = { Text("Branch Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = branchContact,
            onValueChange = { branchContact = it },
            label = { Text("Branch Contact Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (branchName.isNotBlank() && branchAddress.isNotBlank() && branchContact.isNotBlank()) {
              onAddBranch(branchName, branchAddress, branchContact)
              showAddBranchDialog = false
            }
          },
        ) {
          Text("Add Branch", color = AirPropBlue, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddBranchDialog = false }) {
          Text("Cancel", color = AirPropTextSecondary)
        }
      },
    )
  }

  if (showLogoutConfirmation) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirmation = false },
      containerColor = AirPropSurface,
      title = { Text("Log out?", style = MaterialTheme.typography.titleLarge) },
      text = { Text("Are you sure you want to log out of AirProp?") },
      confirmButton = {
        TextButton(
          onClick = {
            showLogoutConfirmation = false
            onLogout()
          },
        ) {
          Text("Logout", color = AirPropBlue, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirmation = false }) {
          Text("Cancel", color = AirPropTextSecondary)
        }
      },
    )
  }

  Scaffold(
    topBar = {
      AirPropWorkspaceTopBar(
        title = stringResource(R.string.company_profile),
        onBackClick = onBackClick,
        notificationCount = 2,
        onNotificationsClick = {},
        onAvatarClick = {},
      )
    },
    bottomBar = {
      AirPropBottomNavBar(
        currentTab = WorkspaceTab.MORE,
        onSelectTab = onSelectTab,
      )
    },
  ) { innerPadding ->
    AirPropBackgroundContainer(showBottomSkyline = true) {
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
          // 1. Company Logo Card
          AirPropCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Verified,
                  contentDescription = null,
                  tint = AirPropBlue,
                  modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Company Logo",
                  style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                  color = AirPropNavy,
                )
              }

              if (profile.isVerified) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = AirPropSuccessBg,
                  border = BorderStroke(1.dp, AirPropSuccessBorder),
                ) {
                  Text(
                    text = "Verified",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AirPropSuccessText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropSurface,
                border = BorderStroke(1.dp, AirPropBorder),
                modifier = Modifier
                  .size(70.dp)
                  .clickable(enabled = profile.logoUri.isNotBlank()) { showLogoViewer = true },
              ) {
                if (profile.logoUri.isNotBlank()) {
                  AsyncImage(
                    model = profile.logoUri,
                    contentDescription = "Company Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                  )
                } else {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.size(34.dp)) {
                      val w = size.width
                      val h = size.height
                      val towerPath = Path().apply {
                        moveTo(w * 0.25f, h * 0.85f)
                        lineTo(w * 0.25f, h * 0.35f)
                        lineTo(w * 0.50f, h * 0.14f)
                        lineTo(w * 0.75f, h * 0.35f)
                        lineTo(w * 0.75f, h * 0.85f)
                      }
                      drawPath(towerPath, AirPropNavy, style = Stroke(width = 2.5.dp.toPx()))
                      drawLine(
                        color = AirPropBlue,
                        start = Offset(w * 0.50f, h * 0.36f),
                        end = Offset(w * 0.50f, h * 0.85f),
                        strokeWidth = 2.2.dp.toPx(),
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column {
                Text(
                  text = profile.companyName,
                  style = MaterialTheme.typography.titleLarge,
                  color = AirPropNavy,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = stringResource(R.string.logo_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = AirPropTextSecondary,
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AirPropPrimaryButton(
                text = "Upload / Change Logo",
                enabled = !isSavingProfile,
                onClick = {
                  logoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                leadingContent = {
                  Icon(
                    imageVector = Icons.Outlined.FileUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.weight(1f),
                testTag = "upload_change_logo_button",
              )
              if (profile.logoUri.isNotBlank()) {
                TextButton(
                  enabled = !isSavingProfile,
                  onClick = { showDeleteLogoConfirmation = true },
                  modifier = Modifier.weight(0.65f),
                ) {
                  Text("Delete", color = AirPropError)
                }
              }
            }
            if (isSavingProfile) {
              CircularProgressIndicator(
                modifier = Modifier.padding(top = 12.dp).size(22.dp),
                color = AirPropBlue,
                strokeWidth = 2.dp,
              )
            }
          }

          // 2. Business Information Card
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.Apartment,
              title = "Business Information",
              trailingContent = {
                EditSavePill(
                  isEditing = editingBusiness,
                  onClick = {
                    if (editingBusiness) {
                      onUpdateProfile(
                        profile.copy(
                          companyName = draftCompanyName,
                          businessType = draftBusinessType,
                          registrationNumber = draftRegNumber,
                          website = draftWebsite,
                          companyDescription = draftDescription,
                        ),
                      )
                    }
                    editingBusiness = !editingBusiness
                  },
                  testTag = "edit_business_info_button",
                )
              },
            )

            ProfileFieldRow("Company Name", draftCompanyName, { draftCompanyName = it }, required = true, editable = editingBusiness)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Business Type", draftBusinessType, { draftBusinessType = it }, required = true, editable = editingBusiness)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Registration Number", draftRegNumber, { draftRegNumber = it }, required = true, editable = editingBusiness)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Website", draftWebsite, { draftWebsite = it }, required = false, editable = editingBusiness)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Company Description", draftDescription, { draftDescription = it }, required = false, editable = editingBusiness, singleLine = false)
          }

          // 3. Contact Information Card
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.ContactMail,
              title = "Contact Information",
              trailingContent = {
                EditSavePill(
                  isEditing = editingContact,
                  onClick = {
                    if (editingContact) {
                      onUpdateProfile(
                        profile.copy(
                          companyEmail = draftEmail,
                          phoneNumber = draftPhone,
                          alternatePhoneNumber = draftAltPhone,
                          officeAddress = draftAddress,
                        ),
                      )
                    }
                    editingContact = !editingContact
                  },
                  testTag = "edit_contact_info_button",
                )
              },
            )

            ProfileFieldRow("Company Email", draftEmail, { draftEmail = it }, required = true, editable = editingContact)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Phone Number", draftPhone, { draftPhone = it }, required = true, editable = editingContact)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Alternate Phone Number", draftAltPhone, { draftAltPhone = it }, required = false, editable = editingContact)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Office Address", draftAddress, { draftAddress = it }, required = true, editable = editingContact)
          }

          // 4. Branch Information Card
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.Storefront,
              title = "Branch Information",
              trailingContent = {
                EditSavePill(
                  isEditing = editingBranch,
                  onClick = { editingBranch = !editingBranch },
                  testTag = "edit_branch_info_button",
                )
              },
            )

            branches.forEachIndexed { idx, branch ->
              if (idx > 0) Spacer(modifier = Modifier.height(14.dp))
              ProfileFieldRow("Branch Name", branch.branchName, {}, required = true, editable = false)
              Spacer(modifier = Modifier.height(10.dp))
              ProfileFieldRow("Branch Address", branch.branchAddress, {}, required = true, editable = false)
              Spacer(modifier = Modifier.height(10.dp))
              ProfileFieldRow("Branch Contact Number", branch.branchContactNumber, {}, required = true, editable = false)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              onClick = { showAddBranchDialog = true },
              shape = RoundedCornerShape(10.dp),
              color = AirPropSurface,
              border = BorderStroke(1.dp, AirPropBorder),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_new_branch_button"),
            ) {
              Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Outlined.AddBusiness,
                  contentDescription = null,
                  tint = AirPropBlue,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Add New Branch",
                  style = MaterialTheme.typography.labelLarge,
                  color = AirPropBlue,
                )
              }
            }
          }

          // 5. Administrator Details Card
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.AdminPanelSettings,
              title = "Administrator Details",
              trailingContent = {
                EditSavePill(
                  isEditing = editingAdmin,
                  onClick = {
                    if (editingAdmin) {
                      onUpdateProfile(
                        profile.copy(
                          adminName = draftAdminName,
                          adminEmail = draftAdminEmail,
                          adminPhone = draftAdminPhone,
                          adminRole = draftAdminRole,
                        ),
                      )
                    }
                    editingAdmin = !editingAdmin
                  },
                  testTag = "edit_admin_info_button",
                )
              },
            )

            ProfileFieldRow("Administrator Name", draftAdminName, { draftAdminName = it }, required = true, editable = editingAdmin)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Administrator Email", draftAdminEmail, { draftAdminEmail = it }, required = true, editable = editingAdmin)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Administrator Phone Number", draftAdminPhone, { draftAdminPhone = it }, required = true, editable = editingAdmin)
            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Administrator Role", draftAdminRole, { draftAdminRole = it }, required = true, editable = editingAdmin)
          }

          // 6. Workspace Settings Card
          AirPropCard {
            AirPropCardHeader(
              icon = Icons.Outlined.Tune,
              title = "Workspace Settings",
              trailingContent = {
                EditSavePill(
                  isEditing = editingWorkspace,
                  onClick = {
                    if (editingWorkspace) {
                      onUpdateProfile(
                        profile.copy(
                          workspaceName = draftWorkspaceName,
                          accountPlan = draftAccountPlan,
                        ),
                      )
                    }
                    editingWorkspace = !editingWorkspace
                  },
                  testTag = "edit_workspace_settings_button",
                )
              },
            )

            ProfileFieldRow("Workspace Name", draftWorkspaceName, { draftWorkspaceName = it }, required = true, editable = editingWorkspace)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                AirPropFieldLabel(label = "Workspace ID (Read-only)")
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropFieldBg,
                  border = BorderStroke(1.dp, AirPropBorder),
                  modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                  Box(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                  ) {
                    Text(
                      text = profile.workspaceId,
                      style = MaterialTheme.typography.bodyLarge,
                      color = AirPropTextBody,
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f)) {
                AirPropFieldLabel(label = "Workspace Status")
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = AirPropSuccessBg,
                  border = BorderStroke(1.dp, AirPropSuccessBorder),
                  modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AirPropSuccessText),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = profile.workspaceStatus,
                      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                      color = AirPropSuccessText,
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            ProfileFieldRow("Account Information", draftAccountPlan, { draftAccountPlan = it }, required = false, editable = editingWorkspace)
          }

          AirPropPrimaryButton(
            text = "Logout",
            onClick = { showLogoutConfirmation = true },
            modifier = Modifier.fillMaxWidth(),
            testTag = "company_profile_logout_button",
          )

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

@Composable
private fun EditSavePill(
  isEditing: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    color = if (isEditing) AirPropBlue else AirPropSurface,
    border = BorderStroke(1.dp, if (isEditing) AirPropBlue else AirPropBorder),
    modifier = Modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (isEditing) Icons.Outlined.Check else Icons.Outlined.Edit,
        contentDescription = if (isEditing) "Save" else "Edit",
        tint = if (isEditing) Color.White else AirPropNavy,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = if (isEditing) "Save" else "Edit",
        style = MaterialTheme.typography.labelMedium,
        color = if (isEditing) Color.White else AirPropNavy,
      )
    }
  }
}

@Composable
private fun ProfileFieldRow(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  required: Boolean,
  editable: Boolean,
  singleLine: Boolean = true,
) {
  if (editable) {
    AirPropTextField(
      value = value,
      onValueChange = onValueChange,
      label = label,
      placeholder = "",
      required = required,
      singleLine = singleLine,
      minLines = if (singleLine) 1 else 3,
    )
  } else {
    Column(modifier = Modifier.fillMaxWidth()) {
      AirPropFieldLabel(label = label, required = required)
      Spacer(modifier = Modifier.height(6.dp))
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = AirPropFieldBg,
        border = BorderStroke(1.dp, AirPropBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = value.ifEmpty { "—" },
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextBody,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
        )
      }
    }
  }
}
