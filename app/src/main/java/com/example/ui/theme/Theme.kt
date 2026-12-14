package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SpotItLightColorScheme =
  lightColorScheme(
    primary = SunnyTurquoise,
    onPrimary = WarmWhite,
    primaryContainer = SunnyTurquoiseContainer,
    onPrimaryContainer = DeepInk,
    secondary = CoralPop,
    onSecondary = WarmWhite,
    secondaryContainer = CoralPopContainer,
    onSecondaryContainer = DeepInk,
    tertiary = SunnyGold,
    onTertiary = DeepInk,
    tertiaryContainer = SunnyGoldContainer,
    onTertiaryContainer = DeepInk,
    background = CreamCanvas,
    onBackground = DeepInk,
    surface = WarmWhite,
    onSurface = DeepInk,
    surfaceVariant = SoftCloud,
    onSurfaceVariant = MutedSlate,
    outline = CartoonOutline,
  )

val SpotItShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
  )

@Composable
fun SpotItTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = SpotItLightColorScheme,
    typography = SpotItTypography,
    shapes = SpotItShapes,
    content = content,
  )
}
