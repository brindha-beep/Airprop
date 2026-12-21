package com.example.ui.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AirPropBackgroundContainer
import com.example.ui.components.AirPropLogoBox
import com.example.util.AirPropDateTime
import com.example.ui.theme.AirPropBlue
import com.example.ui.theme.AirPropBorder
import com.example.ui.theme.AirPropNavy
import com.example.ui.theme.AirPropSurface
import com.example.ui.theme.AirPropTextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  isAuthenticated: Boolean,
  isSessionLoaded: Boolean = true,
  splashDelayMs: Long = 700L,
  onNavigateToLogin: () -> Unit,
  onNavigateToDashboard: () -> Unit,
) {
  val currentIsAuthenticated by rememberUpdatedState(isAuthenticated)
  val currentNavigateToLogin by rememberUpdatedState(onNavigateToLogin)
  val currentNavigateToDashboard by rememberUpdatedState(onNavigateToDashboard)
  var hasNavigated by remember { mutableStateOf(false) }

  LaunchedEffect(isSessionLoaded) {
    if (isSessionLoaded && !hasNavigated) {
      delay(splashDelayMs)
      if (!hasNavigated) {
        hasNavigated = true
        if (currentIsAuthenticated) {
          currentNavigateToDashboard()
        } else {
          currentNavigateToLogin()
        }
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "splash_progress")
  val progress by infiniteTransition.animateFloat(
    initialValue = 0.28f,
    targetValue = 0.72f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "progress_bar",
  )

  AirPropBackgroundContainer {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 16.dp)
        .testTag("splash_screen"),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top version and Secure Boot pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.app_version),
          style = MaterialTheme.typography.bodyMedium,
          color = AirPropTextSecondary,
        )

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = AirPropSurface,
          border = BorderStroke(1.dp, AirPropBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(AirPropBlue),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.secure_boot),
              style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
              color = AirPropNavy,
            )
          }
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      // Center Brand Mark
      AirPropLogoBox(size = 86.dp, cornerRadius = 22.dp)
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
        color = AirPropNavy,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.splash_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = AirPropTextSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Progress bar & checking session status
      Box(
        modifier = Modifier
          .widthIn(max = 260.dp)
          .fillMaxWidth(0.75f)
          .height(6.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(AirPropBorder),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(progress)
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(AirPropBlue),
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("splash_checking_auth"),
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = AirPropBlue,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = if (isSessionLoaded) {
            stringResource(R.string.preparing_workspace)
          } else {
            stringResource(R.string.checking_authentication)
          },
          style = MaterialTheme.typography.bodyMedium,
          color = AirPropNavy,
        )
      }

      Spacer(modifier = Modifier.weight(1.1f))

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
        modifier = Modifier.padding(bottom = 10.dp),
      )
    }
  }
}
