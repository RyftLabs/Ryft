/*
 * Copyright 2023 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.appicon

import android.content.ComponentName
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.signal.appsettings.R

/**
 * @param labelResId The launcher label shown with this icon, or null to use the app's own name.
 */
enum class AppIconPreset(private val componentName: String, @DrawableRes val iconPreviewResId: Int, @StringRes val labelResId: Int?) {
  DEFAULT(".RoutingActivity", R.drawable.ic_app_icon_default_top_preview, null),
  WHITE(".RoutingActivityAltWhite", R.drawable.ic_app_icon_signal_white_top_preview, R.string.app_icon_label_white),
  COLOR(".RoutingActivityAltColor", R.drawable.ic_app_icon_signal_color_top_preview, R.string.app_icon_label_color),
  DARK(".RoutingActivityAltDark", R.drawable.ic_app_icon_signal_dark_top_preview, R.string.app_icon_label_dark),
  DARK_VARIANT(".RoutingActivityAltDarkVariant", R.drawable.ic_app_icon_signal_dark_variant_top_preview, R.string.app_icon_label_dark_variant),
  CHAT(".RoutingActivityAltChat", R.drawable.ic_app_icon_chat_top_preview, null),
  BUBBLES(".RoutingActivityAltBubbles", R.drawable.ic_app_icon_bubbles_top_preview, null),
  YELLOW(".RoutingActivityAltYellow", R.drawable.ic_app_icon_yellow_top_preview, null),
  NEWS(".RoutingActivityAltNews", R.drawable.ic_app_icon_news_top_preview, R.string.app_icon_label_news),
  NOTES(".RoutingActivityAltNotes", R.drawable.ic_app_icon_notes_top_preview, R.string.app_icon_label_notes),
  WEATHER(".RoutingActivityAltWeather", R.drawable.ic_app_icon_weather_top_preview, R.string.app_icon_label_weather),
  WAVES(".RoutingActivityAltWaves", R.drawable.ic_app_icon_waves_top_preview, R.string.app_icon_label_waves),
  RYFT_AURORA(".RoutingActivityAltRyftAurora", R.drawable.ic_app_icon_ryft_aurora_top_preview, R.string.app_icon_label_aurora),
  RYFT_SUNSET(".RoutingActivityAltRyftSunset", R.drawable.ic_app_icon_ryft_sunset_top_preview, R.string.app_icon_label_sunset),
  RYFT_TIDE(".RoutingActivityAltRyftTide", R.drawable.ic_app_icon_ryft_tide_top_preview, R.string.app_icon_label_tide),
  RYFT_EMBER(".RoutingActivityAltRyftEmber", R.drawable.ic_app_icon_ryft_ember_top_preview, R.string.app_icon_label_ember),
  RYFT_FOREST(".RoutingActivityAltRyftForest", R.drawable.ic_app_icon_ryft_forest_top_preview, R.string.app_icon_label_forest),
  RYFT_MONO(".RoutingActivityAltRyftMono", R.drawable.ic_app_icon_ryft_mono_top_preview, R.string.app_icon_label_mono),
  RYFT_BUBBLE(".RoutingActivityAltRyftBubble", R.drawable.ic_app_icon_ryft_bubble_top_preview, R.string.app_icon_label_bubble),
  RYFT_NEON(".RoutingActivityAltRyftNeon", R.drawable.ic_app_icon_ryft_neon_top_preview, R.string.app_icon_label_neon),
  RYFT_SAND(".RoutingActivityAltRyftSand", R.drawable.ic_app_icon_ryft_sand_top_preview, R.string.app_icon_label_sand),
  RYFT_COSMOS(".RoutingActivityAltRyftCosmos", R.drawable.ic_app_icon_ryft_cosmos_top_preview, R.string.app_icon_label_cosmos);

  fun getComponentName(context: Context): ComponentName {
    val applicationContext = context.applicationContext
    return ComponentName(applicationContext, applicationContext.packageName + componentName)
  }
}
