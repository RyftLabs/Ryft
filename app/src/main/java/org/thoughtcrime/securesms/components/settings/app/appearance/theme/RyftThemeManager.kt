/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.signal.appsettings.theme.RyftThemePreset
import org.signal.core.ui.compose.theme.RyftCorners
import org.signal.core.ui.compose.theme.RyftTheme
import org.signal.core.ui.compose.theme.RyftThemeStyle
import org.thoughtcrime.securesms.keyvalue.SignalStore

/**
 * Reads the user's Ryft theme choices and publishes the resulting style to [RyftTheme]. Persistence lives in SignalStore
 * so the theme survives restarts and is included in device transfers and backups alongside the other appearance
 * settings.
 *
 * This only changes colors and shapes. It deliberately has no access to, and no effect on, the networking, message,
 * crypto, or database layers.
 */
object RyftThemeManager {

  @JvmStatic
  @Suppress("UNUSED_PARAMETER")
  fun initialize(context: Context) {
    refresh()
  }

  /** Rebuilds the active style from the store. Call after any theme setting changes. */
  fun refresh() {
    val settings = SignalStore.settings
    val preset = RyftThemePreset.fromId(settings.ryftThemePreset)
    val accent = resolve(settings.ryftThemeAccent, preset.accent)
    val gradientStart = resolve(settings.ryftThemeGradientStart, preset.gradientStart)
    val gradientEnd = resolve(settings.ryftThemeGradientEnd, preset.gradientEnd)

    RyftTheme.set(
      RyftThemeStyle(
        presetId = preset.id,
        accent = Color(accent.toInt()),
        background = colorOrNull(settings.ryftThemeBackground),
        surface = colorOrNull(settings.ryftThemeSurface),
        text = colorOrNull(settings.ryftThemeText),
        gradientStart = Color(gradientStart.toInt()),
        gradientEnd = Color(gradientEnd.toInt()),
        useGradient = settings.ryftThemeGradientHeader,
        gradientAngleDegrees = settings.ryftThemeGradientAngle.toFloat(),
        pureBlack = settings.ryftThemePureBlack,
        corners = RyftCorners.fromKey(settings.ryftThemeCorners)
      )
    )
  }

  private fun resolve(value: Long, fallback: Long): Long = if (value > 0) value else fallback

  private fun colorOrNull(value: Long): Color? = if (value > 0) Color(value.toInt()) else null
}
