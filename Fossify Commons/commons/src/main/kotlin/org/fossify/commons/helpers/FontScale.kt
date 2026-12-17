package org.fossify.commons.helpers

import android.content.Context
import android.content.res.Configuration

// Elder-friendly default: never render the UI with a font scale below this value.
// If the system font scale is already larger, the user/system setting is preserved.
const val MIN_APP_FONT_SCALE = 1.25f

fun Context.applyMinFontScale(minScale: Float = MIN_APP_FONT_SCALE): Context {
    val currentScale = resources.configuration.fontScale
    if (currentScale >= minScale - 0.001f) {
        return this
    }

    val config = Configuration(resources.configuration)
    config.fontScale = minScale
    return createConfigurationContext(config)
}
