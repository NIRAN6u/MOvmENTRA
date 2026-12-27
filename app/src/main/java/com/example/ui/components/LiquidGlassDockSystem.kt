package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.DockDisplayMode
import com.example.studio.DockMenuAction
import com.example.studio.DockMenuContext
import com.example.studio.StudioCatalog
import com.example.studio.StudioTab
import com.example.studio.StudioUiState
import com.example.ui.theme.AshGrey
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * Reference-matched dual-state floating liquid-glass pill dock with:
 * - State A (PRIMARY_NAV, ref 00:05): wide 4-tab frosted capsule with gliding Ember pill + detached Create (+) pill
 * - State B (COMPACT_CONTEXT, ref 00:03–00:04): two compact circular glass buttons + stretched context/status pill
 * - State C (EXPANDED CARD, ref 00:02): upward morphing frosted glass menu card with staggered rows & circular badges
 * - Vertical swipe-up / swipe-down scrubbing, horizontal tab glide, subtle haptics, 60 FPS GPU-layer motion.
 */
@Composable
fun LiquidGlassDockSystem(
  state: StudioUiState,
  onSelectTab: (StudioTab) -> Unit,
  onToggleCreateMenu: () -> Unit,
  onToggleStudioModeMenu: () -> Unit,
  onOpenCurrentMenu: () -> Unit,
  onDismissMenu: () -> Unit,
  onExpandPrimaryNav: () -> Unit,
  onMenuActionClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val density = LocalDensity.current
  val hapticsOn = state.preferences.hapticsEnabled
  val swipeThresholdPx = with(density) {
    (74.dp - (34.dp * state.preferences.dockSwipeSensitivity)).toPx()
  }

  var rawDragOffsetY by remember { mutableFloatStateOf(0f) }
  var isDraggingVertically by remember { mutableStateOf(false) }

  // Critically damped low-overshoot spring for authentic liquid-glass feel (no bouncy wobble)
  val menuExpandProgress by animateFloatAsState(
    targetValue = if (state.isMenuExpanded) 1f else 0f,
    animationSpec = spring(
      dampingRatio = 0.84f,
      stiffness = 380f,
    ),
    label = "menu_expand_progress",
  )

  val dragProgressDelta = remember(rawDragOffsetY, isDraggingVertically, swipeThresholdPx) {
    if (!isDraggingVertically || swipeThresholdPx <= 0f) 0f
    else (-rawDragOffsetY / (swipeThresholdPx * 2.2f)).coerceIn(-0.45f, 0.45f)
  }

  val effectiveExpand = (menuExpandProgress + dragProgressDelta).coerceIn(0f, 1.04f)

  val actions = remember(
    state.menuContext,
    state.activeWorkMode,
    state.captionMode,
    state.selectedEditorCategory,
  ) {
    StudioCatalog.menuActionsFor(
      context = state.menuContext,
      activeWorkMode = state.activeWorkMode,
      activeCaptionMode = state.captionMode,
      selectedCategory = state.selectedEditorCategory,
    )
  }

  val cardTitle = when (state.menuContext) {
    DockMenuContext.CREATE -> "Create Studio"
    DockMenuContext.STUDIO_MODE -> "Workspace Mode"
    DockMenuContext.HOME -> "Home Actions"
    DockMenuContext.EDIT -> "Edit Quick Jump"
    DockMenuContext.AI_TOOLS -> "AI Filter Shortcuts"
    DockMenuContext.PROFILE -> "Studio Controls"
    DockMenuContext.NONE -> ""
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .widthIn(max = 560.dp)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 16.dp)
      .padding(bottom = 14.dp),
    horizontalAlignment = Alignment.End,
  ) {
    // State C: Upward morphing frosted glass menu card anchored above active pill (ref 00:02)
    if (effectiveExpand > 0.01f && actions.isNotEmpty()) {
      UpwardGlassMenuCard(
        menuContext = state.menuContext,
        title = cardTitle,
        actions = actions,
        progress = effectiveExpand,
        onActionClick = { actionId ->
          if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onMenuActionClick(actionId)
        },
        onSwipeDownCollapse = {
          if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onDismissMenu()
        },
        onVerticalDragDelta = { delta ->
          isDraggingVertically = true
          rawDragOffsetY = (rawDragOffsetY + delta).coerceAtLeast(-40f)
        },
        onVerticalDragEnd = { velocityY ->
          val shouldDismiss = rawDragOffsetY > swipeThresholdPx || velocityY > 520f
          rawDragOffsetY = 0f
          isDraggingVertically = false
          if (shouldDismiss) {
            if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDismissMenu()
          }
        },
        modifier = Modifier
          .padding(bottom = 12.dp)
          .align(
            if (state.menuContext == DockMenuContext.CREATE ||
              state.dockDisplayMode == DockDisplayMode.COMPACT_CONTEXT
            ) {
              Alignment.End
            } else {
              Alignment.Start
            },
          ),
      )
    }

    // Floating Multi-Pill Dock Row (switches fluidly between ref 00:05 and ref 00:03–00:04)
    AnimatedContent(
      targetState = state.dockDisplayMode,
      transitionSpec = {
        (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = spring(0.84f, 420f)))
          .togetherWith(
            fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(140)),
          )
          .using(SizeTransform(clip = false))
      },
      label = "dock_display_mode",
      modifier = Modifier
        .fillMaxWidth()
        .pointerInput(state.isMenuExpanded, state.preferences.dockSwipeSensitivity) {
          var dragAccum = 0f
          detectVerticalDragGestures(
            onDragStart = {
              dragAccum = 0f
              isDraggingVertically = true
            },
            onDragEnd = {
              val shouldExpand = !state.isMenuExpanded && dragAccum < -swipeThresholdPx
              val shouldCollapse = state.isMenuExpanded && dragAccum > swipeThresholdPx
              rawDragOffsetY = 0f
              isDraggingVertically = false
              if (shouldExpand) {
                if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenCurrentMenu()
              } else if (shouldCollapse) {
                if (hapticsOn) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDismissMenu()
              }
            },
            onDragCancel = {
              rawDragOffsetY = 0f
              isDraggingVertically = false
            },
            onVerticalDrag = { _, dragAmount ->
              dragAccum += dragAmount
              rawDragOffsetY = dragAccum.coerceIn(-160f, 120f)
            },
          )
        },
    ) { mode ->
      when (mode) {
        DockDisplayMode.PRIMARY_NAV -> {
          PrimaryNavPillRow(
            activeTab = state.activeTab,
            isCreateMenuOpen = state.menuContext == DockMenuContext.CREATE,
            hapticsEnabled = hapticsOn,
            onSelectTab = onSelectTab,
            onToggleCreateMenu = onToggleCreateMenu,
          )
        }

        DockDisplayMode.COMPACT_CONTEXT -> {
          CompactContextPillRow(
            state = state,
            isModeMenuOpen = state.menuContext == DockMenuContext.STUDIO_MODE,
            hapticsEnabled = hapticsOn,
            onExpandNav = onExpandPrimaryNav,
            onToggleModeMenu = onToggleStudioModeMenu,
          )
        }
      }
    }
  }
}

/**
 * State A (reference 00:05): Wide 4-tab frosted glass capsule + detached Ember Red Create (+) pill.
 */
@Composable
private fun PrimaryNavPillRow(
  activeTab: StudioTab,
  isCreateMenuOpen: Boolean,
  hapticsEnabled: Boolean,
  onSelectTab: (StudioTab) -> Unit,
  onToggleCreateMenu: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val tabs = StudioTab.entries
  val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

  var scrubFraction by remember { mutableFloatStateOf(-1f) }
  var lastScrubbedIndex by remember { mutableIntStateOf(selectedIndex) }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(64.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Left Main Frosted Glass Navigation Capsule
    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .drawBehind {
          drawRoundRect(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(0f, 8.dp.toPx()),
            size = size,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
          )
        }
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xEB222228),
              Color(0xE0141418),
            ),
          ),
        )
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(
            colors = listOf(GlassBorderBright, GlassBorder),
          ),
          shape = CircleShape,
        )
        .padding(4.dp)
        .pointerInput(tabs.size, hapticsEnabled) {
          detectHorizontalDragGestures(
            onDragStart = { offset ->
              if (size.width > 0) {
                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                scrubFraction = frac
                lastScrubbedIndex = (frac * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
              }
            },
            onDragEnd = {
              if (scrubFraction >= 0f) {
                val idx = (scrubFraction * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                onSelectTab(tabs[idx])
              }
              scrubFraction = -1f
            },
            onDragCancel = { scrubFraction = -1f },
            onHorizontalDrag = { change, _ ->
              if (size.width > 0) {
                val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                scrubFraction = frac
                val idx = (frac * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                if (idx != lastScrubbedIndex) {
                  lastScrubbedIndex = idx
                  if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
              }
            },
          )
        },
    ) {
      val itemWidth = maxWidth / tabs.size
      val targetOffset = if (scrubFraction >= 0f) {
        ((maxWidth - itemWidth) * scrubFraction).coerceIn(0.dp, maxWidth - itemWidth)
      } else {
        itemWidth * selectedIndex
      }
      val pillOffsetX by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = spring(
          dampingRatio = if (scrubFraction >= 0f) 0.92f else 0.78f,
          stiffness = if (scrubFraction >= 0f) 900f else 420f,
        ),
        label = "nav_pill_slide",
      )

      // Gliding Active Highlight Pill with subtle Ember Red glow accent
      Box(
        modifier = Modifier
          .offset(x = pillOffsetX)
          .width(itemWidth)
          .fillMaxHeight()
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color(0xFF2B2B32),
                Graphite,
              ),
            ),
          )
          .border(
            width = 0.8.dp,
            brush = Brush.verticalGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.22f),
                EmberRed.copy(alpha = 0.26f),
              ),
            ),
            shape = CircleShape,
          ),
      ) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 5.dp)
            .width(18.dp)
            .height(2.5.dp)
            .clip(CircleShape)
            .background(EmberRed),
        )
      }

      // 4 Navigation Items
      Row(modifier = Modifier.fillMaxSize()) {
        tabs.forEach { tab ->
          val isSelected = tab == activeTab
          val interactionSource = remember { MutableInteractionSource() }
          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(CircleShape)
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = SnowWhite.copy(alpha = 0.16f)),
                onClick = {
                  if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectTab(tab)
                },
              )
              .testTag("nav_tab_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
              contentDescription = tab.label,
              tint = if (isSelected) SnowWhite else AshGrey,
              modifier = Modifier
                .size(21.dp)
                .graphicsLayer {
                  val s = if (isSelected) 1.06f else 0.96f
                  scaleX = s
                  scaleY = s
                },
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) SnowWhite else AshGrey,
              ),
              maxLines = 1,
              overflow = TextOverflow.Clip,
            )
          }
        }
      }
    }

    // Detached Prominent Ember Red Create (+) Capsule (mirrors detached right pill in ref 00:05)
    val createInteraction = remember { MutableInteractionSource() }
    val createRotation by animateFloatAsState(
      targetValue = if (isCreateMenuOpen) 45f else 0f,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
      label = "create_icon_rotation",
    )
    Box(
      modifier = Modifier
        .size(64.dp)
        .studioPressScale(0.92f, createInteraction)
        .drawBehind {
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(
                EmberRed.copy(alpha = if (isCreateMenuOpen) 0.56f else 0.42f),
                Color.Transparent,
              ),
              radius = size.minDimension * 0.74f,
            ),
          )
        }
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = if (isCreateMenuOpen) {
              listOf(Color(0xFF282830), Color(0xFF19191F))
            } else {
              listOf(EmberRed, Color(0xFFC11920), EmberDeep)
            },
          ),
        )
        .border(
          width = 1.dp,
          color = if (isCreateMenuOpen) GlassBorderBright else Color.White.copy(alpha = 0.28f),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = createInteraction,
          indication = ripple(color = SnowWhite.copy(alpha = 0.28f)),
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleCreateMenu()
          },
        )
        .testTag("dock_create_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(
          if (isCreateMenuOpen) R.string.cd_close_menu else R.string.cd_create_menu,
        ),
        tint = SnowWhite,
        modifier = Modifier
          .size(28.dp)
          .graphicsLayer { rotationZ = createRotation },
      )
    }
  }
}

/**
 * State B (reference 00:03–00:04): Left compresses to 2 compact glass circles while right
 * stretches horizontally into the active context/project pill with colored status badge.
 */
@Composable
private fun CompactContextPillRow(
  state: StudioUiState,
  isModeMenuOpen: Boolean,
  hapticsEnabled: Boolean,
  onExpandNav: () -> Unit,
  onToggleModeMenu: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val navInteraction = remember { MutableInteractionSource() }
  val logoInteraction = remember { MutableInteractionSource() }
  val pillInteraction = remember { MutableInteractionSource() }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(64.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Compact Circle 1: Expand back to 4-tab Navigation Pill (ref 00:04 -> 00:05)
    Box(
      modifier = Modifier
        .size(58.dp)
        .studioPressScale(0.92f, navInteraction)
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xEB222228), Color(0xE0141418)),
          ),
        )
        .border(1.dp, GlassBorderBright, CircleShape)
        .clickable(
          interactionSource = navInteraction,
          indication = ripple(color = SnowWhite.copy(alpha = 0.2f)),
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onExpandNav()
          },
        )
        .testTag("dock_expand_nav_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.GridView,
        contentDescription = stringResource(R.string.cd_expand_nav),
        tint = SnowWhite,
        modifier = Modifier.size(22.dp),
      )
    }

    // Compact Circle 2: Stylized MOvmENTRA monogram circle (mirrors ref monogram circle)
    Box(
      modifier = Modifier
        .size(58.dp)
        .studioPressScale(0.92f, logoInteraction)
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xEB222228), Color(0xE0141418)),
          ),
        )
        .border(1.dp, GlassBorder, CircleShape)
        .clickable(
          interactionSource = logoInteraction,
          indication = ripple(color = SnowWhite.copy(alpha = 0.2f)),
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onExpandNav()
          },
        )
        .testTag("dock_monogram_button"),
      contentAlignment = Alignment.Center,
    ) {
      val mark = buildAnnotatedString {
        withStyle(
          SpanStyle(
            color = SnowWhite,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
          ),
        ) { append("M") }
        withStyle(
          SpanStyle(
            color = EmberRed,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.SemiBold,
          ),
        ) { append("v") }
      }
      Text(text = mark, fontSize = 15.sp, letterSpacing = (-0.5).sp)
    }

    // Stretched Right Context Pill (ref 00:03 — thumbnail + 2 lines + color-coded status badge)
    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .studioPressScale(0.96f, pillInteraction)
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xEB222228), Color(0xE0141418)),
          ),
        )
        .border(
          width = 1.dp,
          color = if (isModeMenuOpen) GlassBorderBright else GlassBorder,
          shape = CircleShape,
        )
        .clickable(
          interactionSource = pillInteraction,
          indication = ripple(color = SnowWhite.copy(alpha = 0.2f)),
          onClick = {
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleModeMenu()
          },
        )
        .padding(start = 8.dp, end = 8.dp)
        .testTag("dock_context_pill"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      StudioDrawableImage(
        drawableRes = R.drawable.img_preview_frame,
        contentDescription = stringResource(R.string.cd_preview_frame),
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .border(1.dp, GlassBorderBright, CircleShape),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = state.activeProjectTitle,
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 13.sp,
            color = SnowWhite,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = state.activeWorkMode.label,
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.sp,
            color = AshGrey,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // Trailing status circle — flips to clean glass icon when card opens (mirrors ref 00:02)
      AnimatedContent(
        targetState = isModeMenuOpen,
        transitionSpec = {
          (fadeIn(tween(150)) + scaleIn(initialScale = 0.78f))
            .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.78f))
        },
        label = "context_badge_morph",
      ) { open ->
        if (open) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.14f))
              .border(1.dp, GlassBorderBright, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Visibility,
              contentDescription = stringResource(R.string.cd_close_menu),
              tint = SnowWhite,
              modifier = Modifier.size(19.dp),
            )
          }
        } else {
          CircularAccentBadge(
            icon = state.activeWorkMode.icon,
            accentColor = state.activeWorkMode.accentColor,
            size = 42.dp,
            iconSize = 19.dp,
            contentDescription = state.activeWorkMode.label,
          )
        }
      }
    }
  }
}

/**
 * State C (reference 00:02): Rounded frosted-glass vertical menu card rising smoothly
 * directly above the floating pill cluster with staggered icon + label reveals.
 */
@Composable
private fun UpwardGlassMenuCard(
  menuContext: DockMenuContext,
  title: String,
  actions: List<DockMenuAction>,
  progress: Float,
  onActionClick: (String) -> Unit,
  onSwipeDownCollapse: () -> Unit,
  onVerticalDragDelta: (Float) -> Unit,
  onVerticalDragEnd: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clamped = progress.coerceIn(0f, 1.04f)
  val density = LocalDensity.current

  Column(
    modifier = modifier
      .widthIn(min = 248.dp, max = 300.dp)
      .graphicsLayer {
        alpha = clamped.coerceIn(0f, 1f)
        val s = 0.88f + (0.12f * clamped)
        scaleX = s
        scaleY = s
        translationY = with(density) { (28.dp.toPx()) * (1f - clamped.coerceIn(0f, 1f)) }
        transformOrigin = TransformOrigin(0.8f, 1f)
      }
      .clip(RoundedCornerShape(28.dp))
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xF5212127),
            Color(0xF2151519),
          ),
        ),
      )
      .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
          colors = listOf(GlassBorderBright, GlassBorder),
        ),
        shape = RoundedCornerShape(28.dp),
      )
      .pointerInput(menuContext) {
        var lastVelocity = 0f
        detectVerticalDragGestures(
          onDragEnd = { onVerticalDragEnd(lastVelocity) },
          onDragCancel = { onVerticalDragEnd(0f) },
          onVerticalDrag = { _, dragAmount ->
            lastVelocity = dragAmount * 22f
            onVerticalDragDelta(dragAmount)
          },
        )
      }
      .padding(vertical = 10.dp, horizontal = 8.dp)
      .testTag("expanded_dock_menu_card"),
  ) {
    // Tactile top swipe handle
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onSwipeDownCollapse)
        .padding(top = 2.dp, bottom = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .width(34.dp)
          .height(3.5.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.24f)),
      )
    }

    // Header row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
          color = AshGrey,
          fontSize = 11.sp,
          letterSpacing = 0.5.sp,
        ),
      )
      androidx.compose.material3.IconButton(onClick = onSwipeDownCollapse) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_close_menu),
          tint = AshGrey,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Staggered contextual rows with circular color-coded badges (mirrors ref 00:02)
    actions.forEachIndexed { index, action ->
      var visible by remember(menuContext, action.id) { mutableStateOf(false) }
      LaunchedEffect(menuContext, action.id) {
        delay(index * 28L)
        visible = true
      }

      val rowAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 190),
        label = "menu_row_alpha_$index",
      )
      val rowOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 460f),
        label = "menu_row_offset_$index",
      )

      val interactionSource = remember { MutableInteractionSource() }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            alpha = rowAlpha
            translationY = rowOffsetY
          }
          .clip(RoundedCornerShape(18.dp))
          .background(
            if (action.isSelected) Color.White.copy(alpha = 0.09f) else Color.Transparent,
          )
          .clickable(
            interactionSource = interactionSource,
            indication = ripple(color = SnowWhite.copy(alpha = 0.16f)),
            onClick = { onActionClick(action.id) },
          )
          .padding(horizontal = 10.dp, vertical = 9.dp)
          .testTag("dock_action_${action.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CircularAccentBadge(
          icon = action.icon,
          accentColor = action.badgeColor,
          size = 38.dp,
          iconSize = 19.dp,
        )

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = action.title,
            style = MaterialTheme.typography.titleSmall.copy(
              fontSize = 14.sp,
              color = SnowWhite,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = action.subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
              fontSize = 11.sp,
              color = AshGrey,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (action.isSelected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Selected",
            tint = action.badgeColor,
            modifier = Modifier.size(18.dp),
          )
        } else if (action.trailingTag != null) {
          StatusPill(
            label = action.trailingTag,
            accentColor = action.badgeColor,
            showDot = false,
          )
        }
      }
    }
  }
}

/**
 * Helper to translate drag pixel offsets cleanly for subtle rubber-banding.
 */
@Suppress("unused")
private fun Float.toIntOffsetY(): IntOffset = IntOffset(0, this.roundToInt())
