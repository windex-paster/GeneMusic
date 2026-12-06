package com.mochyy.mochymusic.ui.appearance

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.edit
import com.mochyy.mochymusic.constants.AppFont
import com.mochyy.mochymusic.constants.AppFontKey
import com.mochyy.mochymusic.constants.DarkModeKey
import com.mochyy.mochymusic.constants.GeneAppearanceJsonKey
import com.mochyy.mochymusic.constants.GeneBackdrop
import com.mochyy.mochymusic.constants.GeneBackdropKey
import com.mochyy.mochymusic.constants.GeneSeekBarStyleKey
import com.mochyy.mochymusic.constants.HomeStyle
import com.mochyy.mochymusic.constants.HomeStyleKey
import com.mochyy.mochymusic.constants.PlayButtonShape
import com.mochyy.mochymusic.constants.PlayButtonShapeKey
import com.mochyy.mochymusic.constants.PlayerTitleAlign
import com.mochyy.mochymusic.constants.PlayerTitleAlignKey
import com.mochyy.mochymusic.constants.ThumbnailCornerRadiusKey
import com.mochyy.mochymusic.ui.component.SeekBarStyle
import com.mochyy.mochymusic.ui.screens.DarkMode
import com.mochyy.mochymusic.utils.dataStore
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.max
import kotlin.math.min

const val AppearanceEditorRoute = "appearance_editor"

@Serializable
data class AppearanceConfig(
    // Theme & colors (0 = default / automatic)
    val themeMode: String = "AUTO", // AUTO, DARK, LIGHT
    val bgColorArgb: Int = 0,
    val surfaceColorArgb: Int = 0,
    val textColorArgb: Int = 0,
    val accentColorArgb: Int = 0,
    val chameleonCover: Boolean = false,

    // Typography
    val fontPreset: String = "INTER", // INTER, CLAUDE, MONO, ROUNDED
    val headingWeight: Int = 700, // 500, 600, 700, 900
    val textWeight: Int = 400, // 300, 400, 500, 600
    val letterSpacingPercent: Int = 0, // -6..20
    val textScalePercent: Int = 100, // 85..120
    val uppercaseHeadings: Boolean = false,

    // Background & Aura
    val bgStyle: String = "SOLID", // SOLID, GRADIENT, IMAGE
    val bgImagePath: String = "",
    val bgBlur: Float = 0.25f,
    val bgDim: Float = 0.45f,
    val auraEnabled: Boolean = true,
    val auraIntensity: Float = 0.45f,
    val auraColorArgb: Int = 0,

    // Shape & Sizes
    val coverRadiusDp: Int = 16, // 0..32
    val cardRadiusDp: Int = 20, // 4..32
    val buttonRadiusDp: Int = 18, // 6..32
    val shadowStrength: Float = 0.3f,
    val dividerStyle: String = "LINE", // LINE, DOTS, NONE
    val densityPercent: Int = 100, // 85..125
    val rowHeightPercent: Int = 100, // 85..130

    // Home & Library
    val homeHeroStyle: String = "FULL", // FULLSCREEN, FULL, COMPACT, NONE
    val showGreeting: Boolean = true,
    val libraryLayout: String = "LIST", // LIST, GRID
    val libraryCardSize: String = "NORMAL", // SMALL, NORMAL, LARGE

    // Mini-player & Navigation
    val miniPlayerShape: String = "CAPSULE", // CAPSULE, BAR, ISLAND, WITH_NAV
    val miniPlayerBg: String = "GLASS", // SOLID, GLASS, COVER_TINT, COVER
    val miniPlayerProgress: Boolean = true,
    val miniPlayerSwipeSkip: Boolean = true,
    val navShowLabels: Boolean = true,
    val navCapsuleStyle: String = "PILL", // PILL, FLAT, GLASS

    // Player (GenePlayer)
    val playerBackdrop: String = "TINT", // NONE, TINT, COMBINED, COVER, COLOR
    val playerCoverScale: Float = 0.68f, // 0.54..0.84
    val playerCoverFrame: String = "NONE", // NONE, THIN, GLOW, DOUBLE
    val playerCoverFrameWidth: Int = 2, // 1..6
    val playerCoverDecor: String = "NONE", // NONE, SPARKLES, HEARTS, SNOW, NEON
    val playerTitleAlign: String = "START", // START, CENTER, END
    val playerSeekStyle: String = "DEFAULT", // DEFAULT, PLAIN, SMOOTH, M3_EXPRESSIVE, FLOW, BARS, M3_EXPRESSIVE_LINE
    val playerPlayShape: String = "CIRCLE", // CIRCLE, SQUARE, PLAIN

    // Lyrics
    val lyricsSizeSp: Int = 24, // 18..34
    val lyricsWeight: Int = 700, // 500, 600, 700
    val lyricsTracking: Int = 0, // -4..14
    val lyricsGlow: Boolean = true,

    // Material & Components
    val surfaceMaterial: String = "FLAT", // FLAT, GLASS, PAPER, METAL
    val sliderThumb: String = "CIRCLE", // CIRCLE, BAR, NONE
    val sliderThicknessDp: Int = 4, // 2..10

    // Motion, Haptics & Press
    val transitionStyle: String = "SLIDE", // SLIDE, FADE, SCALE, COVER
    val hapticStyle: String = "SYSTEM", // SYSTEM, CRISP, SOFT, MUTED, OFF
    val hapticStrength: Float = 0.6f,
    val seekHapticTicks: Boolean = false,
    val livingFont: String = "NORMAL", // NORMAL, VOLUME, BREATHE
    val pressEffect: String = "NORMAL", // NORMAL, PRESS_IN, SQUISH, SPRING, FLASH
    val pressStrength: Float = 0.6f,

    // Atmosphere (Light & Air, Particles, Patterns)
    val vignetteStrength: Float = 0f,
    val hazeStrength: Float = 0f,
    val fogStrength: Float = 0f,
    val particlesKind: String = "NONE", // NONE, SNOW, SPARKS, RAIN, STARS
    val particlesDensity: Float = 0.4f,
    val patternKind: String = "NONE", // NONE, DOTS, WAVES, STROKES
    val patternDensity: Float = 0.35f,
    val horizonGlow: Float = 0f,
) {
    companion object {
        val Default = AppearanceConfig()
    }
}

enum class EditorCategory(
    val id: String,
    val titleRu: String,
    val groupRu: String,
    val descRu: String,
    val defaultPreview: PreviewScreenKind,
) {
    QUICK("quick", "Быстро", "Основное", "Тема, фон, текст, акцент и шрифт за секунду", PreviewScreenKind.HOME),
    COLOR("color", "Цвет", "Основное", "Тёмная/светлая тема, фон, текст, акцент, хамелеон", PreviewScreenKind.HOME),
    FONT("font", "Шрифт", "Основное", "Гарнитура, насыщенность, трекинг и регистр", PreviewScreenKind.PROFILE),
    BACKGROUND("background", "Фон", "Основное", "Сплошной, градиент или картинка из галереи", PreviewScreenKind.HOME),
    AURA("aura", "Аура", "Основное", "Мягкое свечение сверху экрана и его цвет", PreviewScreenKind.PLAYLIST),
    SHAPE("shape", "Форма", "Форма и размеры", "Скругление обложек, карточек, кнопок, разделители", PreviewScreenKind.PLAYLIST),
    SIZES("sizes", "Размеры", "Форма и размеры", "Масштаб текста, плотность интерфейса и высота строк", PreviewScreenKind.LIBRARY),
    HOME("home", "Главная", "Экраны", "Стиль главного блока и приветствие", PreviewScreenKind.HOME),
    LIBRARY("library", "Медиатека", "Экраны", "Список или сетка, размер карточек", PreviewScreenKind.LIBRARY),
    MINI_PLAYER("mini_player", "Мини-плеер", "Экраны", "Капсула, полоса, фон, прогресс и жесты", PreviewScreenKind.PLAYLIST),
    PLAYER("player", "Плеер", "Экраны", "Обложка, рамка, украшения, фон, ползунок и кнопка Play", PreviewScreenKind.PLAYER),
    LYRICS("lyrics", "Текст песен", "Экраны", "Размер, насыщенность, трекинг и свечение строк", PreviewScreenKind.LYRICS),
    NAVIGATION("navigation", "Навигация", "Экраны", "Подписи вкладок и стиль нижней капсулы", PreviewScreenKind.HOME),
    MATERIAL("material", "Материал", "Стиль и детали", "Плоский, стекло, бумага или металл на плитках", PreviewScreenKind.SHOWCASE),
    COMPONENTS("components", "Компоненты", "Стиль и детали", "Вид бегунка слайдеров и толщина полосы", PreviewScreenKind.SHOWCASE),
    MOTION("motion", "Движение", "Ощущения", "Переходы, вибрация, щелчки и живой шрифт", PreviewScreenKind.PLAYER),
    PRESS("press", "Нажатия", "Ощущения", "Отклик кнопок и плиток: вдавить, сплющить, пружина", PreviewScreenKind.SHOWCASE),
    ATMOSPHERE("atmosphere", "Свет и воздух", "Атмосфера", "Тёмные края, дымка, туман, узор, частицы и горизонт", PreviewScreenKind.HOME),
}

enum class PreviewScreenKind(val labelRu: String) {
    HOME("Главная"),
    SEARCH("Поиск"),
    LIBRARY("Медиатека"),
    PLAYLIST("Мне нравится"),
    PROFILE("Профиль"),
    PLAYER("Плеер"),
    LYRICS("Текст песен"),
    SHOWCASE("Витрина"),
}

val LocalGeneAppearance = compositionLocalOf { AppearanceConfig.Default }

object AppearanceStore {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    fun decode(raw: String?): AppearanceConfig {
        if (raw.isNullOrBlank()) return AppearanceConfig.Default
        return runCatching { json.decodeFromString<AppearanceConfig>(raw) }
            .getOrDefault(AppearanceConfig.Default)
    }

    fun encode(config: AppearanceConfig): String =
        runCatching { json.encodeToString(config) }.getOrDefault("{}")

    fun copyGalleryImage(context: Context, uri: Uri): String? = runCatching {
        val dir = File(context.filesDir, "appearance").apply { mkdirs() }
        val target = File(dir, "bg_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        dir.listFiles()?.forEach { if (it != target && it.name.startsWith("bg_")) it.delete() }
        target.absolutePath
    }.getOrNull()

    suspend fun save(context: Context, config: AppearanceConfig) {
        val encoded = encode(config)
        context.dataStore.edit { prefs ->
            prefs[GeneAppearanceJsonKey] = encoded
            // Mirror core properties into GeneMusic's native preference keys so every screen updates immediately
            prefs[DarkModeKey] = when (config.themeMode) {
                "DARK" -> DarkMode.ON.name
                "LIGHT" -> DarkMode.OFF.name
                else -> DarkMode.AUTO.name
            }
            prefs[AppFontKey] = if (config.fontPreset == "CLAUDE") AppFont.CLAUDE.name else AppFont.INTER.name
            prefs[ThumbnailCornerRadiusKey] = config.coverRadiusDp.toFloat()
            prefs[GeneBackdropKey] = runCatching { GeneBackdrop.valueOf(config.playerBackdrop) }
                .getOrDefault(GeneBackdrop.TINT).name
            prefs[GeneSeekBarStyleKey] = runCatching { SeekBarStyle.valueOf(config.playerSeekStyle) }
                .getOrDefault(SeekBarStyle.DEFAULT).name
            prefs[PlayButtonShapeKey] = runCatching { PlayButtonShape.valueOf(config.playerPlayShape) }
                .getOrDefault(PlayButtonShape.CIRCLE).name
            prefs[PlayerTitleAlignKey] = runCatching { PlayerTitleAlign.valueOf(config.playerTitleAlign) }
                .getOrDefault(PlayerTitleAlign.START).name
            prefs[HomeStyleKey] = when (config.homeHeroStyle) {
                "FULLSCREEN", "FULL" -> HomeStyle.MOCHYY.name
                "COMPACT" -> HomeStyle.LISTEN_NOW.name
                else -> HomeStyle.HOP_IN.name
            }
        }
    }

    fun isModified(config: AppearanceConfig, category: EditorCategory): Boolean {
        val d = AppearanceConfig.Default
        return when (category) {
            EditorCategory.QUICK -> config.themeMode != d.themeMode || config.bgColorArgb != d.bgColorArgb ||
                config.textColorArgb != d.textColorArgb || config.accentColorArgb != d.accentColorArgb ||
                config.fontPreset != d.fontPreset
            EditorCategory.COLOR -> config.themeMode != d.themeMode || config.bgColorArgb != d.bgColorArgb ||
                config.surfaceColorArgb != d.surfaceColorArgb || config.textColorArgb != d.textColorArgb ||
                config.accentColorArgb != d.accentColorArgb || config.chameleonCover != d.chameleonCover
            EditorCategory.FONT -> config.fontPreset != d.fontPreset || config.headingWeight != d.headingWeight ||
                config.textWeight != d.textWeight || config.letterSpacingPercent != d.letterSpacingPercent ||
                config.uppercaseHeadings != d.uppercaseHeadings
            EditorCategory.BACKGROUND -> config.bgStyle != d.bgStyle || config.bgImagePath != d.bgImagePath ||
                config.bgBlur != d.bgBlur || config.bgDim != d.bgDim
            EditorCategory.AURA -> config.auraEnabled != d.auraEnabled || config.auraIntensity != d.auraIntensity ||
                config.auraColorArgb != d.auraColorArgb
            EditorCategory.SHAPE -> config.coverRadiusDp != d.coverRadiusDp || config.cardRadiusDp != d.cardRadiusDp ||
                config.buttonRadiusDp != d.buttonRadiusDp || config.shadowStrength != d.shadowStrength ||
                config.dividerStyle != d.dividerStyle
            EditorCategory.SIZES -> config.textScalePercent != d.textScalePercent ||
                config.densityPercent != d.densityPercent || config.rowHeightPercent != d.rowHeightPercent
            EditorCategory.HOME -> config.homeHeroStyle != d.homeHeroStyle || config.showGreeting != d.showGreeting
            EditorCategory.LIBRARY -> config.libraryLayout != d.libraryLayout || config.libraryCardSize != d.libraryCardSize
            EditorCategory.MINI_PLAYER -> config.miniPlayerShape != d.miniPlayerShape ||
                config.miniPlayerBg != d.miniPlayerBg || config.miniPlayerProgress != d.miniPlayerProgress ||
                config.miniPlayerSwipeSkip != d.miniPlayerSwipeSkip
            EditorCategory.PLAYER -> config.playerBackdrop != d.playerBackdrop ||
                config.playerCoverScale != d.playerCoverScale || config.playerCoverFrame != d.playerCoverFrame ||
                config.playerCoverFrameWidth != d.playerCoverFrameWidth || config.playerCoverDecor != d.playerCoverDecor ||
                config.playerTitleAlign != d.playerTitleAlign || config.playerSeekStyle != d.playerSeekStyle ||
                config.playerPlayShape != d.playerPlayShape
            EditorCategory.LYRICS -> config.lyricsSizeSp != d.lyricsSizeSp || config.lyricsWeight != d.lyricsWeight ||
                config.lyricsTracking != d.lyricsTracking || config.lyricsGlow != d.lyricsGlow
            EditorCategory.NAVIGATION -> config.navShowLabels != d.navShowLabels ||
                config.navCapsuleStyle != d.navCapsuleStyle
            EditorCategory.MATERIAL -> config.surfaceMaterial != d.surfaceMaterial
            EditorCategory.COMPONENTS -> config.sliderThumb != d.sliderThumb ||
                config.sliderThicknessDp != d.sliderThicknessDp
            EditorCategory.MOTION -> config.transitionStyle != d.transitionStyle ||
                config.hapticStyle != d.hapticStyle || config.hapticStrength != d.hapticStrength ||
                config.seekHapticTicks != d.seekHapticTicks || config.livingFont != d.livingFont
            EditorCategory.PRESS -> config.pressEffect != d.pressEffect || config.pressStrength != d.pressStrength
            EditorCategory.ATMOSPHERE -> config.vignetteStrength != d.vignetteStrength ||
                config.hazeStrength != d.hazeStrength || config.fogStrength != d.fogStrength ||
                config.particlesKind != d.particlesKind || config.particlesDensity != d.particlesDensity ||
                config.patternKind != d.patternKind || config.patternDensity != d.patternDensity ||
                config.horizonGlow != d.horizonGlow
        }
    }

    fun resetCategory(config: AppearanceConfig, category: EditorCategory): AppearanceConfig {
        val d = AppearanceConfig.Default
        return when (category) {
            EditorCategory.QUICK -> config.copy(
                themeMode = d.themeMode, bgColorArgb = d.bgColorArgb,
                textColorArgb = d.textColorArgb, accentColorArgb = d.accentColorArgb, fontPreset = d.fontPreset,
            )
            EditorCategory.COLOR -> config.copy(
                themeMode = d.themeMode, bgColorArgb = d.bgColorArgb, surfaceColorArgb = d.surfaceColorArgb,
                textColorArgb = d.textColorArgb, accentColorArgb = d.accentColorArgb, chameleonCover = d.chameleonCover,
            )
            EditorCategory.FONT -> config.copy(
                fontPreset = d.fontPreset, headingWeight = d.headingWeight, textWeight = d.textWeight,
                letterSpacingPercent = d.letterSpacingPercent, uppercaseHeadings = d.uppercaseHeadings,
            )
            EditorCategory.BACKGROUND -> config.copy(
                bgStyle = d.bgStyle, bgImagePath = d.bgImagePath, bgBlur = d.bgBlur, bgDim = d.bgDim,
            )
            EditorCategory.AURA -> config.copy(
                auraEnabled = d.auraEnabled, auraIntensity = d.auraIntensity, auraColorArgb = d.auraColorArgb,
            )
            EditorCategory.SHAPE -> config.copy(
                coverRadiusDp = d.coverRadiusDp, cardRadiusDp = d.cardRadiusDp, buttonRadiusDp = d.buttonRadiusDp,
                shadowStrength = d.shadowStrength, dividerStyle = d.dividerStyle,
            )
            EditorCategory.SIZES -> config.copy(
                textScalePercent = d.textScalePercent, densityPercent = d.densityPercent, rowHeightPercent = d.rowHeightPercent,
            )
            EditorCategory.HOME -> config.copy(homeHeroStyle = d.homeHeroStyle, showGreeting = d.showGreeting)
            EditorCategory.LIBRARY -> config.copy(libraryLayout = d.libraryLayout, libraryCardSize = d.libraryCardSize)
            EditorCategory.MINI_PLAYER -> config.copy(
                miniPlayerShape = d.miniPlayerShape, miniPlayerBg = d.miniPlayerBg,
                miniPlayerProgress = d.miniPlayerProgress, miniPlayerSwipeSkip = d.miniPlayerSwipeSkip,
            )
            EditorCategory.PLAYER -> config.copy(
                playerBackdrop = d.playerBackdrop, playerCoverScale = d.playerCoverScale,
                playerCoverFrame = d.playerCoverFrame, playerCoverFrameWidth = d.playerCoverFrameWidth,
                playerCoverDecor = d.playerCoverDecor, playerTitleAlign = d.playerTitleAlign,
                playerSeekStyle = d.playerSeekStyle, playerPlayShape = d.playerPlayShape,
            )
            EditorCategory.LYRICS -> config.copy(
                lyricsSizeSp = d.lyricsSizeSp, lyricsWeight = d.lyricsWeight,
                lyricsTracking = d.lyricsTracking, lyricsGlow = d.lyricsGlow,
            )
            EditorCategory.NAVIGATION -> config.copy(
                navShowLabels = d.navShowLabels, navCapsuleStyle = d.navCapsuleStyle,
            )
            EditorCategory.MATERIAL -> config.copy(surfaceMaterial = d.surfaceMaterial)
            EditorCategory.COMPONENTS -> config.copy(sliderThumb = d.sliderThumb, sliderThicknessDp = d.sliderThicknessDp)
            EditorCategory.MOTION -> config.copy(
                transitionStyle = d.transitionStyle, hapticStyle = d.hapticStyle,
                hapticStrength = d.hapticStrength, seekHapticTicks = d.seekHapticTicks, livingFont = d.livingFont,
            )
            EditorCategory.PRESS -> config.copy(pressEffect = d.pressEffect, pressStrength = d.pressStrength)
            EditorCategory.ATMOSPHERE -> config.copy(
                vignetteStrength = d.vignetteStrength, hazeStrength = d.hazeStrength, fogStrength = d.fogStrength,
                particlesKind = d.particlesKind, particlesDensity = d.particlesDensity,
                patternKind = d.patternKind, patternDensity = d.patternDensity, horizonGlow = d.horizonGlow,
            )
        }
    }

    /** WCAG contrast ratio between two colours */
    fun contrastRatio(a: Color, b: Color): Float {
        val l1 = a.luminance()
        val l2 = b.luminance()
        return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
    }

    fun resolvedBackground(config: AppearanceConfig, dark: Boolean): Color =
        if (config.bgColorArgb != 0) Color(config.bgColorArgb)
        else if (dark) Color(0xFF0A0A0C) else Color(0xFFF6F6F9)

    fun resolvedSurface(config: AppearanceConfig, dark: Boolean): Color =
        if (config.surfaceColorArgb != 0) Color(config.surfaceColorArgb)
        else if (dark) Color(0xFF1A1A1E) else Color(0xFFFFFFFF)

    fun resolvedText(config: AppearanceConfig, dark: Boolean): Color =
        if (config.textColorArgb != 0) Color(config.textColorArgb)
        else if (dark) Color.White else Color(0xFF111113)

    fun resolvedAccent(config: AppearanceConfig, dark: Boolean, artworkSeed: Color = Color(0xFFFF6A3D)): Color =
        when {
            config.chameleonCover -> artworkSeed
            config.accentColorArgb != 0 -> Color(config.accentColorArgb)
            else -> if (dark) Color(0xFFE0E0E0) else Color(0xFF18181B)
        }

    fun fixLowContrast(config: AppearanceConfig, dark: Boolean): AppearanceConfig {
        val bg = resolvedBackground(config, dark)
        val bestText = if (bg.luminance() < 0.45f) Color.White.toArgb() else Color(0xFF111113).toArgb()
        return config.copy(textColorArgb = bestText)
    }
}

@Composable
fun rememberSavedAppearance(): AppearanceConfig {
    val (raw) = rememberPreference(GeneAppearanceJsonKey, defaultValue = "")
    return remember(raw) { AppearanceStore.decode(raw) }
}

@Composable
fun ProvideGeneAppearance(config: AppearanceConfig, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGeneAppearance provides config, content = content)
}
