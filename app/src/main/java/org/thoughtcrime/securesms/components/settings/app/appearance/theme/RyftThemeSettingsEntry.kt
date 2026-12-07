/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.theme.RyftThemeScreen

/**
 * The theme editor, wired to its view model. The view model navigates by sending events to [parentEventEmitter], so this
 * works from whichever host owns the app settings back stack.
 */
@Composable
fun RyftThemeSettingsEntry(parentEventEmitter: (AppSettingsNavigationEvent) -> Unit) {
  val viewModel: RyftThemeSettingsViewModel = viewModel { RyftThemeSettingsViewModel(parentEventEmitter) }
  val state by viewModel.state.collectAsStateWithLifecycle()

  RyftThemeScreen(
    state = state,
    onEvent = viewModel::onEvent
  )
}
