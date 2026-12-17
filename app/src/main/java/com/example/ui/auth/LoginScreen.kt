package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropLogoBox
import com.example.ui.components.AirPropMiniSkyline
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropTextField
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccess
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropTextSecondary
import com.example.ui.theme.AirPropTheme

@Composable
fun LoginScreen(
  uiState: LoginUiState,
  onEmailChange: (String) -> Unit,
  onPasswordChange: (String) -> Unit,
  onRememberMeChange: (Boolean) -> Unit,
  onForgotPasswordClick: () -> Unit,
  onLoginClick: () -> Unit,
  onContinueToDashboard: () -> Unit,
  onCreateWorkspaceClick: () -> Unit = {},
) {
  val scrollState = rememberScrollState()

  AirPropBackgroundContainer {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      val viewportHeight = maxHeight
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .heightIn(min = viewportHeight)
          .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Spacer(modifier = Modifier.height(34.dp))

          Box(contentAlignment = Alignment.Center) {
            AirPropMiniSkyline(modifier = Modifier.align(Alignment.Center))
            AirPropLogoBox(size = 64.dp, cornerRadius = 16.dp)
          }

          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = AirPropNavy,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = AirPropTextSecondary,
          )

          Spacer(modifier = Modifier.height(32.dp))

          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = stringResource(R.string.welcome_back),
              style = MaterialTheme.typography.headlineLarge,
              color = AirPropNavy,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.login_subtitle),
              style = MaterialTheme.typography.bodyLarge,
              color = AirPropTextSecondary,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Empty field validation banner
            AnimatedVisibility(visible = uiState.bannerError != null) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropErrorBg,
                border = BorderStroke(1.dp, AirPropErrorBorder),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 16.dp)
                  .testTag("login_error_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = AirPropError,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = uiState.bannerError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AirPropError,
                  )
                }
              }
            }

            // Success banner
            AnimatedVisibility(visible = uiState.isSuccess) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = AirPropSuccessBg,
                border = BorderStroke(1.dp, AirPropSuccessBorder),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 16.dp)
                  .testTag("login_success_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = AirPropSuccessText,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = stringResource(R.string.login_success_banner),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = AirPropSuccessText,
                  )
                }
              }
            }

            AirPropTextField(
              value = uiState.email,
              onValueChange = onEmailChange,
              label = stringResource(R.string.email_address),
              placeholder = stringResource(R.string.email_placeholder),
              required = true,
              leadingIcon = Icons.Outlined.Email,
              errorMessage = uiState.emailError,
              keyboardType = KeyboardType.Email,
              testTag = "login_email_input",
            )

            Spacer(modifier = Modifier.height(16.dp))

            AirPropTextField(
              value = uiState.password,
              onValueChange = onPasswordChange,
              label = stringResource(R.string.password),
              placeholder = stringResource(R.string.password_placeholder),
              required = true,
              leadingIcon = Icons.Outlined.Lock,
              isPassword = true,
              errorMessage = uiState.passwordError,
              testTag = "login_password_input",
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable { onRememberMeChange(!uiState.rememberMe) }
                  .testTag("remember_me_row"),
              ) {
                Checkbox(
                  checked = uiState.rememberMe,
                  onCheckedChange = onRememberMeChange,
                  colors = CheckboxDefaults.colors(
                    checkedColor = AirPropBlue,
                    uncheckedColor = AirPropTextSecondary,
                  ),
                )
                Text(
                  text = stringResource(R.string.remember_me),
                  style = MaterialTheme.typography.bodyMedium,
                  color = AirPropTextSecondary,
                )
              }

              Text(
                text = stringResource(R.string.forgot_password_q),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                color = AirPropBlue,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable(onClick = onForgotPasswordClick)
                  .padding(horizontal = 4.dp, vertical = 12.dp)
                  .testTag("forgot_password_link"),
              )
            }

            Spacer(modifier = Modifier.height(18.dp))

            when {
              uiState.isSuccess -> {
                AirPropPrimaryButton(
                  text = stringResource(R.string.continue_to_dashboard),
                  onClick = onContinueToDashboard,
                  containerColor = AirPropSuccess,
                  contentColor = Color.White,
                  leadingContent = {
                    Icon(
                      imageVector = Icons.Outlined.CheckCircle,
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                    )
                  },
                  trailingContent = {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "continue_to_dashboard_button",
                )
              }

              uiState.isLoading -> {
                AirPropPrimaryButton(
                  text = stringResource(R.string.signing_in),
                  onClick = {},
                  enabled = true,
                  containerColor = AirPropNavy,
                  contentColor = Color.White,
                  leadingContent = {
                    CircularProgressIndicator(
                      modifier = Modifier.size(18.dp),
                      strokeWidth = 2.2.dp,
                      color = Color.White,
                    )
                  },
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "login_loading_button",
                )
              }

              else -> {
                val hasAnyInput = uiState.email.isNotBlank() || uiState.password.isNotBlank()
                AirPropPrimaryButton(
                  text = stringResource(R.string.login),
                  onClick = onLoginClick,
                  isMuted = !hasAnyInput,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "login_submit_button",
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.new_to_airprop),
                style = MaterialTheme.typography.bodyMedium,
                color = AirPropTextSecondary,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.create_workspace_link),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = AirPropBlue,
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable(onClick = onCreateWorkspaceClick)
                  .padding(horizontal = 6.dp, vertical = 12.dp)
                  .testTag("create_workspace_link"),
              )
            }
          }
        }

        Column(
          modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.VerifiedUser,
              contentDescription = null,
              tint = AirPropTextSecondary,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.encrypted_workspace_access),
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.copyright_footer),
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, name = "Login - Standard Phone", widthDp = 390, heightDp = 844)
@Composable
private fun LoginScreenPhonePreview() {
  AirPropTheme {
    LoginScreen(
      uiState = LoginUiState(),
      onEmailChange = {},
      onPasswordChange = {},
      onRememberMeChange = {},
      onForgotPasswordClick = {},
      onLoginClick = {},
      onContinueToDashboard = {},
      onCreateWorkspaceClick = {},
    )
  }
}

@Preview(showBackground = true, name = "Login - Compact / Keyboard Open", widthDp = 360, heightDp = 480)
@Composable
private fun LoginScreenCompactPreview() {
  AirPropTheme {
    LoginScreen(
      uiState = LoginUiState(email = "elena@harborviewrealty.com"),
      onEmailChange = {},
      onPasswordChange = {},
      onRememberMeChange = {},
      onForgotPasswordClick = {},
      onLoginClick = {},
      onContinueToDashboard = {},
      onCreateWorkspaceClick = {},
    )
  }
}
