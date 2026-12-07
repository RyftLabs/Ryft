/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.navigateBack
import org.signal.appsettings.theme.RyftThemeEvent
import org.signal.appsettings.theme.RyftThemeState
import org.signal.core.ui.compose.EventDrivenViewModel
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
}
