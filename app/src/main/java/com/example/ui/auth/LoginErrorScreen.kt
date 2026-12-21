package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropLogoBox
import com.example.util.AirPropDateTime
import com.example.ui.components.AirPropMiniSkyline
import com.example.ui.components.AirPropPrimaryButton
import com.example.ui.components.AirPropSecondaryButton
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropError
import com.example.ui.theme.AirPropErrorBg
import com.example.ui.theme.AirPropErrorBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary

@Composable
fun LoginErrorScreen(
  uiState: LoginErrorUiState,
  onTryAgain: () -> Unit,
  onBackToLogin: () -> Unit,
) {
  BackHandler(onBack = onBackToLogin)

  val isOffline = uiState.errorType == LoginNetworkErrorType.NO_INTERNET
  val errorTitle = if (isOffline) "Connection Error" else "Server Unavailable"
  val errorMessage = if (isOffline) {
    "Unable to reach AirProp servers. Check your internet connection and try again."
  } else {
    "AirProp authentication servers are temporarily unavailable or the login request failed. Please try again shortly."
  }
  val errorIcon = if (isOffline) Icons.Outlined.WifiOff else Icons.Outlined.CloudOff

  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .weight(1f, fill = false),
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

        Surface(
          shape = CircleShape,
          color = AirPropErrorBg,
          border = BorderStroke(1.5.dp, AirPropErrorBorder),
          modifier = Modifier.size(84.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = errorIcon,
              contentDescription = errorTitle,
              tint = AirPropError,
              modifier = Modifier.size(38.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = errorTitle,
          style = MaterialTheme.typography.headlineLarge,
          color = AirPropNavy,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = if (isOffline) {
            "No active internet connection detected."
          } else {
            "We couldn't sign you in right now."
          },
          style = MaterialTheme.typography.bodyLarge,
          color = AirPropTextSecondary,
          textAlign = TextAlign.Center,
        )

        if (uiState.attemptedEmail.isNotBlank()) {
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = AirPropSurface,
            border = BorderStroke(1.dp, AirPropBorder),
          ) {
            Text(
              text = uiState.attemptedEmail,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = AirPropNavy,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AirPropErrorBg,
          border = BorderStroke(1.dp, AirPropErrorBorder),
          modifier = Modifier.fillMaxWidth().testTag("login_network_error_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = errorIcon,
              contentDescription = null,
              tint = AirPropError,
              modifier = Modifier.padding(top = 2.dp).size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = errorTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AirPropError,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = AirPropError,
              )
            }
          }
        }

        AnimatedVisibility(visible = uiState.inlineFeedback != null) {
          Text(
            text = uiState.inlineFeedback ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = AirPropTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isRetrying) {
          AirPropPrimaryButton(
            text = "Retrying Connection...",
            onClick = {},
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
            testTag = "login_error_retrying_button",
          )
        } else {
          AirPropPrimaryButton(
            text = "Try Again",
            onClick = onTryAgain,
            leadingContent = {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
              )
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "login_error_retry_button",
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AirPropSecondaryButton(
          text = "Back to Login",
          onClick = onBackToLogin,
          modifier = Modifier.fillMaxWidth(),
          testTag = "login_error_back_button",
        )
      }

      Spacer(modifier = Modifier.weight(1f, fill = true))
      Spacer(modifier = Modifier.height(36.dp))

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
        text = stringResource(R.string.copyright_footer, AirPropDateTime.currentYear()),
        style = MaterialTheme.typography.bodySmall,
        color = AirPropTextSecondary,
        modifier = Modifier.padding(bottom = 18.dp),
      )
    }
  }
}
