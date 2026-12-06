package com.mochyy.mochymusic.ui.appearance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Shared visual primitives used by both Primary and Atmosphere control files
internal val EditorCardBg = Color(0xFF19191F)
internal val EditorChipBg = Color(0xFF23232B)
internal val EditorBorder = Color(0x24FFFFFF)
internal val EditorAccent = Color(0xFFFFFFFF)
internal val EditorOrangeDot = Color(0xFFFF8A2B)

@Composable
internal fun SubTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { idx, label ->
            val sel = idx == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White else EditorChipBg)
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    color = if (sel) Color.Black else Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(4.dp))
            trailing()
        }
    }
}

@Composable
internal fun VisualOptionCardsRow(
    options: List<Triple<String, String, String>>, // id, label, glyph/subtitle
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(options, key = { it.first }) { (id, label, glyph) ->
            val sel = id == selectedId
            Column(
                modifier = Modifier
                    .width(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White.copy(alpha = 0.14f) else EditorCardBg)
                    .border(
                        width = if (sel) 1.5.dp else 0.8.dp,
                        color = if (sel) Color.White else EditorBorder,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .clickable { onSelect(id) }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(glyph, fontSize = 18.sp, color = Color.White)
                Text(
                    text = label,
                    color = if (sel) Color.White else Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun CompactChipRow(
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (id, label) ->
            val sel = id == selectedId
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) Color.White else EditorChipBg)
                    .border(0.8.dp, if (sel) Color.White else EditorBorder, RoundedCornerShape(12.dp))
                    .clickable { onSelect(id) }
                    .padding(horizontal = 11.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    color = if (sel) Color.Black else Color.White.copy(alpha = 0.84f),
                    fontSize = 12.sp,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
internal fun SwatchStrip(
    swatches: List<Pair<Int, String>>,
    selectedArgb: Int,
    onSelect: (Int) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(swatches, key = { it.first }) { (argb, name) ->
            val sel = argb == selectedArgb
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable { onSelect(argb) },
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (argb == 0) Brush.sweepGradient(listOf(Color(0xFF4C8DFF), Color(0xFFE040FB), Color(0xFFFFB300), Color(0xFF4C8DFF)))
                            else Brush.verticalGradient(listOf(Color(argb), Color(argb))),
                        )
                        .border(if (sel) 2.2.dp else 1.dp, if (sel) Color.White else Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (sel) {
                        val iconCol = if (argb != 0 && Color(argb).red * 0.3f + Color(argb).green * 0.6f + Color(argb).blue * 0.1f > 0.6f) Color.Black else Color.White
                        Icon(Icons.Rounded.Check, null, tint = iconCol, modifier = Modifier.size(16.dp))
                    }
                }
                Text(name, color = Color.White.copy(alpha = if (sel) 0.95f else 0.62f), fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun EditorSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
            ),
            modifier = Modifier.height(30.dp),
        )
    }
}

@Composable
internal fun EditorToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(EditorCardBg)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = Color.White.copy(alpha = 0.56f), fontSize = 10.5.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color.White,
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
    }
}

@Composable
internal fun ReorderToggleChips(
    orderCsv: String,
    hiddenCsv: String,
    labels: Map<String, String>,
    hint: String,
    onUpdate: (newOrder: String, newHidden: String) -> Unit,
) {
    val items = remember(orderCsv) { orderCsv.split(",").filter { it.isNotBlank() } }
    val hidden = remember(hiddenCsv) { hiddenCsv.split(",").filter { it.isNotBlank() }.toSet() }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(hint, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEachIndexed { idx, id ->
                val isShown = id !in hidden
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isShown) Color.White.copy(alpha = 0.15f) else EditorCardBg)
                        .border(0.8.dp, if (isShown) Color.White.copy(alpha = 0.45f) else EditorBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            val nextHidden = if (isShown) hidden + id else hidden - id
                            onUpdate(items.joinToString(","), nextHidden.joinToString(","))
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        labels[id] ?: id,
                        color = if (isShown) Color.White else Color.White.copy(alpha = 0.42f),
                        fontSize = 11.5.sp,
                        fontWeight = if (isShown) FontWeight.Medium else FontWeight.Normal,
                    )
                    if (idx < items.lastIndex) {
                        Icon(
                            Icons.Rounded.SwapHoriz,
                            contentDescription = "Переставить",
                            tint = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    val m = items.toMutableList()
                                    val tmp = m[idx]
                                    m[idx] = m[idx + 1]
                                    m[idx + 1] = tmp
                                    onUpdate(m.joinToString(","), hidden.joinToString(","))
                                },
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// CATEGORIES 1–15
// =========================================================================

@Composable
fun PrimaryAppearanceControls(
    category: AppearanceCategory,
    appearance: GeneAppearance,
    previewDark: Boolean,
    onChange: (GeneAppearance) -> Unit,
    onPickImage: (tag: String) -> Unit,
    onPickCustomFont: () -> Unit,
) {
    when (category) {
        AppearanceCategory.QUICK -> QuickPanel(appearance, previewDark, onChange)
        AppearanceCategory.COLOR -> ColorPanel(appearance, previewDark, onChange)
        AppearanceCategory.FONT -> FontPanel(appearance, onChange, onPickCustomFont)
        AppearanceCategory.BACKGROUND -> BackgroundPanel(appearance, onChange, onPickImage)
        AppearanceCategory.AURA -> AuraPanel(appearance, onChange)
        AppearanceCategory.SHAPE -> ShapePanel(appearance, onChange)
        AppearanceCategory.SIZES -> SizesPanel(appearance, onChange)
        AppearanceCategory.HOME -> HomePanel(appearance, onChange)
        AppearanceCategory.LIBRARY -> LibraryPanel(appearance, onChange)
        AppearanceCategory.MINI_PLAYER -> MiniPlayerPanel(appearance, onChange)
        AppearanceCategory.PLAYER -> PlayerPanel(appearance, onChange, onPickImage)
        AppearanceCategory.LYRICS -> LyricsPanel(appearance, onChange)
        AppearanceCategory.NAV -> NavPanel(appearance, onChange)
        AppearanceCategory.DESKTOP -> DesktopPanel(appearance, onChange)
        AppearanceCategory.MATERIAL -> MaterialPanel(appearance, onChange)
        else -> Unit
    }
}

// 1. БЫСТРО (0s–36s)
@Composable
private fun QuickPanel(a: GeneAppearance, previewDark: Boolean, onChange: (GeneAppearance) -> Unit) {
    var drill by remember { mutableStateOf<String?>(null) }

    if (drill != null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clickable { drill = null },
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text("Быстро / $drill", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            when (drill) {
                "Тема" -> CompactChipRow(
                    listOf("DARK" to "Тёмная", "LIGHT" to "Светлая", "AUTO" to "Как в системе"),
                    a.themeMode,
                ) { onChange(a.copy(themeMode = it)) }
                "Фон" -> SwatchStrip(AppearanceStore.BgSwatches, a.bgColorArgb) { onChange(a.copy(bgColorArgb = it)) }
                "Текст" -> SwatchStrip(AppearanceStore.TextSwatches, a.textColorArgb) { onChange(a.copy(textColorArgb = it)) }
                "Акцент" -> SwatchStrip(AppearanceStore.AccentSwatches, a.accentColorArgb) { onChange(a.copy(accentColorArgb = it)) }
                "Шрифт" -> FontSpecimenStrip(a.bodyFont, a.customFontPath, a.customFontName) { f ->
                    onChange(a.copy(bodyFont = f, headingFont = f, playerTitleFont = f))
                }
            }
            val bg = AppearanceStore.resolvedBg(a, previewDark)
            val txt = AppearanceStore.resolvedText(a, previewDark)
            if (AppearanceStore.contrastRatio(bg, txt) < 3.4f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x33FF8A2B))
                        .clickable {
                            val autoTxt = if (bg.red * 0.3f + bg.green * 0.6f + bg.blue * 0.1f > 0.5f) 0xFF111113.toInt() else 0xFFFFFFFF.toInt()
                            onChange(a.copy(textColorArgb = autoTxt))
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("На этом фоне текст читается плохо", color = Color(0xFFFFB74D), fontSize = 11.sp)
                    Text("Подправить", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        return
    }

    val bg = AppearanceStore.resolvedBg(a, previewDark)
    val txt = AppearanceStore.resolvedText(a, previewDark)
    val acc = AppearanceStore.resolvedAccent(a, previewDark)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple("Тема", if (a.themeMode == "LIGHT") Color(0xFFF3F3F7) else Color(0xFF18181E), if (a.themeMode == "LIGHT") "☀" else "◐"),
                Triple("Фон", bg, ""),
                Triple("Текст", txt, "A"),
                Triple("Акцент", acc, ""),
                Triple("Шрифт", EditorChipBg, "Aa"),
            ).forEach { (title, col, glyph) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(EditorCardBg)
                        .border(0.8.dp, EditorBorder, RoundedCornerShape(14.dp))
                        .clickable { drill = title }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (glyph.isNotEmpty()) {
                            val gc = if (col.red * 0.3f + col.green * 0.6f + col.blue * 0.1f > 0.55f) Color.Black else Color.White
                            Text(glyph, color = gc, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(title, color = Color.White.copy(alpha = 0.86f), fontSize = 10.5.sp, maxLines = 1)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(EditorCardBg)
                .clickable { onChange(a.copy(themeMode = if (a.themeMode == "LIGHT") "DARK" else "LIGHT")) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (a.themeMode == "LIGHT") "Сейчас тема светлая" else "Сейчас тема тёмная",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.5.sp,
            )
            Text(
                if (a.themeMode == "LIGHT") "Сделать тёмную" else "Сделать светлую",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

// 2. ЦВЕТ (48s–60s)
@Composable
private fun ColorPanel(a: GeneAppearance, previewDark: Boolean, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var selectedToken by remember { mutableStateOf("Страница") }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Группы", "Каждый цвет", "Хамелеон", "Версии"), tab, { tab = it })
        when (tab) {
            0 -> {
                var grp by remember { mutableStateOf("Акцент") }
                CompactChipRow(
                    listOf("Поверхности" to "Поверхности", "Текст" to "Текст", "Акцент" to "Акцент", "Кнопки" to "Кнопки", "Плеер" to "Плеер", "Стекло" to "Стекло"),
                    grp,
                ) { grp = it }
                when (grp) {
                    "Поверхности" -> SwatchStrip(AppearanceStore.BgSwatches, a.bgColorArgb) { onChange(a.copy(bgColorArgb = it)) }
                    "Текст" -> SwatchStrip(AppearanceStore.TextSwatches, a.textColorArgb) { onChange(a.copy(textColorArgb = it)) }
                    "Кнопки" -> SwatchStrip(AppearanceStore.AccentSwatches, a.buttonColorArgb) { onChange(a.copy(buttonColorArgb = it)) }
                    "Плеер" -> SwatchStrip(AppearanceStore.BgSwatches, a.playerColorArgb) { onChange(a.copy(playerColorArgb = it)) }
                    "Стекло" -> SwatchStrip(AppearanceStore.BgSwatches, a.glassColorArgb) { onChange(a.copy(glassColorArgb = it)) }
                    else -> SwatchStrip(AppearanceStore.AccentSwatches, a.accentColorArgb) { onChange(a.copy(accentColorArgb = it)) }
                }
            }
            1 -> {
                val tokens = listOf(
                    "Страница" to a.bgColorArgb,
                    "Плитка" to a.surfaceColorArgb,
                    "Шторка" to a.sheetColorArgb,
                    "Углубление" to a.recessColorArgb,
                    "Текст" to a.textColorArgb,
                    "Вторичный" to a.secondaryTextColorArgb,
                    "Акцент" to a.accentColorArgb,
                    "Кнопки" to a.buttonColorArgb,
                    "Плеер" to a.playerColorArgb,
                    "Стекло" to a.glassColorArgb,
                    "Границы" to a.borderColorArgb,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tokens.forEach { (lbl, argb) ->
                        val sel = lbl == selectedToken
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) Color.White else EditorChipBg)
                                .clickable { selectedToken = lbl }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (argb != 0) Color(argb) else Color.Gray)
                                    .border(0.6.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                            )
                            Text(lbl, color = if (sel) Color.Black else Color.White, fontSize = 11.5.sp)
                        }
                    }
                }
                val isTextTok = selectedToken in setOf("Текст", "Вторичный")
                val isBgTok = selectedToken in setOf("Страница", "Плитка", "Шторка", "Углубление", "Плеер", "Стекло")
                val swatches = when {
                    isTextTok -> AppearanceStore.TextSwatches
                    isBgTok -> AppearanceStore.BgSwatches
                    else -> AppearanceStore.AccentSwatches
                }
                val cur = tokens.firstOrNull { it.first == selectedToken }?.second ?: 0
                SwatchStrip(swatches, cur) { c ->
                    onChange(
                        when (selectedToken) {
                            "Страница" -> a.copy(bgColorArgb = c)
                            "Плитка" -> a.copy(surfaceColorArgb = c)
                            "Шторка" -> a.copy(sheetColorArgb = c)
                            "Углубление" -> a.copy(recessColorArgb = c)
                            "Текст" -> a.copy(textColorArgb = c)
                            "Вторичный" -> a.copy(secondaryTextColorArgb = c)
                            "Акцент" -> a.copy(accentColorArgb = c)
                            "Кнопки" -> a.copy(buttonColorArgb = c)
                            "Плеер" -> a.copy(playerColorArgb = c)
                            "Стекло" -> a.copy(glassColorArgb = c)
                            else -> a.copy(borderColorArgb = c)
                        },
                    )
                }
            }
            2 -> EditorToggleRow(
                title = "Хамелеон из обложки",
                subtitle = "Акцент и подсветка автоматически подстраиваются под текущий трек",
                checked = a.chameleonCover,
                onCheckedChange = { onChange(a.copy(chameleonCover = it)) },
            )
            3 -> CompactChipRow(
                listOf("BOTH" to "Обе версии", "DARK_ONLY" to "Только тёмная", "LIGHT_ONLY" to "Только светлая"),
                a.colorVersions,
            ) { v ->
                val mode = when (v) {
                    "DARK_ONLY" -> "DARK"
                    "LIGHT_ONLY" -> "LIGHT"
                    else -> a.themeMode
                }
                onChange(a.copy(colorVersions = v, themeMode = mode))
            }
        }
    }
}

// 3. ШРИФТ (72s–156s — ALL 22 REAL FONTS + Weight / Tracking / Case / Custom TTF!)
@Composable
private fun FontPanel(
    a: GeneAppearance,
    onChange: (GeneAppearance) -> Unit,
    onPickCustomFont: () -> Unit,
) {
    var roleTab by remember { mutableIntStateOf(0) } // 0=Заголовки, 1=Текст, 2=Цифры, 3=Текст песен
    var propTab by remember { mutableIntStateOf(0) } // 0=Шрифт, 1=Насыщенность, 2=Трекинг, 3=Регистр / Размер

    val currentFont = when (roleTab) {
        0 -> a.headingFont
        1 -> a.bodyFont
        2 -> a.numbersFont
        else -> a.lyricsFont
    }
    val currentWeight = when (roleTab) {
        0 -> a.headingWeightDelta
        1 -> a.bodyWeightDelta
        2 -> a.numbersWeightDelta
        else -> a.lyricsWeightDelta
    }
    val currentTracking = when (roleTab) {
        0 -> a.headingTracking
        1 -> a.bodyTracking
        2 -> a.numbersTracking
        else -> a.lyricsTracking
    }
    val currentCase = when (roleTab) {
        0 -> a.headingCase
        1 -> a.bodyCase
        2 -> a.numbersCase
        else -> a.lyricsCase
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Role row + Reset button
        SubTabRow(
            tabs = listOf("Заголовки", "Текст", "Цифры", "Текст песен"),
            selectedIndex = roleTab,
            onSelect = { roleTab = it },
            trailing = {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorChipBg)
                        .clickable {
                            onChange(
                                when (roleTab) {
                                    0 -> a.copy(headingFont = "inter", headingWeightDelta = 0, headingTracking = 0f, headingCase = "DEFAULT")
                                    1 -> a.copy(bodyFont = "inter", bodyWeightDelta = 0, bodyTracking = 0f, bodyCase = "DEFAULT")
                                    2 -> a.copy(numbersFont = "inter", numbersWeightDelta = 0, numbersTracking = 0f, numbersCase = "DEFAULT")
                                    else -> a.copy(lyricsFont = "inter", lyricsSizeSp = 22, lyricsWeightDelta = 100, lyricsTracking = 0f, lyricsCase = "DEFAULT")
                                },
                            )
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
                    Text("Сбросить", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
            },
        )

        // Property tabs inside Font panel
        val propTabs = if (roleTab == 3) listOf("Шрифт", "Размер", "Насыщенность", "Трекинг") else listOf("Шрифт", "Насыщенность", "Трекинг", "Регистр")
        CompactChipRow(
            propTabs.mapIndexed { idx, s -> idx.toString() to s },
            propTab.toString(),
        ) { propTab = it.toIntOrNull() ?: 0 }

        when (propTab) {
            0 -> {
                // Full vertical scrollable font list with live specimen rendering (matches video 72s–132s!)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 175.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    item(key = "custom_import") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (currentFont == "custom") Color.White.copy(alpha = 0.16f) else EditorCardBg)
                                .border(0.8.dp, if (currentFont == "custom") Color.White else EditorBorder, RoundedCornerShape(12.dp))
                                .clickable { onPickCustomFont() }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Text(
                                    if (a.customFontName.isNotBlank()) "Свой: ${a.customFontName}" else "Загрузить свой шрифт (.ttf / .otf)",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            Text(".ttf", color = Color.White.copy(alpha = 0.5f), fontSize = 10.5.sp)
                        }
                    }
                    items(AppearanceFonts.catalog, key = { it.id }) { fd ->
                        val sel = fd.id == currentFont
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) Color.White.copy(alpha = 0.16f) else EditorCardBg)
                                .border(
                                    width = if (sel) 1.2.dp else 0.6.dp,
                                    color = if (sel) Color.White else EditorBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    onChange(
                                        when (roleTab) {
                                            0 -> a.copy(headingFont = fd.id)
                                            1 -> a.copy(bodyFont = fd.id)
                                            2 -> a.copy(numbersFont = fd.id)
                                            else -> a.copy(lyricsFont = fd.id)
                                        },
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (roleTab == 2) "12 345 · 3:41" else fd.sample,
                                color = Color.White,
                                fontFamily = fd.family,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(fd.name, color = Color.White.copy(alpha = if (sel) 0.95f else 0.55f), fontSize = 11.sp)
                                if (sel) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(EditorOrangeDot))
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (roleTab == 3) {
                    EditorSliderRow(
                        label = "Размер текста песен",
                        valueText = "${a.lyricsSizeSp} sp",
                        value = a.lyricsSizeSp.toFloat(),
                        range = 14f..34f,
                    ) { onChange(a.copy(lyricsSizeSp = it.roundToInt())) }
                } else {
                    val label = when {
                        currentWeight > 0 -> "Жирнее +$currentWeight"
                        currentWeight < 0 -> "Тоньше $currentWeight"
                        else -> "Обычный 0"
                    }
                    EditorSliderRow(
                        label = "Насыщенность",
                        valueText = label,
                        value = currentWeight.toFloat(),
                        range = -200f..300f,
                    ) { v ->
                        val snapped = ((v / 50f).roundToInt() * 50)
                        onChange(
                            when (roleTab) {
                                0 -> a.copy(headingWeightDelta = snapped)
                                1 -> a.copy(bodyWeightDelta = snapped)
                                else -> a.copy(numbersWeightDelta = snapped)
                            },
                        )
                    }
                }
            }
            2 -> {
                if (roleTab == 3) {
                    EditorSliderRow(
                        label = "Насыщенность",
                        valueText = "${if (a.lyricsWeightDelta >= 0) "+" else ""}${a.lyricsWeightDelta}",
                        value = a.lyricsWeightDelta.toFloat(),
                        range = -200f..300f,
                    ) { onChange(a.copy(lyricsWeightDelta = (it / 50f).roundToInt() * 50)) }
                } else {
                    val pct = (currentTracking * 100f).roundToInt()
                    val tLbl = when {
                        pct > 0 -> "Свободнее +$pct%"
                        pct < 0 -> "Плотнее $pct%"
                        else -> "Обычный 0%"
                    }
                    EditorSliderRow(
                        label = "Трекинг (межбуквенный)",
                        valueText = tLbl,
                        value = currentTracking,
                        range = -0.06f..0.24f,
                    ) { v ->
                        onChange(
                            when (roleTab) {
                                0 -> a.copy(headingTracking = v)
                                1 -> a.copy(bodyTracking = v)
                                else -> a.copy(numbersTracking = v)
                            },
                        )
                    }
                }
            }
            else -> {
                if (roleTab == 3) {
                    val pct = (a.lyricsTracking * 100f).roundToInt()
                    EditorSliderRow(
                        label = "Трекинг",
                        valueText = "${if (pct >= 0) "+" else ""}$pct%",
                        value = a.lyricsTracking,
                        range = -0.06f..0.24f,
                    ) { onChange(a.copy(lyricsTracking = it)) }
                } else {
                    CompactChipRow(
                        listOf("DEFAULT" to "Обычный", "UPPER" to "ЗАГЛАВНЫЕ", "LOWER" to "строчные", "TITLE" to "Каждое Слово"),
                        currentCase,
                    ) { c ->
                        onChange(
                            when (roleTab) {
                                0 -> a.copy(headingCase = c)
                                1 -> a.copy(bodyCase = c)
                                else -> a.copy(numbersCase = c)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FontSpecimenStrip(selectedId: String, customPath: String, customName: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(AppearanceFonts.catalog, key = { it.id }) { fd ->
            val sel = fd.id == selectedId
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) Color.White else EditorCardBg)
                    .border(0.8.dp, if (sel) Color.White else EditorBorder, RoundedCornerShape(12.dp))
                    .clickable { onSelect(fd.id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Aa", fontFamily = fd.family, fontSize = 18.sp, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                Text(fd.name, fontSize = 10.sp, color = if (sel) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.65f))
            }
        }
    }
}

// 4. ФОН (168s–192s)
@Composable
private fun BackgroundPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit, onPickImage: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(2) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Обложка на главной", "Где", "Какой"), tab, { tab = it })
        when (tab) {
            0 -> EditorToggleRow(
                title = "Обложка текущего трека на главной",
                subtitle = "Мягко подсвечивает фон главной страницы тонами играющего трека",
                checked = a.homeCoverBg,
                onCheckedChange = { onChange(a.copy(homeCoverBg = it)) },
            )
            1 -> CompactChipRow(
                listOf("ALL" to "Везде", "HOME" to "Главная", "LIBRARY" to "Медиатека", "PROFILE" to "Профиль", "PLAYER" to "Плеер"),
                a.bgScope,
            ) { onChange(a.copy(bgScope = it)) }
            else -> {
                CompactChipRow(
                    listOf("SOLID" to "Сплошной", "GRADIENT" to "Градиент", "IMAGE" to "Из галереи"),
                    a.bgStyle,
                ) { st ->
                    if (st == "IMAGE") {
                        onChange(a.copy(bgStyle = "IMAGE"))
                        onPickImage("bg")
                    } else {
                        onChange(a.copy(bgStyle = st))
                    }
                }
                if (a.bgStyle == "IMAGE") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EditorCardBg)
                            .clickable { onPickImage("bg") }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Image, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(
                            if (a.bgImagePath.isNotBlank()) "Выбрано фото · Заменить" else "Выбрать картинку из галереи",
                            color = Color.White,
                            fontSize = 12.sp,
                        )
                    }
                    EditorSliderRow("Затемнение", "${(a.bgDimAlpha * 100).roundToInt()}%", a.bgDimAlpha, 0f..0.85f) {
                        onChange(a.copy(bgDimAlpha = it))
                    }
                } else {
                    SwatchStrip(AppearanceStore.BgSwatches, a.bgColorArgb) { onChange(a.copy(bgColorArgb = it)) }
                }
            }
        }
    }
}

// 5. АУРА (195s–203s)
@Composable
private fun AuraPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Вид", "Сила", "Цвет"), tab, { tab = it })
        when (tab) {
            0 -> VisualOptionCardsRow(
                listOf(
                    Triple("NONE", "Нет", "○"),
                    Triple("SOFT", "Мягкая", "◔"),
                    Triple("VIVID", "Яркая", "◑"),
                    Triple("NEON", "Неон", "✦"),
                    Triple("DUAL", "Двойная", "◈"),
                ),
                a.auraStyle,
            ) { onChange(a.copy(auraStyle = it)) }
            1 -> EditorSliderRow("Сила ауры", "${(a.auraIntensity * 100).roundToInt()}%", a.auraIntensity, 0f..1f) {
                onChange(a.copy(auraIntensity = it))
            }
            else -> SwatchStrip(AppearanceStore.AccentSwatches, a.auraColorArgb) { onChange(a.copy(auraColorArgb = it)) }
        }
    }
}

// 6. ФОРМА (204s–288s)
@Composable
private fun ShapePanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Скругления", "Обложки", "Тень", "Разделители", "Списки", "Стекло", "Кромка"), tab, { tab = it })
        when (tab) {
            0 -> {
                VisualOptionCardsRow(
                    listOf(
                        Triple("SHARP", "Острые", "▢"),
                        Triple("SHARPER", "Острее", "◻"),
                        Triple("NORMAL", "Обычные", "▢"),
                        Triple("SOFTER", "Мягче", "◯"),
                        Triple("ROUND", "Круглые", "●"),
                    ),
                    a.cornerPreset,
                ) { p ->
                    val r = when (p) {
                        "SHARP" -> 2
                        "SHARPER" -> 8
                        "NORMAL" -> 16
                        "SOFTER" -> 22
                        else -> 28
                    }
                    onChange(a.copy(cornerPreset = p, cornerRadiusDp = r))
                }
                EditorSliderRow("Радиус скругления", "${a.cornerRadiusDp} dp", a.cornerRadiusDp.toFloat(), 0f..32f) {
                    onChange(a.copy(cornerRadiusDp = it.roundToInt()))
                }
            }
            1 -> {
                VisualOptionCardsRow(
                    listOf(Triple("SHARP", "Острые", "■"), Triple("ROUNDED", "Скруглённые", "▣"), Triple("CIRCLE", "Круглые", "●")),
                    a.coverCornerStyle,
                ) { st ->
                    val r = when (st) {
                        "SHARP" -> 2
                        "CIRCLE" -> 36
                        else -> 14
                    }
                    onChange(a.copy(coverCornerStyle = st, coverRadiusDp = r))
                }
                EditorSliderRow("Скругление обложек", "${a.coverRadiusDp} dp", a.coverRadiusDp.toFloat(), 0f..36f) {
                    onChange(a.copy(coverRadiusDp = it.roundToInt()))
                }
            }
            2 -> {
                CompactChipRow(listOf("ON" to "С тенью", "OFF" to "Без тени"), if (a.shadowEnabled) "ON" else "OFF") {
                    onChange(a.copy(shadowEnabled = it == "ON"))
                }
                if (a.shadowEnabled) {
                    EditorSliderRow("Глубина тени", "${(a.shadowStrength * 100).roundToInt()}%", a.shadowStrength, 0f..1f) {
                        onChange(a.copy(shadowStrength = it))
                    }
                }
            }
            3 -> VisualOptionCardsRow(
                listOf(Triple("LINE", "Линия", "━━"), Triple("DOTS", "Точки", "•••"), Triple("NONE", "Ничего", "∅")),
                a.dividerStyle,
            ) { onChange(a.copy(dividerStyle = it)) }
            4 -> VisualOptionCardsRow(
                listOf(Triple("GROUPED", "Одним блоком", "▤"), Triple("SEPARATE", "Отдельно", "☰"), Triple("PLAIN", "Без блока", "≡")),
                a.listBlockStyle,
            ) { onChange(a.copy(listBlockStyle = it)) }
            5 -> EditorSliderRow("Стекло (размытие)", "Сильнее ${a.glassBlurDp} dp", a.glassBlurDp.toFloat(), 0f..48f) {
                onChange(a.copy(glassBlurDp = it.roundToInt()))
            }
            else -> EditorSliderRow("Кромка (блик рамки)", "Ярче ${(a.edgeHighlight * 100).roundToInt()}%", a.edgeHighlight, 0f..1f) {
                onChange(a.copy(edgeHighlight = it))
            }
        }
    }
}

// 7. РАЗМЕРЫ (300s–324s)
@Composable
private fun SizesPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Текст", "Плотность", "Строки", "Обложки", "Иконки", "Анимация"), tab, { tab = it })
        when (tab) {
            0 -> EditorSliderRow("Масштаб текста", "${(a.textScale * 100).roundToInt()}%", a.textScale, 0.85f..1.25f) { onChange(a.copy(textScale = it)) }
            1 -> EditorSliderRow("Плотность", if (a.density > 1.05f) "Просторно ${(a.density * 100).roundToInt()}%" else "${(a.density * 100).roundToInt()}%", a.density, 0.80f..1.30f) { onChange(a.copy(density = it)) }
            2 -> EditorSliderRow("Высота строк", if (a.rowHeightScale > 1.05f) "Выше ${(a.rowHeightScale * 100).roundToInt()}%" else "${(a.rowHeightScale * 100).roundToInt()}%", a.rowHeightScale, 0.80f..1.35f) { onChange(a.copy(rowHeightScale = it)) }
            3 -> EditorSliderRow("Обложки в списках", "${a.listCoverSizeDp} dp", a.listCoverSizeDp.toFloat(), 36f..64f) { onChange(a.copy(listCoverSizeDp = it.roundToInt())) }
            4 -> EditorSliderRow("Размер иконок", "${(a.iconSizeScale * 100).roundToInt()}%", a.iconSizeScale, 0.80f..1.25f) { onChange(a.copy(iconSizeScale = it)) }
            else -> {
                EditorToggleRow("Анимации интерфейса", checked = a.animationsEnabled, onCheckedChange = { onChange(a.copy(animationsEnabled = it)) })
                EditorSliderRow("Скорость анимаций", "${"%.1f".format(a.animationSpeed)}×", a.animationSpeed, 0.5f..1.8f) { onChange(a.copy(animationSpeed = it)) }
            }
        }
    }
}

// 8. ГЛАВНАЯ (336s–372s)
@Composable
private fun HomePanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Секции", "Герой", "Внутри", "Приветствие"), tab, { tab = it })
        when (tab) {
            0 -> ReorderToggleChips(
                orderCsv = a.homeSectionsOrder,
                hiddenCsv = a.homeSectionsHidden,
                labels = mapOf(
                    "yours" to "Твоё", "quick" to "Быстрый доступ", "sotd" to "Песня дня",
                    "time" to "Время в музыке", "now" to "Сейчас слушают", "chart" to "Чарт",
                    "history" to "История", "releases" to "Новые релизы", "artists" to "Артисты",
                ),
                hint = "Нажми, чтобы скрыть или показать. Стрелка меняет порядок секций",
            ) { ord, hid -> onChange(a.copy(homeSectionsOrder = ord, homeSectionsHidden = hid)) }
            1 -> VisualOptionCardsRow(
                listOf(
                    Triple("FULLSCREEN", "Весь экран", "▮"),
                    Triple("FULL", "Полный", "▬"),
                    Triple("COMPACT", "Компактный", "━"),
                    Triple("NONE", "Без героя", "∅"),
                ),
                a.homeHeroStyle,
            ) { onChange(a.copy(homeHeroStyle = it)) }
            2 -> VisualOptionCardsRow(
                listOf(
                    Triple("CLOUD_COVER", "Облако+обл.", "☁"),
                    Triple("CLOUD", "Облако", "◌"),
                    Triple("COVER", "Обложка", "▣"),
                    Triple("BG", "Фон", "▤"),
                ),
                a.homeHeroInside,
            ) { onChange(a.copy(homeHeroInside = it)) }
            else -> {
                EditorToggleRow("Показывать приветствие", checked = a.homeShowGreeting, onCheckedChange = { onChange(a.copy(homeShowGreeting = it)) })
                CompactChipRow(listOf("CLASSIC" to "Обычное", "MINIMAL" to "Логотип", "PERSONAL" to "По времени суток"), a.homeGreetingStyle) {
                    onChange(a.copy(homeGreetingStyle = it))
                }
            }
        }
    }
}

// 9. МЕДИАТЕКА (384s–468s)
@Composable
private fun LibraryPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Вкладки", "Первая", "Коллекции", "Шапки", "Строки"), tab, { tab = it })
        when (tab) {
            0 -> ReorderToggleChips(
                orderCsv = a.libTabsOrder,
                hiddenCsv = a.libTabsHidden,
                labels = mapOf(
                    "playlists" to "Плейлисты", "albums" to "Альбомы", "artists" to "Артисты",
                    "downloads" to "Скачанное", "local" to "С телефона", "history" to "История",
                ),
                hint = "Нажми для показа/скрытия, стрелка переставляет вкладку",
            ) { ord, hid -> onChange(a.copy(libTabsOrder = ord, libTabsHidden = hid)) }
            1 -> {
                Text("С этой вкладки будет открываться медиатека", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                CompactChipRow(
                    listOf("ALL" to "Всё", "ARTISTS" to "Артисты", "DOWNLOADS" to "Скачанное", "LOCAL" to "С телефона"),
                    a.libDefaultTab,
                ) { onChange(a.copy(libDefaultTab = it)) }
            }
            2 -> {
                CompactChipRow(listOf("LIST" to "Список", "GRID" to "Сетка"), a.libViewMode) { onChange(a.copy(libViewMode = it)) }
                CompactChipRow(listOf("SMALL" to "Мелкие", "NORMAL" to "Обычные", "LARGE" to "Крупные"), a.libCardSize) { onChange(a.copy(libCardSize = it)) }
                CompactChipRow(listOf("RECENT" to "Недавние", "NAME" to "По названию", "ARTIST" to "По артисту"), a.libSort) { onChange(a.copy(libSort = it)) }
            }
            3 -> {
                CompactChipRow(listOf("GLOW" to "Свечение", "AURA" to "Аура", "COVER" to "Обложка", "NONE" to "Без фона"), a.libHeaderStyle) {
                    onChange(a.copy(libHeaderStyle = it))
                }
                EditorSliderRow("Знак коллекции", "${(a.libHeaderIconScale * 100).roundToInt()}%", a.libHeaderIconScale, 0.7f..1.4f) {
                    onChange(a.copy(libHeaderIconScale = it))
                }
            }
            else -> {
                Text("Так строки треков выглядят во всём приложении", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        Triple("Обложка", a.rowShowCover) { v: Boolean -> a.copy(rowShowCover = v) },
                        Triple("Номер", a.rowShowIndex) { v: Boolean -> a.copy(rowShowIndex = v) },
                        Triple("Длительность", a.rowShowDuration) { v: Boolean -> a.copy(rowShowDuration = v) },
                        Triple("Источник", a.rowShowSource) { v: Boolean -> a.copy(rowShowSource = v) },
                        Triple("Скачано", a.rowShowDownloaded) { v: Boolean -> a.copy(rowShowDownloaded = v) },
                        Triple("Пометка E", a.rowShowExplicit) { v: Boolean -> a.copy(rowShowExplicit = v) },
                    ).forEach { (lbl, on, fn) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (on) Color.White else EditorChipBg)
                                .clickable { onChange(fn(!on)) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text(lbl, color = if (on) Color.Black else Color.White, fontSize = 11.5.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
    }
}

// 10. МИНИ-ПЛЕЕР (480s–552s)
@Composable
private fun MiniPlayerPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Форма", "Фон", "Прогресс", "Обложка", "Строка", "Кнопки", "Жесты"), tab, { tab = it })
        when (tab) {
            0 -> VisualOptionCardsRow(
                listOf(Triple("CAPSULE", "Капсула", "💊"), Triple("BAR", "Полоса", "▬"), Triple("ISLAND", "Остров", "◎"), Triple("NAV_DOCK", "С навигацией", "⬓")),
                a.miniShape,
            ) { onChange(a.copy(miniShape = it)) }
            1 -> VisualOptionCardsRow(
                listOf(Triple("SOLID", "Сплошной", "■"), Triple("GLASS", "Стекло", "◈"), Triple("TONE", "Тон обложки", "◔"), Triple("COVER", "Обложка", "🖼")),
                a.miniBg,
            ) { onChange(a.copy(miniBg = it)) }
            2 -> VisualOptionCardsRow(
                listOf(Triple("RING", "Кольцо", "○"), Triple("LINE", "Линия", "━"), Triple("FILL", "Заливка", "▰"), Triple("NONE", "Без полосы", "∅")),
                a.miniProgress,
            ) { onChange(a.copy(miniProgress = it)) }
            3 -> VisualOptionCardsRow(
                listOf(Triple("CIRCLE", "Круг", "●"), Triple("SQUARE", "Квадрат", "■"), Triple("VINYL", "Пластинка", "💿")),
                a.miniCoverStyle,
            ) { onChange(a.copy(miniCoverStyle = it)) }
            4 -> CompactChipRow(listOf("STANDARD" to "Обычная", "COMPACT" to "Компактная", "EXPANDED" to "Просторная"), a.miniRowStyle) {
                onChange(a.copy(miniRowStyle = it))
            }
            5 -> ReorderToggleChips(
                orderCsv = "prev,play,next,like,queue,close",
                hiddenCsv = a.miniButtonsHidden,
                labels = mapOf("prev" to "⏮ Назад", "play" to "⏯ Пауза", "next" to "⏭ Вперёд", "like" to "♥ Лайк", "queue" to "☰ Очередь", "close" to "✕ Скрыть"),
                hint = "Нажми, чтобы показать или убрать. Стрелка переставляет кнопки",
            ) { ord, hid -> onChange(a.copy(miniButtonsOrder = ord, miniButtonsHidden = hid)) }
            else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorToggleRow("Листать вбок (переключение треков)", checked = a.miniSwipeSideways) { onChange(a.copy(miniSwipeSideways = it)) }
                EditorToggleRow("Свайп вверх — открыть плеер", checked = a.miniSwipeUp) { onChange(a.copy(miniSwipeUp = it)) }
                EditorToggleRow("Прятать вниз", "Остаётся кружком с обложкой — нажми, чтобы вернуть", a.miniSwipeDown) { onChange(a.copy(miniSwipeDown = it)) }
            }
        }
    }
}

// 11. ПЛЕЕР (564s–672s)
@Composable
private fun PlayerPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit, onPickImage: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var coverSub by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Обложка", "Фон", "Кнопки", "Раскладка", "Прогресс", "Шрифт"), tab, { tab = it })
        when (tab) {
            0 -> {
                CompactChipRow(
                    listOf("0" to "Размер", "1" to "Рамка", "2" to "Украшения", "3" to "Скругление"),
                    coverSub.toString(),
                ) { coverSub = it.toIntOrNull() ?: 0 }
                when (coverSub) {
                    0 -> EditorSliderRow("Размер обложки", "${(a.playerCoverScale * 100).roundToInt()}%", a.playerCoverScale, 0.54f..0.88f) {
                        onChange(a.copy(playerCoverScale = it))
                    }
                    1 -> {
                        VisualOptionCardsRow(
                            listOf(
                                Triple("NONE", "Нет", "∅"),
                                Triple("THIN", "Тонкая", "▢"),
                                Triple("ASANOHA", "Асаноха", "✳"),
                                Triple("WAVES", "Яп. волны", "🌊"),
                                Triple("INK", "Тушь", "🖌"),
                                Triple("AMETHYST", "Аметист", "💎"),
                                Triple("SILVER", "Серебро", "🪙"),
                                Triple("CUSTOM", "Своя", "🖼"),
                            ),
                            a.playerCoverFrame,
                        ) { f ->
                            onChange(a.copy(playerCoverFrame = f))
                            if (f == "CUSTOM") onPickImage("cover_frame")
                        }
                        if (a.playerCoverFrame != "NONE") {
                            EditorSliderRow("Толщина рамки", "${a.playerCoverFrameWidth} dp", a.playerCoverFrameWidth.toFloat(), 1f..10f) {
                                onChange(a.copy(playerCoverFrameWidth = it.roundToInt()))
                            }
                        }
                    }
                    2 -> {
                        VisualOptionCardsRow(
                            listOf(
                                Triple("NONE", "Сбросить", "∅"),
                                Triple("FLUFF", "Пух", "☁"),
                                Triple("CONFETTI", "Конфетти", "🎉"),
                                Triple("HEARTS", "Сердца", "💖"),
                                Triple("PUMPKIN", "Тыква", "🎃"),
                                Triple("WEB", "Паутина", "🕸"),
                                Triple("VINES", "Лианы", "🌿"),
                                Triple("MANGA", "Манга", "💢"),
                                Triple("INKBLOT", "Клякса", "🖤"),
                                Triple("MOON", "Месяц", "🌙"),
                                Triple("CRYSTALS", "Кристаллы", "💠"),
                                Triple("GLARE", "Блик", "✨"),
                                Triple("MUSHROOM", "Гриб", "🍄"),
                                Triple("LANTERN", "Фонарь", "🏮"),
                                Triple("PIXEL_TORCH", "Пикс. фонарь", "🔦"),
                                Triple("PIXEL_FIRE", "Пикс. огонь", "🔥"),
                            ),
                            a.playerCoverDecor,
                        ) { onChange(a.copy(playerCoverDecor = it)) }
                    }
                    else -> EditorSliderRow("Скругление обложки", "${a.playerCoverRadiusDp} dp", a.playerCoverRadiusDp.toFloat(), 0f..40f) {
                        onChange(a.copy(playerCoverRadiusDp = it.roundToInt()))
                    }
                }
            }
            1 -> {
                CompactChipRow(
                    listOf("COVER" to "Обложка", "TONE" to "Тон", "THEME" to "Цвет темы", "COMBO" to "Комбо", "NONE" to "Нет"),
                    a.playerBackdrop,
                ) { onChange(a.copy(playerBackdrop = it)) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EditorCardBg)
                        .clickable { onPickImage("player_bg") }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Image, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Свой фон плеера из галереи", color = Color.White, fontSize = 12.sp)
                }
            }
            2 -> CompactChipRow(
                listOf("DEFAULT" to "Обычные", "FILLED" to "Заливка", "OUTLINE" to "Контур", "GLASS" to "Стекло"),
                a.playerButtonsStyle,
            ) { onChange(a.copy(playerButtonsStyle = it)) }
            3 -> VisualOptionCardsRow(
                listOf(Triple("ROW", "В ряд", "⏮⏯⏭"), Triple("CENTER", "По центру", "◉"), Triple("LARGE", "Крупно", "⬤"), Triple("NO_CIRCLE", "Без круга", "▶")),
                a.playerLayout,
            ) { onChange(a.copy(playerLayout = it)) }
            4 -> VisualOptionCardsRow(
                listOf(Triple("LINE", "Линия", "━━●"), Triple("WAVE", "Волна", "〰"), Triple("DOTS", "Точки", "••••"), Triple("THICK", "Толстая", "▬▬"), Triple("PILL", "Капсула", "▰")),
                a.playerProgressStyle,
            ) { onChange(a.copy(playerProgressStyle = it)) }
            else -> {
                FontSpecimenStrip(a.playerTitleFont, a.customFontPath, a.customFontName) { onChange(a.copy(playerTitleFont = it)) }
                EditorSliderRow("Размер названия", "${a.playerTitleSizeSp} sp", a.playerTitleSizeSp.toFloat(), 16f..30f) {
                    onChange(a.copy(playerTitleSizeSp = it.roundToInt()))
                }
            }
        }
    }
}

// 12. ТЕКСТ ПЕСЕН (684s–696s)
@Composable
private fun LyricsPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Шрифт", "Выравнивание", "Подсветка", "Фон"), tab, { tab = it })
        when (tab) {
            0 -> {
                FontSpecimenStrip(a.lyricsFont, a.customFontPath, a.customFontName) { onChange(a.copy(lyricsFont = it)) }
                EditorSliderRow("Размер строк", "${a.lyricsSizeSp} sp", a.lyricsSizeSp.toFloat(), 14f..34f) {
                    onChange(a.copy(lyricsSizeSp = it.roundToInt()))
                }
            }
            1 -> CompactChipRow(listOf("DEFAULT" to "Как обычно", "LEFT" to "Слева", "CENTER" to "По центру"), a.lyricsAlign) {
                onChange(a.copy(lyricsAlign = it))
            }
            2 -> CompactChipRow(listOf("GLOW" to "Свечение", "LARGER" to "Крупнее", "ACCENT" to "Цвет акцента"), a.lyricsHighlight) {
                onChange(a.copy(lyricsHighlight = it))
            }
            else -> CompactChipRow(listOf("COVER" to "Обложка", "TONE" to "Тон", "THEME" to "Цвет темы", "PLAYER" to "Как в плеере"), a.lyricsBg) {
                onChange(a.copy(lyricsBg = it))
            }
        }
    }
}

// 13. НАВИГАЦИЯ (708s–744s)
@Composable
private fun NavPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Вкладки", "Подписи", "Капсула", "Отметка", "Фон", "Иконки"), tab, { tab = it })
        when (tab) {
            0 -> ReorderToggleChips(
                orderCsv = a.navTabsOrder,
                hiddenCsv = "",
                labels = mapOf("home" to "Главная", "search" to "Поиск", "library" to "Медиатека", "profile" to "Профиль"),
                hint = "Нажми стрелку, чтобы переставить вкладку в нижней панели",
            ) { ord, _ -> onChange(a.copy(navTabsOrder = ord)) }
            1 -> CompactChipRow(listOf("NONE" to "Без подписей", "SELECTED" to "У выбранной", "ALL" to "У всех"), a.navLabels) { onChange(a.copy(navLabels = it)) }
            2 -> CompactChipRow(listOf("DEFAULT" to "Обычная", "PILL" to "Капсула", "WIDE" to "На всю ширину", "NONE" to "Скрыть фон"), a.navCapsule) { onChange(a.copy(navCapsule = it)) }
            3 -> CompactChipRow(listOf("SOLID" to "Сплошной", "GLASS" to "Стекло", "DOT" to "Точка", "LINE" to "Линия"), a.navIndicator) { onChange(a.copy(navIndicator = it)) }
            4 -> CompactChipRow(listOf("SOLID" to "Сплошной", "GLASS" to "Стекло", "TRANSPARENT" to "Прозрачный"), a.navBg) { onChange(a.copy(navBg = it)) }
            else -> CompactChipRow(listOf("DEFAULT" to "Стандарт", "OUTLINE" to "Контур", "FILLED" to "Заливка"), a.navIconStyle) { onChange(a.copy(navIconStyle = it)) }
        }
    }
}

// 14. РАБОЧИЙ СТОЛ (756s–768s)
@Composable
private fun DesktopPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Виджеты", "Значок", "Фон"), tab, { tab = it })
        when (tab) {
            0 -> {
                Text("Шрифт и цвета виджеты берут из текущей темы", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                VisualOptionCardsRow(
                    listOf(Triple("COVER", "Обложка", "🖼"), Triple("THEME", "Цвет темы", "🎨"), Triple("GLASS", "Стекло", "◈")),
                    a.widgetStyle,
                ) { onChange(a.copy(widgetStyle = it)) }
            }
            1 -> VisualOptionCardsRow(
                listOf(Triple("DEFAULT", "Обычный", "🎵"), Triple("DARK", "Тёмный", "🌑"), Triple("LIGHT", "Светлый", "🌕"), Triple("THEME", "Цвет темы", "✨")),
                a.appIconStyle,
            ) { onChange(a.copy(appIconStyle = it)) }
            else -> CompactChipRow(listOf("SOLID" to "Сплошной", "BLUR" to "Размытие", "GRADIENT" to "Градиент"), a.widgetBgStyle) {
                onChange(a.copy(widgetBgStyle = it))
            }
        }
    }
}

// 15. МАТЕРИАЛ (780s–816s)
@Composable
private fun MaterialPanel(a: GeneAppearance, onChange: (GeneAppearance) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SubTabRow(listOf("Поверхности", "Свет", "Тени"), tab, { tab = it })
        when (tab) {
            0 -> {
                CompactChipRow(listOf("ALL" to "Всё", "TILES" to "Плитки", "SHEETS" to "Шторки", "BUTTONS" to "Кнопки"), a.materialScope) {
                    onChange(a.copy(materialScope = it))
                }
                VisualOptionCardsRow(
                    listOf(
                        Triple("FLAT", "Плоский", "■"),
                        Triple("GLASS", "Стекло", "◈"),
                        Triple("PAPER", "Бумага", "📄"),
                        Triple("METAL", "Металл", "🪙"),
                        Triple("OUTLINE", "Контур", "▢"),
                    ),
                    a.surfaceMaterial,
                ) { onChange(a.copy(surfaceMaterial = it)) }
            }
            1 -> {
                Text("От света зависят тени, блики стекла и металла и объём кнопок", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                EditorSliderRow("Сила света", "${(a.lightStrength * 100).roundToInt()}%", a.lightStrength, 0f..1f) { onChange(a.copy(lightStrength = it)) }
                EditorSliderRow(
                    "Оттенок",
                    when {
                        a.lightTint < -0.15f -> "Холоднее"
                        a.lightTint > 0.15f -> "Теплее"
                        else -> "Нейтральный"
                    },
                    a.lightTint,
                    -1f..1f,
                ) { onChange(a.copy(lightTint = it)) }
            }
            else -> EditorSliderRow("Сила теней материала", "${(a.materialShadow * 100).roundToInt()}%", a.materialShadow, 0f..1f) {
                onChange(a.copy(materialShadow = it))
            }
        }
    }
}
