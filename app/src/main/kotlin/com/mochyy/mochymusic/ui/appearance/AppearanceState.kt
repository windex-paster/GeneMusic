package com.mochyy.mochymusic.ui.appearance

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mochyy.mochymusic.constants.GeneAppearanceJsonKey
import com.mochyy.mochymusic.utils.dataStore
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

const val AppearanceEditorRoute = "appearance_editor"
private val SavedThemesJsonKey = stringPreferencesKey("gene_saved_themes_v1")

@Immutable
data class DecorLayer(
    val id: String = UUID.randomUUID().toString().take(8),
    val kind: String = "ICICLES",   // ICICLES, SNOW_CAPS, VINES, GARLAND, GRASS, KELP, TORCHES, NEON
    val place: String = "TOP",      // TOP, BOTTOM, SIDES, ALL
    val density: Float = 0.65f,
    val style: String = "CLASSIC",  // CLASSIC, GLOW, SOFT
)

@Immutable
data class SavedAppearanceTheme(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val appearance: GeneAppearance,
    val isBuiltIn: Boolean = false,
)

@Immutable
data class HomeAppearance(
    val sectionsOrder: String = "quick,sotd,time,mixes,now,chart,history,releases,artists,user_playlists,podcasts,top_listeners",
    val sectionsHidden: String = "",
    val heroStyle: String = "FULL",         // FULLSCREEN, FULL, COMPACT, NONE
    val heroInside: String = "CLOUD_COVER", // CLOUD_COVER, CLOUD, COVER, BG
    val showGreeting: Boolean = true,
    val greetingStyle: String = "CLASSIC",  // CLASSIC, MINIMAL, PERSONAL
)

@Immutable
data class LibraryAppearance(
    val tabsOrder: String = "playlists,albums,artists,downloads,local,history",
    val tabsHidden: String = "",
    val defaultTab: String = "ALL",          // ALL, PLAYLISTS, ALBUMS, ARTISTS, DOWNLOADS, LOCAL
    val viewMode: String = "LIST",           // LIST, GRID
    val cardSize: String = "NORMAL",         // SMALL, NORMAL, LARGE
    val sort: String = "RECENT",             // RECENT, NAME, ARTIST, TRACK_COUNT
    val sortPlaylists: String = "RECENT",
    val sortAlbums: String = "RECENT",
    val sortArtists: String = "RECENT",
    val sortDownloads: String = "RECENT",
    val sortLocal: String = "RECENT",
    val headerStyle: String = "FULL",        // FULL, COMPACT, NONE
    val headerIconScale: Float = 1.0f,       // 0.7..1.4
    val headerShowStats: Boolean = true,
    val headerShowSearch: Boolean = true,
    val headerShowPlay: Boolean = true,
    val headerShowShuffle: Boolean = true,
    val headerShowDownloadAll: Boolean = true,
)

@Immutable
data class GeneAppearance(
    // 1–2. Theme & Colors (Быстро / Цвет)
    val themeMode: String = "AUTO",             // DARK, LIGHT, AUTO
    val colorVersions: String = "BOTH",         // BOTH, DARK_ONLY, LIGHT_ONLY
    val bgColorArgb: Int = 0,                   // Поверхности -> Страница
    val surfaceColorArgb: Int = 0,              // Поверхности -> Плитка
    val sheetColorArgb: Int = 0,                // Поверхности -> Шторка
    val recessColorArgb: Int = 0,               // Поверхности -> Углубление
    val canvasColorArgb: Int = 0,               // Поверхности -> Холст
    val textColorArgb: Int = 0,                 // Текст -> Основной
    val secondaryTextColorArgb: Int = 0,        // Текст -> Второй
    val tertiaryTextColorArgb: Int = 0,         // Текст -> Третий
    val accentColorArgb: Int = 0,               // Акцент -> Акцент
    val accentSoftColorArgb: Int = 0,           // Акцент -> Мягкий
    val buttonColorArgb: Int = 0,               // Кнопки -> Кнопка
    val onButtonColorArgb: Int = 0,             // Кнопки -> На кнопке
    val buttonOutlineColorArgb: Int = 0,        // Кнопки -> Контур
    val secondaryButtonColorArgb: Int = 0,      // Кнопки -> Вторая
    val playerColorArgb: Int = 0,               // Плеер -> Подложка
    val glassColorArgb: Int = 0,                // Стекло -> Стекло
    val glassStrokeColorArgb: Int = 0,          // Стекло -> Обводка
    val glassRimColorArgb: Int = 0,             // Стекло -> Кромка
    val borderColorArgb: Int = 0,               // Текст -> Линии
    val shadowColorArgb: Int = 0,               // Затемнения -> Тень
    val sheetScrimColorArgb: Int = 0,           // Затемнения -> Под шторкой
    val mediaScrimColorArgb: Int = 0,           // Затемнения -> Над медиа
    val darkOverlayColorArgb: Int = 0,          // Затемнения -> Тёмное
    val skeletonColorArgb: Int = 0,             // Загрузка -> Заглушка
    val shimmerColorArgb: Int = 0,              // Загрузка -> Блик
    val coverTextColorArgb: Int = 0,            // Поверх обложек -> Текст
    val coverCaptionColorArgb: Int = 0,         // Поверх обложек -> Подпись
    val coverRasterColorArgb: Int = 0,          // Поверх обложек -> Растр
    val coverQuietRasterColorArgb: Int = 0,     // Поверх обложек -> Тихий растр
    val lockedColorTokens: String = "",         // Comma-separated locked ColorToken IDs
    val chameleonCover: Boolean = false,

    // 3. Fonts (Шрифт: Заголовки / Текст / Цифры / Текст песен)
    val headingFont: String = "inter",
    val headingWeightDelta: Int = 0,            // -200..+300
    val headingTracking: Float = 0f,            // -0.08..+0.25 em
    val headingCase: String = "DEFAULT",        // DEFAULT, UPPER, LOWER, TITLE

    val bodyFont: String = "inter",
    val bodyWeightDelta: Int = 0,
    val bodyTracking: Float = 0f,
    val bodyCase: String = "DEFAULT",

    val numbersFont: String = "inter",
    val numbersWeightDelta: Int = 0,
    val numbersTracking: Float = 0f,
    val numbersCase: String = "DEFAULT",

    val lyricsFont: String = "inter",
    val lyricsSizeSp: Int = 22,                 // 14..34
    val lyricsWeightDelta: Int = 0,
    val lyricsTracking: Float = 0f,
    val lyricsCase: String = "DEFAULT",

    val customFontPath: String = "",
    val customFontName: String = "",

    // 4. Background (Фон)
    val homeCoverBg: Boolean = false,
    val bgScope: String = "ALL",                // ALL, HOME, LIBRARY, PROFILE, PLAYER
    val bgStyle: String = "SOLID",              // SOLID, GRADIENT, IMAGE
    val bgImagePath: String = "",
    val bgBlurDp: Int = 16,
    val bgDimAlpha: Float = 0.45f,

    // 5. Aura (Аура)
    val auraStyle: String = "SOFT",             // NONE, SOFT, VIVID, NEON, DUAL
    val auraIntensity: Float = 0.45f,
    val auraColorArgb: Int = 0,

    // 6. Shape (Форма)
    val cornerPreset: String = "NORMAL",        // SHARP, SHARPER, NORMAL, SOFTER, ROUND
    val cornerRadiusDp: Int = 16,               // 0..32
    val coverCornerStyle: String = "ROUNDED",   // SHARP, ROUNDED, CIRCLE
    val coverRadiusDp: Int = 14,                // 0..36
    val shadowEnabled: Boolean = true,
    val shadowStrength: Float = 0.35f,
    val dividerStyle: String = "LINE",          // LINE, DOTS, NONE
    val listBlockStyle: String = "GROUPED",     // GROUPED, SEPARATE, PLAIN
    val glassBlurDp: Int = 20,                  // 0..48
    val edgeHighlight: Float = 0.25f,           // 0..1

    // 7. Sizes (Размеры)
    val textScale: Float = 1.0f,                // 0.85..1.30
    val density: Float = 1.0f,                  // 0.80..1.20
    val rowHeightScale: Float = 1.0f,           // 0.85..1.20
    val listCoverSizeDp: Int = 48,              // 36..64
    val coverListScale: Float = 1.0f,           // 0.80..1.25
    val iconSizeScale: Float = 1.0f,            // 0.80..1.25
    val iconStrokeWidthDp: Float = 2.0f,        // 1.50..3.00
    val animationsEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,           // 0.5..1.8

    // 8–9. Grouped Home & Library customization (keeps GeneAppearance well below ART 255-param limit)
    val home: HomeAppearance = HomeAppearance(),
    val library: LibraryAppearance = LibraryAppearance(),
    val rowShowCover: Boolean = true,
    val rowShowIndex: Boolean = false,
    val rowShowDuration: Boolean = true,
    val rowShowSource: Boolean = false,
    val rowShowDownloaded: Boolean = true,
    val rowShowExplicit: Boolean = true,

    // 10. Mini-player (Мини-плеер)
    val miniShape: String = "CAPSULE",          // CAPSULE, BAR, ISLAND, NAV_DOCK
    val miniBg: String = "GLASS",               // SOLID, GLASS, TONE, COVER
    val miniProgress: String = "LINE",          // RING, LINE, FILL, NONE
    val miniCoverStyle: String = "SQUARE",      // CIRCLE, SQUARE, VINYL
    val miniRowStyle: String = "STANDARD",      // STANDARD, COMPACT, EXPANDED
    val miniButtonsOrder: String = "prev,play,next,like",
    val miniButtonsHidden: String = "queue,close",
    val miniSwipeSideways: Boolean = true,
    val miniSwipeUp: Boolean = true,
    val miniSwipeDown: Boolean = true,

    // 11. Player (Плеер)
    val playerCoverScale: Float = 0.74f,        // 0.54..0.88
    val playerCoverFrame: String = "NONE",      // NONE, THIN, ASANOHA, WAVES, INK, AMETHYST, SILVER, CUSTOM
    val playerCoverFrameWidth: Int = 3,         // 1..10
    val playerCoverFrameImagePath: String = "",
    val playerCoverDecor: String = "NONE",      // NONE, FLUFF, CONFETTI, HEARTS, PUMPKIN, WEB, VINES, MANGA, INKBLOT, MOON, CRYSTALS, GLARE, MUSHROOM, LANTERN, PIXEL_TORCH, PIXEL_FIRE
    val playerCoverRadiusDp: Int = 18,          // 0..40
    val playerBackdrop: String = "COVER",       // COVER, TONE, THEME, COMBO, NONE
    val playerCustomBackdropPath: String = "",
    val playerButtonsStyle: String = "DEFAULT", // DEFAULT, FILLED, OUTLINE, GLASS
    val playerLayout: String = "ROW",           // ROW, CENTER, LARGE, NO_CIRCLE
    val playerProgressStyle: String = "LINE",   // LINE, WAVE, DOTS, THICK, PILL
    val playerTitleFont: String = "inter",
    val playerTitleSizeSp: Int = 22,            // 16..30
    val playerTitleWeightDelta: Int = 100,
    val playerTitleTracking: Float = 0f,

    // 12. Lyrics (Текст песен)
    val lyricsAlign: String = "LEFT",           // DEFAULT, LEFT, CENTER
    val lyricsHighlight: String = "GLOW",       // GLOW, LARGER, ACCENT
    val lyricsBg: String = "PLAYER",            // COVER, TONE, THEME, PLAYER

    // 13. Navigation (Навигация)
    val navTabsOrder: String = "home,search,library,profile",
    val navLabels: String = "ALL",              // NONE, SELECTED, ALL
    val navCapsule: String = "PILL",            // DEFAULT, PILL, WIDE, NONE
    val navIndicator: String = "GLASS",         // SOLID, GLASS, DOT, LINE
    val navBg: String = "GLASS",                // SOLID, GLASS, TRANSPARENT
    val navIconStyle: String = "DEFAULT",       // DEFAULT, OUTLINE, FILLED

    // 14. Desktop / Widgets (Рабочий стол)
    val widgetStyle: String = "COVER",          // COVER, THEME, GLASS
    val appIconStyle: String = "DEFAULT",       // DEFAULT, DARK, LIGHT, THEME
    val widgetBgStyle: String = "BLUR",         // SOLID, BLUR, GRADIENT

    // 15. Material (Материал)
    val materialScope: String = "ALL",          // ALL, TILES, SHEETS, BUTTONS
    val surfaceMaterial: String = "FLAT",       // FLAT, GLASS, PAPER, METAL, OUTLINE
    val lightStrength: Float = 0.45f,           // 0..1
    val lightTint: Float = 0f,                  // -1 (cold) .. +1 (warm)
    val materialShadow: Float = 0.35f,          // 0..1

    // 16. Icons (Иконки)
    val iconPack: String = "LINE",              // LINE, FILLED, DOTS, DUOTONE
    val livingIcons: String = "SUBTLE",         // NONE, SUBTLE, PLAYFUL
    val homeTabIcon: Int = 0,
    val searchTabIcon: Int = 0,
    val libraryTabIcon: Int = 0,
    val profileTabIcon: Int = 0,

    // 17. Components (Компоненты)
    val buttonStyle: String = "FILL",           // FILL, OUTLINE, GLASS
    val switchStyle: String = "IOS",            // IOS, MATERIAL, PILL
    val chipStyle: String = "SOFT",             // FILL, OUTLINE, SOFT
    val sliderThumb: String = "CIRCLE",         // CIRCLE, BAR, NONE
    val sliderThickness: Float = 4f,            // 2..10
    val fieldStyle: String = "FILL",            // FILL, LINE
    val badgeStyle: String = "PILL",            // DOT, PILL, OUTLINE
    val sheetPosition: String = "BOTTOM",       // BOTTOM, CENTER, FULL
    val sheetDim: Float = 0.55f,
    val sheetBlur: Int = 18,
    val sheetRadius: Int = 24,
    val sheetInset: Int = 0,
    val loaderStyle: String = "SHIMMER",        // SHIMMER, WAVE, PULSE, NONE
    val emptyIconStyle: String = "ICON",        // ICON, DOTS, NONE
    val emptyTextStyle: String = "TITLE_DESC",  // TITLE_DESC, TITLE_ONLY
    val splashStyle: String = "DEFAULT",        // DEFAULT, MINIMAL, LOGO_GLOW

    // 18. Motion (Движение)
    val motionTransition: String = "SLIDE",     // SLIDE, FADE, SCALE, FROM_COVER
    val motionPlayerOpen: String = "BOTTOM",    // BOTTOM, FROM_MINI, FADE
    val motionTap: String = "RIPPLE",           // RIPPLE, SCALE, GLOW
    val motionLike: String = "SPLASH",          // SPLASH, BOUNCE, FILL, SPIN, NONE
    val hapticStyle: String = "SYSTEM",         // SYSTEM, CRISP, SOFT, DULL
    val hapticStrength: Float = 0.7f,
    val hapticSeekTicks: Boolean = true,
    val soundStyle: String = "NONE",            // NONE, DULL, DROPS, WOOD, GLASS
    val physicsStyle: String = "NATURAL",       // NATURAL, SNAPPY, BOUNCY, SILKY
    val parallaxDepth: Float = 0.3f,            // 0..1
    val rhythmPausePulse: Float = 0.35f,
    val rhythmBgBreathe: Float = 0.30f,
    val rhythmNavBounce: Float = 0.0f,
    val livingFontMode: String = "NORMAL",      // NORMAL, VOLUME, BREATHE
    val coverMaskShape: String = "RECT",        // RECT, PILL, DROP, FLOWER, STAR, HEXAGON
    val playingMaskShape: String = "RECT",
    val avatarMaskShape: String = "CIRCLE",
    val trackChangeCover: String = "SLIDE",     // SLIDE, CARD, PAGE, DOTS, FADE
    val trackChangeTitle: String = "SLIDE",     // INSTANT, LETTERS, SLIDE

    // 19. Layout (Вёрстка)
    val screenMarginMode: String = "NORMAL",    // NORMAL, COMPACT, WIDE
    val patternKind: String = "NONE",           // NONE, NOTES, DOTS, WAVES, STROKES, STATUS, BADGE
    val patternDensity: Float = 0.45f,
    val patternSize: Float = 0.50f,
    val playerBlocksOrder: String = "cover,title,controls",
    val miniBlocksOrder: String = "cover,title,controls",
    val layoutStylePreset: String = "CLASSIC",  // CLASSIC, EDITORIAL, COMPACT, POSTER
    val headerStylePreset: String = "STANDARD", // STANDARD, LARGE, CENTERED
    val rowSplitStyle: String = "NONE",         // NONE, LINE, ZEBRA
    val rowMetaDuration: Boolean = true,
    val rowMetaPlays: Boolean = false,
    val rowMetaYear: Boolean = false,
    val framePreset: String = "NONE",           // NONE, FILM, PASSEPARTOUT, CD, SLEEVE
    val numberFormat: String = "FULL",          // FULL, SHORT, COMPACT
    val durationFormat: String = "CLOCK",       // CLOCK, PRIME, MIN
    val customLabelHome: String = "",
    val customLabelSearch: String = "",
    val customLabelLibrary: String = "",
    val customLabelProfile: String = "",
    val oneHanded: Boolean = false,
    val leftHanded: Boolean = false,

    // 20. Textures (Текстуры)
    val textureScope: String = "PAGE",          // PAGE, TILES, BUTTONS, NAV, MINI, SHEETS, FIELDS, PLAYER
    val textureKind: String = "NONE",           // NONE, GRASS_TOP, GRASS_SIDE, DIRT, STONE, COBBLE, PLANKS, LEAVES, ASANOHA, WAVES, INK, AMETHYST, NOISE, GRID, CUSTOM
    val textureImagePath: String = "",
    val textureVisibility: Float = 0.40f,
    val textureScale: Float = 1.0f,
    val textureTint: Float = 0.30f,

    // 21. Volume & Edges (Объём и форма)
    val volumeDepth: Float = 0.30f,             // 0..1
    val edgeStyle: String = "THEME",            // THEME, ROUND, SMOOTH, CHAMFERED, STEPPED

    // 22. Press (Нажатия)
    val pressResponse: String = "DEFAULT",      // DEFAULT, PUSH, SQUISH, SPRING, FLASH
    val pressSplash: String = "RIPPLE",         // RIPPLE, RING, SPARK, NONE
    val pressStrength: Float = 0.60f,

    // 23. Decorations (Украшения - multi-layer)
    val decorLayersRaw: String = "",            // encoded list of DecorLayer

    // 24. Particles (Частицы)
    val particlesKind: String = "NONE",         // NONE, SNOW, LEAVES, RAINDROPS, SPARKS, PETALS, STARS
    val particlesGustStrength: Float = 0.45f,
    val particlesGustFreq: Float = 0.40f,
    val particlesDirection: String = "RANDOM",  // LEFT, RANDOM, RIGHT

    // 25. Light & Air (Свет и воздух)
    val toneStrength: Float = 0.0f,
    val vignetteStrength: Float = 0.0f,
    val hazeStrength: Float = 0.0f,
    val fogStrength: Float = 0.0f,
    val raysStrength: Float = 0.0f,
    val skyEffect: String = "NONE",             // NONE, AURORA, STARS, STORM, WATER

    // 26. Horizon (Горизонт)
    val horizonKind: String = "NONE",           // NONE, CITY, PINE_FOREST, MOUNTAINS, REEF
    val horizonShimmer: Float = 0.35f,
    val horizonColorArgb: Int = 0,
    val horizonEdge: String = "SOFT",           // SOFT, SHARP, GLOW

    // 27. Transitions (Переходы)
    val screenTransition: String = "DEFAULT",   // DEFAULT, FADE, SLIDE, ZOOM, PIXELS, CURTAIN
    val screenTransitionSpeed: Float = 1.0f,    // 0.5..1.8

    // 28. Playlist Headers (Шапки)
    val playlistHeaderFrame: String = "NONE",   // NONE, CELL, DOUBLE, NEON
    val playlistHeaderFrameWidth: Int = 2,
    val playlistHeaderBg: String = "DEFAULT",   // DEFAULT, PATTERN, CUSTOM
    val playlistHeaderDecor: String = "NONE",   // NONE, GRASS_TOP, GRASS_SIDE, SNOW_CAPS, VINES, GARLAND

    // 29. Scope (Где работает)
    val scopeHome: Boolean = true,
    val scopeLibrary: Boolean = true,
    val scopeSearch: Boolean = true,
    val scopeProfile: Boolean = true,
    val scopePlaylist: Boolean = true,
    val scopePlayer: Boolean = false,
) {
    fun decorLayers(): List<DecorLayer> = AppearanceStore.decodeDecorLayers(decorLayersRaw)
    fun withDecorLayers(list: List<DecorLayer>): GeneAppearance =
        copy(decorLayersRaw = AppearanceStore.encodeDecorLayers(list))

    fun isScopeEnabled(screen: PreviewScreen): Boolean = when (screen) {
        PreviewScreen.HOME -> scopeHome
        PreviewScreen.LIBRARY -> scopeLibrary
        PreviewScreen.SEARCH -> scopeSearch
        PreviewScreen.PROFILE -> scopeProfile
        PreviewScreen.LIKED -> scopePlaylist
        PreviewScreen.PLAYER, PreviewScreen.LYRICS -> scopePlayer
        PreviewScreen.SHOWCASE -> true
    }

    // Backwards-compatible aliases used in existing call sites
    val fontFamily: String get() = bodyFont
    val horizon: String get() = horizonKind
    val particles: String get() = particlesKind
    val texture: String get() = textureKind
    val edgeDecor: String get() = decorLayers().firstOrNull()?.kind ?: "NONE"
    val playerTitleAlign: String get() = lyricsAlign
    val playerSeekStyle: String get() = playerProgressStyle
    val playerPlayShape: String get() = if (playerLayout == "NO_CIRCLE") "NONE" else "CIRCLE"
    val airHaze: Float get() = hazeStrength
    val airVignette: Float get() = vignetteStrength
    val airRays: Float get() = raysStrength
    val ambientGlow: Float get() = auraIntensity

    // Delegating Home & Library properties for seamless read compatibility
    val homeSectionsOrder: String get() = home.sectionsOrder
    val homeSectionsHidden: String get() = home.sectionsHidden
    val homeHeroStyle: String get() = home.heroStyle
    val homeHeroInside: String get() = home.heroInside
    val homeShowGreeting: Boolean get() = home.showGreeting
    val homeGreetingStyle: String get() = home.greetingStyle

    val libTabsOrder: String get() = library.tabsOrder
    val libTabsHidden: String get() = library.tabsHidden
    val libDefaultTab: String get() = library.defaultTab
    val libViewMode: String get() = library.viewMode
    val libCardSize: String get() = library.cardSize
    val libSort: String get() = library.sort
    val libSortPlaylists: String get() = library.sortPlaylists
    val libSortAlbums: String get() = library.sortAlbums
    val libSortArtists: String get() = library.sortArtists
    val libSortDownloads: String get() = library.sortDownloads
    val libSortLocal: String get() = library.sortLocal
    val libHeaderStyle: String get() = library.headerStyle
    val libHeaderIconScale: Float get() = library.headerIconScale
    val libHeaderShowStats: Boolean get() = library.headerShowStats
    val libHeaderShowSearch: Boolean get() = library.headerShowSearch
    val libHeaderShowPlay: Boolean get() = library.headerShowPlay
    val libHeaderShowShuffle: Boolean get() = library.headerShowShuffle
    val libHeaderShowDownloadAll: Boolean get() = library.headerShowDownloadAll

    fun withHome(block: HomeAppearance.() -> HomeAppearance): GeneAppearance = copy(home = home.block())
    fun withLibrary(block: LibraryAppearance.() -> LibraryAppearance): GeneAppearance = copy(library = library.block())
}

enum class AppearanceGroup(val title: String) {
    BASE("Основа"),
    SCREENS("Экраны"),
    STYLE("Стиль"),
    ATMOSPHERE("Атмосфера"),
    THEMES("Темы"),
}

enum class AppearanceCategory(
    val id: String,
    val label: String,
    val group: AppearanceGroup,
    val subtitle: String,
    val defaultPreview: PreviewScreen = PreviewScreen.HOME,
) {
    QUICK("quick", "Быстро", AppearanceGroup.BASE, "Фон, текст, акцент и шрифт сразу на всех экранах", PreviewScreen.HOME),
    COLOR("color", "Цвет", AppearanceGroup.BASE, "Палитра всех экранов, вплоть до каждого цвета", PreviewScreen.HOME),
    FONT("font", "Шрифт", AppearanceGroup.BASE, "Шрифты заголовков, текста, цифр и текста песен", PreviewScreen.HOME),
    SIZES("sizes", "Размеры", AppearanceGroup.BASE, "Размер текста, плотность и высота строк", PreviewScreen.LIBRARY),

    HOME("home", "Главная", AppearanceGroup.SCREENS, "Секции главной и её верхний блок", PreviewScreen.HOME),
    LIBRARY("library", "Медиатека", AppearanceGroup.SCREENS, "Вкладки, полки и шапки коллекций", PreviewScreen.LIBRARY),
    MINI_PLAYER("mini", "Мини-плеер", AppearanceGroup.SCREENS, "Мини-плеер над навигацией", PreviewScreen.HOME),
    PLAYER("player", "Плеер", AppearanceGroup.SCREENS, "Экран плеера: обложка, кнопки и прогресс", PreviewScreen.PLAYER),
    LYRICS("lyrics", "Текст песни", AppearanceGroup.SCREENS, "Экран с текстом песни", PreviewScreen.LYRICS),
    NAV("nav", "Навигация", AppearanceGroup.SCREENS, "Нижняя навигация и её капсула", PreviewScreen.HOME),
    DESKTOP("desktop", "Рабочий стол", AppearanceGroup.SCREENS, "Виджеты и иконка Gene на рабочем столе", PreviewScreen.PROFILE),

    MATERIAL("material", "Материал", AppearanceGroup.STYLE, "Поверхности, свет и тени. Смотри на витрине.", PreviewScreen.SHOWCASE),
    ICONS("icons", "Иконки", AppearanceGroup.STYLE, "Иконки во всём приложении", PreviewScreen.SHOWCASE),
    COMPONENTS("components", "Компоненты", AppearanceGroup.STYLE, "Кнопки, переключатели и шторки. Смотри на витрине.", PreviewScreen.SHOWCASE),
    MOTION("motion", "Движение", AppearanceGroup.STYLE, "Переходы, нажатия, вибрация и звуки", PreviewScreen.PLAYER),
    LAYOUT("layout", "Вёрстка", AppearanceGroup.STYLE, "Эффекты экрана, узоры, шапки и строки списков", PreviewScreen.LIBRARY),

    TEXTURES("textures", "Текстуры", AppearanceGroup.ATMOSPHERE, "Узор на странице, плитках, кнопках и в плеере", PreviewScreen.HOME),
    VOLUME("volume", "Объём и форма", AppearanceGroup.ATMOSPHERE, "Толщина, тени, свечение и края у плиток и кнопок", PreviewScreen.SHOWCASE),
    PRESS("press", "Нажатия", AppearanceGroup.ATMOSPHERE, "Как кнопки и плитки отвечают на касание: вдавливание и всплеск", PreviewScreen.SHOWCASE),
    DECOR("decor", "Украшения", AppearanceGroup.ATMOSPHERE, "Сосульки, лианы, факелы, неон и другое на краях", PreviewScreen.HOME),
    PARTICLES("particles", "Частицы", AppearanceGroup.ATMOSPHERE, "Снег, листья, капли на стекле и порывы ветра", PreviewScreen.HOME),
    AIR("air", "Свет и воздух", AppearanceGroup.ATMOSPHERE, "Тон, туман, лучи, сияние, гроза и блики воды", PreviewScreen.HOME),
    HORIZON("horizon", "Горизонт", AppearanceGroup.ATMOSPHERE, "Город, лес, горы или риф внизу страницы", PreviewScreen.HOME),
    TRANSITIONS("transitions", "Переходы", AppearanceGroup.ATMOSPHERE, "Как экраны сменяют друг друга", PreviewScreen.HOME),
    HEADERS("headers", "Шапки", AppearanceGroup.ATMOSPHERE, "Рамка, фон и украшения в шапках плейлистов", PreviewScreen.LIKED),
    SCOPE("scope", "Где работает", AppearanceGroup.ATMOSPHERE, "На каких экранах видны частицы и украшения", PreviewScreen.HOME),

    THEMES("themes", "Темы", AppearanceGroup.THEMES, "Готовые атмосферы и сохранённые темы", PreviewScreen.HOME),
}

object AppearanceEditorController {
    var isOpen by mutableStateOf(false)
    var previewDarkOverride by mutableStateOf<Boolean?>(null)
    var liveDraft by mutableStateOf<GeneAppearance?>(null)
    var showShowcaseOverlay by mutableStateOf(false)
    var lyricsPageOpen by mutableStateOf(false)
    var requestedLyricsState by mutableStateOf<Boolean?>(null)
    var lyricsRequestTick by mutableStateOf(0)
    var activeCategory by mutableStateOf(AppearanceCategory.QUICK)
    var homeSubTabId by mutableStateOf("sections")
    var librarySubTabId by mutableStateOf("tabs")
    var onLiveDraftMutate by mutableStateOf<((next: GeneAppearance, coalesceKey: String?) -> Unit)?>(null)

    fun requestPlayerLyrics(openLyrics: Boolean) {
        lyricsPageOpen = openLyrics
        requestedLyricsState = openLyrics
        lyricsRequestTick += 1
    }

    fun open() {
        isOpen = true
    }

    fun close() {
        isOpen = false
        previewDarkOverride = null
        liveDraft = null
        showShowcaseOverlay = false
        requestedLyricsState = null
        onLiveDraftMutate = null
    }
}

enum class PreviewScreen(val label: String) {
    HOME("Главная"),
    SEARCH("Поиск"),
    LIBRARY("Медиатека"),
    LIKED("Мне нравится"),
    PROFILE("Профиль"),
    PLAYER("Плеер"),
    LYRICS("Текст песен"),
    SHOWCASE("Витрина"),
}

val LocalGeneAppearance = staticCompositionLocalOf { GeneAppearance() }

object AppearanceStore {
    val AccentSwatches = listOf(
        0 to "Авто",
        0xFFFFFFFF.toInt() to "Белый",
        0xFFE53935.toInt() to "Алый",
        0xFFFF6D00.toInt() to "Оранжевый",
        0xFFFFB300.toInt() to "Янтарь",
        0xFF2ECC71.toInt() to "Изумруд",
        0xFF00BCD4.toInt() to "Бирюза",
        0xFF2979FF.toInt() to "Синий",
        0xFF7C4DFF.toInt() to "Индиго",
        0xFFE040FB.toInt() to "Неон",
        0xFFFF4081.toInt() to "Розовый",
        0xFFFFD54F.toInt() to "Золото",
        0xFF80CBC4.toInt() to "Мята",
        0xFFFF8A65.toInt() to "Персик",
    )

    val BgSwatches = listOf(
        0 to "Авто",
        0xFF000000.toInt() to "Чёрный",
        0xFF0B0B10.toInt() to "Ночь",
        0xFF10131C.toInt() to "Графит",
        0xFF0A1412.toInt() to "Хвоя",
        0xFF160E18.toInt() to "Слива",
        0xFF19120D.toInt() to "Кофе",
        0xFF0A1220.toInt() to "Море",
        0xFF18181B.toInt() to "Уголь",
        0xFFF7F7FA.toInt() to "Светлый",
        0xFFF5EFE6.toInt() to "Бумага",
        0xFFEBF2F7.toInt() to "Лёд",
        0xFFF9ECEF.toInt() to "Пудра",
    )

    val TextSwatches = listOf(
        0 to "Авто",
        0xFFFFFFFF.toInt() to "Белый",
        0xFFEDEDED.toInt() to "Мягкий",
        0xFFFDEBD0.toInt() to "Тёплый",
        0xFFD6EAF8.toInt() to "Холодный",
        0xFFB9F6CA.toInt() to "Мятный",
        0xFFFFD1DC.toInt() to "Розовый",
        0xFF111113.toInt() to "Чёрный",
        0xFF2C231D.toInt() to "Сепия",
    )

    val BuiltInThemes: List<SavedAppearanceTheme> = listOf(
        SavedAppearanceTheme(
            id = "preset_default",
            name = "Чистый Gene",
            subtitle = "Стандартное оформление",
            appearance = GeneAppearance(),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_vinyl",
            name = "Тёплый винил",
            subtitle = "Кофейный фон, Literata, пластинка",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF19120D.toInt(),
                surfaceColorArgb = 0xFF251B14.toInt(),
                accentColorArgb = 0xFFFFB300.toInt(),
                textColorArgb = 0xFFFDEBD0.toInt(),
                headingFont = "playfair_display",
                bodyFont = "literata",
                playerTitleFont = "playfair_display",
                miniCoverStyle = "VINYL",
                surfaceMaterial = "PAPER",
                auraStyle = "SOFT",
                auraIntensity = 0.55f,
                toneStrength = 0.25f,
                vignetteStrength = 0.35f,
                textureKind = "NOISE",
                textureVisibility = 0.22f,
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_neon",
            name = "Ночной неон",
            subtitle = "Неоновые края, Unbounded, город",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF090814.toInt(),
                surfaceColorArgb = 0xFF151229.toInt(),
                accentColorArgb = 0xFFE040FB.toInt(),
                headingFont = "unbounded",
                bodyFont = "geologica",
                numbersFont = "martian_mono",
                playerTitleFont = "unbounded",
                auraStyle = "NEON",
                auraIntensity = 0.80f,
                surfaceMaterial = "GLASS",
                glassBlurDp = 34,
                edgeHighlight = 0.70f,
                decorLayersRaw = "NEON:ALL:0.75:GLOW",
                particlesKind = "SPARKS",
                horizonKind = "CITY",
                horizonEdge = "GLOW",
                skyEffect = "AURORA",
                playerCoverFrame = "AMETHYST",
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_winter",
            name = "Зимний вечер",
            subtitle = "Снег, сосульки, горы и мороз",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF0A1220.toInt(),
                surfaceColorArgb = 0xFF132036.toInt(),
                accentColorArgb = 0xFF00BCD4.toInt(),
                textColorArgb = 0xFFD6EAF8.toInt(),
                headingFont = "ysabeau",
                bodyFont = "onest",
                auraStyle = "SOFT",
                auraIntensity = 0.65f,
                decorLayersRaw = "ICICLES:TOP:0.70:CLASSIC|SNOW_CAPS:TOP:0.55:SOFT",
                particlesKind = "SNOW",
                particlesGustStrength = 0.55f,
                horizonKind = "MOUNTAINS",
                fogStrength = 0.35f,
                skyEffect = "STARS",
                playerCoverFrame = "SILVER",
                playlistHeaderDecor = "SNOW_CAPS",
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_japan",
            name = "Японская бумага",
            subtitle = "Светлая бумага, асаноха, лепестки",
            appearance = GeneAppearance(
                themeMode = "LIGHT",
                bgColorArgb = 0xFFF5EFE6.toInt(),
                surfaceColorArgb = 0xFFEBE2D5.toInt(),
                textColorArgb = 0xFF2C231D.toInt(),
                accentColorArgb = 0xFFE53935.toInt(),
                headingFont = "yeseva_one",
                bodyFont = "cormorant",
                playerTitleFont = "yeseva_one",
                surfaceMaterial = "PAPER",
                textureKind = "ASANOHA",
                textureVisibility = 0.32f,
                particlesKind = "PETALS",
                playerCoverFrame = "WAVES",
                playerCoverDecor = "MOON",
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_forest",
            name = "Лесной туман",
            subtitle = "Хвоя, лианы, ельник и лучи",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF0A1412.toInt(),
                surfaceColorArgb = 0xFF122420.toInt(),
                accentColorArgb = 0xFF2ECC71.toInt(),
                headingFont = "comfortaa",
                bodyFont = "manrope",
                decorLayersRaw = "VINES:TOP:0.65:CLASSIC|GRASS:BOTTOM:0.60:CLASSIC",
                particlesKind = "LEAVES",
                horizonKind = "PINE_FOREST",
                fogStrength = 0.45f,
                raysStrength = 0.40f,
                playerCoverDecor = "VINES",
                playlistHeaderDecor = "GRASS_TOP",
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_pixel",
            name = "Ретро-пиксель",
            subtitle = "Моноширинный шрифт, острые ступеньки",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF10131C.toInt(),
                surfaceColorArgb = 0xFF1C2230.toInt(),
                accentColorArgb = 0xFF2979FF.toInt(),
                headingFont = "martian_mono",
                bodyFont = "jetbrains_mono",
                numbersFont = "martian_mono",
                playerTitleFont = "martian_mono",
                cornerPreset = "SHARP",
                cornerRadiusDp = 4,
                coverRadiusDp = 4,
                edgeStyle = "STEPPED",
                textureKind = "COBBLE",
                textureVisibility = 0.25f,
                playerCoverDecor = "PIXEL_TORCH",
                screenTransition = "PIXELS",
            ),
            isBuiltIn = true,
        ),
        SavedAppearanceTheme(
            id = "preset_cyber",
            name = "Кибер-волна",
            subtitle = "Exo 2, металл, факелы и искры",
            appearance = GeneAppearance(
                bgColorArgb = 0xFF0B0B10.toInt(),
                surfaceColorArgb = 0xFF181A24.toInt(),
                accentColorArgb = 0xFFFF6D00.toInt(),
                headingFont = "exo2",
                bodyFont = "rubik",
                surfaceMaterial = "METAL",
                edgeStyle = "CHAMFERED",
                lightStrength = 0.75f,
                lightTint = 0.45f,
                decorLayersRaw = "TORCHES:SIDES:0.70:GLOW",
                particlesKind = "SPARKS",
                playerCoverDecor = "PIXEL_FIRE",
                playerProgressStyle = "WAVE",
            ),
            isBuiltIn = true,
        ),
    )

    fun decodeDecorLayers(raw: String): List<DecorLayer> {
        if (raw.isBlank()) return emptyList()
        return raw.split("|").mapIndexedNotNull { idx, entry ->
            val parts = entry.split(":")
            val kind = parts.getOrNull(0)?.takeIf { it.isNotBlank() && it != "NONE" } ?: return@mapIndexedNotNull null
            DecorLayer(
                id = "d_${idx}_$kind",
                kind = kind,
                place = parts.getOrNull(1)?.ifBlank { "TOP" } ?: "TOP",
                density = parts.getOrNull(2)?.toFloatOrNull()?.coerceIn(0.1f, 1f) ?: 0.65f,
                style = parts.getOrNull(3)?.ifBlank { "CLASSIC" } ?: "CLASSIC",
            )
        }
    }

    fun encodeDecorLayers(list: List<DecorLayer>): String =
        list.filter { it.kind != "NONE" }
            .joinToString("|") { "${it.kind}:${it.place}:${"%.2f".format(java.util.Locale.US, it.density)}:${it.style}" }

    fun encode(a: GeneAppearance): String = JSONObject().apply {
        put("themeMode", a.themeMode)
        put("colorVersions", a.colorVersions)
        put("bgColorArgb", a.bgColorArgb)
        put("surfaceColorArgb", a.surfaceColorArgb)
        put("sheetColorArgb", a.sheetColorArgb)
        put("recessColorArgb", a.recessColorArgb)
        put("canvasColorArgb", a.canvasColorArgb)
        put("textColorArgb", a.textColorArgb)
        put("secondaryTextColorArgb", a.secondaryTextColorArgb)
        put("tertiaryTextColorArgb", a.tertiaryTextColorArgb)
        put("accentColorArgb", a.accentColorArgb)
        put("accentSoftColorArgb", a.accentSoftColorArgb)
        put("buttonColorArgb", a.buttonColorArgb)
        put("onButtonColorArgb", a.onButtonColorArgb)
        put("buttonOutlineColorArgb", a.buttonOutlineColorArgb)
        put("secondaryButtonColorArgb", a.secondaryButtonColorArgb)
        put("playerColorArgb", a.playerColorArgb)
        put("glassColorArgb", a.glassColorArgb)
        put("glassStrokeColorArgb", a.glassStrokeColorArgb)
        put("glassRimColorArgb", a.glassRimColorArgb)
        put("borderColorArgb", a.borderColorArgb)
        put("shadowColorArgb", a.shadowColorArgb)
        put("sheetScrimColorArgb", a.sheetScrimColorArgb)
        put("mediaScrimColorArgb", a.mediaScrimColorArgb)
        put("darkOverlayColorArgb", a.darkOverlayColorArgb)
        put("skeletonColorArgb", a.skeletonColorArgb)
        put("shimmerColorArgb", a.shimmerColorArgb)
        put("coverTextColorArgb", a.coverTextColorArgb)
        put("coverCaptionColorArgb", a.coverCaptionColorArgb)
        put("coverRasterColorArgb", a.coverRasterColorArgb)
        put("coverQuietRasterColorArgb", a.coverQuietRasterColorArgb)
        put("lockedColorTokens", a.lockedColorTokens)
        put("chameleonCover", a.chameleonCover)

        put("headingFont", a.headingFont)
        put("headingWeightDelta", a.headingWeightDelta)
        put("headingTracking", a.headingTracking.toDouble())
        put("headingCase", a.headingCase)
        put("bodyFont", a.bodyFont)
        put("bodyWeightDelta", a.bodyWeightDelta)
        put("bodyTracking", a.bodyTracking.toDouble())
        put("bodyCase", a.bodyCase)
        put("numbersFont", a.numbersFont)
        put("numbersWeightDelta", a.numbersWeightDelta)
        put("numbersTracking", a.numbersTracking.toDouble())
        put("numbersCase", a.numbersCase)
        put("lyricsFont", a.lyricsFont)
        put("lyricsSizeSp", a.lyricsSizeSp)
        put("lyricsWeightDelta", a.lyricsWeightDelta)
        put("lyricsTracking", a.lyricsTracking.toDouble())
        put("lyricsCase", a.lyricsCase)
        put("customFontPath", a.customFontPath)
        put("customFontName", a.customFontName)

        put("homeCoverBg", a.homeCoverBg)
        put("bgScope", a.bgScope)
        put("bgStyle", a.bgStyle)
        put("bgImagePath", a.bgImagePath)
        put("bgBlurDp", a.bgBlurDp)
        put("bgDimAlpha", a.bgDimAlpha.toDouble())

        put("auraStyle", a.auraStyle)
        put("auraIntensity", a.auraIntensity.toDouble())
        put("auraColorArgb", a.auraColorArgb)

        put("cornerPreset", a.cornerPreset)
        put("cornerRadiusDp", a.cornerRadiusDp)
        put("coverCornerStyle", a.coverCornerStyle)
        put("coverRadiusDp", a.coverRadiusDp)
        put("shadowEnabled", a.shadowEnabled)
        put("shadowStrength", a.shadowStrength.toDouble())
        put("dividerStyle", a.dividerStyle)
        put("listBlockStyle", a.listBlockStyle)
        put("glassBlurDp", a.glassBlurDp)
        put("edgeHighlight", a.edgeHighlight.toDouble())

        put("textScale", a.textScale.toDouble())
        put("density", a.density.toDouble())
        put("rowHeightScale", a.rowHeightScale.toDouble())
        put("listCoverSizeDp", a.listCoverSizeDp)
        put("coverListScale", a.coverListScale.toDouble())
        put("iconSizeScale", a.iconSizeScale.toDouble())
        put("iconStrokeWidthDp", a.iconStrokeWidthDp.toDouble())
        put("animationsEnabled", a.animationsEnabled)
        put("animationSpeed", a.animationSpeed.toDouble())

        put("homeSectionsOrder", a.homeSectionsOrder)
        put("homeSectionsHidden", a.homeSectionsHidden)
        put("homeHeroStyle", a.homeHeroStyle)
        put("homeHeroInside", a.homeHeroInside)
        put("homeShowGreeting", a.homeShowGreeting)
        put("homeGreetingStyle", a.homeGreetingStyle)

        put("libTabsOrder", a.libTabsOrder)
        put("libTabsHidden", a.libTabsHidden)
        put("libDefaultTab", a.libDefaultTab)
        put("libViewMode", a.libViewMode)
        put("libCardSize", a.libCardSize)
        put("libSort", a.libSort)
        put("libSortPlaylists", a.libSortPlaylists)
        put("libSortAlbums", a.libSortAlbums)
        put("libSortArtists", a.libSortArtists)
        put("libSortDownloads", a.libSortDownloads)
        put("libSortLocal", a.libSortLocal)
        put("libHeaderStyle", a.libHeaderStyle)
        put("libHeaderIconScale", a.libHeaderIconScale.toDouble())
        put("libHeaderShowStats", a.libHeaderShowStats)
        put("libHeaderShowSearch", a.libHeaderShowSearch)
        put("libHeaderShowPlay", a.libHeaderShowPlay)
        put("libHeaderShowShuffle", a.libHeaderShowShuffle)
        put("libHeaderShowDownloadAll", a.libHeaderShowDownloadAll)
        put("rowShowCover", a.rowShowCover)
        put("rowShowIndex", a.rowShowIndex)
        put("rowShowDuration", a.rowShowDuration)
        put("rowShowSource", a.rowShowSource)
        put("rowShowDownloaded", a.rowShowDownloaded)
        put("rowShowExplicit", a.rowShowExplicit)

        put("miniShape", a.miniShape)
        put("miniBg", a.miniBg)
        put("miniProgress", a.miniProgress)
        put("miniCoverStyle", a.miniCoverStyle)
        put("miniRowStyle", a.miniRowStyle)
        put("miniButtonsOrder", a.miniButtonsOrder)
        put("miniButtonsHidden", a.miniButtonsHidden)
        put("miniSwipeSideways", a.miniSwipeSideways)
        put("miniSwipeUp", a.miniSwipeUp)
        put("miniSwipeDown", a.miniSwipeDown)

        put("playerCoverScale", a.playerCoverScale.toDouble())
        put("playerCoverFrame", a.playerCoverFrame)
        put("playerCoverFrameWidth", a.playerCoverFrameWidth)
        put("playerCoverFrameImagePath", a.playerCoverFrameImagePath)
        put("playerCoverDecor", a.playerCoverDecor)
        put("playerCoverRadiusDp", a.playerCoverRadiusDp)
        put("playerBackdrop", a.playerBackdrop)
        put("playerCustomBackdropPath", a.playerCustomBackdropPath)
        put("playerButtonsStyle", a.playerButtonsStyle)
        put("playerLayout", a.playerLayout)
        put("playerProgressStyle", a.playerProgressStyle)
        put("playerTitleFont", a.playerTitleFont)
        put("playerTitleSizeSp", a.playerTitleSizeSp)
        put("playerTitleWeightDelta", a.playerTitleWeightDelta)
        put("playerTitleTracking", a.playerTitleTracking.toDouble())

        put("lyricsAlign", a.lyricsAlign)
        put("lyricsHighlight", a.lyricsHighlight)
        put("lyricsBg", a.lyricsBg)

        put("navTabsOrder", a.navTabsOrder)
        put("navLabels", a.navLabels)
        put("navCapsule", a.navCapsule)
        put("navIndicator", a.navIndicator)
        put("navBg", a.navBg)
        put("navIconStyle", a.navIconStyle)

        put("widgetStyle", a.widgetStyle)
        put("appIconStyle", a.appIconStyle)
        put("widgetBgStyle", a.widgetBgStyle)

        put("materialScope", a.materialScope)
        put("surfaceMaterial", a.surfaceMaterial)
        put("lightStrength", a.lightStrength.toDouble())
        put("lightTint", a.lightTint.toDouble())
        put("materialShadow", a.materialShadow.toDouble())

        put("iconPack", a.iconPack)
        put("livingIcons", a.livingIcons)
        put("homeTabIcon", a.homeTabIcon)
        put("searchTabIcon", a.searchTabIcon)
        put("libraryTabIcon", a.libraryTabIcon)
        put("profileTabIcon", a.profileTabIcon)

        put("buttonStyle", a.buttonStyle)
        put("switchStyle", a.switchStyle)
        put("chipStyle", a.chipStyle)
        put("sliderThumb", a.sliderThumb)
        put("sliderThickness", a.sliderThickness.toDouble())
        put("fieldStyle", a.fieldStyle)
        put("badgeStyle", a.badgeStyle)
        put("sheetPosition", a.sheetPosition)
        put("sheetDim", a.sheetDim.toDouble())
        put("sheetBlur", a.sheetBlur)
        put("sheetRadius", a.sheetRadius)
        put("sheetInset", a.sheetInset)
        put("loaderStyle", a.loaderStyle)
        put("emptyIconStyle", a.emptyIconStyle)
        put("emptyTextStyle", a.emptyTextStyle)
        put("splashStyle", a.splashStyle)

        put("motionTransition", a.motionTransition)
        put("motionPlayerOpen", a.motionPlayerOpen)
        put("motionTap", a.motionTap)
        put("motionLike", a.motionLike)
        put("hapticStyle", a.hapticStyle)
        put("hapticStrength", a.hapticStrength.toDouble())
        put("hapticSeekTicks", a.hapticSeekTicks)
        put("soundStyle", a.soundStyle)
        put("physicsStyle", a.physicsStyle)
        put("parallaxDepth", a.parallaxDepth.toDouble())
        put("rhythmPausePulse", a.rhythmPausePulse.toDouble())
        put("rhythmBgBreathe", a.rhythmBgBreathe.toDouble())
        put("rhythmNavBounce", a.rhythmNavBounce.toDouble())
        put("livingFontMode", a.livingFontMode)
        put("coverMaskShape", a.coverMaskShape)
        put("playingMaskShape", a.playingMaskShape)
        put("avatarMaskShape", a.avatarMaskShape)
        put("trackChangeCover", a.trackChangeCover)
        put("trackChangeTitle", a.trackChangeTitle)

        put("screenMarginMode", a.screenMarginMode)
        put("patternKind", a.patternKind)
        put("patternDensity", a.patternDensity.toDouble())
        put("patternSize", a.patternSize.toDouble())
        put("playerBlocksOrder", a.playerBlocksOrder)
        put("miniBlocksOrder", a.miniBlocksOrder)
        put("layoutStylePreset", a.layoutStylePreset)
        put("headerStylePreset", a.headerStylePreset)
        put("rowSplitStyle", a.rowSplitStyle)
        put("rowMetaDuration", a.rowMetaDuration)
        put("rowMetaPlays", a.rowMetaPlays)
        put("rowMetaYear", a.rowMetaYear)
        put("framePreset", a.framePreset)
        put("numberFormat", a.numberFormat)
        put("durationFormat", a.durationFormat)
        put("customLabelHome", a.customLabelHome)
        put("customLabelSearch", a.customLabelSearch)
        put("customLabelLibrary", a.customLabelLibrary)
        put("customLabelProfile", a.customLabelProfile)
        put("oneHanded", a.oneHanded)
        put("leftHanded", a.leftHanded)

        put("textureScope", a.textureScope)
        put("textureKind", a.textureKind)
        put("textureImagePath", a.textureImagePath)
        put("textureVisibility", a.textureVisibility.toDouble())
        put("textureScale", a.textureScale.toDouble())
        put("textureTint", a.textureTint.toDouble())

        put("volumeDepth", a.volumeDepth.toDouble())
        put("edgeStyle", a.edgeStyle)

        put("pressResponse", a.pressResponse)
        put("pressSplash", a.pressSplash)
        put("pressStrength", a.pressStrength.toDouble())

        put("decorLayersRaw", a.decorLayersRaw)

        put("particlesKind", a.particlesKind)
        put("particlesGustStrength", a.particlesGustStrength.toDouble())
        put("particlesGustFreq", a.particlesGustFreq.toDouble())
        put("particlesDirection", a.particlesDirection)

        put("toneStrength", a.toneStrength.toDouble())
        put("vignetteStrength", a.vignetteStrength.toDouble())
        put("hazeStrength", a.hazeStrength.toDouble())
        put("fogStrength", a.fogStrength.toDouble())
        put("raysStrength", a.raysStrength.toDouble())
        put("skyEffect", a.skyEffect)

        put("horizonKind", a.horizonKind)
        put("horizonShimmer", a.horizonShimmer.toDouble())
        put("horizonColorArgb", a.horizonColorArgb)
        put("horizonEdge", a.horizonEdge)

        put("screenTransition", a.screenTransition)
        put("screenTransitionSpeed", a.screenTransitionSpeed.toDouble())

        put("playlistHeaderFrame", a.playlistHeaderFrame)
        put("playlistHeaderFrameWidth", a.playlistHeaderFrameWidth)
        put("playlistHeaderBg", a.playlistHeaderBg)
        put("playlistHeaderDecor", a.playlistHeaderDecor)

        put("scopeHome", a.scopeHome)
        put("scopeLibrary", a.scopeLibrary)
        put("scopeSearch", a.scopeSearch)
        put("scopeProfile", a.scopeProfile)
        put("scopePlaylist", a.scopePlaylist)
        put("scopePlayer", a.scopePlayer)
    }.toString()

    fun decode(raw: String?): GeneAppearance {
        if (raw.isNullOrBlank()) return GeneAppearance()
        return runCatching {
            val j = JSONObject(raw)
            val d = GeneAppearance()
            GeneAppearance(
                themeMode = j.optString("themeMode", d.themeMode),
                colorVersions = j.optString("colorVersions", d.colorVersions),
                bgColorArgb = j.optInt("bgColorArgb", d.bgColorArgb),
                surfaceColorArgb = j.optInt("surfaceColorArgb", d.surfaceColorArgb),
                sheetColorArgb = j.optInt("sheetColorArgb", d.sheetColorArgb),
                recessColorArgb = j.optInt("recessColorArgb", d.recessColorArgb),
                canvasColorArgb = j.optInt("canvasColorArgb", d.canvasColorArgb),
                textColorArgb = j.optInt("textColorArgb", d.textColorArgb),
                secondaryTextColorArgb = j.optInt("secondaryTextColorArgb", d.secondaryTextColorArgb),
                tertiaryTextColorArgb = j.optInt("tertiaryTextColorArgb", d.tertiaryTextColorArgb),
                accentColorArgb = j.optInt("accentColorArgb", d.accentColorArgb),
                accentSoftColorArgb = j.optInt("accentSoftColorArgb", d.accentSoftColorArgb),
                buttonColorArgb = j.optInt("buttonColorArgb", d.buttonColorArgb),
                onButtonColorArgb = j.optInt("onButtonColorArgb", d.onButtonColorArgb),
                buttonOutlineColorArgb = j.optInt("buttonOutlineColorArgb", d.buttonOutlineColorArgb),
                secondaryButtonColorArgb = j.optInt("secondaryButtonColorArgb", d.secondaryButtonColorArgb),
                playerColorArgb = j.optInt("playerColorArgb", d.playerColorArgb),
                glassColorArgb = j.optInt("glassColorArgb", d.glassColorArgb),
                glassStrokeColorArgb = j.optInt("glassStrokeColorArgb", d.glassStrokeColorArgb),
                glassRimColorArgb = j.optInt("glassRimColorArgb", d.glassRimColorArgb),
                borderColorArgb = j.optInt("borderColorArgb", d.borderColorArgb),
                shadowColorArgb = j.optInt("shadowColorArgb", d.shadowColorArgb),
                sheetScrimColorArgb = j.optInt("sheetScrimColorArgb", d.sheetScrimColorArgb),
                mediaScrimColorArgb = j.optInt("mediaScrimColorArgb", d.mediaScrimColorArgb),
                darkOverlayColorArgb = j.optInt("darkOverlayColorArgb", d.darkOverlayColorArgb),
                skeletonColorArgb = j.optInt("skeletonColorArgb", d.skeletonColorArgb),
                shimmerColorArgb = j.optInt("shimmerColorArgb", d.shimmerColorArgb),
                coverTextColorArgb = j.optInt("coverTextColorArgb", d.coverTextColorArgb),
                coverCaptionColorArgb = j.optInt("coverCaptionColorArgb", d.coverCaptionColorArgb),
                coverRasterColorArgb = j.optInt("coverRasterColorArgb", d.coverRasterColorArgb),
                coverQuietRasterColorArgb = j.optInt("coverQuietRasterColorArgb", d.coverQuietRasterColorArgb),
                lockedColorTokens = j.optString("lockedColorTokens", d.lockedColorTokens),
                chameleonCover = j.optBoolean("chameleonCover", d.chameleonCover),

                headingFont = j.optString("headingFont", j.optString("fontFamily", d.headingFont)),
                headingWeightDelta = j.optInt("headingWeightDelta", d.headingWeightDelta),
                headingTracking = j.optDouble("headingTracking", d.headingTracking.toDouble()).toFloat(),
                headingCase = j.optString("headingCase", d.headingCase),
                bodyFont = j.optString("bodyFont", j.optString("fontFamily", d.bodyFont)),
                bodyWeightDelta = j.optInt("bodyWeightDelta", d.bodyWeightDelta),
                bodyTracking = j.optDouble("bodyTracking", d.bodyTracking.toDouble()).toFloat(),
                bodyCase = j.optString("bodyCase", d.bodyCase),
                numbersFont = j.optString("numbersFont", d.numbersFont),
                numbersWeightDelta = j.optInt("numbersWeightDelta", d.numbersWeightDelta),
                numbersTracking = j.optDouble("numbersTracking", d.numbersTracking.toDouble()).toFloat(),
                numbersCase = j.optString("numbersCase", d.numbersCase),
                lyricsFont = j.optString("lyricsFont", d.lyricsFont),
                lyricsSizeSp = j.optInt("lyricsSizeSp", d.lyricsSizeSp),
                lyricsWeightDelta = j.optInt("lyricsWeightDelta", d.lyricsWeightDelta),
                lyricsTracking = j.optDouble("lyricsTracking", d.lyricsTracking.toDouble()).toFloat(),
                lyricsCase = j.optString("lyricsCase", d.lyricsCase),
                customFontPath = j.optString("customFontPath", d.customFontPath),
                customFontName = j.optString("customFontName", d.customFontName),

                homeCoverBg = j.optBoolean("homeCoverBg", d.homeCoverBg),
                bgScope = j.optString("bgScope", d.bgScope),
                bgStyle = j.optString("bgStyle", d.bgStyle),
                bgImagePath = j.optString("bgImagePath", d.bgImagePath),
                bgBlurDp = j.optInt("bgBlurDp", d.bgBlurDp),
                bgDimAlpha = j.optDouble("bgDimAlpha", d.bgDimAlpha.toDouble()).toFloat(),

                auraStyle = j.optString("auraStyle", d.auraStyle),
                auraIntensity = j.optDouble("auraIntensity", d.auraIntensity.toDouble()).toFloat(),
                auraColorArgb = j.optInt("auraColorArgb", d.auraColorArgb),

                cornerPreset = j.optString("cornerPreset", d.cornerPreset),
                cornerRadiusDp = j.optInt("cornerRadiusDp", d.cornerRadiusDp),
                coverCornerStyle = j.optString("coverCornerStyle", d.coverCornerStyle),
                coverRadiusDp = j.optInt("coverRadiusDp", d.coverRadiusDp),
                shadowEnabled = j.optBoolean("shadowEnabled", d.shadowEnabled),
                shadowStrength = j.optDouble("shadowStrength", d.shadowStrength.toDouble()).toFloat(),
                dividerStyle = j.optString("dividerStyle", d.dividerStyle),
                listBlockStyle = j.optString("listBlockStyle", d.listBlockStyle),
                glassBlurDp = j.optInt("glassBlurDp", d.glassBlurDp),
                edgeHighlight = j.optDouble("edgeHighlight", d.edgeHighlight.toDouble()).toFloat(),

                textScale = j.optDouble("textScale", d.textScale.toDouble()).toFloat(),
                density = j.optDouble("density", d.density.toDouble()).toFloat(),
                rowHeightScale = j.optDouble("rowHeightScale", d.rowHeightScale.toDouble()).toFloat(),
                listCoverSizeDp = j.optInt("listCoverSizeDp", d.listCoverSizeDp),
                coverListScale = j.optDouble("coverListScale", d.coverListScale.toDouble()).toFloat(),
                iconSizeScale = j.optDouble("iconSizeScale", d.iconSizeScale.toDouble()).toFloat(),
                iconStrokeWidthDp = j.optDouble("iconStrokeWidthDp", d.iconStrokeWidthDp.toDouble()).toFloat(),
                animationsEnabled = j.optBoolean("animationsEnabled", d.animationsEnabled),
                animationSpeed = j.optDouble("animationSpeed", d.animationSpeed.toDouble()).toFloat(),

                home = HomeAppearance(
                    sectionsOrder = j.optString("homeSectionsOrder", d.homeSectionsOrder),
                    sectionsHidden = j.optString("homeSectionsHidden", d.homeSectionsHidden),
                    heroStyle = j.optString("homeHeroStyle", d.homeHeroStyle),
                    heroInside = j.optString("homeHeroInside", d.homeHeroInside),
                    showGreeting = j.optBoolean("homeShowGreeting", d.homeShowGreeting),
                    greetingStyle = j.optString("homeGreetingStyle", d.homeGreetingStyle),
                ),

                library = LibraryAppearance(
                    tabsOrder = j.optString("libTabsOrder", d.libTabsOrder),
                    tabsHidden = j.optString("libTabsHidden", d.libTabsHidden),
                    defaultTab = j.optString("libDefaultTab", d.libDefaultTab),
                    viewMode = j.optString("libViewMode", d.libViewMode),
                    cardSize = j.optString("libCardSize", d.libCardSize),
                    sort = j.optString("libSort", d.libSort),
                    sortPlaylists = j.optString("libSortPlaylists", d.libSortPlaylists),
                    sortAlbums = j.optString("libSortAlbums", d.libSortAlbums),
                    sortArtists = j.optString("libSortArtists", d.libSortArtists),
                    sortDownloads = j.optString("libSortDownloads", d.libSortDownloads),
                    sortLocal = j.optString("libSortLocal", d.libSortLocal),
                    headerStyle = when (val hs = j.optString("libHeaderStyle", d.libHeaderStyle)) {
                        "GLOW", "AURA", "COVER" -> "FULL"
                        "FULL", "COMPACT", "NONE" -> hs
                        else -> d.libHeaderStyle
                    },
                    headerIconScale = j.optDouble("libHeaderIconScale", d.libHeaderIconScale.toDouble()).toFloat(),
                    headerShowStats = j.optBoolean("libHeaderShowStats", d.libHeaderShowStats),
                    headerShowSearch = j.optBoolean("libHeaderShowSearch", d.libHeaderShowSearch),
                    headerShowPlay = j.optBoolean("libHeaderShowPlay", d.libHeaderShowPlay),
                    headerShowShuffle = j.optBoolean("libHeaderShowShuffle", d.libHeaderShowShuffle),
                    headerShowDownloadAll = j.optBoolean("libHeaderShowDownloadAll", d.libHeaderShowDownloadAll),
                ),
                rowShowCover = j.optBoolean("rowShowCover", d.rowShowCover),
                rowShowIndex = j.optBoolean("rowShowIndex", d.rowShowIndex),
                rowShowDuration = j.optBoolean("rowShowDuration", d.rowShowDuration),
                rowShowSource = j.optBoolean("rowShowSource", d.rowShowSource),
                rowShowDownloaded = j.optBoolean("rowShowDownloaded", d.rowShowDownloaded),
                rowShowExplicit = j.optBoolean("rowShowExplicit", d.rowShowExplicit),

                miniShape = j.optString("miniShape", d.miniShape),
                miniBg = j.optString("miniBg", d.miniBg),
                miniProgress = j.optString("miniProgress", d.miniProgress),
                miniCoverStyle = j.optString("miniCoverStyle", d.miniCoverStyle),
                miniRowStyle = j.optString("miniRowStyle", d.miniRowStyle),
                miniButtonsOrder = j.optString("miniButtonsOrder", d.miniButtonsOrder),
                miniButtonsHidden = j.optString("miniButtonsHidden", d.miniButtonsHidden),
                miniSwipeSideways = j.optBoolean("miniSwipeSideways", d.miniSwipeSideways),
                miniSwipeUp = j.optBoolean("miniSwipeUp", d.miniSwipeUp),
                miniSwipeDown = j.optBoolean("miniSwipeDown", d.miniSwipeDown),

                playerCoverScale = j.optDouble("playerCoverScale", d.playerCoverScale.toDouble()).toFloat(),
                playerCoverFrame = j.optString("playerCoverFrame", d.playerCoverFrame),
                playerCoverFrameWidth = j.optInt("playerCoverFrameWidth", d.playerCoverFrameWidth),
                playerCoverFrameImagePath = j.optString("playerCoverFrameImagePath", d.playerCoverFrameImagePath),
                playerCoverDecor = j.optString("playerCoverDecor", d.playerCoverDecor),
                playerCoverRadiusDp = j.optInt("playerCoverRadiusDp", d.playerCoverRadiusDp),
                playerBackdrop = j.optString("playerBackdrop", d.playerBackdrop),
                playerCustomBackdropPath = j.optString("playerCustomBackdropPath", d.playerCustomBackdropPath),
                playerButtonsStyle = j.optString("playerButtonsStyle", d.playerButtonsStyle),
                playerLayout = j.optString("playerLayout", d.playerLayout),
                playerProgressStyle = j.optString("playerProgressStyle", d.playerProgressStyle),
                playerTitleFont = j.optString("playerTitleFont", d.playerTitleFont),
                playerTitleSizeSp = j.optInt("playerTitleSizeSp", d.playerTitleSizeSp),
                playerTitleWeightDelta = j.optInt("playerTitleWeightDelta", d.playerTitleWeightDelta),
                playerTitleTracking = j.optDouble("playerTitleTracking", d.playerTitleTracking.toDouble()).toFloat(),

                lyricsAlign = j.optString("lyricsAlign", d.lyricsAlign),
                lyricsHighlight = j.optString("lyricsHighlight", d.lyricsHighlight),
                lyricsBg = j.optString("lyricsBg", d.lyricsBg),

                navTabsOrder = j.optString("navTabsOrder", d.navTabsOrder),
                navLabels = j.optString("navLabels", d.navLabels),
                navCapsule = j.optString("navCapsule", d.navCapsule),
                navIndicator = j.optString("navIndicator", d.navIndicator),
                navBg = j.optString("navBg", d.navBg),
                navIconStyle = j.optString("navIconStyle", d.navIconStyle),

                widgetStyle = j.optString("widgetStyle", d.widgetStyle),
                appIconStyle = j.optString("appIconStyle", d.appIconStyle),
                widgetBgStyle = j.optString("widgetBgStyle", d.widgetBgStyle),

                materialScope = j.optString("materialScope", d.materialScope),
                surfaceMaterial = j.optString("surfaceMaterial", d.surfaceMaterial),
                lightStrength = j.optDouble("lightStrength", d.lightStrength.toDouble()).toFloat(),
                lightTint = j.optDouble("lightTint", d.lightTint.toDouble()).toFloat(),
                materialShadow = j.optDouble("materialShadow", d.materialShadow.toDouble()).toFloat(),

                iconPack = j.optString("iconPack", d.iconPack),
                livingIcons = j.optString("livingIcons", d.livingIcons),
                homeTabIcon = j.optInt("homeTabIcon", d.homeTabIcon),
                searchTabIcon = j.optInt("searchTabIcon", d.searchTabIcon),
                libraryTabIcon = j.optInt("libraryTabIcon", d.libraryTabIcon),
                profileTabIcon = j.optInt("profileTabIcon", d.profileTabIcon),

                buttonStyle = j.optString("buttonStyle", d.buttonStyle),
                switchStyle = j.optString("switchStyle", d.switchStyle),
                chipStyle = j.optString("chipStyle", d.chipStyle),
                sliderThumb = j.optString("sliderThumb", d.sliderThumb),
                sliderThickness = j.optDouble("sliderThickness", d.sliderThickness.toDouble()).toFloat(),
                fieldStyle = j.optString("fieldStyle", d.fieldStyle),
                badgeStyle = j.optString("badgeStyle", d.badgeStyle),
                sheetPosition = j.optString("sheetPosition", d.sheetPosition),
                sheetDim = j.optDouble("sheetDim", d.sheetDim.toDouble()).toFloat(),
                sheetBlur = j.optInt("sheetBlur", d.sheetBlur),
                sheetRadius = j.optInt("sheetRadius", d.sheetRadius),
                sheetInset = j.optInt("sheetInset", d.sheetInset),
                loaderStyle = j.optString("loaderStyle", d.loaderStyle),
                emptyIconStyle = j.optString("emptyIconStyle", d.emptyIconStyle),
                emptyTextStyle = j.optString("emptyTextStyle", d.emptyTextStyle),
                splashStyle = j.optString("splashStyle", d.splashStyle),

                motionTransition = j.optString("motionTransition", d.motionTransition),
                motionPlayerOpen = j.optString("motionPlayerOpen", d.motionPlayerOpen),
                motionTap = j.optString("motionTap", d.motionTap),
                motionLike = j.optString("motionLike", d.motionLike),
                hapticStyle = j.optString("hapticStyle", d.hapticStyle),
                hapticStrength = j.optDouble("hapticStrength", d.hapticStrength.toDouble()).toFloat(),
                hapticSeekTicks = j.optBoolean("hapticSeekTicks", d.hapticSeekTicks),
                soundStyle = j.optString("soundStyle", d.soundStyle),
                physicsStyle = j.optString("physicsStyle", d.physicsStyle),
                parallaxDepth = j.optDouble("parallaxDepth", d.parallaxDepth.toDouble()).toFloat(),
                rhythmPausePulse = j.optDouble("rhythmPausePulse", d.rhythmPausePulse.toDouble()).toFloat(),
                rhythmBgBreathe = j.optDouble("rhythmBgBreathe", d.rhythmBgBreathe.toDouble()).toFloat(),
                rhythmNavBounce = j.optDouble("rhythmNavBounce", d.rhythmNavBounce.toDouble()).toFloat(),
                livingFontMode = j.optString("livingFontMode", d.livingFontMode),
                coverMaskShape = j.optString("coverMaskShape", d.coverMaskShape),
                playingMaskShape = j.optString("playingMaskShape", d.playingMaskShape),
                avatarMaskShape = j.optString("avatarMaskShape", d.avatarMaskShape),
                trackChangeCover = j.optString("trackChangeCover", d.trackChangeCover),
                trackChangeTitle = j.optString("trackChangeTitle", d.trackChangeTitle),

                screenMarginMode = j.optString("screenMarginMode", d.screenMarginMode),
                patternKind = j.optString("patternKind", d.patternKind),
                patternDensity = j.optDouble("patternDensity", d.patternDensity.toDouble()).toFloat(),
                patternSize = j.optDouble("patternSize", d.patternSize.toDouble()).toFloat(),
                playerBlocksOrder = j.optString("playerBlocksOrder", d.playerBlocksOrder),
                miniBlocksOrder = j.optString("miniBlocksOrder", d.miniBlocksOrder),
                layoutStylePreset = j.optString("layoutStylePreset", d.layoutStylePreset),
                headerStylePreset = j.optString("headerStylePreset", d.headerStylePreset),
                rowSplitStyle = j.optString("rowSplitStyle", d.rowSplitStyle),
                rowMetaDuration = j.optBoolean("rowMetaDuration", d.rowMetaDuration),
                rowMetaPlays = j.optBoolean("rowMetaPlays", d.rowMetaPlays),
                rowMetaYear = j.optBoolean("rowMetaYear", d.rowMetaYear),
                framePreset = j.optString("framePreset", d.framePreset),
                numberFormat = j.optString("numberFormat", d.numberFormat),
                durationFormat = j.optString("durationFormat", d.durationFormat),
                customLabelHome = j.optString("customLabelHome", d.customLabelHome),
                customLabelSearch = j.optString("customLabelSearch", d.customLabelSearch),
                customLabelLibrary = j.optString("customLabelLibrary", d.customLabelLibrary),
                customLabelProfile = j.optString("customLabelProfile", d.customLabelProfile),
                oneHanded = j.optBoolean("oneHanded", d.oneHanded),
                leftHanded = j.optBoolean("leftHanded", d.leftHanded),

                textureScope = j.optString("textureScope", d.textureScope),
                textureKind = j.optString("textureKind", j.optString("texture", d.textureKind)),
                textureImagePath = j.optString("textureImagePath", d.textureImagePath),
                textureVisibility = j.optDouble("textureVisibility", d.textureVisibility.toDouble()).toFloat(),
                textureScale = j.optDouble("textureScale", d.textureScale.toDouble()).toFloat(),
                textureTint = j.optDouble("textureTint", d.textureTint.toDouble()).toFloat(),

                volumeDepth = j.optDouble("volumeDepth", d.volumeDepth.toDouble()).toFloat(),
                edgeStyle = j.optString("edgeStyle", d.edgeStyle),

                pressResponse = j.optString("pressResponse", d.pressResponse),
                pressSplash = j.optString("pressSplash", d.pressSplash),
                pressStrength = j.optDouble("pressStrength", d.pressStrength.toDouble()).toFloat(),

                decorLayersRaw = j.optString("decorLayersRaw", d.decorLayersRaw),

                particlesKind = j.optString("particlesKind", j.optString("particles", d.particlesKind)),
                particlesGustStrength = j.optDouble("particlesGustStrength", d.particlesGustStrength.toDouble()).toFloat(),
                particlesGustFreq = j.optDouble("particlesGustFreq", d.particlesGustFreq.toDouble()).toFloat(),
                particlesDirection = j.optString("particlesDirection", d.particlesDirection),

                toneStrength = j.optDouble("toneStrength", d.toneStrength.toDouble()).toFloat(),
                vignetteStrength = j.optDouble("vignetteStrength", d.vignetteStrength.toDouble()).toFloat(),
                hazeStrength = j.optDouble("hazeStrength", d.hazeStrength.toDouble()).toFloat(),
                fogStrength = j.optDouble("fogStrength", d.fogStrength.toDouble()).toFloat(),
                raysStrength = j.optDouble("raysStrength", d.raysStrength.toDouble()).toFloat(),
                skyEffect = j.optString("skyEffect", d.skyEffect),

                horizonKind = j.optString("horizonKind", j.optString("horizon", d.horizonKind)),
                horizonShimmer = j.optDouble("horizonShimmer", d.horizonShimmer.toDouble()).toFloat(),
                horizonColorArgb = j.optInt("horizonColorArgb", d.horizonColorArgb),
                horizonEdge = j.optString("horizonEdge", d.horizonEdge),

                screenTransition = j.optString("screenTransition", d.screenTransition),
                screenTransitionSpeed = j.optDouble("screenTransitionSpeed", d.screenTransitionSpeed.toDouble()).toFloat(),

                playlistHeaderFrame = j.optString("playlistHeaderFrame", d.playlistHeaderFrame),
                playlistHeaderFrameWidth = j.optInt("playlistHeaderFrameWidth", d.playlistHeaderFrameWidth),
                playlistHeaderBg = j.optString("playlistHeaderBg", d.playlistHeaderBg),
                playlistHeaderDecor = j.optString("playlistHeaderDecor", d.playlistHeaderDecor),

                scopeHome = j.optBoolean("scopeHome", d.scopeHome),
                scopeLibrary = j.optBoolean("scopeLibrary", d.scopeLibrary),
                scopeSearch = j.optBoolean("scopeSearch", d.scopeSearch),
                scopeProfile = j.optBoolean("scopeProfile", d.scopeProfile),
                scopePlaylist = j.optBoolean("scopePlaylist", d.scopePlaylist),
                scopePlayer = j.optBoolean("scopePlayer", d.scopePlayer),
            )
        }.getOrElse { GeneAppearance() }
    }

    fun modifiedCategories(a: GeneAppearance): Set<AppearanceCategory> {
        val d = GeneAppearance()
        val set = LinkedHashSet<AppearanceCategory>()
        if (a.themeMode != d.themeMode || a.bgColorArgb != d.bgColorArgb || a.textColorArgb != d.textColorArgb || a.accentColorArgb != d.accentColorArgb) {
            set += AppearanceCategory.QUICK
            set += AppearanceCategory.COLOR
        }
        if (a.headingFont != d.headingFont || a.bodyFont != d.bodyFont) {
            set += AppearanceCategory.QUICK
        }
        if (a.colorVersions != d.colorVersions || a.surfaceColorArgb != d.surfaceColorArgb || a.sheetColorArgb != d.sheetColorArgb ||
            a.recessColorArgb != d.recessColorArgb || a.canvasColorArgb != d.canvasColorArgb ||
            a.secondaryTextColorArgb != d.secondaryTextColorArgb || a.tertiaryTextColorArgb != d.tertiaryTextColorArgb ||
            a.accentSoftColorArgb != d.accentSoftColorArgb || a.buttonColorArgb != d.buttonColorArgb ||
            a.onButtonColorArgb != d.onButtonColorArgb || a.buttonOutlineColorArgb != d.buttonOutlineColorArgb ||
            a.secondaryButtonColorArgb != d.secondaryButtonColorArgb || a.playerColorArgb != d.playerColorArgb ||
            a.glassColorArgb != d.glassColorArgb || a.glassStrokeColorArgb != d.glassStrokeColorArgb ||
            a.glassRimColorArgb != d.glassRimColorArgb || a.borderColorArgb != d.borderColorArgb ||
            a.shadowColorArgb != d.shadowColorArgb || a.sheetScrimColorArgb != d.sheetScrimColorArgb ||
            a.mediaScrimColorArgb != d.mediaScrimColorArgb || a.darkOverlayColorArgb != d.darkOverlayColorArgb ||
            a.skeletonColorArgb != d.skeletonColorArgb || a.shimmerColorArgb != d.shimmerColorArgb ||
            a.coverTextColorArgb != d.coverTextColorArgb || a.coverCaptionColorArgb != d.coverCaptionColorArgb ||
            a.coverRasterColorArgb != d.coverRasterColorArgb || a.coverQuietRasterColorArgb != d.coverQuietRasterColorArgb ||
            a.lockedColorTokens.isNotBlank() || a.chameleonCover != d.chameleonCover
        ) set += AppearanceCategory.COLOR
        if (a.headingFont != d.headingFont || a.headingWeightDelta != d.headingWeightDelta || a.headingTracking != d.headingTracking || a.headingCase != d.headingCase ||
            a.bodyFont != d.bodyFont || a.bodyWeightDelta != d.bodyWeightDelta || a.bodyTracking != d.bodyTracking || a.bodyCase != d.bodyCase ||
            a.numbersFont != d.numbersFont || a.numbersWeightDelta != d.numbersWeightDelta || a.numbersTracking != d.numbersTracking || a.numbersCase != d.numbersCase ||
            a.lyricsFont != d.lyricsFont || a.lyricsSizeSp != d.lyricsSizeSp || a.lyricsWeightDelta != d.lyricsWeightDelta ||
            a.lyricsTracking != d.lyricsTracking || a.lyricsCase != d.lyricsCase
        ) set += AppearanceCategory.FONT
        if (kotlin.math.abs(a.textScale - d.textScale) > 0.001f ||
            kotlin.math.abs(a.density - d.density) > 0.001f ||
            kotlin.math.abs(a.rowHeightScale - d.rowHeightScale) > 0.001f ||
            kotlin.math.abs(a.coverListScale - d.coverListScale) > 0.001f ||
            kotlin.math.abs(a.iconStrokeWidthDp - d.iconStrokeWidthDp) > 0.001f
        ) set += AppearanceCategory.SIZES
        if (a.homeSectionsOrder != d.homeSectionsOrder || a.homeSectionsHidden != d.homeSectionsHidden ||
            a.homeHeroStyle != d.homeHeroStyle || a.homeHeroInside != d.homeHeroInside || a.homeShowGreeting != d.homeShowGreeting
        ) set += AppearanceCategory.HOME
        if (a.libTabsOrder != d.libTabsOrder || a.libTabsHidden != d.libTabsHidden || a.libDefaultTab != d.libDefaultTab ||
            a.libViewMode != d.libViewMode || a.libCardSize != d.libCardSize || a.libSort != d.libSort ||
            a.libSortPlaylists != d.libSortPlaylists || a.libSortAlbums != d.libSortAlbums ||
            a.libSortArtists != d.libSortArtists || a.libSortDownloads != d.libSortDownloads || a.libSortLocal != d.libSortLocal ||
            a.libHeaderStyle != d.libHeaderStyle || a.libHeaderShowStats != d.libHeaderShowStats ||
            a.libHeaderShowSearch != d.libHeaderShowSearch || a.libHeaderShowPlay != d.libHeaderShowPlay ||
            a.libHeaderShowShuffle != d.libHeaderShowShuffle || a.libHeaderShowDownloadAll != d.libHeaderShowDownloadAll ||
            a.rowShowCover != d.rowShowCover || a.rowShowIndex != d.rowShowIndex ||
            a.rowShowDuration != d.rowShowDuration || a.rowShowSource != d.rowShowSource
        ) set += AppearanceCategory.LIBRARY
        if (a.miniShape != d.miniShape || a.miniBg != d.miniBg || a.miniProgress != d.miniProgress ||
            a.miniCoverStyle != d.miniCoverStyle || a.miniButtonsOrder != d.miniButtonsOrder || a.miniButtonsHidden != d.miniButtonsHidden
        ) set += AppearanceCategory.MINI_PLAYER
        if (a.playerCoverScale != d.playerCoverScale || a.playerCoverFrame != d.playerCoverFrame ||
            a.playerCoverDecor != d.playerCoverDecor || a.playerCoverRadiusDp != d.playerCoverRadiusDp ||
            a.playerBackdrop != d.playerBackdrop || a.playerLayout != d.playerLayout ||
            a.playerProgressStyle != d.playerProgressStyle || a.playerTitleFont != d.playerTitleFont
        ) set += AppearanceCategory.PLAYER
        if (a.lyricsAlign != d.lyricsAlign || a.lyricsHighlight != d.lyricsHighlight || a.lyricsBg != d.lyricsBg) set += AppearanceCategory.LYRICS
        if (a.navTabsOrder != d.navTabsOrder || a.navLabels != d.navLabels || a.navCapsule != d.navCapsule ||
            a.navIndicator != d.navIndicator || a.navBg != d.navBg
        ) set += AppearanceCategory.NAV
        if (a.widgetStyle != d.widgetStyle || a.appIconStyle != d.appIconStyle || a.widgetBgStyle != d.widgetBgStyle) set += AppearanceCategory.DESKTOP
        if (a.surfaceMaterial != d.surfaceMaterial || a.lightStrength != d.lightStrength || a.lightTint != d.lightTint) set += AppearanceCategory.MATERIAL
        if (a.iconPack != d.iconPack || a.livingIcons != d.livingIcons || a.homeTabIcon != 0 || a.searchTabIcon != 0 || a.libraryTabIcon != 0 || a.profileTabIcon != 0) set += AppearanceCategory.ICONS
        if (a.buttonStyle != d.buttonStyle || a.switchStyle != d.switchStyle || a.chipStyle != d.chipStyle ||
            a.sliderThumb != d.sliderThumb || a.fieldStyle != d.fieldStyle || a.sheetPosition != d.sheetPosition ||
            a.loaderStyle != d.loaderStyle
        ) set += AppearanceCategory.COMPONENTS
        if (a.motionTransition != d.motionTransition || a.motionLike != d.motionLike || a.hapticStyle != d.hapticStyle ||
            a.soundStyle != d.soundStyle || a.parallaxDepth != d.parallaxDepth || a.coverMaskShape != d.coverMaskShape ||
            a.trackChangeCover != d.trackChangeCover
        ) set += AppearanceCategory.MOTION
        if (a.patternKind != d.patternKind || a.playerBlocksOrder != d.playerBlocksOrder || a.rowSplitStyle != d.rowSplitStyle ||
            a.framePreset != d.framePreset || a.numberFormat != d.numberFormat || a.durationFormat != d.durationFormat ||
            a.oneHanded != d.oneHanded || a.leftHanded != d.leftHanded || a.customLabelHome.isNotEmpty()
        ) set += AppearanceCategory.LAYOUT
        if (a.textureKind != d.textureKind) set += AppearanceCategory.TEXTURES
        if (a.volumeDepth != d.volumeDepth || a.edgeStyle != d.edgeStyle) set += AppearanceCategory.VOLUME
        if (a.pressResponse != d.pressResponse || a.pressSplash != d.pressSplash) set += AppearanceCategory.PRESS
        if (a.decorLayersRaw.isNotBlank()) set += AppearanceCategory.DECOR
        if (a.particlesKind != d.particlesKind) set += AppearanceCategory.PARTICLES
        if (a.toneStrength > 0f || a.vignetteStrength > 0f || a.hazeStrength > 0f || a.fogStrength > 0f || a.raysStrength > 0f || a.skyEffect != d.skyEffect) set += AppearanceCategory.AIR
        if (a.horizonKind != d.horizonKind) set += AppearanceCategory.HORIZON
        if (a.screenTransition != d.screenTransition || a.screenTransitionSpeed != d.screenTransitionSpeed) set += AppearanceCategory.TRANSITIONS
        if (a.playlistHeaderFrame != d.playlistHeaderFrame || a.playlistHeaderBg != d.playlistHeaderBg || a.playlistHeaderDecor != d.playlistHeaderDecor) set += AppearanceCategory.HEADERS
        if (a.scopeHome != d.scopeHome || a.scopeLibrary != d.scopeLibrary || a.scopeSearch != d.scopeSearch ||
            a.scopeProfile != d.scopeProfile || a.scopePlaylist != d.scopePlaylist || a.scopePlayer != d.scopePlayer
        ) set += AppearanceCategory.SCOPE
        return set
    }

    suspend fun save(context: Context, appearance: GeneAppearance) {
        context.dataStore.edit { prefs ->
            prefs[GeneAppearanceJsonKey] = encode(appearance)
        }
    }

    fun decodeSavedThemes(raw: String?): List<SavedAppearanceTheme> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").ifBlank { continue }
                    val name = o.optString("name").ifBlank { "Моя тема" }
                    val sub = o.optString("subtitle", "")
                    val appRaw = o.optString("appearance", "")
                    add(SavedAppearanceTheme(id = id, name = name, subtitle = sub, appearance = decode(appRaw), isBuiltIn = false))
                }
            }
        }.getOrElse { emptyList() }
    }

    fun encodeSavedThemes(list: List<SavedAppearanceTheme>): String = JSONArray().apply {
        list.filter { !it.isBuiltIn }.forEach { t ->
            put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("subtitle", t.subtitle)
                put("appearance", encode(t.appearance))
            })
        }
    }.toString()

    suspend fun saveUserTheme(context: Context, name: String, appearance: GeneAppearance, existing: List<SavedAppearanceTheme>) {
        val next = existing.filter { !it.isBuiltIn } + SavedAppearanceTheme(
            id = "user_${System.currentTimeMillis()}",
            name = name.trim().ifBlank { "Моя тема ${existing.size + 1}" },
            subtitle = "Сохранена вручную",
            appearance = appearance,
            isBuiltIn = false,
        )
        context.dataStore.edit { it[SavedThemesJsonKey] = encodeSavedThemes(next) }
    }

    suspend fun deleteUserTheme(context: Context, id: String, existing: List<SavedAppearanceTheme>) {
        val next = existing.filter { !it.isBuiltIn && it.id != id }
        context.dataStore.edit { it[SavedThemesJsonKey] = encodeSavedThemes(next) }
    }

    fun copyPickedImage(context: Context, uri: Uri, tag: String): String? = runCatching {
        val dir = File(context.filesDir, "gene_appearance_images").apply { mkdirs() }
        val out = File(dir, "${tag}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { inp ->
            out.outputStream().use { inp.copyTo(it) }
        } ?: return null
        out.absolutePath
    }.getOrNull()

    fun resolvedBg(a: GeneAppearance, dark: Boolean): Color =
        if (a.bgColorArgb != 0) Color(a.bgColorArgb) else if (dark) Color(0xFF0A0A0D) else Color(0xFFF6F6FA)

    fun resolvedSurface(a: GeneAppearance, dark: Boolean): Color =
        if (a.surfaceColorArgb != 0) Color(a.surfaceColorArgb) else if (dark) Color(0xFF17171C) else Color(0xFFEAEAF0)

    fun resolvedSheet(a: GeneAppearance, dark: Boolean): Color =
        if (a.sheetColorArgb != 0) Color(a.sheetColorArgb) else if (dark) Color(0xFF1C1C22) else Color(0xFFFFFFFF)

    fun resolvedRecess(a: GeneAppearance, dark: Boolean): Color =
        if (a.recessColorArgb != 0) Color(a.recessColorArgb) else if (dark) Color(0xFF111116) else Color(0xFFE2E2EA)

    fun resolvedText(a: GeneAppearance, dark: Boolean): Color =
        if (a.textColorArgb != 0) Color(a.textColorArgb) else if (dark) Color.White else Color(0xFF121216)

    fun resolvedSecondaryText(a: GeneAppearance, dark: Boolean): Color =
        if (a.secondaryTextColorArgb != 0) Color(a.secondaryTextColorArgb) else resolvedText(a, dark).copy(alpha = 0.62f)

    fun resolvedAccent(a: GeneAppearance, dark: Boolean, artworkSeed: Color? = null): Color = when {
        a.accentColorArgb != 0 -> Color(a.accentColorArgb)
        a.chameleonCover && artworkSeed != null -> artworkSeed
        dark -> Color(0xFF4C8DFF)
        else -> Color(0xFF1E64F0)
    }

    fun resolvedBorder(a: GeneAppearance, dark: Boolean): Color =
        if (a.borderColorArgb != 0) Color(a.borderColorArgb)
        else if (dark) Color.White.copy(alpha = (0.08f + a.edgeHighlight * 0.35f).coerceIn(0f, 0.7f))
        else Color.Black.copy(alpha = (0.08f + a.edgeHighlight * 0.25f).coerceIn(0f, 0.5f))

    fun contrastRatio(c1: Color, c2: Color): Float {
        fun lum(c: Color): Double {
            fun ch(v: Float): Double = if (v <= 0.03928f) v / 12.92 else Math.pow(((v + 0.055) / 1.055), 2.4)
            return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
        }
        val l1 = lum(c1)
        val l2 = lum(c2)
        val hi = maxOf(l1, l2)
        val lo = minOf(l1, l2)
        return ((hi + 0.05) / (lo + 0.05)).toFloat()
    }
}

@Composable
fun rememberSavedAppearance(): GeneAppearance {
    val context = LocalContext.current
    val flow = remember(context) {
        context.dataStore.data.map { prefs -> AppearanceStore.decode(prefs[GeneAppearanceJsonKey]) }
    }
    val state by flow.collectAsState(initial = GeneAppearance())
    return state
}

@Composable
fun rememberSavedUserThemes(): List<SavedAppearanceTheme> {
    val context = LocalContext.current
    val flow = remember(context) {
        context.dataStore.data.map { prefs -> AppearanceStore.decodeSavedThemes(prefs[SavedThemesJsonKey]) }
    }
    val state by flow.collectAsState(initial = emptyList())
    return state
}

@Composable
fun ProvideGeneAppearance(
    appearance: GeneAppearance,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGeneAppearance provides appearance, content = content)
}
