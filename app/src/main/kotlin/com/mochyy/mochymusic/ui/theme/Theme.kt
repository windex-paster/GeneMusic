// Theme.kt

package com.mochyy.mochymusic.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

val DefaultThemeColor = Color(0xFF8E8E8E)

/**
 * Whether the app is dark, as the theme card in settings has it: light, dark, or the phone's own.
 *
 * Only the main screens (home, the bottom bar, settings, the library and the wave) were made to read well on light;
 * the player is always dark, wrapped in its own dark [MochyTheme].
 */
@Composable
fun rememberUseDarkTheme(): Boolean {
    val (mode) = com.mochyy.mochymusic.utils.rememberEnumPreference(
        com.mochyy.mochymusic.constants.DarkModeKey,
        defaultValue = com.mochyy.mochymusic.ui.screens.DarkMode.AUTO,
    )
    return when (mode) {
        com.mochyy.mochymusic.ui.screens.DarkMode.ON -> true
        com.mochyy.mochymusic.ui.screens.DarkMode.OFF -> false
        com.mochyy.mochymusic.ui.screens.DarkMode.AUTO -> isSystemInDarkTheme()
    }
}

/** whether the theme around is the dark one; true outside any [MochyTheme] */
val LocalDarkTheme = androidx.compose.runtime.staticCompositionLocalOf { true }

@Composable
fun MochyTheme(
    darkTheme: Boolean = true,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    // Dynamic (Material You) colour is deliberately not used - the app ships its own palette.
    // The branch is gone rather than dead-but-present: dynamic*ColorScheme is API 31.
    val baseColorScheme = run {

        if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFE0E0E0),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF333333),
                onPrimaryContainer = Color.White,
                secondary = Color(0xFFB0B0B0),
                onSecondary = Color.Black,
                secondaryContainer = Color(0xFF2C2C2C),
                onSecondaryContainer = Color.White,
                background = Color.Black,
                onBackground = Color.White,
                surface = Color.Black,
                onSurface = Color.White,
                surfaceVariant = Color(0xFF1A1A1A),
                onSurfaceVariant = Color.White,
                surfaceTint = Color.Black
            )
        } else {
            lightColorScheme(
                primary = Color.Black,
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE0E0E0),
                onPrimaryContainer = Color.Black,
                secondary = Color(0xFF333333),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFCCCCCC),
                onSecondaryContainer = Color.Black,
                background = Color.White,
                onBackground = Color.Black,
                surface = Color.White,
                onSurface = Color.Black,
                surfaceVariant = Color(0xFFF0F0F0),
                onSurfaceVariant = Color.Black,
                surfaceTint = Color.White
            )
        }
    }

    val appearance = com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current
    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme, appearance) {
        val base = if (darkTheme && pureBlack) baseColorScheme.pureBlack(true) else baseColorScheme
        val customBg = appearance.bgColorArgb.takeIf { it != 0 }?.let(::Color)
        val customSurface = appearance.surfaceColorArgb.takeIf { it != 0 }?.let(::Color)
        val customText = appearance.textColorArgb.takeIf { it != 0 }?.let(::Color)
        val customAccent = appearance.accentColorArgb.takeIf { it != 0 }?.let(::Color)
        base.copy(
            background = customBg ?: base.background,
            surface = customBg ?: base.surface,
            surfaceVariant = customSurface ?: base.surfaceVariant,
            onBackground = customText ?: base.onBackground,
            onSurface = customText ?: base.onSurface,
            onSurfaceVariant = customText ?: base.onSurfaceVariant,
            primary = customAccent ?: base.primary,
            onPrimary = customAccent?.let { if (it.luminance() > 0.55f) Color.Black else Color.White } ?: base.onPrimary,
        )
    }

    val (appFont) = com.mochyy.mochymusic.utils.rememberEnumPreference(
        com.mochyy.mochymusic.constants.AppFontKey,
        defaultValue = com.mochyy.mochymusic.constants.AppFont.INTER,
    )
    val appearanceBodyFamily = remember(appearance.bodyFont, appearance.customFontPath) {
        if (appearance.bodyFont != "inter") {
            com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.bodyFont, appearance.customFontPath)
        } else null
    }
    val chosen = appearanceBodyFamily ?: if (appFont == com.mochyy.mochymusic.constants.AppFont.CLAUDE) ClaudeSerif else null
    androidx.compose.runtime.SideEffect { UserFont.family = chosen }
    val resolvedFonts = AppFonts.resolvedFonts()
    val typography = remember(resolvedFonts, appearance.headingFont, appearance.bodyFont, appearance.customFontPath, appearance.textScale) {
        val base = appTypography(resolvedFonts)
        val scale = appearance.textScale.coerceIn(0.85f, 1.25f)
        val headFam = if (appearance.headingFont != "inter") {
            com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
        } else null
        if (headFam == null && scale == 1.0f) {
            base
        } else {
            base.copy(
                displayLarge = base.displayLarge.copy(fontFamily = headFam ?: base.displayLarge.fontFamily, fontSize = base.displayLarge.fontSize * scale),
                displayMedium = base.displayMedium.copy(fontFamily = headFam ?: base.displayMedium.fontFamily, fontSize = base.displayMedium.fontSize * scale),
                displaySmall = base.displaySmall.copy(fontFamily = headFam ?: base.displaySmall.fontFamily, fontSize = base.displaySmall.fontSize * scale),
                headlineLarge = base.headlineLarge.copy(fontFamily = headFam ?: base.headlineLarge.fontFamily, fontSize = base.headlineLarge.fontSize * scale),
                headlineMedium = base.headlineMedium.copy(fontFamily = headFam ?: base.headlineMedium.fontFamily, fontSize = base.headlineMedium.fontSize * scale),
                headlineSmall = base.headlineSmall.copy(fontFamily = headFam ?: base.headlineSmall.fontFamily, fontSize = base.headlineSmall.fontSize * scale),
                titleLarge = base.titleLarge.copy(fontFamily = headFam ?: base.titleLarge.fontFamily, fontSize = base.titleLarge.fontSize * scale),
                titleMedium = base.titleMedium.copy(fontFamily = headFam ?: base.titleMedium.fontFamily, fontSize = base.titleMedium.fontSize * scale),
                bodyLarge = base.bodyLarge.copy(fontSize = base.bodyLarge.fontSize * scale),
                bodyMedium = base.bodyMedium.copy(fontSize = base.bodyMedium.fontSize * scale),
                bodySmall = base.bodySmall.copy(fontSize = base.bodySmall.fontSize * scale),
            )
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
            ProvideTextStyle(
                value = typography.bodyLarge,
                content = content
            )
        }
    }
}

fun Bitmap.extractThemeColor(): Color {
    val colorsToPopulation = Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val rankedColors = Score.score(colorsToPopulation)
    return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
    val extractedColors = Palette.from(this)
        .maximumColorCount(64)
        .generate()
        .swatches
        .associate { it.rgb to it.population }

    val orderedColors = Score.score(extractedColors, 2, 0xff4285f4.toInt(), true)
        .sortedByDescending { Color(it).luminance() }

    return if (orderedColors.size >= 2)
        listOf(Color(orderedColors[0]), Color(orderedColors[1]))
    else
        listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
