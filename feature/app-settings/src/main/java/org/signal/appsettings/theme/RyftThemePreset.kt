/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.theme

import androidx.annotation.StringRes
import org.signal.appsettings.R

/**
 * The built-in Ryft theme presets. A preset is a starting point: choosing one applies its accent and gradient, while
 * the light/dark choice is kept. Choosing another preset intentionally clears custom color overrides so the new preset
 * is shown exactly as designed.
 *
 * @param accent The primary color used for buttons, switches, links, and the selected state of controls.
 * @param gradientStart First color of a gradient preset's app bar. For solid presets this is the same as [accent].
 * @param gradientEnd Second color of a gradient preset's app bar. For solid presets this is the same as [accent].
 */
enum class RyftThemePreset(
  val id: String,
  @StringRes val labelRes: Int,
  val isGradient: Boolean,
  val accent: Long,
  val gradientStart: Long = accent,
  val gradientEnd: Long = accent
) {
  RYFT_BLUE("ryft_blue", R.string.RyftTheme__preset_ryft_blue, false, 0xFF3A5BE0),
  VIOLET("violet", R.string.RyftTheme__preset_violet, false, 0xFF7C4DFF),
  EMERALD("emerald", R.string.RyftTheme__preset_emerald, false, 0xFF0E9F6E),
  AMBER("amber", R.string.RyftTheme__preset_amber, false, 0xFFD97706),
  ROSE("rose", R.string.RyftTheme__preset_rose, false, 0xFFE11D48),
  SLATE("slate", R.string.RyftTheme__preset_slate, false, 0xFF475569),
  AURORA("aurora", R.string.RyftTheme__preset_aurora, true, 0xFF7C3AED, 0xFF7C3AED, 0xFF22D3EE),
  SUNSET("sunset", R.string.RyftTheme__preset_sunset, true, 0xFFF97316, 0xFFF97316, 0xFFDB2777),
  OCEAN("ocean", R.string.RyftTheme__preset_ocean, true, 0xFF0EA5E9, 0xFF0EA5E9, 0xFF14B8A6),
  NEBULA("nebula", R.string.RyftTheme__preset_nebula, true, 0xFF4F46E5, 0xFF312E81, 0xFFA21CAF),
  MINT("mint", R.string.RyftTheme__preset_mint, true, 0xFF10B981, 0xFF10B981, 0xFF84CC16),
  CANDY("candy", R.string.RyftTheme__preset_candy, true, 0xFFEC4899, 0xFFF472B6, 0xFF818CF8);

  companion object {
    val SOLID: List<RyftThemePreset> = entries.filterNot { it.isGradient }
    val GRADIENT: List<RyftThemePreset> = entries.filter { it.isGradient }

    fun fromId(id: String?): RyftThemePreset = entries.firstOrNull { it.id == id } ?: RYFT_BLUE
  }
}
