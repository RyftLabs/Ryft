/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.theme

import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.core.ui.compose.theme.RyftCorners

/**
 * Reminder that these events are logged, so don't include anything sensitive in the toString.
 */
sealed interface RyftThemeEvent {

  /** The user tapped the navigation (back) icon. */
  data object NavigateBackClicked : RyftThemeEvent

  /** The user picked one of the built-in presets. */
  data class PresetSelected(val preset: RyftThemePreset) : RyftThemeEvent

  /** The user changed the light/dark/system base theme. */
  data class BaseThemeSelected(val theme: AppearanceSettingsState.Theme) : RyftThemeEvent

  /** The user tapped a color row, asking for the color picker for [target]. */
  data class ColorRowClicked(val target: ColorTarget) : RyftThemeEvent

  /** The user confirmed [argb] in the color picker. */
  data class ColorConfirmed(val target: ColorTarget, val argb: Long) : RyftThemeEvent

  /** The user asked to stop overriding [target] and go back to the preset or app color. */
  data class ColorCleared(val target: ColorTarget) : RyftThemeEvent

  /** The user turned the gradient app bar on or off. */
  data class GradientHeaderToggled(val enabled: Boolean) : RyftThemeEvent

  /** The user turned the app-wide gradient background on or off. */
  data class GradientBackgroundToggled(val enabled: Boolean) : RyftThemeEvent

  /** The user added a point to the gradient at [position], or asked for the widest gap when it is null. */
  data class GradientStopAdded(val position: Float? = null) : RyftThemeEvent

  /** The user removed the point at [index]. */
  data class GradientStopRemoved(val index: Int) : RyftThemeEvent

  /** The user moved the point at [index] to [position] (0..1). */
  data class GradientStopPositionChanged(val index: Int, val position: Float) : RyftThemeEvent

  /** The user picked a new color for the point at [index]. */
  data class GradientStopColorChanged(val index: Int, val argb: Long) : RyftThemeEvent

  /** The user asked for a pure black background in dark mode. */
  data class PureBlackToggled(val enabled: Boolean) : RyftThemeEvent

  /** The user picked a corner style. */
  data class CornersSelected(val corners: RyftCorners) : RyftThemeEvent

  /** The user picked a gradient direction, in degrees. */
  data class GradientAngleSelected(val degrees: Int) : RyftThemeEvent

  /** The user asked to reset the theme to its preset and the app's default colors. */
  data object ResetClicked : RyftThemeEvent

  /** Dismisses whatever is in [RyftThemeState.dialog]. */
  data object DialogDismissed : RyftThemeEvent
}
