package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SpaceBar
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.DockDisplayMode
import com.example.studio.StudioProjectDraft
import com.example.studio.StudioUiState
import com.example.ui.components.CircularAccentBadge
import com.example.ui.components.EmberActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.MovmentraWordmark
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioDrawableImage
import com.example.ui.components.studioPressScale
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TimecodeTextStyle

@Composable
fun HomeScreen(
  state: StudioUiState,
  onOpenDraft: (StudioProjectDraft) -> Unit,
  onOpenCreateMenu: () -> Unit,
  onOpenAutoClip: () -> Unit,
  onOpenAssets: () -> Unit,
  onToggleDockMode: () -> Unit,
  onToggleEmptyView: () -> Unit,
  onQuickAction: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .windowInsetsPadding(WindowInsets.statusBars),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 126.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Top Stylized Brand Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            MovmentraWordmark(fontSize = 23.sp)
            Text(
              text = stringResource(R.string.brand_tagline),
              style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            StatusPill(
              label = if (state.networkState.isOnline && state.networkState.isValidated) "Online" else "Offline",
              accentColor = if (state.networkState.isOnline && state.networkState.isValidated) CobaltBlue else Tangerine,
              modifier = Modifier.testTag("home_network_status_pill"),
            )
            IconButton(
              onClick = onToggleDockMode,
              modifier = Modifier.testTag("home_dock_morph_icon"),
            ) {
              Icon(
                imageVector = Icons.Outlined.SpaceBar,
                contentDescription = stringResource(R.string.cd_toggle_context_dock),
                tint = SnowWhite,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }

      // Hero Studio Card with generated abstract frosted-glass art
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f),
          shape = RoundedCornerShape(28.dp),
          borderColor = GlassBorderBright,
        ) {
          StudioDrawableImage(
            drawableRes = R.drawable.img_studio_hero,
            contentDescription = stringResource(R.string.cd_studio_hero),
            modifier = Modifier.fillMaxSize(),
          )
          // Subtle directional gradient for crisp legibility on left
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(
                    Color(0xE80A0A0B),
                    Color(0xAA0A0A0B),
                    Color(0x280A0A0B),
                  ),
                ),
              ),
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            StatusPill(
              label = "Phase 1 · Studio Shell",
              accentColor = EmberRed,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "Turn long cuts into\nsharp vertical stories.",
                style = MaterialTheme.typography.headlineMedium.copy(
                  color = SnowWhite,
                  lineHeight = 29.sp,
                ),
              )
              Text(
                text = "Try the floating glass dock below—swipe up or tap Create (+) to morph.",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = SnowWhite.copy(alpha = 0.78f),
                ),
                maxLines = 2,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                EmberActionButton(
                  label = "New Project",
                  icon = Icons.Rounded.Add,
                  onClick = onOpenCreateMenu,
                  modifier = Modifier.testTag("home_new_project_button"),
                )
                Box(
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, GlassBorderBright, CircleShape)
                    .clickable(onClick = onOpenAutoClip)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("home_auto_clip_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.SmartToy,
                      contentDescription = null,
                      tint = SnowWhite,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "Auto-Clip",
                      style = MaterialTheme.typography.labelLarge.copy(color = SnowWhite),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Quick Action Strip (clean horizontal glass cards)
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickStudioTile(
            label = "Assets",
            sublabel = "Offline Packs",
            icon = Icons.Outlined.FolderOpen,
            accent = EmberRed,
            onClick = onOpenAssets,
          )
          QuickStudioTile(
            label = "Import Media",
            sublabel = "Photo Picker",
            icon = Icons.Outlined.Image,
            accent = CobaltBlue,
            onClick = { onQuickAction("Zero-permission media picker connects in Phase 4") },
          )
          QuickStudioTile(
            label = "Multitrack",
            sublabel = "Preview Shell",
            icon = Icons.Outlined.Videocam,
            accent = EmberRed,
            onClick = { onOpenDraft(state.drafts.first()) },
          )
          QuickStudioTile(
            label = "Voiceover",
            sublabel = "Cobalt Lane",
            icon = Icons.Outlined.Mic,
            accent = SkyBlue,
            onClick = { onQuickAction("Voiceover lane preview ready in Edit") },
          )
          QuickStudioTile(
            label = "Beat Sync",
            sublabel = "Tangerine",
            icon = Icons.Outlined.ContentCut,
            accent = Tangerine,
            onClick = { onQuickAction("Beat detection engine arrives in Phase 5") },
          )
        }
      }

      // Recent Projects Header + Empty State toggle (useful for reviewing both states)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Recent Drafts",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = if (state.showEmptyProjectsView) "Show Samples" else "Empty View",
            style = MaterialTheme.typography.labelLarge.copy(color = EmberRed),
            modifier = Modifier
              .clip(CircleShape)
              .clickable(onClick = onToggleEmptyView)
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("home_toggle_empty_view"),
          )
        }
      }

      if (state.showEmptyProjectsView) {
        item {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CircularAccentBadge(
                icon = Icons.Outlined.FolderOpen,
                accentColor = Graphite,
                size = 52.dp,
                iconSize = 24.dp,
                iconTint = AshGrey,
              )
              Text(
                text = "Your studio is ready",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Local Room project storage connects in Phase 2. Tap Create (+) to explore actions.",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      } else {
        items(state.drafts, key = { it.id }) { draft ->
          DraftProjectCard(
            draft = draft,
            onClick = { onOpenDraft(draft) },
          )
        }
      }

      // Compact Dock Gesture Hint Banner
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleDockMode),
          shape = RoundedCornerShape(22.dp),
          fillBrush = Brush.horizontalGradient(
            colors = listOf(
              EmberDeep.copy(alpha = 0.28f),
              Graphite.copy(alpha = 0.85f),
            ),
          ),
          borderColor = EmberRed.copy(alpha = 0.28f),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularAccentBadge(
              icon = Icons.Outlined.AutoAwesome,
              accentColor = EmberRed,
              size = 40.dp,
              iconSize = 20.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Liquid Glass Morphing Dock",
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = "Tap to switch Primary Pill vs Compact Context Pill, or swipe up on the dock.",
                style = MaterialTheme.typography.bodySmall,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = null,
              tint = AshGrey,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickStudioTile(
  label: String,
  sublabel: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  GlassCard(
    modifier = Modifier
      .width(126.dp)
      .studioPressScale(0.95f, interactionSource)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.16f)),
        onClick = onClick,
      ),
    shape = RoundedCornerShape(22.dp),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CircularAccentBadge(
        icon = icon,
        accentColor = accent,
        size = 34.dp,
        iconSize = 17.dp,
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = sublabel,
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun DraftProjectCard(
  draft: StudioProjectDraft,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  GlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .studioPressScale(0.97f, interactionSource)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.16f)),
        onClick = onClick,
      )
      .testTag("draft_card_${draft.id}"),
    shape = RoundedCornerShape(24.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .width(104.dp)
          .aspectRatio(4f / 3f)
          .clip(RoundedCornerShape(16.dp))
          .border(0.75.dp, GlassBorder, RoundedCornerShape(16.dp)),
      ) {
        StudioDrawableImage(
          drawableRes = draft.thumbnailRes,
          contentDescription = draft.title,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = draft.durationLabel,
            style = TimecodeTextStyle.copy(fontSize = 10.sp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = draft.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${draft.formatLabel} · ${draft.trackCount} tracks",
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        StatusPill(
          label = draft.statusLabel,
          accentColor = draft.accentColor,
        )
      }

      AnimatedContent(
        targetState = draft.accentColor,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "draft_play_btn",
      ) { accent ->
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.4f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Open ${draft.title}",
            tint = SnowWhite,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
