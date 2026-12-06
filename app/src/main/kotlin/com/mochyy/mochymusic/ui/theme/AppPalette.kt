// AppPalette.kt

package com.mochyy.mochymusic.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The few fixed tones the main screens are drawn in, for the light theme as well as the dark one.
 *
 * Those screens were drawn with fixed colours (white text on black, dark grey cards) long before there was a light
 * theme. These are the same tones, turned over when the app is light. [dark] follows the theme card in settings and
 * is set once at the app's root, so the player, which keeps its own dark theme, doesn't flip it; being snapshot
 * state, whatever reads a colour here redraws when it changes. Plain getters rather than composables, so they work
 * in drawing code and remembered lambdas too.
 */
object AppPalette {
    var dark by mutableStateOf(true)
    var customBg by mutableStateOf<Color?>(null)
    var customInk by mutableStateOf<Color?>(null)
    var customSurface by mutableStateOf<Color?>(null)

    /** text and icons on the page */
    val ink: Color get() = customInk ?: if (dark) Color.White else Color(0xFF111113)

    /** the page itself */
    val page: Color get() = customBg ?: if (dark) Color.Black else Color.White

    /** grey secondary text, the same on both */
    val muted: Color get() = customInk?.copy(alpha = 0.6f) ?: if (dark) Color(0xFF8E8E93) else Color(0xFF6E6E73)

    /** a card on the page (settings groups) */
    val bubble: Color get() = customSurface ?: if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F5)

    /** a card that's lit (the page open beside the list) */
    val bubbleLit: Color get() = if (dark) Color(0xFF3A3A3E) else Color(0xFFDCDCE2)

    /** the round or square place an icon sits on */
    val iconBg: Color get() = if (dark) Color(0xFF333338) else Color(0xFFE3E3E8)

    /** a chip or a tile */
    val tile: Color get() = if (dark) Color(0xFF262626) else Color(0xFFE8E8ED)

    /** the plain bottom bar */
    val navSurface: Color get() = if (dark) Color(0xFF161616) else Color(0xFFF2F2F5)
}
