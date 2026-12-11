// Theme.kt

package com.mochyy.mochymusic.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import com.mochyy.mochymusic.modules.skin.ActiveSkin
import com.mochyy.mochymusic.modules.skin.ActiveTheme
import com.mochyy.mochymusic.ui.component.FlickerTap

val DefaultThemeColor = Color(0xFF8E8E8E)

const val ForceDarkTheme = false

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

val LocalDarkTheme = androidx.compose.runtime.staticCompositionLocalOf { true }

@Composable
fun MochyTheme(
    darkTheme: Boolean = true,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    // dynamic material you colour is deliberately not used since the app ships its own palette, the branch is gone rather than dead but present because the dynamic color schemes are api 31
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

    val look = ActiveSkin.theme
    val appearance = com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current
    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme, look, appearance) {
        val base = (if (darkTheme && pureBlack) baseColorScheme.pureBlack(true) else baseColorScheme).withLook(look)
        val customBg = appearance.bgColorArgb.takeIf { it != 0 }?.let(::Color)
        val customCanvas = appearance.canvasColorArgb.takeIf { it != 0 }?.let(::Color)
        val customSurface = appearance.surfaceColorArgb.takeIf { it != 0 }?.let(::Color)
        val customSheet = appearance.sheetColorArgb.takeIf { it != 0 }?.let(::Color)
        val customRecess = appearance.recessColorArgb.takeIf { it != 0 }?.let(::Color)
        val customText = appearance.textColorArgb.takeIf { it != 0 }?.let(::Color)
        val customSubText = appearance.secondaryTextColorArgb.takeIf { it != 0 }?.let(::Color)
        val customLine = appearance.borderColorArgb.takeIf { it != 0 }?.let(::Color)
        val customAccent = appearance.accentColorArgb.takeIf { it != 0 }?.let(::Color)
        val customAccentSoft = appearance.accentSoftColorArgb.takeIf { it != 0 }?.let(::Color)
        val customButton = appearance.buttonColorArgb.takeIf { it != 0 }?.let(::Color)
        val customOnButton = appearance.onButtonColorArgb.takeIf { it != 0 }?.let(::Color)
        val customSecondaryBtn = appearance.secondaryButtonColorArgb.takeIf { it != 0 }?.let(::Color)
        val customBtnOutline = appearance.buttonOutlineColorArgb.takeIf { it != 0 }?.let(::Color)
        val customScrim = appearance.sheetScrimColorArgb.takeIf { it != 0 }?.let(::Color)
        val primaryCol = customButton ?: customAccent ?: base.primary
        val onPrimaryCol = customOnButton ?: (customButton ?: customAccent)?.let {
            if (it.luminance() > 0.55f) Color.Black else Color.White
        } ?: base.onPrimary
        base.copy(
            background = customBg ?: customCanvas ?: base.background,
            surface = customSheet ?: customBg ?: base.surface,
            surfaceVariant = customSurface ?: base.surfaceVariant,
            surfaceContainer = customSheet ?: customSurface ?: base.surfaceContainer,
            surfaceContainerHigh = customRecess ?: customSurface ?: base.surfaceContainerHigh,
            onBackground = customText ?: base.onBackground,
            onSurface = customText ?: base.onSurface,
            onSurfaceVariant = customSubText ?: customText ?: base.onSurfaceVariant,
            outline = customBtnOutline ?: customLine ?: base.outline,
            outlineVariant = customLine ?: base.outlineVariant,
            primary = primaryCol,
            onPrimary = onPrimaryCol,
            primaryContainer = customAccentSoft ?: base.primaryContainer,
            tertiary = customAccent ?: base.tertiary,
            secondary = customSecondaryBtn ?: base.secondary,
            secondaryContainer = customRecess ?: customSecondaryBtn ?: base.secondaryContainer,
            scrim = customScrim ?: base.scrim,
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
    val typography = remember(
        resolvedFonts,
        appearance.headingFont,
        appearance.headingWeightDelta,
        appearance.headingTracking,
        appearance.bodyFont,
        appearance.bodyWeightDelta,
        appearance.bodyTracking,
        appearance.customFontPath,
        appearance.textScale,
    ) {
        val base = appTypography(resolvedFonts)
        val scale = appearance.textScale.coerceIn(0.85f, 1.25f)
        val headFam = if (appearance.headingFont != "inter") {
            com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
        } else null
        val bodyFam = appearanceBodyFamily
        val headDelta = appearance.headingWeightDelta
        val bodyDelta = appearance.bodyWeightDelta
        val headTrack = appearance.headingTracking
        val bodyTrack = appearance.bodyTracking
        val customTypography = headFam != null || bodyFam != null || scale != 1.0f ||
            headDelta != 0 || bodyDelta != 0 || headTrack != 0f || bodyTrack != 0f
        if (!customTypography) {
            base
        } else {
            fun headStyle(s: androidx.compose.ui.text.TextStyle) = s.copy(
                fontFamily = headFam ?: s.fontFamily,
                fontSize = s.fontSize * scale,
                fontWeight = if (headDelta != 0) com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(s.fontWeight ?: FontWeight.SemiBold, headDelta) else s.fontWeight,
                letterSpacing = if (headTrack != 0f) headTrack.em else s.letterSpacing,
            )
            fun bodyStyle(s: androidx.compose.ui.text.TextStyle) = s.copy(
                fontFamily = bodyFam ?: s.fontFamily,
                fontSize = s.fontSize * scale,
                fontWeight = if (bodyDelta != 0) com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(s.fontWeight ?: FontWeight.Normal, bodyDelta) else s.fontWeight,
                letterSpacing = if (bodyTrack != 0f) bodyTrack.em else s.letterSpacing,
            )
            base.copy(
                displayLarge = headStyle(base.displayLarge),
                displayMedium = headStyle(base.displayMedium),
                displaySmall = headStyle(base.displaySmall),
                headlineLarge = headStyle(base.headlineLarge),
                headlineMedium = headStyle(base.headlineMedium),
                headlineSmall = headStyle(base.headlineSmall),
                titleLarge = headStyle(base.titleLarge),
                titleMedium = headStyle(base.titleMedium),
                bodyLarge = bodyStyle(base.bodyLarge),
                bodyMedium = bodyStyle(base.bodyMedium),
                bodySmall = bodyStyle(base.bodySmall),
                labelLarge = bodyStyle(base.labelLarge),
                labelMedium = bodyStyle(base.labelMedium),
                labelSmall = bodyStyle(base.labelSmall),
            )
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = if (LookShapes.square) SquareShapes else DefaultShapes,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
            if (look?.flickerPress == true) {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.LocalIndication provides FlickerTap) {
                    ProvideTextStyle(value = typography.bodyLarge, content = content)
                }
            } else {
                ProvideTextStyle(
                    value = typography.bodyLarge,
                    content = content
                )
            }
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

private val DefaultShapes = Shapes()

// material's own cards, sheets, fields and dialogs under a theme that squares every corner
private val SquareShapes = Shapes(
    extraSmall = RoundedCornerShape(0),
    small = RoundedCornerShape(0),
    medium = RoundedCornerShape(0),
    large = RoundedCornerShape(0),
    extraLarge = RoundedCornerShape(0),
)

// a look's theme colours laid over mochy's dark scheme, each one it leaves out stays mochy's
private fun ColorScheme.withLook(look: ActiveTheme?): ColorScheme {
    look ?: return this
    // the locals are named apart from the theme's colours, or the lambdas below would read a local instead of the theme
    val paper = look.color { background } ?: background
    val sheet = look.color { surface } ?: look.color { background } ?: surface
    val text = look.color { ink } ?: onSurface
    val soft = look.color { muted } ?: onSurfaceVariant
    val lit = look.color { accent } ?: primary
    val edge = look.color { line } ?: outline
    // containers stay pure surface when pure outline is on (no grey wash), or low-alpha ink over surface otherwise
    val pureOutline = look.theme.outline.value > 0f
    val container = if (pureOutline) sheet else text.copy(alpha = 0.16f).compositeOver(sheet)
    return copy(
        primary = lit,
        onPrimary = paper,
        primaryContainer = container,
        onPrimaryContainer = text,
        secondary = soft,
        onSecondary = paper,
        secondaryContainer = container,
        onSecondaryContainer = text,
        tertiary = lit,
        onTertiary = paper,
        background = paper,
        onBackground = text,
        surface = sheet,
        onSurface = text,
        surfaceVariant = sheet,
        onSurfaceVariant = soft,
        surfaceTint = sheet,
        surfaceContainerLowest = sheet,
        surfaceContainerLow = sheet,
        surfaceContainer = sheet,
        surfaceContainerHigh = container,
        surfaceContainerHighest = container,
        inverseSurface = text,
        inverseOnSurface = paper,
        outline = edge,
        outlineVariant = if (pureOutline) edge else soft,
    )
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
