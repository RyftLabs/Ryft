/*
 * Copyright 2026 Ryft contributors
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * The user's Ryft theme choices. Every field is an override: null means "use the app's normal color", and presets only
 * have to fill in the values they actually change. This is merged with the light or dark Material color scheme in
 * [SignalTheme], so a theme keeps working when the user switches between light and dark mode.
 *
 * Colors are deliberately not stored as resource values. Signal's XML themes stay untouched, which means the protocol,
 * database, and every other non-visual part of the app are unaffected by the theming layer.
 */
@Immutable
data class RyftThemeStyle(
  val presetId: String,
  val accent: Color? = null,
  val background: Color? = null,
  val surface: Color? = null,
  val text: Color? = null,
  val gradientStart: Color? = null,
  val gradientEnd: Color? = null,
  val useGradient: Boolean = false,
  val gradientAngleDegrees: Float = 135f,
  val pureBlack: Boolean = false,
  val corners: RyftCorners = RyftCorners.DEFAULT
)

enum class RyftCorners {
  DEFAULT,
  ROUNDED,
  SHARP;

  companion object {
    fun fromKey(key: String?): RyftCorners = when (key) {
      "rounded" -> ROUNDED
      "sharp" -> SHARP
      else -> DEFAULT
    }
  }

  fun key(): String = when (this) {
    DEFAULT -> "default"
    ROUNDED -> "rounded"
    SHARP -> "sharp"
  }
}

/**
 * Small, dependency-free contrast helpers. The theme uses actual WCAG contrast ratios rather than a luminance cutoff,
 * because mid-tone accents such as orange or mint are much more readable with dark text than white.
 */
object RyftContrast {
  private val LightText = Color.White
  private val DarkText = Color(0xFF101828)

  fun ratio(foreground: Color, background: Color): Float {
    val a = foreground.luminance()
    val b = background.luminance()
    val lighter = if (a > b) a else b
    val darker = if (a > b) b else a
    return (lighter + 0.05f) / (darker + 0.05f)
  }

  /** Picks whichever of a light or dark text color has the higher contrast against [background]. */
  fun bestTextOn(background: Color): Color {
    return if (ratio(DarkText, background) >= ratio(LightText, background)) DarkText else LightText
  }

  /**
   * Walks [text] toward [surface] as far as possible while keeping at least [minRatio] contrast. Used for secondary
   * text so a custom mid-tone surface cannot silently make labels unreadable.
   */
  fun mutedOn(surface: Color, text: Color, minRatio: Float = 4.5f): Color {
    var result = text
    for (step in 1..20) {
      val candidate = lerp(text, surface, step / 100f)
      if (ratio(candidate, surface) < minRatio) {
        break
      }
      result = candidate
    }
    return result
  }
}

/**
 * Holds the active Ryft theme for the process. [SignalTheme] reads this state, so replacing the style recomposes every
 * Compose screen that asks for the app's colors. The app module owns persistence and calls [set]; the UI library stays
 * independent of SignalStore.
 */
object RyftTheme {

  var style: RyftThemeStyle? by mutableStateOf(null)
    private set

  /** The style most recently applied, or null while the app is using its built-in theme. */
  val current: RyftThemeStyle?
    get() = style

  fun set(style: RyftThemeStyle?) {
    this.style = style
  }

  /**
   * The gradient painted behind top app bars. It is deliberately a blend of the app's surface color and the chosen
   * gradient, which keeps the standard onSurface text and icons readable no matter which colors the user picked. Returns
   * null when the user is on a solid preset or turned the gradient header off.
   */
  private const val APP_BAR_START_BLEND = 0.18f
  private const val APP_BAR_END_BLEND = 0.34f

  /**
   * The two colors an app bar actually paints. They are blended toward [surface] so onSurface text stays readable, and
   * both the real app bar and the theme preview use this function so they cannot drift apart.
   */
  fun appBarGradientColors(start: Color, end: Color, surface: Color): List<Color> {
    return listOf(
      lerp(surface, start, APP_BAR_START_BLEND),
      lerp(surface, end, APP_BAR_END_BLEND)
    )
  }

  /** Builds the app-bar gradient for a direction in degrees (0 = horizontal, 90 = vertical, 135 = diagonal). */
  fun appBarGradientBrush(start: Color, end: Color, angleDegrees: Float, surface: Color): Brush {
    val colors = appBarGradientColors(start, end, surface)
    val radians = Math.toRadians(angleDegrees.toDouble())
    val direction = Offset(cos(radians).toFloat(), sin(radians).toFloat())

    return Brush.linearGradient(
      colors = colors,
      start = Offset.Zero,
      end = Offset(direction.x * 1200f, direction.y * 1200f)
    )
  }

  @Composable
  fun appBarBrush(): Brush? {
    val style = style ?: return null

    if (!style.useGradient) {
      return null
    }

    val start = style.gradientStart ?: style.accent ?: return null
    val end = style.gradientEnd ?: style.gradientStart ?: style.accent ?: return null

    return appBarGradientBrush(
      start = start,
      end = end,
      angleDegrees = style.gradientAngleDegrees,
      surface = MaterialTheme.colorScheme.surface
    )
  }

  /** The corner shapes of a theme. Material's default shapes are used unless the user picked another style. */
  @Composable
  fun shapesOrNull(): Shapes? {
    return when (style?.corners) {
      null, RyftCorners.DEFAULT -> null
      RyftCorners.ROUNDED -> Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(36.dp)
      )

      RyftCorners.SHARP -> Shapes(
        extraSmall = RoundedCornerShape(2.dp),
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(6.dp),
        large = RoundedCornerShape(8.dp),
        extraLarge = RoundedCornerShape(12.dp)
      )
    }
  }
}
