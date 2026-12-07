/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class RyftContrastTest {

  /** Mirrors RyftThemePreset's accents so the color math can be checked without a device. */
  private val presetAccents = listOf(
    0xFF3A5BE0, 0xFF7C4DFF, 0xFF0E9F6E, 0xFFD97706,
    0xFFE11D48, 0xFF475569, 0xFF7C3AED, 0xFFF97316,
    0xFF0EA5E9, 0xFF4F46E5, 0xFF10B981, 0xFFEC4899
  )

  @Test
  fun `every preset accent gets AA text`() {
    for (argb in presetAccents) {
      val background = Color(argb)
      val text = RyftContrast.bestTextOn(background)
      val ratio = RyftContrast.ratio(text, background)
      assertTrue("accent %08X only reached %.2f:1".format(argb, ratio), ratio >= 4.5f)
    }
  }

  @Test
  fun `mid gray surfaces get readable text`() {
    for (argb in listOf(0xFF8A8A8A, 0xFF999999, 0xFF222222)) {
      val background = Color(argb)
      val text = RyftContrast.bestTextOn(background)
      val ratio = RyftContrast.ratio(text, background)
      assertTrue("surface %08X only reached %.2f:1".format(argb, ratio), ratio >= 4.5f)
    }
  }

  @Test
  fun `muted secondary text keeps the contrast floor`() {
    val surface = Color(0xFF8A8A8A)
    val text = RyftContrast.bestTextOn(surface)
    val muted = RyftContrast.mutedOn(surface, text)

    assertTrue(RyftContrast.ratio(muted, surface) >= 4.5f)
  }
}
