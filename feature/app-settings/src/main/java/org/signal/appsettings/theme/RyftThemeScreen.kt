/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.theme

import android.graphics.Color as AndroidColor
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Dividers
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import org.signal.core.ui.compose.Texts
import org.signal.core.ui.compose.theme.RyftContrast
import org.signal.core.ui.compose.theme.RyftCorners
import org.signal.core.ui.compose.theme.RyftGradientStop
import org.signal.core.ui.compose.theme.RyftTheme
import java.util.Locale
import kotlin.math.roundToInt
import org.signal.core.ui.R as CoreUiR

@VisibleForTesting
object RyftThemeTestTags {
  const val SCROLLER = "scroller"
  const val ROW_BASE_THEME = "row-base-theme"
  const val ROW_ACCENT = "row-accent"
  const val ROW_BACKGROUND = "row-background"
  const val ROW_SURFACE = "row-surface"
  const val ROW_TEXT = "row-text"
  const val ROW_GRADIENT_HEADER = "row-gradient-header"
  const val ROW_GRADIENT_BACKGROUND = "row-gradient-background"
  const val ROW_GRADIENT_STOPS = "row-gradient-stops"
  const val ROW_GRADIENT_ANGLE = "row-gradient-angle"
  const val ROW_GRADIENT_START = "row-gradient-start"
  const val ROW_GRADIENT_END = "row-gradient-end"
  const val ROW_GRADIENT_DIRECTION = "row-gradient-direction"
  const val ROW_PURE_BLACK = "row-pure-black"
  const val ROW_CORNERS = "row-corners"
  const val ROW_RESET = "row-reset"
  const val DIALOG_CONFIRM = "dialog-confirm"
  const val DIALOG_CANCEL = "dialog-cancel"
  const val DIALOG_AUTOMATIC = "dialog-automatic"

  fun preset(preset: RyftThemePreset): String = "preset-" + preset.id
}

private enum class RyftPreviewMode {
  MAIN,
  CHAT
}

private data class GradientStopDialog(
  val index: Int,
  val initialColor: Long
)

/**
 * The Ryft theme editor: solid and gradient presets at the top, a live preview, and then every color the theme engine
 * understands. Every change is applied immediately, so the preview and the surrounding app update as the user edits.
 */
@Composable
fun RyftThemeScreen(
  state: RyftThemeState,
  onEvent: (RyftThemeEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  var previewMode by remember { mutableStateOf(RyftPreviewMode.MAIN) }
  var gradientStopDialog by remember { mutableStateOf<GradientStopDialog?>(null) }

  Scaffolds.Settings(
    title = stringResource(R.string.RyftTheme__title),
    onNavigationClick = { onEvent(RyftThemeEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ArrowStart.imageVector,
    navigationContentDescription = stringResource(CoreUiR.string.CloseButton__content_description),
    modifier = modifier,
    expandableTitle = true
  ) { paddingValues ->
    AppSettingsLazyColumn(
      scaffoldPadding = paddingValues,
      modifier = Modifier.testTag(RyftThemeTestTags.SCROLLER)
    ) {
      item {
        Text(
          text = stringResource(R.string.RyftTheme__intro),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
      }

      item {
        PresetSection(
          title = stringResource(R.string.RyftTheme__solid),
          presets = RyftThemePreset.SOLID,
          state = state,
          onEvent = onEvent
        )
      }

      item {
        PresetSection(
          title = stringResource(R.string.RyftTheme__gradient),
          presets = RyftThemePreset.GRADIENT,
          state = state,
          onEvent = onEvent
        )
      }

      item {
        Texts.SectionHeader(stringResource(R.string.RyftTheme__preview))
        Rows.RadioListRow(
          text = "Preview",
          labels = arrayOf("Main", "Chat"),
          values = RyftPreviewMode.entries.map { it.name }.toTypedArray(),
          selectedValue = previewMode.name,
          onSelected = { previewMode = RyftPreviewMode.valueOf(it) }
        )
        RyftThemePreview(
          state = state,
          mode = previewMode,
          modifier = Modifier.padding(horizontal = 24.dp)
        )
      }

      item {
        Dividers.Default()
        Texts.SectionHeader(stringResource(R.string.RyftTheme__customize))
      }

      item {
        val themes = state.availableThemes

        Rows.RadioListRow(
          text = stringResource(R.string.RyftTheme__base_theme),
          labels = themes.map {
            stringResource(
              when (it) {
                AppearanceSettingsState.Theme.SYSTEM -> R.string.preferences__system_default
                AppearanceSettingsState.Theme.LIGHT -> R.string.preferences__light_theme
                AppearanceSettingsState.Theme.DARK -> R.string.preferences__dark_theme
              }
            )
          }.toTypedArray(),
          values = themes.map { it.name }.toTypedArray(),
          selectedValue = state.baseTheme.name,
          onSelected = { onEvent(RyftThemeEvent.BaseThemeSelected(AppearanceSettingsState.Theme.valueOf(it))) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_BASE_THEME)
        )
      }

      item {
        ColorRow(
          title = stringResource(R.string.RyftTheme__accent_color),
          label = colorLabel(state, ColorTarget.ACCENT),
          color = state.colorFor(ColorTarget.ACCENT),
          onClick = { onEvent(RyftThemeEvent.ColorRowClicked(ColorTarget.ACCENT)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_ACCENT)
        )
      }

      item {
        ColorRow(
          title = stringResource(R.string.RyftTheme__background_color),
          label = colorLabel(state, ColorTarget.BACKGROUND),
          color = state.colorFor(ColorTarget.BACKGROUND),
          onClick = { onEvent(RyftThemeEvent.ColorRowClicked(ColorTarget.BACKGROUND)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_BACKGROUND)
        )
      }

      item {
        ColorRow(
          title = stringResource(R.string.RyftTheme__surface_color),
          label = colorLabel(state, ColorTarget.SURFACE),
          color = state.colorFor(ColorTarget.SURFACE),
          onClick = { onEvent(RyftThemeEvent.ColorRowClicked(ColorTarget.SURFACE)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_SURFACE)
        )
      }

      item {
        ColorRow(
          title = stringResource(R.string.RyftTheme__text_color),
          label = colorLabel(state, ColorTarget.TEXT),
          color = state.colorFor(ColorTarget.TEXT),
          onClick = { onEvent(RyftThemeEvent.ColorRowClicked(ColorTarget.TEXT)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_TEXT)
        )
      }

      item {
        Dividers.Default()
      }

      item {
        Rows.ToggleRow(
          checked = state.gradientHeader,
          text = stringResource(R.string.RyftTheme__gradient_header),
          label = stringResource(R.string.RyftTheme__gradient_header_description),
          onCheckChanged = { onEvent(RyftThemeEvent.GradientHeaderToggled(it)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_GRADIENT_HEADER)
        )
      }

      if (state.gradientHeader) {
        item {
          GradientStopsEditor(
            stops = state.resolvedGradientStops,
            onAdd = { position -> onEvent(RyftThemeEvent.GradientStopAdded(position)) },
            onRemove = { onEvent(RyftThemeEvent.GradientStopRemoved(it)) },
            onPosition = { index, position -> onEvent(RyftThemeEvent.GradientStopPositionChanged(index, position)) },
            onColorClick = { index ->
              val stop = state.resolvedGradientStops.getOrNull(index)
              if (stop != null) {
                gradientStopDialog = GradientStopDialog(index, stop.color.toArgb().toLong() and 0xFFFFFFFFL)
              }
            },
            modifier = Modifier.testTag(RyftThemeTestTags.ROW_GRADIENT_STOPS)
          )
        }

        item {
          Rows.ToggleRow(
            checked = state.gradientBackground,
            text = "Gradient app background",
            label = "Paint the main list and chat surfaces with the same gradient",
            onCheckChanged = { onEvent(RyftThemeEvent.GradientBackgroundToggled(it)) },
            modifier = Modifier.testTag(RyftThemeTestTags.ROW_GRADIENT_BACKGROUND)
          )
        }

        item {
          GradientAngleEditor(
            angle = state.gradientAngle,
            onAngle = { onEvent(RyftThemeEvent.GradientAngleSelected(it)) },
            modifier = Modifier.testTag(RyftThemeTestTags.ROW_GRADIENT_ANGLE)
          )
        }
      }

      item {
        Rows.ToggleRow(
          checked = state.pureBlack,
          text = stringResource(R.string.RyftTheme__pure_black),
          label = stringResource(R.string.RyftTheme__pure_black_description),
          onCheckChanged = { onEvent(RyftThemeEvent.PureBlackToggled(it)) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_PURE_BLACK)
        )
      }

      item {
        Rows.RadioListRow(
          text = stringResource(R.string.RyftTheme__corners),
          labels = arrayOf(
            stringResource(R.string.RyftTheme__corners_default),
            stringResource(R.string.RyftTheme__corners_rounded),
            stringResource(R.string.RyftTheme__corners_sharp)
          ),
          values = RyftCorners.entries.map { it.key() }.toTypedArray(),
          selectedValue = state.corners.key(),
          onSelected = { onEvent(RyftThemeEvent.CornersSelected(RyftCorners.fromKey(it))) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_CORNERS)
        )
      }

      item {
        Dividers.Default()
      }

      item {
        Rows.TextRow(
          text = {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.RyftTheme__reset),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
              )
              Text(
                text = stringResource(R.string.RyftTheme__reset_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          },
          onClick = { onEvent(RyftThemeEvent.ResetClicked) },
          modifier = Modifier.testTag(RyftThemeTestTags.ROW_RESET)
        )
      }

      item {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  when (val dialog = state.dialog) {
    RyftThemeState.Dialog.None -> Unit
    is RyftThemeState.Dialog.ColorPicker -> {
      RyftColorPickerDialog(
        title = dialog.target.label(),
        initialColor = dialog.initialColor,
        onConfirm = { onEvent(RyftThemeEvent.ColorConfirmed(dialog.target, it)) },
        onClear = { onEvent(RyftThemeEvent.ColorCleared(dialog.target)) },
        onDismiss = { onEvent(RyftThemeEvent.DialogDismissed) }
      )
    }
  }

  gradientStopDialog?.let { dialog ->
    RyftColorPickerDialog(
      title = "Gradient point",
      initialColor = dialog.initialColor,
      onConfirm = {
        onEvent(RyftThemeEvent.GradientStopColorChanged(dialog.index, it))
        gradientStopDialog = null
      },
      onClear = {
        onEvent(RyftThemeEvent.GradientStopRemoved(dialog.index))
        gradientStopDialog = null
      },
      onDismiss = { gradientStopDialog = null }
    )
  }
}

/**
 * One group of presets, drawn as a three-column grid. A short last row keeps its cards in the same columns as the rows
 * above it, like the app icon picker does.
 */
@Composable
private fun PresetSection(
  title: String,
  presets: List<RyftThemePreset>,
  state: RyftThemeState,
  onEvent: (RyftThemeEvent) -> Unit
) {
  Texts.SectionHeader(title)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    presets.chunked(3).forEach { row ->
      Row(modifier = Modifier.fillMaxWidth()) {
        row.forEach { preset ->
          PresetItem(
            preset = preset,
            selected = preset.id == state.presetId,
            onClick = { onEvent(RyftThemeEvent.PresetSelected(preset)) },
            modifier = Modifier
              .weight(1f)
              .testTag(RyftThemeTestTags.preset(preset))
          )
        }

        repeat(3 - row.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }

  Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun PresetItem(
  preset: RyftThemePreset,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp)
  ) {
    Box(
      modifier = Modifier
        .size(56.dp)
        .clip(CircleShape)
        .background(preset.brush())
        .then(
          if (selected) {
            Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
          } else {
            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
          }
        )
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = stringResource(preset.labelRes),
      style = MaterialTheme.typography.bodySmall,
      textAlign = TextAlign.Center,
      maxLines = 2,
      modifier = Modifier.padding(horizontal = 2.dp)
    )
  }
}

@Composable
private fun GradientStopsEditor(
  stops: List<RyftGradientStop>,
  onAdd: (Float?) -> Unit,
  onRemove: (Int) -> Unit,
  onPosition: (Int, Float) -> Unit,
  onColorClick: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 8.dp)
  ) {
    Text(
      text = "Gradient points",
      style = MaterialTheme.typography.titleMedium
    )
    Text(
      text = "Tap a point to change its color. Tap the bar to add another point; drag a slider to move one.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(12.dp))

    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .clip(RoundedCornerShape(16.dp))
        .pointerInput(stops) {
          detectTapGestures { offset ->
            val position = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
            val nearest = stops.indices.minByOrNull { kotlin.math.abs(stops[it].position - position) }
            if (nearest != null && kotlin.math.abs(stops[nearest].position - position) < 0.10f) {
              onColorClick(nearest)
            } else {
              onAdd(position)
            }
          }
        }
    ) {
      drawRect(brush = RyftTheme.gradientBrush(stops, 0f))
      stops.forEach { stop ->
        val center = Offset(stop.position * size.width, size.height / 2f)
        drawCircle(Color.White, radius = 10.dp.toPx(), center = center)
        drawCircle(stop.color, radius = 7.dp.toPx(), center = center)
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "${stops.size} points",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.weight(1f))
      TextButton(
        onClick = { onAdd(null) },
        enabled = stops.size < 6
      ) {
        Text("Add point")
      }
    }

    stops.forEachIndexed { index, stop ->
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(stop.color)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable { onColorClick(index) }
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Point ${index + 1} · ${(stop.position * 100).roundToInt()}%",
            style = MaterialTheme.typography.bodySmall
          )
          Slider(
            value = stop.position,
            onValueChange = { onPosition(index, it) },
            valueRange = 0f..1f
          )
        }

        if (stops.size > 2) {
          TextButton(onClick = { onRemove(index) }) {
            Text("Remove")
          }
        }
      }
    }
  }
}

@Composable
private fun GradientAngleEditor(
  angle: Int,
  onAngle: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 8.dp)
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      Text("Gradient angle", style = MaterialTheme.typography.bodyLarge)
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = "$angle°",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    Slider(
      value = angle.toFloat(),
      onValueChange = { onAngle(it.roundToInt()) },
      valueRange = 0f..360f
    )

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      listOf(0 to "Horizontal", 90 to "Vertical", 135 to "Diagonal").forEach { (degrees, label) ->
        TextButton(onClick = { onAngle(degrees) }) {
          Text(label)
        }
      }
    }
  }
}

@Composable
private fun RyftThemePreview(
  state: RyftThemeState,
  mode: RyftPreviewMode,
  modifier: Modifier = Modifier
) {
  val accent = Color(state.resolvedAccent.toInt())
  val stops = state.resolvedGradientStops
  val surface = MaterialTheme.colorScheme.surface
  val headerBrush = if (state.gradientHeader) {
    RyftTheme.appBarGradientBrush(stops, state.gradientAngle.toFloat(), surface)
  } else {
    SolidColor(accent)
  }
  val onHeader = if (state.gradientHeader) {
    val colors = RyftTheme.appBarGradientColors(stops, surface)
    onColor(lerp(colors.first(), colors.last(), 0.5f))
  } else {
    onColor(accent)
  }
  val appBackground = if (state.gradientHeader && state.gradientBackground) {
    RyftTheme.backgroundBrush(stops, state.gradientAngle.toFloat(), surface)
  } else {
    SolidColor(MaterialTheme.colorScheme.surfaceContainerLow)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = Color.Transparent,
    tonalElevation = 1.dp
  ) {
    Column(modifier = Modifier.background(appBackground)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp)
          .background(headerBrush)
          .padding(horizontal = 16.dp)
      ) {
        if (mode == RyftPreviewMode.CHAT) {
          Text("‹", color = onHeader, style = MaterialTheme.typography.headlineSmall)
          Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.22f))
        ) {
          Text(
            text = if (mode == RyftPreviewMode.MAIN) "R" else "A",
            color = onHeader,
            style = MaterialTheme.typography.titleMedium
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
          text = if (mode == RyftPreviewMode.MAIN) "Ryft" else "Alex",
          color = onHeader,
          style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
          text = stringResource(if (state.gradientHeader) R.string.RyftTheme__gradient else R.string.RyftTheme__solid),
          color = onHeader,
          style = MaterialTheme.typography.labelMedium
        )
      }

      if (mode == RyftPreviewMode.MAIN) {
        PreviewMainContent(accent)
      } else {
        PreviewChatContent(accent, onHeader)
      }
    }
  }
}

@Composable
private fun PreviewMainContent(accent: Color) {
  Column(
    verticalArrangement = Arrangement.spacedBy(2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    listOf("Maya" to "See you at 7", "Design" to "The new gradient looks great", "Sam" to "Thanks!").forEach { (name, message) ->
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .padding(horizontal = 8.dp, vertical = 10.dp)
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.82f))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
          Text(
            message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
        }
        Text("now", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun PreviewChatContent(accent: Color, onHeader: Color) {
  Column(
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(12.dp)
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      PreviewBubble(
        text = stringResource(R.string.RyftTheme__preview_incoming),
        background = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    Row(
      horizontalArrangement = Arrangement.End,
      modifier = Modifier.fillMaxWidth()
    ) {
      PreviewBubble(
        text = stringResource(R.string.RyftTheme__preview_outgoing),
        background = accent,
        contentColor = onColor(accent)
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
        .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
      Text(
        text = "Message",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1f)
      )
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(accent)
      ) {
        Text("↑", color = onHeader, style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

@Composable
private fun PreviewBubble(text: String, background: Color, contentColor: Color) {
  Text(
    text = text,
    color = contentColor,
    style = MaterialTheme.typography.bodyMedium,
    modifier = Modifier
      .clip(RoundedCornerShape(16.dp))
      .background(background)
      .padding(horizontal = 14.dp, vertical = 8.dp)
  )
}

@Composable
private fun ColorRow(
  title: String,
  label: String,
  color: Long,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Rows.TextRow(
    text = {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Box(
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(Color(color.toInt()))
          .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
      )
    },
    onClick = onClick,
    modifier = modifier
  )
}

@Composable
private fun colorLabel(state: RyftThemeState, target: ColorTarget): String {
  val isAutomatic = !state.isCustomized(target) && target != ColorTarget.ACCENT && target != ColorTarget.GRADIENT_START && target != ColorTarget.GRADIENT_END

  return if (isAutomatic) {
    stringResource(R.string.RyftTheme__automatic)
  } else {
    state.colorFor(target).toHex()
  }
}

/**
 * A small HSV color picker. It is self-contained so the theme screen needs no color-picker dependency, and it offers
 * both channel sliders and a hex field for people who already know the value they want.
 */
@Composable
private fun RyftColorPickerDialog(
  title: String,
  initialColor: Long,
  onConfirm: (Long) -> Unit,
  onClear: () -> Unit,
  onDismiss: () -> Unit
) {
  val initialHsv = remember(initialColor) {
    FloatArray(3).also { AndroidColor.colorToHSV(initialColor.toInt(), it) }
  }
  var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
  var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
  var brightness by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }
  var hexText by remember(initialColor) { mutableStateOf(initialColor.toHex()) }

  fun currentColor(): Long {
    return AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)).toLong() and 0xFFFFFFFFL
  }

  fun updateHex() {
    hexText = currentColor().toHex()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      tonalElevation = 3.dp
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .padding(24.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Text(
          text = stringResource(R.string.RyftTheme__color_picker_title),
          style = MaterialTheme.typography.headlineSmall
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(Color(currentColor().toInt()))
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
          )

          Spacer(modifier = Modifier.width(16.dp))

          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
          )
        }

        ColorSlider(
          label = stringResource(R.string.RyftTheme__hue),
          value = hue,
          valueRange = 0f..360f,
          displayValue = "${hue.roundToInt()}°",
          onValueChange = {
            hue = it
            updateHex()
          }
        )

        ColorSlider(
          label = stringResource(R.string.RyftTheme__saturation),
          value = saturation,
          valueRange = 0f..1f,
          displayValue = "${(saturation * 100).roundToInt()}%",
          onValueChange = {
            saturation = it
            updateHex()
          }
        )

        ColorSlider(
          label = stringResource(R.string.RyftTheme__brightness),
          value = brightness,
          valueRange = 0f..1f,
          displayValue = "${(brightness * 100).roundToInt()}%",
          onValueChange = {
            brightness = it
            updateHex()
          }
        )

        OutlinedTextField(
          value = hexText,
          onValueChange = { text ->
            hexText = text
            parseHexColor(text)?.let { parsed ->
              val hsv = FloatArray(3)
              AndroidColor.colorToHSV(parsed, hsv)
              hue = hsv[0]
              saturation = hsv[1]
              brightness = hsv[2]
            }
          },
          label = { Text(stringResource(R.string.RyftTheme__hex)) },
          isError = parseHexColor(hexText) == null,
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
        ) {
          ColorPickerSwatches.forEach { swatch ->
            Box(
              modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(swatch.toInt()))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .clickable {
                  val hsv = FloatArray(3)
                  AndroidColor.colorToHSV(swatch, hsv)
                  hue = hsv[0]
                  saturation = hsv[1]
                  brightness = hsv[2]
                  updateHex()
                }
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth()
        ) {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag(RyftThemeTestTags.DIALOG_CANCEL)
          ) {
            Text(stringResource(android.R.string.cancel))
          }

          TextButton(
            onClick = onClear,
            modifier = Modifier.testTag(RyftThemeTestTags.DIALOG_AUTOMATIC)
          ) {
            Text(stringResource(R.string.RyftTheme__automatic))
          }

          Button(
            onClick = { onConfirm(currentColor()) },
            modifier = Modifier.testTag(RyftThemeTestTags.DIALOG_CONFIRM)
          ) {
            Text(stringResource(android.R.string.ok))
          }
        }
      }
    }
  }
}

@Composable
private fun ColorSlider(
  label: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  displayValue: String,
  onValueChange: (Float) -> Unit
) {
  Column {
    Row(modifier = Modifier.fillMaxWidth()) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium)
      Spacer(modifier = Modifier.weight(1f))
      Text(
        text = displayValue,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange
    )
  }
}

@Composable
private fun ColorTarget.label(): String {
  return stringResource(
    when (this) {
      ColorTarget.ACCENT -> R.string.RyftTheme__accent_color
      ColorTarget.BACKGROUND -> R.string.RyftTheme__background_color
      ColorTarget.SURFACE -> R.string.RyftTheme__surface_color
      ColorTarget.TEXT -> R.string.RyftTheme__text_color
      ColorTarget.GRADIENT_START -> R.string.RyftTheme__gradient_start
      ColorTarget.GRADIENT_END -> R.string.RyftTheme__gradient_end
    }
  )
}

private fun RyftThemePreset.brush(): Brush {
  return if (isGradient) {
    Brush.linearGradient(listOf(Color(gradientStart.toInt()), Color(gradientEnd.toInt())))
  } else {
    SolidColor(Color(accent.toInt()))
  }
}

private fun onColor(color: Color): Color {
  return RyftContrast.bestTextOn(color)
}

private fun Long.toHex(): String {
  return String.format(Locale.US, "#%06X", this and 0xFFFFFFL)
}

private fun parseHexColor(text: String): Int? {
  val clean = text.trim().removePrefix("#")
  if (clean.length != 6) {
    return null
  }

  val rgb = clean.toLongOrNull(16) ?: return null
  return (0xFF000000L or rgb).toInt()
}

private val ColorPickerSwatches = intArrayOf(
  0xFF3A5BE0.toInt(),
  0xFF7C4DFF.toInt(),
  0xFFE11D48.toInt(),
  0xFFF97316.toInt(),
  0xFFD97706.toInt(),
  0xFF10B981.toInt(),
  0xFF14B8A6.toInt(),
  0xFF0EA5E9.toInt(),
  0xFFEC4899.toInt(),
  0xFF8B5CF6.toInt(),
  0xFF475569.toInt(),
  0xFF111318.toInt()
)

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun RyftThemeScreenPreview() {
  RyftThemeScreen(
    state = RyftThemeState(),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun RyftThemeScreenGradientPreview() {
  RyftThemeScreen(
    state = RyftThemeState(presetId = RyftThemePreset.AURORA.id, gradientHeader = true),
    onEvent = {}
  )
}
