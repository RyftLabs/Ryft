/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance.theme

import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.appsettings.theme.ColorTarget
import org.signal.appsettings.theme.RyftThemePreset
import org.signal.appsettings.theme.RyftThemeState
import androidx.compose.ui.graphics.toArgb
import org.signal.core.ui.compose.theme.RyftCorners
import org.signal.core.ui.compose.theme.RyftGradientStop
import org.thoughtcrime.securesms.components.settings.app.appearance.toAppearanceTheme
import org.thoughtcrime.securesms.components.settings.app.appearance.toSettingsTheme
import org.thoughtcrime.securesms.dependencies.AppDependencies
import org.thoughtcrime.securesms.keyvalue.SignalStore
import org.thoughtcrime.securesms.util.DynamicTheme

/**
 * All of the storage access behind [RyftThemeSettingsViewModel]. The theme is intentionally stored as a handful of
 * key-value settings rather than in the database, so it cannot affect schema migrations or encrypted message storage.
 */
object RyftThemeSettingsRepository {

  private const val NO_COLOR = -1L

  fun getState(): RyftThemeState {
    val settings = SignalStore.settings

    return RyftThemeState(
      baseTheme = settings.theme.toAppearanceTheme(),
      isSystemThemeAvailable = DynamicTheme.systemThemeAvailable(),
      isDarkTheme = DynamicTheme.isDarkTheme(AppDependencies.application),
      presetId = RyftThemePreset.fromId(settings.ryftThemePreset).id,
      accent = settings.ryftThemeAccent.takeIf { it > 0 },
      background = settings.ryftThemeBackground.takeIf { it > 0 },
      surface = settings.ryftThemeSurface.takeIf { it > 0 },
      text = settings.ryftThemeText.takeIf { it > 0 },
      gradientStart = settings.ryftThemeGradientStart.takeIf { it > 0 },
      gradientEnd = settings.ryftThemeGradientEnd.takeIf { it > 0 },
      gradientStops = parseGradientStops(settings.ryftThemeGradientStops),
      gradientHeader = settings.ryftThemeGradientHeader,
      gradientBackground = settings.ryftThemeGradientBackground,
      pureBlack = settings.ryftThemePureBlack,
      corners = RyftCorners.fromKey(settings.ryftThemeCorners),
      gradientAngle = settings.ryftThemeGradientAngle
    )
  }

  fun selectPreset(preset: RyftThemePreset) {
    val settings = SignalStore.settings

    settings.ryftThemePreset = preset.id
    clearColorOverrides()
    settings.ryftThemeGradientHeader = preset.isGradient
    settings.ryftThemeGradientBackground = true

    RyftThemeManager.refresh()
  }

  fun setBaseTheme(theme: AppearanceSettingsState.Theme) {
    SignalStore.settings.theme = theme.toSettingsTheme()
    RyftThemeManager.refresh()
  }

  fun setColor(target: ColorTarget, argb: Long?) {
    val settings = SignalStore.settings
    val value = argb ?: NO_COLOR

    when (target) {
      ColorTarget.ACCENT -> settings.ryftThemeAccent = value
      ColorTarget.BACKGROUND -> settings.ryftThemeBackground = value
      ColorTarget.SURFACE -> settings.ryftThemeSurface = value
      ColorTarget.TEXT -> settings.ryftThemeText = value
      ColorTarget.GRADIENT_START -> settings.ryftThemeGradientStart = value
      ColorTarget.GRADIENT_END -> settings.ryftThemeGradientEnd = value
    }

    RyftThemeManager.refresh()
  }

  fun setGradientHeader(enabled: Boolean) {
    SignalStore.settings.ryftThemeGradientHeader = enabled
    RyftThemeManager.refresh()
  }

  fun setGradientBackground(enabled: Boolean) {
    SignalStore.settings.ryftThemeGradientBackground = enabled
    RyftThemeManager.refresh()
  }

  fun setGradientStops(stops: List<RyftGradientStop>) {
    SignalStore.settings.ryftThemeGradientStops = encodeGradientStops(stops)
    RyftThemeManager.refresh()
  }

  fun setPureBlack(enabled: Boolean) {
    SignalStore.settings.ryftThemePureBlack = enabled
    RyftThemeManager.refresh()
  }

  fun setCorners(corners: RyftCorners) {
    SignalStore.settings.ryftThemeCorners = corners.key()
    RyftThemeManager.refresh()
  }

  fun setGradientAngle(degrees: Int) {
    SignalStore.settings.ryftThemeGradientAngle = degrees
    RyftThemeManager.refresh()
  }

  /** Clears every customization but keeps the selected preset and the light/dark choice. */
  fun reset() {
    val settings = SignalStore.settings
    val preset = RyftThemePreset.fromId(settings.ryftThemePreset)

    clearColorOverrides()
    settings.ryftThemeGradientStops = ""
    settings.ryftThemeGradientHeader = preset.isGradient
    settings.ryftThemeGradientBackground = true
    settings.ryftThemePureBlack = false
    settings.ryftThemeCorners = RyftCorners.DEFAULT.key()
    settings.ryftThemeGradientAngle = RyftThemeState.DIAGONAL_ANGLE

    RyftThemeManager.refresh()
  }

  private fun clearColorOverrides() {
    val settings = SignalStore.settings

    settings.ryftThemeAccent = NO_COLOR
    settings.ryftThemeBackground = NO_COLOR
    settings.ryftThemeSurface = NO_COLOR
    settings.ryftThemeText = NO_COLOR
    settings.ryftThemeGradientStart = NO_COLOR
    settings.ryftThemeGradientEnd = NO_COLOR
    settings.ryftThemeGradientStops = ""
  }

  private fun parseGradientStops(raw: String): List<RyftGradientStop> {
    if (raw.isBlank()) {
      return emptyList()
    }

    return raw.split(';').mapNotNull { entry ->
      val position = entry.substringBefore(':', "").toFloatOrNull() ?: return@mapNotNull null
      val color = entry.substringAfter(':', "").toLongOrNull(16) ?: return@mapNotNull null
      if (color <= 0L) null else RyftGradientStop(position.coerceIn(0f, 1f), androidx.compose.ui.graphics.Color(color.toInt()))
    }
  }

  private fun encodeGradientStops(stops: List<RyftGradientStop>): String {
    return stops.joinToString(";") { stop ->
      String.format(java.util.Locale.US, "%.4f:%08X", stop.position, stop.color.toArgb())
    }
  }
}
