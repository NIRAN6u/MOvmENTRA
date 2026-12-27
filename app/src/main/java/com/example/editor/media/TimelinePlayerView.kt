package com.example.editor.media

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.editor.timeline.TimelineClipModel
import kotlinx.coroutines.delay

/**
 * Real Media3 ExoPlayer surface bound directly to the active timeline clip's
 * non-destructive trim range (sourceInMs..sourceOutMs) and speed.
 */
@OptIn(UnstableApi::class)
@Composable
fun TimelineVideoPlayer(
  activeClip: TimelineClipModel?,
  playheadMs: Long,
  isPlaying: Boolean,
  isTrackMuted: Boolean,
  onPositionTick: (Long) -> Unit,
  onPlaybackEnded: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val player = remember(context) {
    ExoPlayer.Builder(context).build().apply {
      repeatMode = Player.REPEAT_MODE_OFF
    }
  }

  DisposableEffect(player) {
    val listener = object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        if (playbackState == Player.STATE_ENDED) {
          onPlaybackEnded()
        }
      }
    }
    player.addListener(listener)
    onDispose {
      player.removeListener(listener)
      player.release()
    }
  }

  val clipKey = activeClip?.let {
    "${it.id}|${it.mediaUri}|${it.sourceInMs}|${it.sourceOutMs}|${it.safeSpeed}"
  }

  LaunchedEffect(clipKey) {
    val uriString = activeClip?.mediaUri
    if (uriString.isNullOrBlank()) {
      player.stop()
      player.clearMediaItems()
      return@LaunchedEffect
    }
    val item = MediaItem.Builder()
      .setUri(Uri.parse(uriString))
      .setClippingConfiguration(
        MediaItem.ClippingConfiguration.Builder()
          .setStartPositionMs(activeClip.sourceInMs.coerceAtLeast(0L))
          .setEndPositionMs(activeClip.sourceOutMs.coerceAtLeast(activeClip.sourceInMs + 33L))
          .build(),
      )
      .build()
    player.setMediaItem(item)
    player.playbackParameters = PlaybackParameters(activeClip.safeSpeed)
    player.prepare()
    val relMs = ((playheadMs - activeClip.timelineStartMs).coerceAtLeast(0L) * activeClip.safeSpeed).toLong()
    player.seekTo(relMs)
    player.playWhenReady = isPlaying
  }

  LaunchedEffect(isPlaying, isTrackMuted) {
    player.volume = if (isTrackMuted) 0f else 1f
    player.playWhenReady = isPlaying
  }

  // Keep ExoPlayer frame-synced during playhead scrubbing and +/-1 frame stepping
  LaunchedEffect(playheadMs, activeClip?.id) {
    if (!isPlaying && activeClip?.mediaUri != null) {
      val targetRelMs = ((playheadMs - activeClip.timelineStartMs).coerceAtLeast(0L) * activeClip.safeSpeed).toLong()
      if (kotlin.math.abs(player.currentPosition - targetRelMs) > 25L) {
        player.seekTo(targetRelMs)
      }
    }
  }

  LaunchedEffect(isPlaying, activeClip?.id) {
    while (isPlaying && activeClip?.mediaUri != null) {
      val timelineMs = activeClip.timelineStartMs + (player.currentPosition / activeClip.safeSpeed).toLong()
      onPositionTick(timelineMs.coerceIn(activeClip.timelineStartMs, activeClip.timelineEndMs))
      delay(40L)
    }
  }

  AndroidView(
    factory = { ctx ->
      PlayerView(ctx).apply {
        this.player = player
        useController = false
        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        layoutParams = FrameLayout.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      }
    },
    update = { view ->
      if (view.player !== player) view.player = player
    },
    modifier = modifier,
  )
}
