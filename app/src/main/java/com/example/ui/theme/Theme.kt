package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AirPropLightColorScheme = lightColorScheme(
  primary = AirPropBlue,
  onPrimary = AirPropSurface,
  primaryContainer = AirPropBlueTint,
  onPrimaryContainer = AirPropNavy,
  secondary = AirPropNavy,
  onSecondary = AirPropSurface,
  secondaryContainer = AirPropMutedButtonBg,
  onSecondaryContainer = AirPropNavy,
  background = AirPropCanvas,
  onBackground = AirPropNavy,
  surface = AirPropSurface,
  onSurface = AirPropTextBody,
  surfaceVariant = AirPropFieldBg,
  onSurfaceVariant = AirPropTextSecondary,
  outline = AirPropBorder,
  outlineVariant = AirPropFieldBorder,
  error = AirPropError,
  onError = AirPropSurface,
  errorContainer = AirPropErrorBg,
  onErrorContainer = AirPropError,
)

private val AirPropShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
)

@Composable
fun AirPropTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = AirPropLightColorScheme,
    typography = Typography,
    shapes = AirPropShapes,
    content = content,
  )
}
