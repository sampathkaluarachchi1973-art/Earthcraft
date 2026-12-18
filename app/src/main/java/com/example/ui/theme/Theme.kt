package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EarthcraftColorScheme = darkColorScheme(
  primary = RkElectricTurquoise,
  onPrimary = RkDeepNavy,
  primaryContainer = RkTurquoiseContainer,
  onPrimaryContainer = RkCrispWhite,
  secondary = RkBioEmerald,
  onSecondary = RkDeepNavy,
  secondaryContainer = RkNavyCard,
  onSecondaryContainer = RkCrispWhite,
  tertiary = RkAmberTelemetry,
  onTertiary = RkDeepNavy,
  background = RkDeepNavy,
  onBackground = RkCrispWhite,
  surface = RkNavySurface,
  onSurface = RkCrispWhite,
  surfaceVariant = RkNavyCard,
  onSurfaceVariant = RkMutedIce,
  outline = RkNavyBorder,
  outlineVariant = RkNavyCard,
  error = RkCoralAlert,
  onError = RkDeepNavy,
)

val EarthcraftShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = EarthcraftColorScheme,
    typography = Typography,
    shapes = EarthcraftShapes,
    content = content,
  )
}
