package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.CaptionMode
import com.example.studio.DockDisplayMode
import com.example.studio.StudioCatalog
import com.example.studio.StudioUiState
import com.example.ui.components.CircularAccentBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.MovmentraWordmark
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioDrawableImage
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TimecodeTextStyle

@Composable
fun ProfileScreen(
  state: StudioUiState,
  onToggleHaptics: (Boolean) -> Unit,
  onToggleAutoSave: (Boolean) -> Unit,
  onUpdateResolution: (String) -> Unit,
  onUpdateFps: (String) -> Unit,
  onUpdateCodec: (String) -> Unit,
  onUpdateCaptionMode: (CaptionMode) -> Unit,
  onUpdateSwipeSensitivity: (Float) -> Unit,
  onToggleDockMode: () -> Unit,
  onOpenAssets: () -> Unit,
  onOpenStorage: () -> Unit,
  onShowAbout: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = state.preferences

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
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Text(
          text = "Studio Profile",
          style = MaterialTheme.typography.headlineMedium,
        )
      }

      // Creator Card with generated avatar
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(26.dp),
          borderColor = GlassBorderBright,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            StudioDrawableImage(
              drawableRes = R.drawable.img_creator_avatar,
              contentDescription = stringResource(R.string.cd_creator_avatar),
              modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .border(1.5.dp, EmberRed.copy(alpha = 0.7f), CircleShape),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "Local Creator Studio",
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "Local Room storage + Gemini AI roadmap",
                style = MaterialTheme.typography.bodySmall,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                  label = state.networkState.statusLabel,
                  accentColor = if (state.networkState.isOnline && state.networkState.isValidated) CobaltBlue else Tangerine,
                )
              }
            }
          }
        }
      }

      // Dedicated Assets & Downloads + Storage Management Entry Card
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenAssets)
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .testTag("profile_open_assets"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularAccentBadge(
                icon = Icons.Outlined.Save,
                accentColor = EmberRed,
                size = 40.dp,
                iconSize = 19.dp,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Assets & Downloads", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${state.assets.count { it.isBundled || it.installStatus == "INSTALLED" }} installed · 15 categories",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AshGrey)
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(1.dp)
                .background(GlassBorder),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenStorage)
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .testTag("profile_open_storage"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularAccentBadge(
                icon = Icons.Outlined.Storage,
                accentColor = Tangerine,
                size = 40.dp,
                iconSize = 19.dp,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text("Storage Management", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = state.storageSnapshot?.let {
                    "${com.example.data.storage.formatBytes(it.totalAppBytes)} app · ${com.example.data.storage.formatBytes(it.deviceAvailableBytes)} free"
                  } ?: "Inspect device & cache storage",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AshGrey)
            }
          }
        }
      }

      // Interactive Dock & Motion Controls
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "Motion & Dock Preferences",
              style = MaterialTheme.typography.titleMedium,
            )

            PreferenceToggleRow(
              icon = Icons.Outlined.TouchApp,
              accent = EmberRed,
              title = "Haptic Feedback",
              subtitle = "Subtle ticks on tab glides and menu snaps",
              checked = prefs.hapticsEnabled,
              onCheckedChange = onToggleHaptics,
              testTag = "pref_haptics_switch",
            )

            PreferenceToggleRow(
              icon = Icons.Outlined.Save,
              accent = CobaltBlue,
              title = "Project Autosave",
              subtitle = "Saves drafts locally via Room (Phase 2+)",
              checked = prefs.autoSaveEnabled,
              onCheckedChange = onToggleAutoSave,
              testTag = "pref_autosave_switch",
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Dock Swipe Sensitivity",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "${(prefs.dockSwipeSensitivity * 100).toInt()}%",
                  style = TimecodeTextStyle.copy(color = EmberRed),
                )
              }
              Slider(
                value = prefs.dockSwipeSensitivity,
                onValueChange = onUpdateSwipeSensitivity,
                valueRange = 0.3f..1f,
                colors = SliderDefaults.colors(
                  thumbColor = SnowWhite,
                  activeTrackColor = EmberRed,
                  inactiveTrackColor = Graphite,
                ),
                modifier = Modifier.testTag("pref_swipe_slider"),
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .clickable(onClick = onToggleDockMode)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("pref_switch_dock_mode"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = "Active Dock Layout",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = if (state.dockDisplayMode == DockDisplayMode.PRIMARY_NAV) {
                    "Primary Pill + Create (+)"
                  } else {
                    "Compact Circles + Context Pill"
                  },
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AshGrey,
              )
            }
          }
        }
      }

      // Default Export Preset Preferences (720p–4K, 24–60 FPS, H.264/H.265)
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Default Export Spec",
              style = MaterialTheme.typography.titleMedium,
            )
            PreferenceChipGroup(
              label = "Resolution",
              options = StudioCatalog.resolutionOptions,
              selected = prefs.preferredResolution,
              accent = EmberRed,
              onSelect = onUpdateResolution,
            )
            PreferenceChipGroup(
              label = "Frame Rate",
              options = StudioCatalog.fpsOptions,
              selected = prefs.preferredFps,
              accent = Tangerine,
              onSelect = onUpdateFps,
            )
            PreferenceChipGroup(
              label = "Codec",
              options = StudioCatalog.codecOptions,
              selected = prefs.preferredCodec,
              accent = CobaltBlue,
              onSelect = onUpdateCodec,
            )
            PreferenceChipGroup(
              label = "Caption Default",
              options = CaptionMode.entries.map { it.label },
              selected = prefs.defaultCaptionMode.label,
              accent = SkyBlue,
              onSelect = { label ->
                val mode = CaptionMode.entries.firstOrNull { it.label == label } ?: CaptionMode.ANIMATED
                onUpdateCaptionMode(mode)
              },
            )
          }
        }
      }

      // Export History & Local Storage Summary
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularAccentBadge(
                icon = Icons.Outlined.History,
                accentColor = Graphite,
                size = 38.dp,
                iconSize = 18.dp,
                iconTint = AshGrey,
              )
              Column {
                Text(
                  text = "Export History",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "No exports yet — MP4 & audio queue arrives in Phase 7.",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(GlassBorder),
            )
            Row(
              modifier = Modifier.clickable(onClick = onOpenStorage),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularAccentBadge(
                icon = Icons.Outlined.Storage,
                accentColor = Tangerine,
                size = 38.dp,
                iconSize = 18.dp,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Local Storage",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Real Room DB, assets & render cache breakdown.",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              Text(
                text = com.example.data.storage.formatBytes(state.storageSnapshot?.totalAppBytes ?: 0L),
                style = TimecodeTextStyle.copy(color = SnowWhite),
              )
            }
          }
        }
      }

      // About MOvmENTRA
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onShowAbout(true) }
            .testTag("profile_about_button"),
          shape = RoundedCornerShape(22.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularAccentBadge(
              icon = Icons.Outlined.Info,
              accentColor = SkyBlue,
              size = 38.dp,
              iconSize = 18.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "About MOvmENTRA",
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = "v1.0 · Phase 1 Design & Motion System",
                style = MaterialTheme.typography.bodySmall,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = null,
              tint = AshGrey,
            )
          }
        }
      }
    }
  }

  if (state.showAboutDialog) {
    AlertDialog(
      onDismissRequest = { onShowAbout(false) },
      containerColor = Color(0xFF18181D),
      titleContentColor = SnowWhite,
      textContentColor = AshGrey,
      title = {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          MovmentraWordmark(fontSize = 22.sp)
          Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.bodySmall,
          )
        }
      },
      text = {
        Text(
          text = "MOvmENTRA is a mobile-first AI video editing and auto-clipping studio built with Kotlin, Jetpack Compose, and Material 3. This build completes Phase 1: design system, local typography, adaptive app icon, floating morphing liquid-glass dock, and five interactive studio shells.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(onClick = { onShowAbout(false) }) {
          Text(
            text = "Done",
            color = EmberRed,
            fontWeight = FontWeight.SemiBold,
          )
        }
      },
    )
  }
}

@Composable
private fun PreferenceToggleRow(
  icon: ImageVector,
  accent: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    CircularAccentBadge(
      icon = icon,
      accentColor = accent,
      size = 38.dp,
      iconSize = 18.dp,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = SnowWhite,
        checkedTrackColor = EmberRed,
        uncheckedThumbColor = AshGrey,
        uncheckedTrackColor = Graphite,
      ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun PreferenceChipGroup(
  label: String,
  options: List<String>,
  selected: String,
  accent: Color,
  onSelect: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, color = AshGrey),
    )
    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEach { option ->
        GlassFilterChip(
          label = option,
          selected = option == selected,
          accentColor = accent,
          onClick = { onSelect(option) },
        )
      }
    }
  }
}
