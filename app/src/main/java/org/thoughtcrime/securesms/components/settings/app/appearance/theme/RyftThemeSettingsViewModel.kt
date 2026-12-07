/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.flow.update
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.navigateBack
import org.signal.appsettings.theme.RyftThemeEvent
import org.signal.appsettings.theme.RyftThemeState
import org.signal.core.ui.compose.EventDrivenViewModel
import org.signal.core.ui.compose.theme.RyftGradientStop
import org.signal.core.util.logging.Log

/**
 * Drives the Ryft theme editor. Every setting is written and published immediately, which is what lets the preview and
 * the rest of the app update while the user is still on the screen.
 */
class RyftThemeSettingsViewModel(
  private val parentEventEmitter: (AppSettingsNavigationEvent) -> Unit
) : EventDrivenViewModel<RyftThemeEvent>(TAG) {

  companion object {
    private val TAG = Log.tag(RyftThemeSettingsViewModel::class)
    private const val MIN_GRADIENT_STOPS = 2
    private const val MAX_GRADIENT_STOPS = 6
  }

  private val _state = MutableStateFlow(RyftThemeSettingsRepository.getState())

  val state: StateFlow<RyftThemeState> = _state.asStateFlow()

  override suspend fun processEvent(event: RyftThemeEvent) {
    when (event) {
      RyftThemeEvent.NavigateBackClicked -> parentEventEmitter.navigateBack()

      is RyftThemeEvent.PresetSelected -> {
        RyftThemeSettingsRepository.selectPreset(event.preset)
        refresh()
      }

      is RyftThemeEvent.BaseThemeSelected -> {
        RyftThemeSettingsRepository.setBaseTheme(event.theme)
        refresh()
      }

      is RyftThemeEvent.ColorRowClicked -> {
        _state.update {
          it.copy(dialog = RyftThemeState.Dialog.ColorPicker(event.target, it.colorFor(event.target)))
        }
      }

      is RyftThemeEvent.ColorConfirmed -> {
        RyftThemeSettingsRepository.setColor(event.target, event.argb)
        refresh()
      }

      is RyftThemeEvent.ColorCleared -> {
        RyftThemeSettingsRepository.setColor(event.target, null)
        refresh()
      }

      is RyftThemeEvent.GradientHeaderToggled -> {
        RyftThemeSettingsRepository.setGradientHeader(event.enabled)
        refresh()
      }

      is RyftThemeEvent.GradientBackgroundToggled -> {
        RyftThemeSettingsRepository.setGradientBackground(event.enabled)
        refresh()
      }

      is RyftThemeEvent.GradientStopAdded -> {
        val stops = currentStops()
        if (stops.size < MAX_GRADIENT_STOPS) {
          val requested = event.position?.coerceIn(0f, 1f)
          val insertAt: Int
          val position: Float

          if (requested != null && stops.none { kotlin.math.abs(it.position - requested) < 0.02f }) {
            insertAt = stops.indexOfFirst { it.position > requested }.let { if (it == -1) stops.size else it }
            position = requested
          } else {
            insertAt = (1 until stops.size).maxByOrNull { stops[it].position - stops[it - 1].position } ?: 1
            position = (stops[insertAt - 1].position + stops[insertAt].position) / 2f
          }

          val before = stops[insertAt - 1]
          val after = stops[insertAt]
          val span = after.position - before.position
          val fraction = if (span <= 0f) 0.5f else ((position - before.position) / span).coerceIn(0f, 1f)
          val color = lerp(before.color, after.color, fraction)

          stops.add(insertAt, RyftGradientStop(position, color))
          RyftThemeSettingsRepository.setGradientStops(stops)
          refresh()
        }
      }

      is RyftThemeEvent.GradientStopRemoved -> {
        val stops = currentStops()
        if (stops.size > MIN_GRADIENT_STOPS && event.index in stops.indices) {
          stops.removeAt(event.index)
          RyftThemeSettingsRepository.setGradientStops(stops)
          refresh()
        }
      }

      is RyftThemeEvent.GradientStopPositionChanged -> {
        val stops = currentStops()
        if (event.index in stops.indices) {
          stops[event.index] = stops[event.index].copy(position = event.position.coerceIn(0f, 1f))
          RyftThemeSettingsRepository.setGradientStops(stops)
          refresh()
        }
      }

      is RyftThemeEvent.GradientStopColorChanged -> {
        val stops = currentStops()
        if (event.index in stops.indices) {
          stops[event.index] = stops[event.index].copy(color = Color(event.argb.toInt()))
          RyftThemeSettingsRepository.setGradientStops(stops)
          refresh()
        }
      }

      is RyftThemeEvent.PureBlackToggled -> {
        RyftThemeSettingsRepository.setPureBlack(event.enabled)
        refresh()
      }

      is RyftThemeEvent.CornersSelected -> {
        RyftThemeSettingsRepository.setCorners(event.corners)
        refresh()
      }

      is RyftThemeEvent.GradientAngleSelected -> {
        RyftThemeSettingsRepository.setGradientAngle(event.degrees)
        refresh()
      }

      RyftThemeEvent.ResetClicked -> {
        RyftThemeSettingsRepository.reset()
        refresh()
      }

      RyftThemeEvent.DialogDismissed -> {
        _state.update { it.copy(dialog = RyftThemeState.Dialog.None) }
      }
    }
  }

  private fun refresh() {
    _state.value = RyftThemeSettingsRepository.getState()
  }

  private fun currentStops(): MutableList<RyftGradientStop> {
    return _state.value.resolvedGradientStops.toMutableList()
  }
}
