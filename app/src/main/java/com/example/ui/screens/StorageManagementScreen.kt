package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.storage.StorageBucket
import com.example.data.storage.StorageSnapshot
import com.example.data.storage.formatBytes
import com.example.ui.components.CircularAccentBadge
import com.example.ui.components.EmberActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TimecodeTextStyle

@Composable
fun StorageManagementScreen(
  snapshot: StorageSnapshot?,
  onBack: () -> Unit,
  onRefresh: () -> Unit,
  onClearTempCache: () -> Unit,
  onOpenAssets: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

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
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("storage_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              tint = SnowWhite,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("Storage Management", style = MaterialTheme.typography.titleLarge)
            Text("Real device & app-private directory usage", style = MaterialTheme.typography.bodySmall)
          }
          IconButton(onClick = onRefresh) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = "Refresh storage usage",
              tint = SnowWhite,
            )
          }
        }
      }

      if (snapshot != null) {
        item {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            borderColor = GlassBorderBright,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Available Device Storage", style = MaterialTheme.typography.bodySmall)
                  Text(
                    text = formatBytes(snapshot.deviceAvailableBytes),
                    style = MaterialTheme.typography.headlineMedium,
                  )
                }
                StatusPill(
                  label = "MOvmENTRA: ${formatBytes(snapshot.totalAppBytes)}",
                  accentColor = CobaltBlue,
                )
              }

              LinearProgressIndicator(
                progress = { snapshot.usedDeviceFraction },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(CircleShape),
                color = if (snapshot.usedDeviceFraction > 0.88f) EmberRed else CobaltBlue,
                trackColor = Graphite,
              )

              Text(
                text = "${formatBytes(snapshot.usedDeviceBytes)} used of ${formatBytes(snapshot.deviceTotalBytes)} total",
                style = TimecodeTextStyle.copy(color = AshGrey, fontSize = 11.sp),
              )
            }
          }
        }

        items(snapshot.buckets, key = { it.id }) { bucket ->
          StorageBucketCard(
            bucket = bucket,
            onClear = if (bucket.isClearable) onClearTempCache else null,
          )
        }

        item {
          Spacer(modifier = Modifier.height(2.dp))
          EmberActionButton(
            label = "Manage Downloaded Assets",
            icon = Icons.Outlined.Palette,
            onClick = onOpenAssets,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        item {
          Text(
            text = "Safety guarantee: deleting downloaded assets or temporary render cache never removes your projects or original videos.",
            style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
          )
        }
      }
    }
  }
}

@Composable
private fun StorageBucketCard(
  bucket: StorageBucket,
  onClear: (() -> Unit)?,
) {
  val (icon, accent) = bucketIconAndColor(bucket.id)
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularAccentBadge(
        icon = icon,
        accentColor = accent,
        size = 40.dp,
        iconSize = 19.dp,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(bucket.label, style = MaterialTheme.typography.titleSmall)
        Text(bucket.subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
      }
      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = formatBytes(bucket.bytes),
          style = TimecodeTextStyle.copy(color = SnowWhite),
        )
        if (onClear != null) {
          Text(
            text = "Clear",
            style = MaterialTheme.typography.labelMedium.copy(color = EmberRed),
            modifier = Modifier
              .clip(CircleShape)
              .background(EmberRed.copy(alpha = 0.14f))
              .clickable(onClick = onClear)
              .padding(horizontal = 10.dp, vertical = 4.dp)
              .testTag("storage_clear_temp_cache"),
          )
        }
      }
    }
  }
}

private fun bucketIconAndColor(id: String): Pair<ImageVector, Color> = when (id) {
  "projects" -> Icons.Outlined.Folder to CobaltBlue
  "media_refs" -> Icons.Outlined.VideoFile to SkyBlue
  "exports" -> Icons.Outlined.Movie to EmberRed
  "filters" -> Icons.Outlined.Palette to Tangerine
  "effects" -> Icons.Outlined.Storage to EmberRed
  "fonts_captions" -> Icons.Outlined.Subtitles to CobaltBlue
  "ai_models" -> Icons.Outlined.SmartToy to SkyBlue
  "render_cache" -> Icons.Outlined.CleaningServices to Tangerine
  else -> Icons.Outlined.Storage to AshGrey
}
