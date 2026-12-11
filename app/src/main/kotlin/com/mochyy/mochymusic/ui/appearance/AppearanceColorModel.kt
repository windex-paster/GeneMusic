package com.mochyy.mochymusic.ui.appearance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ColorSubCategory(val id: String, val label: String) {
    SURFACES("surfaces", "Поверхности"),
    TEXT("text", "Текст"),
    ACCENT("accent", "Акцент"),
    BUTTONS("buttons", "Кнопки"),
    PLAYER("player", "Плеер"),
    GLASS("glass", "Стекло"),
    DIMMING("dimming", "Затемнения"),
    LOADING("loading", "Загрузка"),
    OVER_COVERS("over_covers", "Поверх обложек"),
}

enum class ColorToken(
    val id: String,
    val label: String,
    val subCategory: ColorSubCategory,
    val darkDefault: Int,
    val lightDefault: Int,
) {
    // 1. Поверхности
    PAGE("page", "Страница", ColorSubCategory.SURFACES, 0xFF121212.toInt(), 0xFFFFFFFF.toInt()),
    TILE("tile", "Плитка", ColorSubCategory.SURFACES, 0xFF222222.toInt(), 0xFFF2F2F5.toInt()),
    SHEET("sheet", "Шторка", ColorSubCategory.SURFACES, 0xFF121212.toInt(), 0xFFFFFFFF.toInt()),
    RECESS("recess", "Углубление", ColorSubCategory.SURFACES, 0xFF2A2A2A.toInt(), 0xFFE5E5EA.toInt()),
    CANVAS("canvas", "Холст", ColorSubCategory.SURFACES, 0xFF121212.toInt(), 0xFFF8F8FA.toInt()),

    // 2. Текст
    TEXT_PRIMARY("text_primary", "Основной", ColorSubCategory.TEXT, 0xFFFFFFFF.toInt(), 0xFF111113.toInt()),
    TEXT_SECONDARY("text_secondary", "Второй", ColorSubCategory.TEXT, 0xFFB3B3B3.toInt(), 0xFF6E6E73.toInt()),
    TEXT_TERTIARY("text_tertiary", "Третий", ColorSubCategory.TEXT, 0xFF808080.toInt(), 0xFF8E8E93.toInt()),
    TEXT_LINES("text_lines", "Линии", ColorSubCategory.TEXT, 0xFF333333.toInt(), 0xFFDCDCE0.toInt()),

    // 3. Акцент
    ACCENT("accent", "Акцент", ColorSubCategory.ACCENT, 0xFFFFFFFF.toInt(), 0xFF121212.toInt()),
    ACCENT_SOFT("accent_soft", "Мягкий", ColorSubCategory.ACCENT, 0xFF2C2C30.toInt(), 0xFFE8E8ED.toInt()),

    // 4. Кнопки
    BUTTON_BG("button_bg", "Кнопка", ColorSubCategory.BUTTONS, 0xFFFFFFFF.toInt(), 0xFF121212.toInt()),
    ON_BUTTON("on_button", "На кнопке", ColorSubCategory.BUTTONS, 0xFF121212.toInt(), 0xFFFFFFFF.toInt()),
    BUTTON_OUTLINE("button_outline", "Контур", ColorSubCategory.BUTTONS, 0xFF333333.toInt(), 0xFFD1D1D6.toInt()),
    BUTTON_SECONDARY("button_secondary", "Вторая", ColorSubCategory.BUTTONS, 0xFF2A2A2A.toInt(), 0xFFE5E5EA.toInt()),

    // 5. Плеер
    PLAYER_BACKDROP("player_backdrop", "Подложка", ColorSubCategory.PLAYER, 0xFF121212.toInt(), 0xFF121212.toInt()),

    // 6. Стекло
    GLASS_FILL("glass_fill", "Стекло", ColorSubCategory.GLASS, 0xFF262629.toInt(), 0xFFEEEEF2.toInt()),
    GLASS_STROKE("glass_stroke", "Обводка", ColorSubCategory.GLASS, 0xFF3D3D42.toInt(), 0xFFD4D4DA.toInt()),
    GLASS_RIM("glass_rim", "Кромка", ColorSubCategory.GLASS, 0xFF5A5A60.toInt(), 0xFFFFFFFF.toInt()),

    // 7. Затемнения
    DIM_SHADOW("dim_shadow", "Тень", ColorSubCategory.DIMMING, 0xFF0A0A0C.toInt(), 0xFF000000.toInt()),
    DIM_SHEET("dim_sheet", "Под шторкой", ColorSubCategory.DIMMING, 0xFF000000.toInt(), 0xFF000000.toInt()),
    DIM_MEDIA("dim_media", "Над медиа", ColorSubCategory.DIMMING, 0xFF141416.toInt(), 0xFF1C1C1E.toInt()),
    DIM_DARK("dim_dark", "Тёмное", ColorSubCategory.DIMMING, 0xFF08080A.toInt(), 0xFF141416.toInt()),

    // 8. Загрузка
    LOAD_PLACEHOLDER("load_placeholder", "Заглушка", ColorSubCategory.LOADING, 0xFF222226.toInt(), 0xFFE5E5EA.toInt()),
    LOAD_SHIMMER("load_shimmer", "Блик", ColorSubCategory.LOADING, 0xFF38383E.toInt(), 0xFFF2F2F7.toInt()),

    // 9. Поверх обложек
    COVER_TEXT("cover_text", "Текст", ColorSubCategory.OVER_COVERS, 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt()),
    COVER_CAPTION("cover_caption", "Подпись", ColorSubCategory.OVER_COVERS, 0xFFCCCCCC.toInt(), 0xFFE0E0E0.toInt()),
    COVER_RASTER("cover_raster", "Растр", ColorSubCategory.OVER_COVERS, 0xFF1A1A1D.toInt(), 0xFF242428.toInt()),
    COVER_QUIET_RASTER("cover_quiet_raster", "Тихий растр", ColorSubCategory.OVER_COVERS, 0xFF0F0F12.toInt(), 0xFF16161A.toInt()),
    ;

    fun defaultArgb(dark: Boolean): Int = if (dark) darkDefault else lightDefault

    fun readRaw(a: GeneAppearance): Int = when (this) {
        PAGE -> a.bgColorArgb
        TILE -> a.surfaceColorArgb
        SHEET -> a.sheetColorArgb
        RECESS -> a.recessColorArgb
        CANVAS -> a.canvasColorArgb
        TEXT_PRIMARY -> a.textColorArgb
        TEXT_SECONDARY -> a.secondaryTextColorArgb
        TEXT_TERTIARY -> a.tertiaryTextColorArgb
        TEXT_LINES -> a.borderColorArgb
        ACCENT -> a.accentColorArgb
        ACCENT_SOFT -> a.accentSoftColorArgb
        BUTTON_BG -> a.buttonColorArgb
        ON_BUTTON -> a.onButtonColorArgb
        BUTTON_OUTLINE -> a.buttonOutlineColorArgb
        BUTTON_SECONDARY -> a.secondaryButtonColorArgb
        PLAYER_BACKDROP -> a.playerColorArgb
        GLASS_FILL -> a.glassColorArgb
        GLASS_STROKE -> a.glassStrokeColorArgb
        GLASS_RIM -> a.glassRimColorArgb
        DIM_SHADOW -> a.shadowColorArgb
        DIM_SHEET -> a.sheetScrimColorArgb
        DIM_MEDIA -> a.mediaScrimColorArgb
        DIM_DARK -> a.darkOverlayColorArgb
        LOAD_PLACEHOLDER -> a.skeletonColorArgb
        LOAD_SHIMMER -> a.shimmerColorArgb
        COVER_TEXT -> a.coverTextColorArgb
        COVER_CAPTION -> a.coverCaptionColorArgb
        COVER_RASTER -> a.coverRasterColorArgb
        COVER_QUIET_RASTER -> a.coverQuietRasterColorArgb
    }

    fun resolvedArgb(a: GeneAppearance, dark: Boolean): Int =
        readRaw(a).takeIf { it != 0 } ?: defaultArgb(dark)

    fun resolvedColor(a: GeneAppearance, dark: Boolean): Color = Color(resolvedArgb(a, dark))

    fun writeRaw(a: GeneAppearance, argb: Int): GeneAppearance = when (this) {
        PAGE -> a.copy(bgColorArgb = argb)
        TILE -> a.copy(surfaceColorArgb = argb)
        SHEET -> a.copy(sheetColorArgb = argb)
        RECESS -> a.copy(recessColorArgb = argb)
        CANVAS -> a.copy(canvasColorArgb = argb)
        TEXT_PRIMARY -> a.copy(textColorArgb = argb)
        TEXT_SECONDARY -> a.copy(secondaryTextColorArgb = argb)
        TEXT_TERTIARY -> a.copy(tertiaryTextColorArgb = argb)
        TEXT_LINES -> a.copy(borderColorArgb = argb)
        ACCENT -> a.copy(accentColorArgb = argb)
        ACCENT_SOFT -> a.copy(accentSoftColorArgb = argb)
        BUTTON_BG -> a.copy(buttonColorArgb = argb)
        ON_BUTTON -> a.copy(onButtonColorArgb = argb)
        BUTTON_OUTLINE -> a.copy(buttonOutlineColorArgb = argb)
        BUTTON_SECONDARY -> a.copy(secondaryButtonColorArgb = argb)
        PLAYER_BACKDROP -> a.copy(playerColorArgb = argb)
        GLASS_FILL -> a.copy(glassColorArgb = argb)
        GLASS_STROKE -> a.copy(glassStrokeColorArgb = argb)
        GLASS_RIM -> a.copy(glassRimColorArgb = argb)
        DIM_SHADOW -> a.copy(shadowColorArgb = argb)
        DIM_SHEET -> a.copy(sheetScrimColorArgb = argb)
        DIM_MEDIA -> a.copy(mediaScrimColorArgb = argb)
        DIM_DARK -> a.copy(darkOverlayColorArgb = argb)
        LOAD_PLACEHOLDER -> a.copy(skeletonColorArgb = argb)
        LOAD_SHIMMER -> a.copy(shimmerColorArgb = argb)
        COVER_TEXT -> a.copy(coverTextColorArgb = argb)
        COVER_CAPTION -> a.copy(coverCaptionColorArgb = argb)
        COVER_RASTER -> a.copy(coverRasterColorArgb = argb)
        COVER_QUIET_RASTER -> a.copy(coverQuietRasterColorArgb = argb)
    }

    companion object {
        fun forSubCategory(sub: ColorSubCategory): List<ColorToken> =
            entries.filter { it.subCategory == sub }

        fun lockedSet(a: GeneAppearance): Set<String> =
            a.lockedColorTokens.split(',').mapNotNull { it.trim().ifEmpty { null } }.toSet()

        fun withLockedSet(a: GeneAppearance, locked: Set<String>): GeneAppearance =
            a.copy(lockedColorTokens = locked.sorted().joinToString(","))

        fun hasModifiedInSubCategory(a: GeneAppearance, sub: ColorSubCategory): Boolean =
            forSubCategory(sub).any { it.readRaw(a) != 0 }
    }
}

// =========================================================================
// HSL COLOR UTILITIES
// =========================================================================

data class HslColor(val h: Float, val s: Float, val l: Float)

fun rgbToHsl(color: Color): HslColor {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = max(r, max(g, b))
    val min = min(r, min(g, b))
    val d = max - min
    val l = (max + min) / 2f
    if (d < 1e-4f) return HslColor(0f, 0f, l)
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    var h = when (max) {
        r -> (g - b) / d + (if (g < b) 6f else 0f)
        g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    }
    h *= 60f
    return HslColor((h % 360f + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

fun hslToColor(h: Float, s: Float, l: Float): Color {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val light = l.coerceIn(0f, 1f)
    val c = (1f - abs(2f * light - 1f)) * sat
    val x = c * (1f - abs((hue / 60f) % 2f - 1f))
    val m = light - c / 2f
    val (r1, g1, b1) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}

fun blendArgb(baseArgb: Int, overlayArgb: Int, ratio: Float): Int {
    val t = ratio.coerceIn(0f, 1f)
    val r1 = (baseArgb ushr 16) and 0xFF
    val g1 = (baseArgb ushr 8) and 0xFF
    val b1 = baseArgb and 0xFF

    val r2 = (overlayArgb ushr 16) and 0xFF
    val g2 = (overlayArgb ushr 8) and 0xFF
    val b2 = overlayArgb and 0xFF

    val r = (r1 + (r2 - r1) * t).roundToInt().coerceIn(0, 255)
    val g = (g1 + (g2 - g1) * t).roundToInt().coerceIn(0, 255)
    val b = (b1 + (b2 - b1) * t).roundToInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

fun shiftLightness(argb: Int, deltaL: Float, maxSat: Float? = null): Int {
    val hsl = rgbToHsl(Color(argb))
    val sat = if (maxSat != null) min(hsl.s, maxSat) else hsl.s
    return hslToColor(hsl.h, sat, (hsl.l + deltaL).coerceIn(0.03f, 0.97f)).toArgb()
}

fun formatHex(argb: Int): String = "#%06X".format(argb and 0xFFFFFF)

// =========================================================================
// SMART HARMONIC INHERITANCE + LOCKING
// =========================================================================

fun applyColorWithInheritance(
    current: GeneAppearance,
    token: ColorToken,
    argb: Int,
    dark: Boolean,
): GeneAppearance {
    val locked = ColorToken.lockedSet(current).toMutableSet()
    locked += token.id
    var next = ColorToken.withLockedSet(token.writeRaw(current, argb), locked)
    next = recomputeUnlockedDependents(next, locked, trigger = token, dark = dark)
    return next
}

fun unlockColorToken(
    current: GeneAppearance,
    token: ColorToken,
    dark: Boolean,
): GeneAppearance {
    val locked = ColorToken.lockedSet(current).toMutableSet()
    locked -= token.id
    var next = ColorToken.withLockedSet(token.writeRaw(current, 0), locked)

    // Recompute any inherited value from currently customized parents
    val pageCustomized = ColorToken.PAGE.readRaw(next) != 0
    val accentCustomized = ColorToken.ACCENT.readRaw(next) != 0
    val textCustomized = ColorToken.TEXT_PRIMARY.readRaw(next) != 0
    val buttonCustomized = ColorToken.BUTTON_BG.readRaw(next) != 0
    val tileCustomized = ColorToken.TILE.readRaw(next) != 0

    if (pageCustomized) {
        next = recomputeFromPage(next, locked, singleTarget = token, dark = dark)
    }
    if (tileCustomized && (token == ColorToken.RECESS || token == ColorToken.LOAD_PLACEHOLDER || token == ColorToken.LOAD_SHIMMER)) {
        next = recomputeFromTile(next, locked, singleTarget = token, dark = dark)
    }
    if (accentCustomized && token == ColorToken.ACCENT_SOFT) {
        next = recomputeFromAccent(next, locked, dark = dark)
    }
    if (textCustomized && (token == ColorToken.TEXT_SECONDARY || token == ColorToken.TEXT_TERTIARY || token == ColorToken.TEXT_LINES)) {
        next = recomputeFromText(next, locked, singleTarget = token, dark = dark)
    }
    if (buttonCustomized && (token == ColorToken.ON_BUTTON || token == ColorToken.BUTTON_OUTLINE)) {
        next = recomputeFromButton(next, locked, singleTarget = token, dark = dark)
    }
    if (token == ColorToken.PAGE && !pageCustomized) {
        // When Page itself is reset to default, cascade clean recompute to all unlocked tokens
        next = resetUnlockedTokensFromDefaults(next, locked, dark)
    }
    return next
}

private fun recomputeUnlockedDependents(
    a: GeneAppearance,
    locked: Set<String>,
    trigger: ColorToken,
    dark: Boolean,
): GeneAppearance {
    return when (trigger) {
        ColorToken.PAGE -> recomputeFromPage(a, locked, singleTarget = null, dark = dark)
        ColorToken.TILE -> recomputeFromTile(a, locked, singleTarget = null, dark = dark)
        ColorToken.ACCENT -> recomputeFromAccent(a, locked, dark = dark)
        ColorToken.TEXT_PRIMARY -> recomputeFromText(a, locked, singleTarget = null, dark = dark)
        ColorToken.BUTTON_BG -> recomputeFromButton(a, locked, singleTarget = null, dark = dark)
        else -> a
    }
}

private fun recomputeFromPage(
    a: GeneAppearance,
    locked: Set<String>,
    singleTarget: ColorToken?,
    dark: Boolean,
): GeneAppearance {
    var next = a
    val pageArgb = ColorToken.PAGE.resolvedArgb(next, dark)
    val isPageLight = Color(pageArgb).luminance() > 0.45f
    val dir = if (isPageLight) -1f else 1f

    fun setIfUnlocked(target: ColorToken, value: Int) {
        if (singleTarget != null && singleTarget != target) return
        if (target.id !in locked) next = target.writeRaw(next, value)
    }

    val tileArgb = shiftLightness(pageArgb, dir * 0.065f)
    setIfUnlocked(ColorToken.TILE, tileArgb)
    setIfUnlocked(ColorToken.SHEET, shiftLightness(pageArgb, if (isPageLight) 0.01f else 0.02f))
    setIfUnlocked(ColorToken.RECESS, shiftLightness(pageArgb, dir * 0.105f))
    setIfUnlocked(ColorToken.CANVAS, pageArgb)
    setIfUnlocked(ColorToken.TEXT_LINES, shiftLightness(pageArgb, dir * 0.14f, maxSat = 0.25f))
    setIfUnlocked(ColorToken.BUTTON_OUTLINE, shiftLightness(pageArgb, dir * 0.14f, maxSat = 0.25f))
    setIfUnlocked(ColorToken.BUTTON_SECONDARY, shiftLightness(pageArgb, dir * 0.105f))
    setIfUnlocked(ColorToken.GLASS_FILL, shiftLightness(pageArgb, dir * 0.085f))
    setIfUnlocked(ColorToken.GLASS_STROKE, shiftLightness(pageArgb, dir * 0.17f))
    setIfUnlocked(ColorToken.GLASS_RIM, shiftLightness(pageArgb, dir * 0.28f))
    setIfUnlocked(ColorToken.LOAD_PLACEHOLDER, shiftLightness(pageArgb, dir * 0.07f))
    setIfUnlocked(ColorToken.LOAD_SHIMMER, shiftLightness(pageArgb, dir * 0.15f))
    setIfUnlocked(ColorToken.PLAYER_BACKDROP, pageArgb)

    val textBase = if (isPageLight) 0xFF121216.toInt() else 0xFFFFFFFF.toInt()
    if (ColorToken.TEXT_PRIMARY.id !in locked) {
        setIfUnlocked(ColorToken.TEXT_PRIMARY, textBase)
        setIfUnlocked(ColorToken.TEXT_SECONDARY, blendArgb(textBase, pageArgb, 0.35f))
        setIfUnlocked(ColorToken.TEXT_TERTIARY, blendArgb(textBase, pageArgb, 0.56f))
    } else {
        val currentText = ColorToken.TEXT_PRIMARY.resolvedArgb(next, dark)
        setIfUnlocked(ColorToken.TEXT_SECONDARY, blendArgb(currentText, pageArgb, 0.35f))
        setIfUnlocked(ColorToken.TEXT_TERTIARY, blendArgb(currentText, pageArgb, 0.56f))
    }

    val accentArgb = ColorToken.ACCENT.resolvedArgb(next, dark)
    setIfUnlocked(ColorToken.ACCENT_SOFT, blendArgb(pageArgb, accentArgb, 0.22f))
    return next
}

private fun recomputeFromTile(
    a: GeneAppearance,
    locked: Set<String>,
    singleTarget: ColorToken?,
    dark: Boolean,
): GeneAppearance {
    var next = a
    val tileArgb = ColorToken.TILE.resolvedArgb(next, dark)
    val dir = if (Color(tileArgb).luminance() > 0.45f) -1f else 1f
    fun setIfUnlocked(target: ColorToken, value: Int) {
        if (singleTarget != null && singleTarget != target) return
        if (target.id !in locked) next = target.writeRaw(next, value)
    }
    setIfUnlocked(ColorToken.RECESS, shiftLightness(tileArgb, dir * 0.045f))
    setIfUnlocked(ColorToken.LOAD_PLACEHOLDER, shiftLightness(tileArgb, dir * 0.015f))
    setIfUnlocked(ColorToken.LOAD_SHIMMER, shiftLightness(tileArgb, dir * 0.095f))
    return next
}

private fun recomputeFromAccent(
    a: GeneAppearance,
    locked: Set<String>,
    dark: Boolean,
): GeneAppearance {
    if (ColorToken.ACCENT_SOFT.id in locked) return a
    val pageArgb = ColorToken.PAGE.resolvedArgb(a, dark)
    val accentArgb = ColorToken.ACCENT.resolvedArgb(a, dark)
    return ColorToken.ACCENT_SOFT.writeRaw(a, blendArgb(pageArgb, accentArgb, 0.22f))
}

private fun recomputeFromText(
    a: GeneAppearance,
    locked: Set<String>,
    singleTarget: ColorToken?,
    dark: Boolean,
): GeneAppearance {
    var next = a
    val textArgb = ColorToken.TEXT_PRIMARY.resolvedArgb(next, dark)
    val pageArgb = ColorToken.PAGE.resolvedArgb(next, dark)
    fun setIfUnlocked(target: ColorToken, value: Int) {
        if (singleTarget != null && singleTarget != target) return
        if (target.id !in locked) next = target.writeRaw(next, value)
    }
    setIfUnlocked(ColorToken.TEXT_SECONDARY, blendArgb(textArgb, pageArgb, 0.34f))
    setIfUnlocked(ColorToken.TEXT_TERTIARY, blendArgb(textArgb, pageArgb, 0.55f))
    setIfUnlocked(ColorToken.TEXT_LINES, blendArgb(textArgb, pageArgb, 0.85f))
    return next
}

private fun recomputeFromButton(
    a: GeneAppearance,
    locked: Set<String>,
    singleTarget: ColorToken?,
    dark: Boolean,
): GeneAppearance {
    var next = a
    val btnArgb = ColorToken.BUTTON_BG.resolvedArgb(next, dark)
    val pageArgb = ColorToken.PAGE.resolvedArgb(next, dark)
    val onBtn = if (Color(btnArgb).luminance() > 0.5f) 0xFF121212.toInt() else 0xFFFFFFFF.toInt()
    if ((singleTarget == null || singleTarget == ColorToken.ON_BUTTON) && ColorToken.ON_BUTTON.id !in locked) {
        next = ColorToken.ON_BUTTON.writeRaw(next, onBtn)
    }
    if ((singleTarget == null || singleTarget == ColorToken.BUTTON_OUTLINE) && ColorToken.BUTTON_OUTLINE.id !in locked) {
        next = ColorToken.BUTTON_OUTLINE.writeRaw(next, blendArgb(btnArgb, pageArgb, 0.72f))
    }
    return next
}

private fun resetUnlockedTokensFromDefaults(
    a: GeneAppearance,
    locked: Set<String>,
    dark: Boolean,
): GeneAppearance {
    var next = a
    for (t in ColorToken.entries) {
        if (t.id !in locked) next = t.writeRaw(next, 0)
    }
    if (ColorToken.ACCENT.id in locked) next = recomputeFromAccent(next, locked, dark)
    if (ColorToken.TEXT_PRIMARY.id in locked) next = recomputeFromText(next, locked, null, dark)
    if (ColorToken.BUTTON_BG.id in locked) next = recomputeFromButton(next, locked, null, dark)
    return next
}

// =========================================================================
// EYEDROPPER INSPECTOR BOUNDS REGISTRY
// =========================================================================

object ColorInspectorRegistry {
    private data class Entry(val token: ColorToken, val rect: Rect)
    private val entries = ConcurrentHashMap<Any, Entry>()

    fun register(key: Any, token: ColorToken, rect: Rect) {
        if (rect.width > 1f && rect.height > 1f) {
            entries[key] = Entry(token, rect)
        }
    }

    fun unregister(key: Any) {
        entries.remove(key)
    }

    fun clear() {
        entries.clear()
    }

    fun hitTest(rootOffset: Offset): ColorToken? {
        var best: Entry? = null
        var bestArea = Float.MAX_VALUE
        for (entry in entries.values) {
            if (entry.rect.contains(rootOffset)) {
                val area = entry.rect.width * entry.rect.height
                if (area <= bestArea) {
                    bestArea = area
                    best = entry
                }
            }
        }
        return best?.token
    }
}

@Composable
fun Modifier.colorInspectTarget(token: ColorToken): Modifier {
    if (!AppearanceEditorController.isOpen) return this
    val key = remember(token) { Any() }
    DisposableEffect(key) {
        onDispose { ColorInspectorRegistry.unregister(key) }
    }
    return this.onGloballyPositioned { coords ->
        if (AppearanceEditorController.isOpen && coords.isAttached) {
            ColorInspectorRegistry.register(key, token, coords.boundsInRoot())
        }
    }
}

fun fallbackInspectToken(screen: PreviewScreen, nx: Float, ny: Float): ColorToken {
    return when (screen) {
        PreviewScreen.PLAYER -> when {
            ny < 0.14f -> ColorToken.TEXT_PRIMARY
            ny in 0.14f..0.52f -> ColorToken.COVER_RASTER
            ny in 0.52f..0.60f -> if (nx > 0.65f) ColorToken.TILE else ColorToken.COVER_TEXT
            ny in 0.60f..0.71f -> if (nx > 0.65f) ColorToken.COVER_CAPTION else ColorToken.ACCENT
            ny in 0.71f..0.84f -> if (nx in 0.36f..0.64f) ColorToken.BUTTON_BG else ColorToken.TEXT_PRIMARY
            ny > 0.84f -> ColorToken.GLASS_FILL
            else -> ColorToken.PLAYER_BACKDROP
        }
        PreviewScreen.LYRICS -> when {
            ny < 0.15f -> ColorToken.TEXT_PRIMARY
            ny in 0.25f..0.60f -> ColorToken.COVER_TEXT
            ny > 0.80f -> ColorToken.GLASS_FILL
            else -> ColorToken.PLAYER_BACKDROP
        }
        PreviewScreen.SHOWCASE -> when {
            ny < 0.18f -> ColorToken.TEXT_PRIMARY
            ny in 0.18f..0.34f -> ColorToken.TILE
            ny in 0.34f..0.48f -> if (nx < 0.5f) ColorToken.ACCENT else ColorToken.BUTTON_SECONDARY
            ny in 0.48f..0.66f -> ColorToken.GLASS_FILL
            ny in 0.66f..0.82f -> ColorToken.LOAD_PLACEHOLDER
            else -> ColorToken.PAGE
        }
        else -> when {
            ny > 0.85f -> ColorToken.GLASS_FILL
            ny > 0.75f -> ColorToken.SHEET
            ny < 0.16f -> ColorToken.TEXT_PRIMARY
            else -> ColorToken.PAGE
        }
    }
}

// 19 curated spectrum hues shared between Color and Quick pickers
internal val SpectrumHues = floatArrayOf(
    0f, 15f, 28f, 44f, 60f, 82f, 112f, 140f, 165f, 184f,
    202f, 220f, 242f, 266f, 286f, 306f, 326f, 342f, 354f,
)

/** Perceptual APCA-style contrast magnitude (Lc 0..108) between foreground/text and background. */
fun apcaLc(foreground: Color, background: Color): Int {
    fun srgbY(c: Color): Double {
        fun lin(v: Float): Double = Math.pow(v.toDouble().coerceIn(0.0, 1.0), 2.4)
        val y = 0.2126729 * lin(c.red) + 0.7151522 * lin(c.green) + 0.0721750 * lin(c.blue)
        return if (y < 0.022) y + Math.pow(0.022 - y, 1.414) else y
    }
    val yTxt = srgbY(foreground)
    val yBg = srgbY(background)
    if (abs(yBg - yTxt) < 0.0005) return 0
    val raw = if (yBg > yTxt) {
        (Math.pow(yBg, 0.56) - Math.pow(yTxt, 0.57)) * 1.14
    } else {
        (Math.pow(yBg, 0.65) - Math.pow(yTxt, 0.62)) * 1.14
    }
    val scaled = if (abs(raw) < 0.1) 0.0 else if (raw > 0) (raw - 0.027) * 100.0 else (-raw - 0.027) * 100.0
    return scaled.roundToInt().coerceIn(0, 108)
}

/** Shifts lightness of [target] away from its paired contrast surface until readable (Lc >= 65). */
fun autoFixColorForContrast(target: ColorToken, current: GeneAppearance, dark: Boolean): Int {
    val pageColor = ColorToken.PAGE.resolvedColor(current, dark)
    val textColor = ColorToken.TEXT_PRIMARY.resolvedColor(current, dark)
    val currentColor = target.resolvedColor(current, dark)
    val hsl = rgbToHsl(currentColor)

    return when (target) {
        ColorToken.PAGE -> {
            val txtIsLight = textColor.luminance() > 0.45f
            val dir = if (txtIsLight) -1f else 1f
            var l = hsl.l
            for (step in 0..24) {
                val cand = hslToColor(hsl.h, hsl.s, l)
                if (apcaLc(textColor, cand) >= 65) return cand.toArgb()
                l = (l + dir * 0.045f).coerceIn(0.04f, 0.96f)
            }
            hslToColor(hsl.h, hsl.s, l).toArgb()
        }
        ColorToken.TEXT_PRIMARY -> {
            val bgIsDark = pageColor.luminance() < 0.45f
            val dir = if (bgIsDark) 1f else -1f
            var l = hsl.l
            for (step in 0..24) {
                val cand = hslToColor(hsl.h, hsl.s, l)
                if (apcaLc(cand, pageColor) >= 65) return cand.toArgb()
                l = (l + dir * 0.045f).coerceIn(0.04f, 0.98f)
            }
            hslToColor(hsl.h, hsl.s, l).toArgb()
        }
        ColorToken.ACCENT -> {
            val bgIsDark = pageColor.luminance() < 0.45f
            val dir = if (bgIsDark) 1f else -1f
            var l = hsl.l
            for (step in 0..24) {
                val cand = hslToColor(hsl.h, hsl.s.coerceAtLeast(0.45f), l)
                if (apcaLc(cand, pageColor) >= 62) return cand.toArgb()
                l = (l + dir * 0.04f).coerceIn(0.12f, 0.92f)
            }
            hslToColor(hsl.h, hsl.s, l).toArgb()
        }
        else -> currentColor.toArgb()
    }
}

private val DisplayPairingBody = mapOf(
    "bbh_bartle" to "inter",
    "yeseva_one" to "literata",
    "unbounded" to "manrope",
    "caveat" to "onest",
    "playfair_display" to "pt_serif",
    "cormorant" to "ysabeau",
)

fun applyQuickFont(current: GeneAppearance, fontId: String): GeneAppearance {
    val pairedBody = DisplayPairingBody[fontId] ?: fontId
    return current.copy(
        headingFont = fontId,
        bodyFont = pairedBody,
        numbersFont = pairedBody,
        lyricsFont = fontId,
        playerTitleFont = fontId,
    )
}
