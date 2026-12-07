/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.theme

import androidx.compose.ui.graphics.Color
import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.core.ui.compose.theme.RyftCorners
import org.signal.core.ui.compose.theme.RyftGradientStop
import org.signal.core.ui.compose.theme.RyftTheme

/**
 * Everything [RyftThemeScreen] needs to render. Colors are nullable on purpose: null means "use the app's normal color",
 * while a non-null value is the user's explicit override. [resolvedAccent] and the gradient equivalents always return a
 * concrete color, falling back to the selected preset.
 *
 * This is logged, so be sure `toString()` contains nothing sensitive.
 */
data class RyftThemeState(
  val baseTheme: AppearanceSettingsState.Theme = AppearanceSettingsState.Theme.SYSTEM,
  val isSystemThemeAvailable: Boolean = true,
  val isDarkTheme: Boolean = false,
  val presetId: String = RyftThemePreset.RYFT_BLUE.id,
  val accent: Long? = null,
  val background: Long? = null,
  val surface: Long? = null,
  val text: Long? = null,
  val gradientStart: Long? = null,
  val gradientEnd: Long? = null,
  val gradientStops: List<RyftGradientStop> = emptyList(),
  val gradientHeader: Boolean = false,
  val gradientBackground: Boolean = true,
  val pureBlack: Boolean = false,
  val corners: RyftCorners = RyftCorners.DEFAULT,
  val gradientAngle: Int = VERTICAL_ANGLE,
  val dialog: Dialog = Dialog.None
) {

  val preset: RyftThemePreset
    get() = RyftThemePreset.fromId(presetId)

  val availableThemes: List<AppearanceSettingsState.Theme>
    get() = if (isSystemThemeAvailable) AppearanceSettingsState.Theme.entries else AppearanceSettingsState.Theme.entries - AppearanceSettingsState.Theme.SYSTEM

  val resolvedAccent: Long
    get() = accent ?: preset.accent

  val resolvedGradientStart: Long
    get() = gradientStart ?: preset.gradientStart

  val resolvedGradientEnd: Long
    get() = gradientEnd ?: preset.gradientEnd

  /** The ordered points the editor and preview draw. Always has at least two points when a preset color exists. */
  val resolvedGradientStops: List<RyftGradientStop>
    get() = RyftTheme.normalizeGradientStops(
      gradientStops = gradientStops,
      fallbackStart = Color(resolvedGradientStart.toInt()),
      fallbackEnd = Color(resolvedGradientEnd.toInt())
    )

  /** The background the app is actually using right now, used as the starting point of the color picker. */
  val effectiveBackground: Long
    get() = background ?: if (isDarkTheme) DARK_BACKGROUND else LIGHT_BACKGROUND

  val effectiveSurface: Long
    get() = surface ?: if (isDarkTheme) DARK_SURFACE else LIGHT_SURFACE

  val effectiveText: Long
    get() = text ?: if (isDarkTheme) DARK_TEXT else LIGHT_TEXT

  fun colorFor(target: ColorTarget): Long {
    return when (target) {
      ColorTarget.ACCENT -> resolvedAccent
      ColorTarget.BACKGROUND -> effectiveBackground
      ColorTarget.SURFACE -> effectiveSurface
      ColorTarget.TEXT -> effectiveText
      ColorTarget.GRADIENT_START -> resolvedGradientStart
      ColorTarget.GRADIENT_END -> resolvedGradientEnd
    }
  }

  fun isCustomized(target: ColorTarget): Boolean {
    return when (target) {
      ColorTarget.ACCENT -> accent != null
      ColorTarget.BACKGROUND -> background != null
      ColorTarget.SURFACE -> surface != null
      ColorTarget.TEXT -> text != null
      ColorTarget.GRADIENT_START -> gradientStart != null
      ColorTarget.GRADIENT_END -> gradientEnd != null
    }
  }

  /** Whichever dialog the screen is showing, if any. */
  sealed interface Dialog {
    data object None : Dialog

    /** Edits the color for [target], starting at [initialColor]. */
    data class ColorPicker(val target: ColorTarget, val initialColor: Long) : Dialog
  }

  companion object {
    const val VERTICAL_ANGLE = 90
    const val DIAGONAL_ANGLE = 135
    const val HORIZONTAL_ANGLE = 0

    // These mirror SignalTheme's built-in color schemes so that "automatic" pickers start somewhere sensible.
    private const val LIGHT_BACKGROUND = 0xFFFBFCFF
    private const val LIGHT_SURFACE = 0xFFFBFCFF
    private const val LIGHT_TEXT = 0xFF1B1B1D
    private const val DARK_BACKGROUND = 0xFF1B1C1F
    private const val DARK_SURFACE = 0xFF1B1C1F
    private const val DARK_TEXT = 0xFFE2E1E5
  }
}

/** The colors the Theme screen lets the user customize. */
enum class ColorTarget {
  ACCENT,
  BACKGROUND,
  SURFACE,
  TEXT,
  GRADIENT_START,
  GRADIENT_END
}
