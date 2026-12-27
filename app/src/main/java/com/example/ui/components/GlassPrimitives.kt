package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GlassFillStrong
import com.example.ui.theme.Graphite
import com.example.ui.theme.MovmentraTokens
import com.example.ui.theme.Onyx
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Stylized MOvmENTRA brand wordmark using Space Grotesk with crisp weight/accent contrast on "vm".
 */
@Composable
fun MovmentraWordmark(
  modifier: Modifier = Modifier,
  fontSize: TextUnit = 21.sp,
) {
  val text = buildAnnotatedString {
    withStyle(
      SpanStyle(
        color = SnowWhite,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
      ),
    ) {
      append("MO")
    }
    withStyle(
      SpanStyle(
        color = EmberRed,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.4).sp,
      ),
    ) {
      append("vm")
    }
    withStyle(
      SpanStyle(
        color = SnowWhite,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
      ),
    ) {
      append("ENTRA")
    }
  }
  Text(
    text = text,
    fontSize = fontSize,
    maxLines = 1,
    modifier = modifier,
  )
}

/**
 * Ambient Onyx studio backdrop with subtle Ember Deep & Cobalt glow pools (no purple).
 */
@Composable
fun StudioAmbientBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .background(Onyx)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              EmberDeep.copy(alpha = 0.28f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.88f, size.height * 0.08f),
            radius = size.width * 0.72f,
          ),
          center = Offset(size.width * 0.88f, size.height * 0.08f),
          radius = size.width * 0.72f,
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0xFF142A4A).copy(alpha = 0.20f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.12f, size.height * 0.42f),
            radius = size.width * 0.65f,
          ),
          center = Offset(size.width * 0.12f, size.height * 0.42f),
          radius = size.width * 0.65f,
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              EmberDeep.copy(alpha = 0.18f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.76f, size.height * 0.94f),
            radius = size.width * 0.58f,
          ),
          center = Offset(size.width * 0.76f, size.height * 0.94f),
          radius = size.width * 0.58f,
        )
      },
    content = content,
  )
}

/**
 * Translucent dark liquid-glass surface with subtle top rim catchlight and 14% hairline border.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  borderColor: Color = if (elevated) GlassBorderBright else GlassBorder,
  fillBrush: Brush? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val defaultBrush = remember(elevated) {
    if (elevated) {
      Brush.verticalGradient(
        colors = listOf(
          Color(0xF0202026),
          Color(0xE6141418),
        ),
      )
    } else {
      Brush.verticalGradient(
        colors = listOf(
          GlassFillStrong,
          GlassFill,
        ),
      )
    }
  }
  Box(
    modifier = modifier
      .clip(shape)
      .background(fillBrush ?: defaultBrush)
      .border(width = 1.dp, color = borderColor, shape = shape),
    content = content,
  )
}

/**
 * Subtle tactile press-scale feedback with Material ripple for interactive controls.
 */
fun Modifier.studioPressScale(
  pressedScale: Float = 0.95f,
  interactionSource: MutableInteractionSource,
): Modifier = composed {
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) pressedScale else 1f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = 550f),
    label = "press_scale",
  )
  graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

/**
 * Tactile circular color-coded icon badge matching the reference video's contextual row badges.
 */
@Composable
fun CircularAccentBadge(
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
  iconSize: Dp = 18.dp,
  iconTint: Color = SnowWhite,
  contentDescription: String? = null,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(
        Brush.verticalGradient(
          colors = listOf(
            accentColor,
            accentColor.copy(alpha = 0.78f),
          ),
        ),
      )
      .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = iconTint,
      modifier = Modifier.size(iconSize),
    )
  }
}

/**
 * Compact pill badge communicating processing mode (On-Device / Cloud AI / Hybrid) or status.
 */
@Composable
fun StatusPill(
  label: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  showDot: Boolean = true,
) {
  Row(
    modifier = modifier
      .clip(CircleShape)
      .background(accentColor.copy(alpha = 0.14f))
      .border(0.75.dp, accentColor.copy(alpha = 0.36f), CircleShape)
      .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (showDot) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(accentColor),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(
        color = if (accentColor == MovmentraTokens.colors.ashGrey) SnowWhite else accentColor,
        fontWeight = FontWeight.SemiBold,
      ),
      maxLines = 1,
    )
  }
}

/**
 * Reusable glossy Ember Red primary pill action button with soft Ember Deep aura shadow.
 */
@Composable
fun EmberActionButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Row(
    modifier = modifier
      .studioPressScale(0.95f, interactionSource)
      .drawBehind {
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(EmberRed.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(size.width / 2f, size.height * 0.65f),
            radius = size.width * 0.65f,
          ),
          cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
        )
      }
      .clip(CircleShape)
      .background(
        Brush.horizontalGradient(
          colors = listOf(EmberRed, Color(0xFFC51D24)),
        ),
      )
      .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.28f)),
        onClick = onClick,
      )
      .padding(horizontal = 18.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = SnowWhite,
        modifier = Modifier.size(18.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(
        color = SnowWhite,
        fontWeight = FontWeight.SemiBold,
      ),
      maxLines = 1,
    )
  }
}

/**
 * Glass pill chip with >= 48.dp touch target when interactive.
 */
@Composable
fun GlassFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentColor: Color = EmberRed,
  leadingIcon: ImageVector? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Box(
    modifier = modifier
      .studioPressScale(0.95f, interactionSource)
      .clip(CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.2f)),
        onClick = onClick,
      )
      .padding(vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .clip(CircleShape)
        .background(if (selected) accentColor.copy(alpha = 0.22f) else Graphite.copy(alpha = 0.85f))
        .border(
          width = 1.dp,
          color = if (selected) accentColor.copy(alpha = 0.7f) else GlassBorder,
          shape = CircleShape,
        )
        .padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = if (selected) SnowWhite else MovmentraTokens.colors.ashGrey,
          modifier = Modifier.size(15.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          color = if (selected) SnowWhite else MovmentraTokens.colors.ashGrey,
          fontSize = 12.sp,
        ),
        maxLines = 1,
      )
    }
  }
}

/**
 * AsyncImage wrapper for bundled studio drawables with LocalInspectionMode fallback for Compose previews.
 */
@Composable
fun StudioDrawableImage(
  @DrawableRes drawableRes: Int,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(drawableRes)
  } else {
    null
  }
  AsyncImage(
    model = drawableRes,
    contentDescription = contentDescription,
    placeholder = previewPainter,
    error = previewPainter,
    contentScale = contentScale,
    modifier = modifier,
  )
}
