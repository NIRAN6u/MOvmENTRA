package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MovmentraExtendedColors(
  val onyx: Color = Onyx,
  val graphite: Color = Graphite,
  val glassFill: Color = GlassFill,
  val glassFillStrong: Color = GlassFillStrong,
  val glassBorder: Color = GlassBorder,
  val glassBorderBright: Color = GlassBorderBright,
  val emberRed: Color = EmberRed,
  val emberDeep: Color = EmberDeep,
  val emberGlow: Color = EmberGlow,
  val cobaltBlue: Color = CobaltBlue,
  val skyBlue: Color = SkyBlue,
  val tangerine: Color = Tangerine,
  val blushPink: Color = BlushPink,
  val ashGrey: Color = AshGrey,
  val snowWhite: Color = SnowWhite,
)

val LocalMovmentraColors = staticCompositionLocalOf { MovmentraExtendedColors() }

private val MovmentraDarkColorScheme = darkColorScheme(
  primary = EmberRed,
  onPrimary = SnowWhite,
  primaryContainer = EmberDeep,
  onPrimaryContainer = SnowWhite,
  secondary = CobaltBlue,
  onSecondary = SnowWhite,
  secondaryContainer = Graphite,
  onSecondaryContainer = SkyBlue,
  tertiary = Tangerine,
  onTertiary = Onyx,
  tertiaryContainer = Graphite,
  onTertiaryContainer = Tangerine,
  background = Onyx,
  onBackground = SnowWhite,
  surface = Graphite,
  onSurface = SnowWhite,
  surfaceVariant = GraphiteSoft,
  onSurfaceVariant = AshGrey,
  outline = GlassBorder,
  outlineVariant = GlassFillStrong,
)

val MovmentraShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MovmentraTheme(
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalMovmentraColors provides MovmentraExtendedColors(),
  ) {
    MaterialTheme(
      colorScheme = MovmentraDarkColorScheme,
      typography = MovmentraTypography,
      shapes = MovmentraShapes,
      content = content,
    )
  }
}

object MovmentraTokens {
  val colors: MovmentraExtendedColors
    @Composable get() = LocalMovmentraColors.current
}
