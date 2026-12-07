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
import androidx.compose.runtime.remember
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
 * One point in a user-authored color gradient. [position] is a fraction from the start (0) to the end (1) of the
 * gradient. Keeping points as data rather than only a start/end pair is what lets the theme editor build Telegram-style
 * multi-point gradients.
 */
@Immutable
data class RyftGradientStop(
  val position: Float,
  val color: Color
)

/**
 * The user's Ryft theme choices. Every color is an override: null means "use the app's normal color", and presets only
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
  val gradientStops: List<RyftGradientStop> = emptyList(),
  val useGradient: Boolean = false,
  val gradientBackground: Boolean = true,
  val gradientAngleDegrees: Float = 135f,
  val pureBlack: Boolean = false,
  val corners: RyftCorners = RyftCorners.DEFAULT
) {

  /**
   * A safe, ordered copy of the points. The first and last point are extended to 0 and 1 so the whole surface is
   * covered even while the user is still editing.
   */
  fun resolvedGradientStops(): List<RyftGradientStop> {
    val fallbackStart = gradientStart ?: accent
    val fallbackEnd = gradientEnd ?: gradientStart ?: accent

    return RyftTheme.normalizeGradientStops(
      gradientStops = gradientStops,
      fallbackStart = fallbackStart,
      fallbackEnd = fallbackEnd
    )
  }
}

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
  private const val APP_BACKGROUND_BLEND = 0.64f
  private const val APP_BAR_SAMPLES = 24
  private const val APP_BACKGROUND_SAMPLES = 32
  private const val MAX_GRADIENT_STOPS = 8
  private const val MIN_STOP_GAP = 0.02f

  /**
   * Sorts points, removes points that are too close together, caps the list, and extends the ends to 0 and 1. Public so
   * the editor and the app bar use exactly the same rules.
   */
  fun normalizeGradientStops(
    gradientStops: List<RyftGradientStop>,
    fallbackStart: Color?,
    fallbackEnd: Color?
  ): List<RyftGradientStop> {
    val sorted = gradientStops
      .map { it.copy(position = it.position.coerceIn(0f, 1f)) }
      .sortedBy { it.position }

    val deduped = ArrayList<RyftGradientStop>(sorted.size)
    for (stop in sorted) {
      val previous = deduped.lastOrNull()
      if (previous != null && stop.position - previous.position < MIN_STOP_GAP) {
        deduped[deduped.lastIndex] = stop
      } else {
        deduped += stop
      }
    }

    val limited = if (deduped.size > MAX_GRADIENT_STOPS) {
      deduped.subList(0, MAX_GRADIENT_STOPS - 1) + deduped.last()
    } else {
      deduped
    }

    if (limited.size >= 2) {
      val result = limited.toMutableList()
      if (result.first().position > 0f) {
        result.add(0, result.first().copy(position = 0f))
      }
      if (result.last().position < 1f) {
        result.add(result.last().copy(position = 1f))
      }
      return result
    }

    val start = limited.firstOrNull()?.color?.takeIf { limited.isNotEmpty() } ?: fallbackStart
    val end = limited.lastOrNull()?.color?.takeIf { limited.isNotEmpty() } ?: fallbackEnd ?: start

    if (start == null) {
      return emptyList()
    }

    return listOf(
      RyftGradientStop(0f, start),
      RyftGradientStop(1f, end ?: start)
    )
  }

  /** The two colors an app bar actually paints, blended toward [surface] so onSurface text stays readable. */
  fun appBarGradientColors(start: Color, end: Color, surface: Color): List<Color> {
    return appBarGradientColors(
      stops = listOf(RyftGradientStop(0f, start), RyftGradientStop(1f, end)),
      surface = surface
    )
  }

  /** The app-bar sample colors for a multi-point gradient. */
  fun appBarGradientColors(stops: List<RyftGradientStop>, surface: Color): List<Color> {
    return sampleGradient(
      stops = normalizeGradientStops(stops, fallbackStart = null, fallbackEnd = null),
      samples = APP_BAR_SAMPLES
    ) { color, position ->
      lerp(surface, color, APP_BAR_START_BLEND + (APP_BAR_END_BLEND - APP_BAR_START_BLEND) * position)
    }
  }

  /** Builds the app-bar gradient for a direction in degrees (0 = horizontal, 90 = vertical, 135 = diagonal). */
  fun appBarGradientBrush(start: Color, end: Color, angleDegrees: Float, surface: Color): Brush {
    return appBarGradientBrush(
      stops = listOf(RyftGradientStop(0f, start), RyftGradientStop(1f, end)),
      angleDegrees = angleDegrees,
      surface = surface
    )
  }

  /** Builds the app-bar gradient for a multi-point gradient. */
  fun appBarGradientBrush(stops: List<RyftGradientStop>, angleDegrees: Float, surface: Color): Brush {
    return brushFor(
      colors = appBarGradientColors(stops, surface),
      angleDegrees = angleDegrees
    )
  }

  /** A full-color gradient for previews and editors, without the surface softening used by app chrome. */
  fun gradientBrush(stops: List<RyftGradientStop>, angleDegrees: Float): Brush {
    return brushFor(
      colors = sampleGradient(
        stops = normalizeGradientStops(stops, fallbackStart = null, fallbackEnd = null),
        samples = APP_BACKGROUND_SAMPLES
      ) { color, _ -> color },
      angleDegrees = angleDegrees
    )
  }

  /** Builds a brush for the full app background, softened toward the surface so content stays readable. */
  fun backgroundBrush(stops: List<RyftGradientStop>, angleDegrees: Float, surface: Color): Brush {
    return brushFor(
      colors = sampleGradient(
        stops = normalizeGradientStops(stops, fallbackStart = null, fallbackEnd = null),
        samples = APP_BACKGROUND_SAMPLES
      ) { color, _ ->
        lerp(surface, color, APP_BACKGROUND_BLEND)
      },
      angleDegrees = angleDegrees
    )
  }

  @Composable
  fun appBarBrush(): Brush? {
    val style = style ?: return null

    if (!style.useGradient) {
      return null
    }

    val surface = MaterialTheme.colorScheme.surface
    return remember(style, surface) {
      appBarGradientBrush(
        stops = style.resolvedGradientStops(),
        angleDegrees = style.gradientAngleDegrees,
        surface = surface
      )
    }
  }

  /**
   * The full-screen background gradient used by the main list and conversation screens. It is cached by [remember] so
   * scrolling does not rebuild a 32-color gradient on every recomposition.
   */
  @Composable
  fun appBackgroundBrush(): Brush? {
    val style = style ?: return null

    if (!style.useGradient || !style.gradientBackground) {
      return null
    }

    val stops = style.resolvedGradientStops()
    if (stops.size < 2) {
      return null
    }

    val surface = MaterialTheme.colorScheme.surface
    return remember(style, surface) {
      backgroundBrush(
        stops = stops,
        angleDegrees = style.gradientAngleDegrees,
        surface = surface
      )
    }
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

  private fun brushFor(colors: List<Color>, angleDegrees: Float): Brush {
    val radians = Math.toRadians(angleDegrees.toDouble())
    val direction = Offset(cos(radians).toFloat(), sin(radians).toFloat())

    return Brush.linearGradient(
      colors = colors,
      start = Offset.Zero,
      end = Offset(direction.x * 1200f, direction.y * 1200f)
    )
  }

  /**
   * Samples a multi-point gradient into evenly spaced colors. Compose's simple linear-gradient overload takes a color
   * list without positions, so sampling keeps the public drawing path small and predictable across Compose versions.
   */
  private fun sampleGradient(
    stops: List<RyftGradientStop>,
    samples: Int,
    transform: (Color, Float) -> Color
  ): List<Color> {
    if (stops.isEmpty()) {
      return emptyList()
    }

    val result = ArrayList<Color>(samples)
    for (index in 0 until samples) {
      val position = if (samples == 1) 0f else index / (samples - 1f)
      val lower = stops.lastOrNull { it.position <= position } ?: stops.first()
      val upper = stops.firstOrNull { it.position >= position } ?: stops.last()
      val span = upper.position - lower.position
      val fraction = if (span <= 0f) 0f else ((position - lower.position) / span).coerceIn(0f, 1f)

      result += transform(lerp(lower.color, upper.color, fraction), position)
    }
    return result
  }
}
