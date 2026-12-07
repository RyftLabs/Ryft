/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components

import android.app.Activity
import androidx.compose.ui.graphics.toArgb
import org.signal.core.ui.compose.theme.RyftTheme

/**
 * Paints the user's Ryft gradient behind every activity window. Main screens already draw the
 * gradient themselves; this covers XML-backed settings, profile, and management screens that would
 * otherwise keep the stock window background.
 */
object RyftWindowBackground {

  @JvmStatic
  fun apply(activity: Activity) {
    val style = RyftTheme.current ?: return
    if (!style.useGradient || !style.gradientBackground) {
      return
    }

    val stops = style.resolvedGradientStops()
    if (stops.size < 2) {
      return
    }

    activity.window.setBackgroundDrawable(
      RotatableGradientDrawable(
        style.gradientAngleDegrees,
        stops.map { it.color.toArgb() }.toIntArray(),
        stops.map { it.position }.toFloatArray()
      )
    )
  }
}
