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
    var customSheet by mutableStateOf<Color?>(null)
    var customRecess by mutableStateOf<Color?>(null)
    var customCanvas by mutableStateOf<Color?>(null)
    var customSecondaryInk by mutableStateOf<Color?>(null)
    var customTertiaryInk by mutableStateOf<Color?>(null)
    var customLine by mutableStateOf<Color?>(null)
    var customAccent by mutableStateOf<Color?>(null)
    var customAccentSoft by mutableStateOf<Color?>(null)
    var customButton by mutableStateOf<Color?>(null)
    var customOnButton by mutableStateOf<Color?>(null)
    var customButtonOutline by mutableStateOf<Color?>(null)
    var customSecondaryButton by mutableStateOf<Color?>(null)
    var customPlayer by mutableStateOf<Color?>(null)
    var customGlass by mutableStateOf<Color?>(null)
    var customGlassStroke by mutableStateOf<Color?>(null)
    var customGlassRim by mutableStateOf<Color?>(null)
    var customShadow by mutableStateOf<Color?>(null)
    var customSheetScrim by mutableStateOf<Color?>(null)
    var customMediaScrim by mutableStateOf<Color?>(null)
    var customDarkOverlay by mutableStateOf<Color?>(null)
    var customSkeleton by mutableStateOf<Color?>(null)
    var customShimmer by mutableStateOf<Color?>(null)
    var customCoverText by mutableStateOf<Color?>(null)
    var customCoverCaption by mutableStateOf<Color?>(null)
    var customCoverRaster by mutableStateOf<Color?>(null)
    var customCoverQuietRaster by mutableStateOf<Color?>(null)

    /** text and icons on the page */
    val ink: Color get() = customInk ?: if (dark) Color.White else Color(0xFF111113)

    /** the page itself */
    val page: Color get() = customBg ?: if (dark) Color.Black else Color.White

    /** grey secondary text */
    val muted: Color get() = customSecondaryInk ?: customInk?.copy(alpha = 0.6f) ?: if (dark) Color(0xFF8E8E93) else Color(0xFF6E6E73)

    /** tertiary / caption ink */
    val tertiaryInk: Color get() = customTertiaryInk ?: customInk?.copy(alpha = 0.45f) ?: if (dark) Color(0xFF808080) else Color(0xFF8E8E93)

    /** subtle divider lines */
    val line: Color get() = customLine ?: if (dark) Color(0xFF333333) else Color(0xFFDCDCE0)

    /** a card on the page (settings groups) */
    val bubble: Color get() = customSurface ?: if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F5)

    /** a bottom sheet surface */
    val sheet: Color get() = customSheet ?: customBg ?: if (dark) Color(0xFF121212) else Color.White

    /** a recessed input / search box */
    val recess: Color get() = customRecess ?: if (dark) Color(0xFF2A2A2A) else Color(0xFFE5E5EA)

    /** the root canvas */
    val canvas: Color get() = customCanvas ?: customBg ?: if (dark) Color(0xFF121212) else Color.White

    /** a card that's lit (the page open beside the list) */
    val bubbleLit: Color get() = customRecess ?: if (dark) Color(0xFF3A3A3E) else Color(0xFFDCDCE2)

    /** the round or square place an icon sits on */
    val iconBg: Color get() = customRecess ?: if (dark) Color(0xFF333338) else Color(0xFFE3E3E8)

    /** a chip or a tile */
    val tile: Color get() = customSurface ?: if (dark) Color(0xFF262626) else Color(0xFFE8E8ED)

    /** accent and soft accent */
    val accent: Color get() = customAccent ?: if (dark) Color.White else Color(0xFF121212)
    val accentSoft: Color get() = customAccentSoft ?: if (dark) Color(0xFF2C2C30) else Color(0xFFE8E8ED)

    /** buttons */
    val button: Color get() = customButton ?: if (dark) Color.White else Color(0xFF121212)
    val onButton: Color get() = customOnButton ?: if (dark) Color(0xFF121212) else Color.White
    val buttonOutline: Color get() = customButtonOutline ?: line
    val secondaryButton: Color get() = customSecondaryButton ?: recess

    /** player backdrop */
    val player: Color get() = customPlayer ?: Color(0xFF121212)

    /** glass & navigation */
    val glass: Color get() = customGlass ?: if (dark) Color(0xFF262629) else Color(0xFFEEEEF2)
    val glassStroke: Color get() = customGlassStroke ?: if (dark) Color(0xFF3D3D42) else Color(0xFFD4D4DA)
    val glassRim: Color get() = customGlassRim ?: if (dark) Color(0xFF5A5A60) else Color.White
    val navSurface: Color get() = customGlass ?: if (dark) Color(0xFF161616) else Color(0xFFF2F2F5)

    /** scrims & shadows */
    val shadow: Color get() = customShadow ?: Color(0xFF0A0A0C)
    val sheetScrim: Color get() = customSheetScrim ?: Color.Black
    val mediaScrim: Color get() = customMediaScrim ?: Color(0xFF141416)
    val darkOverlay: Color get() = customDarkOverlay ?: Color(0xFF08080A)

    /** loading placeholders */
    val skeleton: Color get() = customSkeleton ?: if (dark) Color(0xFF222226) else Color(0xFFE5E5EA)
    val shimmer: Color get() = customShimmer ?: if (dark) Color(0xFF38383E) else Color(0xFFF2F2F7)

    /** over-cover overlays */
    val coverText: Color get() = customCoverText ?: Color.White
    val coverCaption: Color get() = customCoverCaption ?: Color(0xFFCCCCCC)
    val coverRaster: Color get() = customCoverRaster ?: Color(0xFF1A1A1D)
    val coverQuietRaster: Color get() = customCoverQuietRaster ?: Color(0xFF0F0F12)
}

/**
 * Live scale / size design tokens updated instantaneously from the «Размеры» editor tab
 * (--font-scale, --density-scale, --row-height-scale, --cover-list-scale, --icon-stroke-width).
 */
object AppSizes {
    var fontScale by mutableStateOf(1.0f)
    var densityScale by mutableStateOf(1.0f)
    var rowHeightScale by mutableStateOf(1.0f)
    var coverListScale by mutableStateOf(1.0f)
    var iconStrokeWidthDp by mutableStateOf(2.0f)

    /** Subtle optical weight factor applied to vector / drawable icons across navigation & rows */
    val iconVisualScale: Float
        get() = (1f + (iconStrokeWidthDp - 2.0f) * 0.16f).coerceIn(0.88f, 1.22f)
}
