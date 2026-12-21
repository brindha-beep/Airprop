package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TeamMemberInviteEntity
import com.example.ui.components.AirPropAuthHeader
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropCard
import com.example.ui.components.AirPropDropdownField
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.components.AirPropTextField
import com.example.util.AirPropDateTime
import com.example.ui.components.StatusPill
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBlueTint
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropCanvas
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

// Step 3 of 6: Company Details
@Composable
fun CompanyDetailsScreen(
  uiState: WorkspaceOnboardingUiState,
  onUpdate: ((WorkspaceOnboardingUiState) -> WorkspaceOnboardingUiState) -> Unit,
  onContinueClick: () -> Unit,
  onBackClick: () -> Unit,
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
        onBackClick = onBackClick,
        badgeText = "Step 3 of 6",
        progressFraction = 3f / 6f,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Company Details",
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Add your website, registration credentials, and company profile for client proposals and compliance.",
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedVisibility(visible = uiState.detailsError != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropErrorBg,
            border = BorderStroke(1.dp, AirPropErrorBorder),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(uiState.detailsError ?: "", style = MaterialTheme.typography.bodySmall, color = AirPropError)
            }
          }
        }

        AirPropTextField(
          value = uiState.companyWebsite,
          onValueChange = { v -> onUpdate { it.copy(companyWebsite = v) } },
          label = "Company Website",
          placeholder = "https://www.harborviewrealty.in",
          leadingIcon = Icons.Outlined.Language,
          keyboardType = KeyboardType.Uri,
          testTag = "details_website_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropDropdownField(
          value = uiState.registrationType,
          options = listOf("RERA & GSTIN", "RERA Registration", "GSTIN Certificate", "LLP / Pvt Ltd"),
          onOptionSelected = { v -> onUpdate { it.copy(registrationType = v) } },
          label = "Registration Type",
          placeholder = "Select registration type",
          required = true,
          leadingIcon = Icons.Outlined.Verified,
          testTag = "details_reg_type_dropdown",
        )
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.registrationNumber,
          onValueChange = { v -> onUpdate { it.copy(registrationNumber = v) } },
          label = "Registration / GSTIN Number",
          placeholder = "E.G. A51800012345 OR 27AABCH1234F1Z5",
          required = true,
          leadingIcon = Icons.Outlined.Badge,
          testTag = "details_reg_number_input",
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AirPropTextField(
            value = uiState.yearEstablished,
            onValueChange = { v -> onUpdate { it.copy(yearEstablished = v) } },
            label = "Year Established",
            placeholder = AirPropDateTime.currentYear().toString(),
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f),
            testTag = "details_year_input",
          )
          AirPropDropdownField(
            value = uiState.teamSize,
            options = listOf("1–10 Employees", "11–25 Employees", "26–50 Employees", "50+ Employees"),
            onOptionSelected = { v -> onUpdate { it.copy(teamSize = v) } },
            label = "Team Size",
            placeholder = "Select size",
            required = true,
            modifier = Modifier.weight(1f),
            testTag = "details_team_size_dropdown",
          )
        }
        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.companyFocus,
          onValueChange = { v -> onUpdate { it.copy(companyFocus = v) } },
          label = "Company Profile & Focus",
          placeholder = "Briefly describe your brokerage focus (e.g., residential luxury, commercial leasing, MMR & Pune markets)...",
          required = true,
          singleLine = false,
          minLines = 3,
          testTag = "details_focus_input",
        )

        Spacer(modifier = Modifier.height(22.dp))

        AirPropPrimaryButton(
          text = "Continue to Plan Selection",
          onClick = onContinueClick,
          trailingContent = {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "details_continue_button",
        )

        Spacer(modifier = Modifier.height(24.dp))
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

// Step 4 of 6: Subscription Plan Selection
@Composable
fun SubscriptionPlanScreen(
  uiState: WorkspaceOnboardingUiState,
  onSelectBilling: (String) -> Unit,
  onSelectPlan: (String) -> Unit,
  onBackClick: () -> Unit,
  onContinueClick: () -> Unit,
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
        onBackClick = onBackClick,
        badgeText = "Step 4 of 6",
        progressFraction = 4f / 6f,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 540.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Choose Your\nSubscription Plan",
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Select a plan that fits your brokerage team size. You can switch or upgrade anytime.",
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Monthly / Yearly toggle
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
        ) {
          Row(modifier = Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            val monthlyActive = uiState.billingCycle == "Monthly"
            Surface(
              onClick = { onSelectBilling("Monthly") },
              shape = RoundedCornerShape(8.dp),
              color = if (monthlyActive) AirPropNavy else Color.Transparent,
              modifier = Modifier.testTag("billing_monthly"),
            ) {
              Text(
                text = "Monthly",
                style = MaterialTheme.typography.labelMedium,
                color = if (monthlyActive) Color.White else AirPropTextSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
              onClick = { onSelectBilling("Yearly") },
              shape = RoundedCornerShape(8.dp),
              color = if (!monthlyActive) AirPropNavy else Color.Transparent,
              modifier = Modifier.testTag("billing_yearly"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Yearly",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (!monthlyActive) Color.White else AirPropTextSecondary,
                )
                Spacer(modifier = Modifier.width(6.dp))
                StatusPill(text = "[Save XX%]", styleType = "verified")
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Current Selected Plan Card
        AirPropCard(contentPadding = PaddingValues(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = CircleShape,
              color = AirPropBlueTint,
              modifier = Modifier.size(34.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text("Current Selected Plan", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              val userLimit = when (uiState.selectedPlan) {
                "Starter" -> "[Up to X Users]"
                "Enterprise" -> "[Enterprise User Limit TBD]"
                else -> "[Up to Y Users]"
              }
              Text(
                text = "${uiState.selectedPlan} Plan — $userLimit",
                style = MaterialTheme.typography.titleMedium,
                color = AirPropNavy,
              )
              Text(
                text = buildAnnotatedString {
                  withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = AirPropNavy)) {
                    append("₹[X,XXX] ")
                  }
                  append(if (uiState.billingCycle == "Yearly") "/ year" else "/ month")
                },
                style = MaterialTheme.typography.bodySmall,
                color = AirPropTextSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PlanTierCard(
          name = "Starter",
          description = "For solo brokers and small teams getting organized.",
          userLimit = "[Up to X Users]",
          features = listOf(
            "Lead & customer pipeline",
            "[Listing Limit TBD] active listings",
            "Site visit scheduling & reminders",
            "[Support Tier TBD]",
          ),
          isSelected = uiState.selectedPlan == "Starter",
          isRecommended = false,
          buttonLabel = if (uiState.selectedPlan == "Starter") "Selected Plan" else "Downgrade Plan",
          onClick = { onSelectPlan("Starter") },
        )

        Spacer(modifier = Modifier.height(14.dp))

        PlanTierCard(
          name = "Growth",
          description = "For growing brokerages managing multiple agents and deals.",
          userLimit = "[Up to Y Users]",
          features = listOf(
            "[Listing Limit TBD] listings & leads",
            "Smart property matching & follow-ups",
            "Channel partners & commission tracking",
            "Business analytics & [Support Tier TBD]",
          ),
          isSelected = uiState.selectedPlan == "Growth",
          isRecommended = true,
          buttonLabel = if (uiState.selectedPlan == "Growth") "Selected Plan" else "Select Growth Plan",
          onClick = { onSelectPlan("Growth") },
        )

        Spacer(modifier = Modifier.height(14.dp))

        PlanTierCard(
          name = "Enterprise",
          description = "For multi-branch agencies needing custom controls and scale.",
          userLimit = "[Enterprise User Limit TBD]",
          features = listOf(
            "Everything in Growth included",
            "Multi-branch roles & audit logs",
            "Automated payouts & custom reports",
            "[Dedicated Support & SLA TBD]",
          ),
          isSelected = uiState.selectedPlan == "Enterprise",
          isRecommended = false,
          buttonLabel = if (uiState.selectedPlan == "Enterprise") "Selected Plan" else "Upgrade Plan",
          onClick = { onSelectPlan("Enterprise") },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Plan Comparison Table Card
        AirPropCard(contentPadding = PaddingValues(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Plan Comparison", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
            }
            Text("All prices in INR", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }

          Spacer(modifier = Modifier.height(12.dp))
          PlanComparisonRow("Capability", "Starter", "Growth", isHeader = true)
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          PlanComparisonRow("User Limit", "[X Users]", "[Y Users]")
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          PlanComparisonRow("Active Listings", "[Limit TBD]", "[Limit TBD]")
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          PlanComparisonRow("Property Matching", "—", "Included", highlightRight = true)
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          PlanComparisonRow("Commissions & Deals", "—", "Standard", highlightRight = true)
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          PlanComparisonRow("Support", "[Tier TBD]", "[Tier TBD]")
        }

        Spacer(modifier = Modifier.height(18.dp))

        AirPropSecondaryButton(
          text = "← Back to Company Details",
          onClick = onBackClick,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        AirPropPrimaryButton(
          text = "Continue",
          onClick = onContinueClick,
          trailingContent = {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "plan_continue_button",
        )

        Spacer(modifier = Modifier.height(18.dp))
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Text("[Trial & Cancellation Terms TBD]", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          Spacer(modifier = Modifier.height(4.dp))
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
private fun PlanTierCard(
  name: String,
  description: String,
  userLimit: String,
  features: List<String>,
  isSelected: Boolean,
  isRecommended: Boolean,
  buttonLabel: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = AirPropSurface,
    border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) AirPropBlue else AirPropBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(name, style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
          if (isRecommended) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(999.dp), color = AirPropBlue) {
              Text(
                text = "Recommended",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
        if (isSelected) {
          StatusPill(text = "Selected", styleType = "selected")
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(description, style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary)
      Spacer(modifier = Modifier.height(12.dp))

      Row(verticalAlignment = Alignment.Bottom) {
        Text("₹[X,XXX]", style = MaterialTheme.typography.headlineMedium, color = AirPropNavy)
        Spacer(modifier = Modifier.width(4.dp))
        Text("/ month", style = MaterialTheme.typography.bodyMedium, color = AirPropTextSecondary, modifier = Modifier.padding(bottom = 3.dp))
      }

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = AirPropCanvas,
        border = BorderStroke(1.dp, AirPropBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.PeopleOutline, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(userLimit, style = MaterialTheme.typography.labelMedium, color = AirPropNavy)
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
      Spacer(modifier = Modifier.height(12.dp))

      features.forEach { feat ->
        Row(
          modifier = Modifier.padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Outlined.Check, contentDescription = null, tint = AirPropSuccessText, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(feat, style = MaterialTheme.typography.bodyMedium, color = AirPropNavy)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      if (isSelected) {
        AirPropPrimaryButton(text = buttonLabel, onClick = onClick, modifier = Modifier.fillMaxWidth())
      } else {
        AirPropSecondaryButton(text = buttonLabel, onClick = onClick, modifier = Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
private fun PlanComparisonRow(
  col1: String,
  col2: String,
  col3: String,
  isHeader: Boolean = false,
  highlightRight: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = col1,
      style = if (isHeader) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelMedium,
      color = if (isHeader) AirPropTextSecondary else AirPropNavy,
      modifier = Modifier.weight(1.4f),
    )
    Text(
      text = col2,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isHeader) FontWeight.Normal else FontWeight.SemiBold),
      color = if (isHeader) AirPropTextSecondary else AirPropNavy,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = col3,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = when {
        isHeader -> AirPropBlue
        highlightRight -> AirPropSuccessText
        else -> AirPropNavy
      },
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f),
    )
  }
}

// Step 5 of 6: Invite Your Team
@Composable
fun InviteTeamScreen(
  uiState: WorkspaceOnboardingUiState,
  teamInvites: List<TeamMemberInviteEntity>,
  onUpdate: ((WorkspaceOnboardingUiState) -> WorkspaceOnboardingUiState) -> Unit,
  onAddAnotherMember: () -> Unit,
  onSendInvitations: () -> Unit,
  onSkipForNow: () -> Unit,
  onBackClick: () -> Unit,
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
        onBackClick = onBackClick,
        badgeText = "Step 5 of 6",
        progressFraction = 5f / 6f,
      )

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Invite Your Team",
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Send email invitations to your employees, assign their department and reporting manager, and onboard them to your AirProp workspace.",
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Growth Plan Remaining Slots Card
        AirPropCard(contentPadding = PaddingValues(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(10.dp), color = AirPropBlueTint, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(20.dp))
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text("${uiState.selectedPlan} Plan", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Text("Remaining Slots: [Plan Limit TBD]", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
            }
            Surface(shape = RoundedCornerShape(999.dp), color = AirPropCanvas, border = BorderStroke(1.dp, AirPropBorder)) {
              Text(
                text = "${uiState.addedMembersCount} Added",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AirPropNavy,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(visible = uiState.teamInviteError != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropErrorBg,
            border = BorderStroke(1.dp, AirPropErrorBorder),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = AirPropError, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(uiState.teamInviteError ?: "", style = MaterialTheme.typography.bodySmall, color = AirPropError)
            }
          }
        }

        AirPropCard(contentPadding = PaddingValues(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier.size(24.dp).clip(CircleShape).background(AirPropNavy),
              contentAlignment = Alignment.Center,
            ) {
              Text("1", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text("Team Member 1", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
          }

          Spacer(modifier = Modifier.height(16.dp))

          AirPropTextField(
            value = uiState.memberName,
            onValueChange = { v -> onUpdate { it.copy(memberName = v) } },
            label = "Employee Name",
            placeholder = "e.g. Aarav Sharma",
            required = true,
            leadingIcon = Icons.Outlined.PersonOutline,
            testTag = "team_member_name_input",
          )
          Spacer(modifier = Modifier.height(14.dp))

          AirPropTextField(
            value = uiState.memberEmail,
            onValueChange = { v -> onUpdate { it.copy(memberEmail = v) } },
            label = "Employee Email Address",
            placeholder = "name@company.in",
            required = true,
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            testTag = "team_member_email_input",
          )
          Spacer(modifier = Modifier.height(14.dp))

          AirPropDropdownField(
            value = uiState.memberDepartment,
            options = listOf("Sales", "Leasing", "Operations", "Marketing"),
            onOptionSelected = { v -> onUpdate { it.copy(memberDepartment = v) } },
            label = "Department",
            placeholder = "Select department",
            required = true,
            leadingIcon = Icons.Outlined.Apartment,
            testTag = "team_department_dropdown",
          )
          Spacer(modifier = Modifier.height(14.dp))

          AirPropDropdownField(
            value = uiState.memberRole,
            options = listOf("Advisor", "Senior Advisor", "Team Lead", "Operations Coordinator"),
            onOptionSelected = { v -> onUpdate { it.copy(memberRole = v) } },
            label = "Role",
            placeholder = "Select role",
            required = true,
            leadingIcon = Icons.Outlined.WorkOutline,
            testTag = "team_role_dropdown",
          )
          Spacer(modifier = Modifier.height(14.dp))

          AirPropDropdownField(
            value = uiState.reportingManager,
            options = listOf("Arjun Mehta", "Elena Rostova", "Rahul Kumar"),
            onOptionSelected = { v -> onUpdate { it.copy(reportingManager = v) } },
            label = "Reporting Manager",
            placeholder = "Select reporting manager",
            required = true,
            leadingIcon = Icons.Outlined.SupervisorAccount,
            testTag = "team_manager_dropdown",
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          onClick = onAddAnotherMember,
          shape = RoundedCornerShape(12.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("add_another_member_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, tint = AirPropBlue, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Another Member", style = MaterialTheme.typography.labelLarge, color = AirPropNavy)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AirPropCard(contentPadding = PaddingValues(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Invitation Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AirPropNavy)
            Text("Recent Activity", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
          }
          Spacer(modifier = Modifier.height(12.dp))

          teamInvites.forEachIndexed { idx, invite ->
            if (idx > 0) {
              HorizontalDivider(color = AirPropBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(invite.employeeName, style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
                Text("${invite.employeeEmail} • ${invite.department}", style = MaterialTheme.typography.bodySmall, color = AirPropTextSecondary)
              }
              StatusPill(text = invite.status)
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        AirPropPrimaryButton(
          text = "Send Invitations",
          onClick = onSendInvitations,
          modifier = Modifier.fillMaxWidth(),
          testTag = "send_invitations_button",
        )
        Spacer(modifier = Modifier.height(10.dp))
        AirPropSecondaryButton(
          text = "Skip for Now",
          onClick = onSkipForNow,
          modifier = Modifier.fillMaxWidth(),
          testTag = "skip_invitations_button",
        )

        Spacer(modifier = Modifier.height(18.dp))
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "You can also invite or manage team members anytime in Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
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

// Step 6 of 6: Workspace Created Successfully!
@Composable
fun WorkspaceCreatedScreen(
  companyName: String,
  selectedPlan: String,
  adminEmail: String = "",
  onGoToDashboard: () -> Unit,
  onBackClick: () -> Unit,
) {
  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Custom green Step 5 of 5 header matching screenshot
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            onClick = onBackClick,
            shape = CircleShape,
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AirPropNavy, modifier = Modifier.size(20.dp))
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            AirPropLogoBox(size = 34.dp, cornerRadius = 9.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("AirProp", style = MaterialTheme.typography.titleLarge, color = AirPropNavy)
          }

          StatusPill(text = "Step 6 of 6", styleType = "verified")
        }

        Spacer(modifier = Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(AirPropSuccess),
        )
      }

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(modifier = Modifier.height(26.dp))

        Box(contentAlignment = Alignment.BottomEnd) {
          Surface(
            shape = CircleShape,
            color = AirPropSuccessBg,
            border = BorderStroke(1.5.dp, AirPropSuccessBorder),
            modifier = Modifier.size(96.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Outlined.Home, contentDescription = null, tint = AirPropNavy, modifier = Modifier.size(42.dp))
            }
          }
          Surface(
            shape = CircleShape,
            color = AirPropSuccess,
            border = BorderStroke(2.dp, Color.White),
            modifier = Modifier.size(34.dp).offset(x = 2.dp, y = 2.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = AirPropSuccessBg,
          border = BorderStroke(1.dp, AirPropSuccessBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.Verified, contentDescription = null, tint = AirPropSuccessText, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Workspace Active", style = MaterialTheme.typography.labelMedium, color = AirPropSuccessText)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Workspace Created\nSuccessfully!",
          style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
          color = AirPropNavy,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Your real estate business workspace is ready. Sign in with your administrator credentials to manage listings, leads, and deals.",
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        AirPropCard(contentPadding = PaddingValues(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Company Setup Progress", style = MaterialTheme.typography.titleMedium, color = AirPropNavy)
            StatusPill(text = "100% Complete", styleType = "100% complete")
          }
          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = AirPropBorder, thickness = 1.dp)
          Spacer(modifier = Modifier.height(10.dp))

          SetupProgressRow("Company Information", companyName.ifBlank { "Harborview Realty" })
          SetupProgressRow("Administrator Account", adminEmail.ifBlank { "Configured" }, valueColor = AirPropSuccessText)
          SetupProgressRow("Company Details & Registration", "Verified", valueColor = AirPropSuccessText)
          SetupProgressRow("Subscription Plan", "$selectedPlan Plan", valueColor = AirPropNavy, boldValue = true)
          SetupProgressRow("Team Invitations", "Dispatched")
        }

        Spacer(modifier = Modifier.height(22.dp))

        AirPropPrimaryButton(
          text = "Go to Dashboard",
          onClick = onGoToDashboard,
          trailingContent = {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "workspace_created_dashboard_button",
        )
      }

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.height(36.dp))

      Text(text = stringResource(R.string.tagline), style = MaterialTheme.typography.bodyMedium, color = AirPropNavy)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.copyright_footer, AirPropDateTime.currentYear()),
        style = MaterialTheme.typography.bodySmall,
        color = AirPropTextSecondary,
        modifier = Modifier.padding(bottom = 18.dp),
      )
    }
  }
}

@Composable
private fun SetupProgressRow(
  label: String,
  value: String,
  valueColor: Color = AirPropTextSecondary,
  boldValue: Boolean = false,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = AirPropSuccessText, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(label, style = MaterialTheme.typography.bodyMedium, color = AirPropNavy)
    }
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium),
      color = valueColor,
    )
  }
}
