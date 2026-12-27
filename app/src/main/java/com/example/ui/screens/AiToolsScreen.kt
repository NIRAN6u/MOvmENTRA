package com.example.ui.screens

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.AiToolCategory
import com.example.studio.AiToolItem
import com.example.studio.ProcessingMode
import com.example.studio.StudioCatalog
import com.example.studio.StudioUiState
import com.example.ui.components.CircularAccentBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.StatusPill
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiToolsScreen(
  state: StudioUiState,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (AiToolCategory) -> Unit,
  onUpdateRoutingMode: (com.example.studio.AiRoutingMode) -> Unit,
  onQueueToolJob: (AiToolItem) -> Unit,
  onInspectTool: (AiToolItem?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredTools = remember(state.aiSearchQuery, state.selectedAiCategory) {
    val q = state.aiSearchQuery.trim().lowercase()
    StudioCatalog.aiTools.filter { tool ->
      val catMatch = state.selectedAiCategory == AiToolCategory.ALL ||
        tool.category == state.selectedAiCategory
      val qMatch = q.isEmpty() ||
        tool.name.lowercase().contains(q) ||
        tool.shortDescription.lowercase().contains(q)
      catMatch && qMatch
    }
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 126.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "AI Creator Toolbox",
              style = MaterialTheme.typography.headlineMedium,
            )
            StatusPill(
              label = if (state.networkState.isOnline && state.networkState.isValidated) "Online" else "Offline",
              accentColor = if (state.networkState.isOnline && state.networkState.isValidated) CobaltBlue else Tangerine,
            )
          }
          Text(
            text = "Choose Local, Online, or Auto processing. Offline tasks queue in Room.",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      // Local / Online / Auto AI Routing Selector
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("AI Processing Mode", style = MaterialTheme.typography.titleSmall)
              if (state.aiJobs.isNotEmpty()) {
                StatusPill(
                  label = "${state.aiJobs.size} Queued",
                  accentColor = EmberRed,
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              com.example.studio.AiRoutingMode.entries.forEach { mode ->
                GlassFilterChip(
                  label = mode.label,
                  selected = state.preferences.aiRoutingMode == mode,
                  accentColor = when (mode) {
                    com.example.studio.AiRoutingMode.LOCAL -> Tangerine
                    com.example.studio.AiRoutingMode.ONLINE -> CobaltBlue
                    com.example.studio.AiRoutingMode.AUTO -> EmberRed
                  },
                  onClick = { onUpdateRoutingMode(mode) },
                )
              }
            }
            Text(
              text = state.preferences.aiRoutingMode.note,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            )
          }
        }
      }

      // Featured 7-Stage Auto-Clipper Card
      item {
        val autoClipper = StudioCatalog.aiTools.first()
        val interactionSource = remember { MutableInteractionSource() }
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .studioPressScale(0.97f, interactionSource)
            .clickable(
              interactionSource = interactionSource,
              indication = ripple(color = SnowWhite.copy(alpha = 0.16f)),
              onClick = { onInspectTool(autoClipper) },
            )
            .testTag("ai_featured_autoclipper"),
          shape = RoundedCornerShape(26.dp),
          fillBrush = Brush.linearGradient(
            colors = listOf(
              EmberDeep.copy(alpha = 0.52f),
              Graphite.copy(alpha = 0.92f),
            ),
          ),
          borderColor = EmberRed.copy(alpha = 0.44f),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              StatusPill(label = "Flagship · 7 Stages", accentColor = EmberRed)
              StatusPill(label = "Hybrid AI", accentColor = SkyBlue)
            }
            Text(
              text = "AI Auto-Clipping Intelligence",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(
              text = "Story-aware highlight detection, speaker reframing, word-synced captions, and explainable scoring — never blind equal-interval slicing.",
              style = MaterialTheme.typography.bodySmall.copy(color = SnowWhite.copy(alpha = 0.8f)),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "View 7-stage pipeline",
                style = MaterialTheme.typography.labelLarge.copy(color = SnowWhite),
              )
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SnowWhite,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }

      // Glass Search Bar
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = CircleShape,
          borderColor = if (state.aiSearchQuery.isNotEmpty()) GlassBorderBright else GlassBorder,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = stringResource(R.string.cd_search),
              tint = AshGrey,
              modifier = Modifier.size(20.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
              if (state.aiSearchQuery.isEmpty()) {
                Text(
                  text = "Search 24 AI tools…",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
              BasicTextField(
                value = state.aiSearchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                cursorBrush = SolidColor(EmberRed),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("ai_search_input"),
              )
            }
            if (state.aiSearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = AshGrey,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // Category Filters
      item {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AiToolCategory.entries.forEach { category ->
            GlassFilterChip(
              label = category.label,
              selected = category == state.selectedAiCategory,
              accentColor = when (category) {
                AiToolCategory.CLIPPING -> EmberRed
                AiToolCategory.AUDIO -> Tangerine
                AiToolCategory.COPY -> CobaltBlue
                AiToolCategory.VISUAL -> SkyBlue
                AiToolCategory.ALL -> EmberRed
              },
              onClick = { onSelectCategory(category) },
              modifier = Modifier.testTag("ai_cat_${category.name.lowercase()}"),
            )
          }
        }
      }

      if (filteredTools.isEmpty()) {
        item {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = AshGrey,
                modifier = Modifier.size(26.dp),
              )
              Text(
                text = "No matching AI tools",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Try a different keyword or select All (24).",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      } else {
        items(filteredTools, key = { it.id }) { tool ->
          AiToolRowCard(
            tool = tool,
            onClick = { onInspectTool(tool) },
          )
        }
      }
    }
  }

  // Detail Bottom Sheet explaining honest local vs cloud AI status + 7-stage Auto-Clipper pipeline
  val inspected = state.inspectedAiTool
  if (inspected != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { onInspectTool(null) },
      sheetState = sheetState,
      containerColor = Color(0xFF16161B),
      contentColor = SnowWhite,
      shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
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
            icon = inspected.icon,
            accentColor = inspected.accentColor,
            size = 46.dp,
            iconSize = 22.dp,
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = inspected.name,
              style = MaterialTheme.typography.titleLarge,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              StatusPill(
                label = inspected.processingMode.label,
                accentColor = processingModeColor(inspected.processingMode),
              )
              StatusPill(
                label = inspected.phaseLabel,
                accentColor = AshGrey,
                showDot = false,
              )
            }
          }
        }

        Text(
          text = inspected.shortDescription,
          style = MaterialTheme.typography.bodyLarge.copy(color = SnowWhite.copy(alpha = 0.88f)),
        )

        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DetailMetaRow(label = "Input", value = inspected.inputs)
            DetailMetaRow(label = "Output", value = inspected.outputs)
            DetailMetaRow(
              label = "Engine",
              value = when (inspected.processingMode) {
                ProcessingMode.ON_DEVICE -> "Runs locally on device hardware."
                ProcessingMode.CLOUD_AI -> "Powered by Firebase AI Logic (Gemini) via App Check."
                ProcessingMode.HYBRID -> "Combines local media analysis with Gemini AI reasoning."
              },
            )
          }
        }

        if (inspected.id == 1) {
          Text(
            text = "7-Stage Auto-Clipping Pipeline",
            style = MaterialTheme.typography.titleSmall,
          )
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StudioCatalog.autoClipStages.forEach { (stage, desc) ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White.copy(alpha = 0.05f))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Column {
                  Text(
                    text = stage,
                    style = MaterialTheme.typography.labelLarge.copy(
                      color = EmberRed,
                      fontSize = 12.sp,
                    ),
                  )
                  Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))
        com.example.ui.components.EmberActionButton(
          label = if (state.networkState.isOnline && state.networkState.isValidated) {
            "Save Task (${state.preferences.aiRoutingMode.label})"
          } else {
            "Queue Offline in Room"
          },
          icon = Icons.Outlined.AutoAwesome,
          onClick = { onQueueToolJob(inspected) },
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = "Live processing activates in ${inspected.phaseLabel}. Local heuristics and Gemini cloud reasoning differ in depth; no mock AI outputs are used.",
          style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
        )
      }
    }
  }
}

@Composable
private fun AiToolRowCard(
  tool: AiToolItem,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  GlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .studioPressScale(0.97f, interactionSource)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = SnowWhite.copy(alpha = 0.14f)),
        onClick = onClick,
      )
      .testTag("ai_tool_card_${tool.id}"),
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
        icon = tool.icon,
        accentColor = tool.accentColor,
        size = 42.dp,
        iconSize = 20.dp,
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = tool.name,
          style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = tool.shortDescription,
          style = MaterialTheme.typography.bodySmall,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusPill(
            label = tool.processingMode.label,
            accentColor = processingModeColor(tool.processingMode),
          )
          Text(
            text = tool.phaseLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
          )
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
private fun DetailMetaRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(color = AshGrey),
      modifier = Modifier.widthIn(min = 56.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(color = SnowWhite),
      modifier = Modifier.weight(1f),
    )
  }
}

private fun processingModeColor(mode: ProcessingMode): Color = when (mode) {
  ProcessingMode.ON_DEVICE -> Tangerine
  ProcessingMode.CLOUD_AI -> CobaltBlue
  ProcessingMode.HYBRID -> SkyBlue
}
