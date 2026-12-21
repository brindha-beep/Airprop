package com.example.ui.auth

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AirPropAuthHeader
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropTextField
import com.example.util.AirPropDateTime
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSuccessBg
import com.example.ui.theme.AirPropSuccessBorder
import com.example.ui.theme.AirPropSuccessText
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

@Composable
fun ForgotPasswordScreen(
  uiState: ForgotPasswordUiState,
  onEmailChange: (String) -> Unit,
  onSendResetLink: () -> Unit,
  onBackToLogin: () -> Unit,
) {
  val isValidEmail = Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()

  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AirPropAuthHeader(onBackClick = onBackToLogin)

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.LockReset,
              contentDescription = null,
              tint = AirPropNavy,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.forgot_password_title),
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.forgot_password_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(22.dp))

        AirPropTextField(
          value = uiState.email,
          onValueChange = onEmailChange,
          label = stringResource(R.string.email_address),
          placeholder = stringResource(R.string.email_placeholder),
          required = true,
          leadingIcon = Icons.Outlined.Email,
          errorMessage = uiState.emailError,
          keyboardType = KeyboardType.Email,
          testTag = "forgot_email_input",
        )

        Spacer(modifier = Modifier.height(20.dp))

        AirPropPrimaryButton(
          text = stringResource(R.string.send_reset_link),
          onClick = onSendResetLink,
          isMuted = !isValidEmail,
          modifier = Modifier.fillMaxWidth(),
          testTag = "send_reset_link_button",
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.back_to_login),
            style = MaterialTheme.typography.labelLarge,
            color = AirPropBlue,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onBackToLogin)
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("forgot_back_to_login"),
          )
        }
      }

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.height(40.dp))

      Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.bodyMedium,
        color = AirPropNavy,
      )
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
fun ResetLinkConfirmationScreen(
  targetEmail: String,
  confirmationBanner: String?,
  onContinueToResetPassword: () -> Unit,
  onResendLink: () -> Unit,
  onBackToForgotPassword: () -> Unit,
  onBackToLogin: () -> Unit,
) {
  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AirPropAuthHeader(onBackClick = onBackToForgotPassword)

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSuccessBg,
            border = BorderStroke(1.dp, AirPropSuccessBorder),
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.MarkEmailRead,
                contentDescription = null,
                tint = AirPropSuccessText,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
          ) {
            Text(
              text = targetEmail,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = AirPropNavy,
              modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("reset_confirmation_email_pill"),
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = stringResource(R.string.reset_link_confirmation_title),
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.reset_link_confirmation_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedVisibility(visible = confirmationBanner != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSuccessBg,
            border = BorderStroke(1.dp, AirPropSuccessBorder),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 14.dp)
              .testTag("reset_confirmation_resend_banner"),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = AirPropSuccessText,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = confirmationBanner ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropSuccessText,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Email,
              contentDescription = null,
              tint = AirPropBlue,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.did_not_receive_email),
              style = MaterialTheme.typography.bodySmall,
              color = AirPropTextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        AirPropPrimaryButton(
          text = stringResource(R.string.continue_to_reset_password),
          onClick = onContinueToResetPassword,
          trailingContent = {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "reset_confirmation_continue_button",
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onResendLink)
              .padding(vertical = 8.dp)
              .testTag("reset_confirmation_resend_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = null,
              tint = AirPropBlue,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.resend_link),
              style = MaterialTheme.typography.labelLarge,
              color = AirPropBlue,
            )
          }

          Text(
            text = stringResource(R.string.back_to_login),
            style = MaterialTheme.typography.labelLarge,
            color = AirPropBlue,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onBackToLogin)
              .padding(vertical = 8.dp)
              .testTag("reset_confirmation_back_to_login"),
          )
        }
      }

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.height(40.dp))

      Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.bodyMedium,
        color = AirPropNavy,
      )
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
fun ResetPasswordScreen(
  targetEmail: String,
  uiState: ResetPasswordUiState,
  onNewPasswordChange: (String) -> Unit,
  onConfirmPasswordChange: (String) -> Unit,
  onSubmitReset: () -> Unit,
  onResendLink: () -> Unit,
  onBackToLogin: () -> Unit,
  onBackClick: () -> Unit = onBackToLogin,
) {
  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AirPropAuthHeader(onBackClick = onBackClick)

      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
      ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.Password,
                contentDescription = null,
                tint = AirPropNavy,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
          ) {
            Text(
              text = targetEmail,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = AirPropNavy,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = stringResource(R.string.reset_password_title),
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.reset_password_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        AnimatedVisibility(visible = uiState.infoBanner != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = AirPropSuccessBg,
            border = BorderStroke(1.dp, AirPropSuccessBorder),
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = AirPropSuccessText,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = uiState.infoBanner ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = AirPropSuccessText,
              )
            }
          }
        }

        AirPropTextField(
          value = uiState.newPassword,
          onValueChange = onNewPasswordChange,
          label = stringResource(R.string.new_password),
          placeholder = stringResource(R.string.enter_new_password),
          required = true,
          leadingIcon = Icons.Outlined.Lock,
          isPassword = true,
          testTag = "reset_new_password_input",
        )

        Spacer(modifier = Modifier.height(10.dp))

        PasswordRequirementItem(
          text = stringResource(R.string.rule_8_chars),
          met = uiState.hasMinLength,
        )
        PasswordRequirementItem(
          text = stringResource(R.string.rule_uppercase),
          met = uiState.hasUppercase,
        )
        PasswordRequirementItem(
          text = stringResource(R.string.rule_number),
          met = uiState.hasNumber,
        )

        Spacer(modifier = Modifier.height(14.dp))

        AirPropTextField(
          value = uiState.confirmPassword,
          onValueChange = onConfirmPasswordChange,
          label = stringResource(R.string.confirm_new_password),
          placeholder = stringResource(R.string.reenter_new_password),
          required = true,
          leadingIcon = Icons.Outlined.RadioButtonUnchecked,
          isPassword = true,
          errorMessage = uiState.confirmError,
          testTag = "reset_confirm_password_input",
        )

        Spacer(modifier = Modifier.height(20.dp))

        AirPropPrimaryButton(
          text = stringResource(R.string.reset_password_title),
          onClick = onSubmitReset,
          isMuted = !uiState.allRulesMet,
          modifier = Modifier.fillMaxWidth(),
          testTag = "reset_password_submit_button",
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onResendLink)
              .padding(vertical = 8.dp)
              .testTag("resend_link_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = null,
              tint = AirPropBlue,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.resend_link),
              style = MaterialTheme.typography.labelLarge,
              color = AirPropBlue,
            )
          }

          Text(
            text = stringResource(R.string.back_to_login),
            style = MaterialTheme.typography.labelLarge,
            color = AirPropBlue,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onBackToLogin)
              .padding(vertical = 8.dp)
              .testTag("reset_back_to_login"),
          )
        }
      }

      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.height(36.dp))

      Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.bodyMedium,
        color = AirPropNavy,
      )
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
fun PasswordRequirementItem(
  text: String,
  met: Boolean,
) {
  Row(
    modifier = Modifier.padding(vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (met) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
      contentDescription = null,
      tint = if (met) AirPropSuccessText else AirPropTextSecondary,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = if (met) AirPropSuccessText else AirPropTextSecondary,
    )
  }
}
