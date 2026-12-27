package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.network.NetworkState
import com.example.data.assets.AssetCategory
import com.example.data.assets.AssetStatusConstants
import com.example.data.assets.LocalEngineRegistry
import com.example.data.local.AssetRecordEntity
import com.example.data.storage.formatBytes
import com.example.ui.components.CircularAccentBadge
import com.example.ui.components.EmberActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.components.studioPressScale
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetsDownloadsScreen(
  assets: List<AssetRecordEntity>,
  networkState: NetworkState,
  pendingDeleteWarning: Pair<AssetRecordEntity, List<String>>?,
  onBack: () -> Unit,
  onDownloadOrResume: (String) -> Unit,
  onPauseDownload: (String) -> Unit,
  onCancelDownload: (String) -> Unit,
  onRequestDelete: (AssetRecordEntity) -> Unit,
  onConfirmDelete: (String) -> Unit,
  onDismissDeleteWarning: () -> Unit,
  onVerifyAsset: (String) -> Unit,
  onOpenStorage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var selectedCategory by remember { mutableStateOf(AssetCategory.ALL) }
  var previewAssetId by remember { mutableStateOf<String?>(null) }

  val filtered = remember(assets, selectedCategory) {
    if (selectedCategory == AssetCategory.ALL) assets
    else assets.filter { it.categoryName == selectedCategory.name }
  }
  val previewAsset = remember(assets, previewAssetId) {
    previewAssetId?.let { id -> assets.firstOrNull { it.assetId == id } }
  }

  val offlineReadyCount = remember(assets) {
    assets.count { it.installStatus == AssetStatusConstants.INSTALL_INSTALLED && it.offlineCompatible }
  }
  val installedBytes = remember(assets) {
    assets.filter { it.installStatus == AssetStatusConstants.INSTALL_INSTALLED }.sumOf { it.sizeBytes }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .windowInsetsPadding(WindowInsets.statusBars),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 126.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("assets_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              tint = SnowWhite,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Assets & Downloads",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Room-backed local library · 15 categories",
              style = MaterialTheme.typography.bodySmall,
            )
          }
          StatusPill(
            label = if (networkState.isOnline && networkState.isValidated) "Online" else "Offline",
            accentColor = if (networkState.isOnline && networkState.isValidated) CobaltBlue else Tangerine,
          )
        }
      }

      // Summary Card
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStorage)
            .testTag("assets_storage_summary_card"),
          shape = RoundedCornerShape(24.dp),
          borderColor = GlassBorderBright,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "$offlineReadyCount packs ready offline",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Tap to inspect real device & cache storage",
                style = MaterialTheme.typography.bodySmall,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = formatBytes(installedBytes),
                style = TimecodeTextStyle.copy(color = SnowWhite, fontSize = 14.sp),
              )
              Text(
                text = "Installed",
                style = MaterialTheme.typography.labelSmall,
              )
            }
          }
        }
      }

      // 15 Category Filter Chips
      item {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AssetCategory.entries.forEach { category ->
            GlassFilterChip(
              label = category.label,
              selected = category == selectedCategory,
              accentColor = EmberRed,
              onClick = { selectedCategory = category },
              modifier = Modifier.testTag("asset_cat_${category.name.lowercase()}"),
            )
          }
        }
      }

      if (filtered.isEmpty()) {
        item {
          GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text("No packs in this category yet", style = MaterialTheme.typography.titleSmall)
              Text(
                "Choose All (15) to browse bundled offline and catalog packs.",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      } else {
        items(filtered, key = { it.assetId }) { asset ->
          AssetRowCard(
            asset = asset,
            onClick = { previewAssetId = asset.assetId },
          )
        }
      }
    }
  }

  // Preview Before Download / Manage Asset Bottom Sheet
  if (previewAsset != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { previewAssetId = null },
      sheetState = sheetState,
      containerColor = Color(0xFF16161B),
      contentColor = SnowWhite,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      val accent = Color(previewAsset.previewAccentHex)
      val isInstalled = previewAsset.installStatus == AssetStatusConstants.INSTALL_INSTALLED
      val isDownloading = previewAsset.downloadStatus == AssetStatusConstants.DL_DOWNLOADING
      val isPaused = previewAsset.downloadStatus == AssetStatusConstants.DL_PAUSED
      val isRemoteRequired = previewAsset.downloadStatus == AssetStatusConstants.DL_REMOTE_REQUIRED

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularAccentBadge(
            icon = assetIconFor(previewAsset.categoryName),
            accentColor = accent,
            size = 48.dp,
            iconSize = 23.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(previewAsset.name, style = MaterialTheme.typography.titleLarge)
            Text(
              text = "v${previewAsset.version} · ${formatBytes(previewAsset.sizeBytes)}",
              style = TimecodeTextStyle.copy(color = AshGrey, fontSize = 11.sp),
            )
          }
          IconButton(onClick = { previewAssetId = null }) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = AshGrey)
          }
        }

        // Status Badges
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          StatusPill(
            label = assetStatusLabel(previewAsset),
            accentColor = assetStatusColor(previewAsset),
          )
          StatusPill(
            label = if (previewAsset.offlineCompatible) "Offline Engine Ready" else "Engine Pending",
            accentColor = if (previewAsset.offlineCompatible) CobaltBlue else Tangerine,
          )
        }

        Text(
          text = previewAsset.description,
          style = MaterialTheme.typography.bodyMedium.copy(color = SnowWhite.copy(alpha = 0.88f)),
        )

        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AssetMetaLine("Category", categoryLabelFor(previewAsset.categoryName))
            AssetMetaLine("Engine", LocalEngineRegistry.labelFor(previewAsset.requiredEngineId))
            AssetMetaLine("Install", previewAsset.installStatus.replace("_", " "))
            AssetMetaLine(
              "Source",
              if (previewAsset.isBundled) "Bundled inside APK"
              else previewAsset.remoteUrl ?: "No HTTPS manifest URL configured yet",
            )
          }
        }

        if (isDownloading || isPaused) {
          val progress = if (previewAsset.sizeBytes > 0L) {
            (previewAsset.downloadedBytes.toFloat() / previewAsset.sizeBytes.toFloat()).coerceIn(0f, 1f)
          } else 0f
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
              color = EmberRed,
              trackColor = Graphite,
            )
            Text(
              text = "${formatBytes(previewAsset.downloadedBytes)} / ${formatBytes(previewAsset.sizeBytes)}",
              style = TimecodeTextStyle.copy(color = AshGrey),
            )
          }
        }

        // Honest Actions (no fake downloads!)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          when {
            previewAsset.isBundled -> {
              EmberActionButton(
                label = "Verify Local Asset",
                icon = Icons.Outlined.VerifiedUser,
                onClick = { onVerifyAsset(previewAsset.assetId) },
                modifier = Modifier.weight(1f),
              )
            }
            isInstalled -> {
              EmberActionButton(
                label = "Verify",
                icon = Icons.Outlined.VerifiedUser,
                onClick = { onVerifyAsset(previewAsset.assetId) },
                modifier = Modifier.weight(1f),
              )
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Graphite)
                  .border(1.dp, EmberRed.copy(alpha = 0.5f), CircleShape)
                  .clickable { onRequestDelete(previewAsset) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = EmberRed, modifier = Modifier.size(18.dp))
                  Text("Delete", style = MaterialTheme.typography.labelLarge.copy(color = EmberRed))
                }
              }
            }
            isDownloading -> {
              EmberActionButton(
                label = "Pause",
                icon = Icons.Outlined.Pause,
                onClick = { onPauseDownload(previewAsset.assetId) },
                modifier = Modifier.weight(1f),
              )
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Graphite)
                  .border(1.dp, GlassBorder, CircleShape)
                  .clickable { onCancelDownload(previewAsset.assetId) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
              }
            }
            isPaused -> {
              EmberActionButton(
                label = "Resume",
                icon = Icons.Outlined.PlayArrow,
                onClick = { onDownloadOrResume(previewAsset.assetId) },
                modifier = Modifier.weight(1f),
              )
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Graphite)
                  .border(1.dp, GlassBorder, CircleShape)
                  .clickable { onCancelDownload(previewAsset.assetId) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
              }
            }
            else -> {
              EmberActionButton(
                label = if (isRemoteRequired) "Check Remote Source" else "Download Pack",
                icon = Icons.Outlined.CloudDownload,
                onClick = { onDownloadOrResume(previewAsset.assetId) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        if (isRemoteRequired) {
          Text(
            text = "Honest mode: remote downloads stay paused until a real HTTPS asset manifest URL is connected. No fake progress is simulated.",
            style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
          )
        }
      }
    }
  }

  // Dependency warning before deleting any asset referenced by saved projects
  if (pendingDeleteWarning != null) {
    val (asset, titles) = pendingDeleteWarning
    AlertDialog(
      onDismissRequest = onDismissDeleteWarning,
      containerColor = Color(0xFF18181D),
      titleContentColor = SnowWhite,
      textContentColor = AshGrey,
      icon = {
        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Tangerine)
      },
      title = {
        Text("Used by existing projects", style = MaterialTheme.typography.titleLarge)
      },
      text = {
        Text(
          text = if (titles.isNotEmpty()) {
            "${asset.name} is referenced by: ${titles.joinToString(", ")}. Deleting the asset file will NOT delete your projects, and you can re-download it later."
          } else {
            "Delete ${asset.name} from local storage? Your projects and original videos will never be deleted."
          },
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(onClick = { onConfirmDelete(asset.assetId) }) {
          Text("Delete Asset", color = EmberRed, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = onDismissDeleteWarning) {
          Text("Keep", color = SnowWhite)
        }
      },
    )
  }
}

@Composable
private fun AssetRowCard(
  asset: AssetRecordEntity,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val accent = Color(asset.previewAccentHex)
  GlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .studioPressScale(0.97f, interactionSource)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.14f)),
        onClick = onClick,
      )
      .testTag("asset_row_${asset.assetId}"),
    shape = RoundedCornerShape(22.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularAccentBadge(
        icon = assetIconFor(asset.categoryName),
        accentColor = accent,
        size = 42.dp,
        iconSize = 20.dp,
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = asset.name,
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${categoryLabelFor(asset.categoryName)} · v${asset.version} · ${formatBytes(asset.sizeBytes)}",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
          maxLines = 1,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StatusPill(
            label = assetStatusLabel(asset),
            accentColor = assetStatusColor(asset),
          )
          if (asset.isBundled) {
            StatusPill(label = "Available Offline", accentColor = CobaltBlue, showDot = false)
          }
        }
      }
      Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = AshGrey,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun AssetMetaLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(color = AshGrey),
      modifier = Modifier.widthIn(min = 66.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(color = SnowWhite),
      modifier = Modifier.weight(1f),
    )
  }
}

private fun assetStatusLabel(asset: AssetRecordEntity): String = when (asset.downloadStatus) {
  AssetStatusConstants.DL_BUNDLED -> "Downloaded"
  AssetStatusConstants.DL_COMPLETED -> "Downloaded"
  AssetStatusConstants.DL_DOWNLOADING -> "Downloading"
  AssetStatusConstants.DL_PAUSED -> "Paused"
  AssetStatusConstants.DL_FAILED -> "Retry Required"
  AssetStatusConstants.DL_REMOTE_REQUIRED -> "Online Required"
  else -> "Not Downloaded"
}

private fun assetStatusColor(asset: AssetRecordEntity): Color = when (asset.downloadStatus) {
  AssetStatusConstants.DL_BUNDLED, AssetStatusConstants.DL_COMPLETED -> CobaltBlue
  AssetStatusConstants.DL_DOWNLOADING -> EmberRed
  AssetStatusConstants.DL_PAUSED, AssetStatusConstants.DL_FAILED -> Tangerine
  AssetStatusConstants.DL_REMOTE_REQUIRED -> SkyBlue
  else -> AshGrey
}

private fun categoryLabelFor(categoryName: String): String =
  AssetCategory.entries.firstOrNull { it.name == categoryName }?.label ?: categoryName

private fun assetIconFor(categoryName: String): ImageVector = when (categoryName) {
  "FONTS" -> Icons.Outlined.FontDownload
  "CAPTION_STYLES", "ANIMATED_TEXT" -> Icons.Outlined.Subtitles
  "VIDEO_FILTERS", "COLOR_PRESETS", "LUTS" -> Icons.Outlined.Palette
  "SOUND_EFFECTS", "BACKGROUND_MUSIC" -> Icons.Outlined.GraphicEq
  "TRANSITIONS", "VIDEO_EFFECTS", "INTRO_OUTRO" -> Icons.Outlined.MovieFilter
  "EXPORT_PRESETS" -> Icons.Outlined.OfflinePin
  else -> Icons.Outlined.Layers
}
