package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.theme.ClaudeSerif
import kotlin.math.roundToInt

private val DockSurface = Color(0xFF1A1A1D)
private val DockMuted = Color(0xFF9A9AA0)
private val OrangeDot = Color(0xFFFF8A3D)

private val BgSwatches = listOf(
    0, // Auto
    0xFF0A0A0C.toInt(),
    0xFF121318.toInt(),
    0xFF181412.toInt(),
    0xFF0E1716.toInt(),
    0xFF121222.toInt(),
    0xFF20131A.toInt(),
    0xFFF6F6F9.toInt(),
    0xFFF3EFE6.toInt(),
)

private val SurfaceSwatches = listOf(
    0,
    0xFF1A1A1E.toInt(),
    0xFF222228.toInt(),
    0xFF261E1A.toInt(),
    0xFF1A2524.toInt(),
    0xFF1E1E32.toInt(),
    0xFF2B1C24.toInt(),
    0xFFFFFFFF.toInt(),
    0xFFEBE6DC.toInt(),
)

private val TextSwatches = listOf(
    0,
    0xFFFFFFFF.toInt(),
    0xFFF3E8D8.toInt(),
    0xFFD6E4FF.toInt(),
    0xFFD9F7E8.toInt(),
    0xFFFFD8CC.toInt(),
    0xFF111113.toInt(),
    0xFF2B241E.toInt(),
)

private val AccentSwatches = listOf(
    0,
    0xFFFF6A3D.toInt(),
    0xFF4CC9F0.toInt(),
    0xFF38D39F.toInt(),
    0xFFA855F7.toInt(),
    0xFFFF4D6D.toInt(),
    0xFFF5B700.toInt(),
    0xFF3B82F6.toInt(),
    0xFFFFFFFF.toInt(),
)

@Composable
internal fun EditorCategoryControls(
    category: EditorCategory,
    config: AppearanceConfig,
    onChange: (AppearanceConfig) -> Unit,
    onResetCategory: () -> Unit,
    onPickBackgroundImage: () -> Unit,
) {
    var subTab by remember(category) { mutableIntStateOf(0) }

    val subTabs = when (category) {
        EditorCategory.QUICK -> listOf("Тема", "Фон", "Текст", "Акцент", "Шрифт")
        EditorCategory.COLOR -> listOf("Режим", "Фон", "Плитки", "Текст", "Акцент")
        EditorCategory.FONT -> listOf("Шрифт", "Насыщенность", "Трекинг", "Регистр")
        EditorCategory.BACKGROUND -> listOf("Тип", "Картинка", "Размытие")
        EditorCategory.AURA -> listOf("Аура", "Цвет")
        EditorCategory.SHAPE -> listOf("Скругление", "Тени", "Разделители")
        EditorCategory.SIZES -> listOf("Текст", "Плотность", "Строки")
        EditorCategory.HOME -> listOf("Герой", "Приветствие")
        EditorCategory.LIBRARY -> listOf("Вид", "Размер карточек")
        EditorCategory.MINI_PLAYER -> listOf("Форма", "Фон", "Поведение")
        EditorCategory.PLAYER -> listOf("Обложка", "Рамка", "Украшения", "Фон", "Кнопки", "Прогресс")
        EditorCategory.LYRICS -> listOf("Размер", "Насыщенность", "Трекинг", "Свечение")
        EditorCategory.NAVIGATION -> listOf("Капсула", "Подписи")
        EditorCategory.MATERIAL -> listOf("Поверхности")
        EditorCategory.COMPONENTS -> listOf("Слайдеры", "Толщина")
        EditorCategory.MOTION -> listOf("Переходы", "Вибрация", "Живой шрифт")
        EditorCategory.PRESS -> listOf("Отклик", "Сила")
        EditorCategory.ATMOSPHERE -> listOf("Тон и края", "Туман", "Частицы", "Узор")
    }
    val safeSub = subTab.coerceIn(0, subTabs.lastIndex)

    Column(Modifier.fillMaxWidth()) {
        // Sub-tabs row + Reset button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            ) {
                subTabs.forEachIndexed { idx, label ->
                    val active = idx == safeSub
                    Text(
                        text = label,
                        fontSize = 13.5.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) Color.White else DockMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { subTab = idx }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DockSurface)
                    .clickable(onClick = onResetCategory)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(13.dp))
                Text("Сбросить", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(6.dp))

        // Interactive controls content box (fixed comfortable height so preview never jumps)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            when (category) {
                EditorCategory.QUICK -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("AUTO" to "Как в системе", "DARK" to "Тёмная", "LIGHT" to "Светлая"),
                        selected = config.themeMode,
                        onSelect = { onChange(config.copy(themeMode = it)) },
                    )
                    1 -> SwatchRow(BgSwatches, config.bgColorArgb) { onChange(config.copy(bgColorArgb = it)) }
                    2 -> SwatchRow(TextSwatches, config.textColorArgb) { onChange(config.copy(textColorArgb = it)) }
                    3 -> SwatchRow(AccentSwatches, config.accentColorArgb) { onChange(config.copy(accentColorArgb = it, chameleonCover = false)) }
                    else -> FontPresetRow(config.fontPreset) { onChange(config.copy(fontPreset = it)) }
                }

                EditorCategory.COLOR -> when (safeSub) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OptionChipRow(
                            items = listOf("AUTO" to "Обе", "DARK" to "Только тёмная", "LIGHT" to "Только светлая"),
                            selected = config.themeMode,
                            onSelect = { onChange(config.copy(themeMode = it)) },
                        )
                        ToggleChip(
                            label = "Хамелеон (акцент из обложки)",
                            checked = config.chameleonCover,
                            onToggle = { onChange(config.copy(chameleonCover = !config.chameleonCover)) },
                        )
                    }
                    1 -> SwatchRow(BgSwatches, config.bgColorArgb) { onChange(config.copy(bgColorArgb = it)) }
                    2 -> SwatchRow(SurfaceSwatches, config.surfaceColorArgb) { onChange(config.copy(surfaceColorArgb = it)) }
                    3 -> SwatchRow(TextSwatches, config.textColorArgb) { onChange(config.copy(textColorArgb = it)) }
                    else -> SwatchRow(AccentSwatches, config.accentColorArgb) { onChange(config.copy(accentColorArgb = it, chameleonCover = false)) }
                }

                EditorCategory.FONT -> when (safeSub) {
                    0 -> FontPresetRow(config.fontPreset) { onChange(config.copy(fontPreset = it)) }
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChipRow(
                            items = listOf("500" to "Средний", "600" to "Полужирный", "700" to "Жирный", "900" to "Ультра"),
                            selected = config.headingWeight.toString(),
                            onSelect = { onChange(config.copy(headingWeight = it.toInt())) },
                        )
                        OptionChipRow(
                            items = listOf("300" to "Тонкий текст", "400" to "Обычный текст", "500" to "Плотный текст"),
                            selected = config.textWeight.toString(),
                            onSelect = { onChange(config.copy(textWeight = it.toInt())) },
                        )
                    }
                    2 -> LabeledSlider(
                        title = "Трекинг",
                        valueLabel = if (config.letterSpacingPercent == 0) "Обычный" else "${if (config.letterSpacingPercent > 0) "+" else ""}${config.letterSpacingPercent}%",
                        value = config.letterSpacingPercent.toFloat(),
                        range = -6f..20f,
                        onValueChange = { onChange(config.copy(letterSpacingPercent = it.roundToInt())) },
                    )
                    else -> ToggleChip(
                        label = "ЗАГЛАВНЫЕ ЗАГОЛОВКИ",
                        checked = config.uppercaseHeadings,
                        onToggle = { onChange(config.copy(uppercaseHeadings = !config.uppercaseHeadings)) },
                    )
                }

                EditorCategory.BACKGROUND -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("SOLID" to "Сплошной", "GRADIENT" to "Градиент", "IMAGE" to "Из галереи"),
                        selected = config.bgStyle,
                        onSelect = { style ->
                            if (style == "IMAGE" && config.bgImagePath.isBlank()) {
                                onPickBackgroundImage()
                            } else {
                                onChange(config.copy(bgStyle = style))
                            }
                        },
                    )
                    1 -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .clickable(onClick = onPickBackgroundImage)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Icon(Icons.Rounded.Image, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Text("Выбрать фото", color = Color.Black, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        if (config.bgImagePath.isNotBlank()) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DockSurface)
                                    .clickable { onChange(config.copy(bgStyle = "SOLID", bgImagePath = "")) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Text("Убрать", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledSlider(
                            title = "Размытие",
                            valueLabel = "${(config.bgBlur * 100).roundToInt()}%",
                            value = config.bgBlur,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(bgBlur = it)) },
                        )
                        LabeledSlider(
                            title = "Затемнение",
                            valueLabel = "${(config.bgDim * 100).roundToInt()}%",
                            value = config.bgDim,
                            range = 0f..0.85f,
                            onValueChange = { onChange(config.copy(bgDim = it)) },
                        )
                    }
                }

                EditorCategory.AURA -> when (safeSub) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleChip(
                            label = "Свечение сверху",
                            checked = config.auraEnabled,
                            onToggle = { onChange(config.copy(auraEnabled = !config.auraEnabled)) },
                        )
                        LabeledSlider(
                            title = "Сила ауры",
                            valueLabel = "${(config.auraIntensity * 100).roundToInt()}%",
                            value = config.auraIntensity,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(auraIntensity = it, auraEnabled = it > 0.02f)) },
                        )
                    }
                    else -> SwatchRow(AccentSwatches, config.auraColorArgb) { onChange(config.copy(auraColorArgb = it, auraEnabled = true)) }
                }

                EditorCategory.SHAPE -> when (safeSub) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledSlider(
                            title = "Обложки",
                            valueLabel = "${config.coverRadiusDp} dp",
                            value = config.coverRadiusDp.toFloat(),
                            range = 0f..32f,
                            onValueChange = { onChange(config.copy(coverRadiusDp = it.roundToInt())) },
                        )
                        LabeledSlider(
                            title = "Карточки и кнопки",
                            valueLabel = "${config.cardRadiusDp} dp",
                            value = config.cardRadiusDp.toFloat(),
                            range = 4f..32f,
                            onValueChange = {
                                val v = it.roundToInt()
                                onChange(config.copy(cardRadiusDp = v, buttonRadiusDp = v))
                            },
                        )
                    }
                    1 -> LabeledSlider(
                        title = "Глубина теней",
                        valueLabel = "${(config.shadowStrength * 100).roundToInt()}%",
                        value = config.shadowStrength,
                        range = 0f..1f,
                        onValueChange = { onChange(config.copy(shadowStrength = it)) },
                    )
                    else -> OptionChipRow(
                        items = listOf("LINE" to "Линия", "DOTS" to "Точки", "NONE" to "Ничего"),
                        selected = config.dividerStyle,
                        onSelect = { onChange(config.copy(dividerStyle = it)) },
                    )
                }

                EditorCategory.SIZES -> when (safeSub) {
                    0 -> LabeledSlider(
                        title = "Размер текста",
                        valueLabel = "${config.textScalePercent}%",
                        value = config.textScalePercent.toFloat(),
                        range = 85f..120f,
                        onValueChange = { onChange(config.copy(textScalePercent = it.roundToInt())) },
                    )
                    1 -> LabeledSlider(
                        title = "Плотность",
                        valueLabel = when {
                            config.densityPercent < 95 -> "Компактно ${config.densityPercent}%"
                            config.densityPercent > 108 -> "Просторно ${config.densityPercent}%"
                            else -> "Обычная ${config.densityPercent}%"
                        },
                        value = config.densityPercent.toFloat(),
                        range = 85f..125f,
                        onValueChange = { onChange(config.copy(densityPercent = it.roundToInt())) },
                    )
                    else -> LabeledSlider(
                        title = "Высота строк",
                        valueLabel = "${config.rowHeightPercent}%",
                        value = config.rowHeightPercent.toFloat(),
                        range = 85f..130f,
                        onValueChange = { onChange(config.copy(rowHeightPercent = it.roundToInt())) },
                    )
                }

                EditorCategory.HOME -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("FULLSCREEN" to "Весь экран", "FULL" to "Полный", "COMPACT" to "Компактный", "NONE" to "Без героя"),
                        selected = config.homeHeroStyle,
                        onSelect = { onChange(config.copy(homeHeroStyle = it)) },
                    )
                    else -> ToggleChip(
                        label = "Показывать приветствие",
                        checked = config.showGreeting,
                        onToggle = { onChange(config.copy(showGreeting = !config.showGreeting)) },
                    )
                }

                EditorCategory.LIBRARY -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("LIST" to "Список", "GRID" to "Сетка"),
                        selected = config.libraryLayout,
                        onSelect = { onChange(config.copy(libraryLayout = it)) },
                    )
                    else -> OptionChipRow(
                        items = listOf("SMALL" to "Малые", "NORMAL" to "Обычные", "LARGE" to "Крупные"),
                        selected = config.libraryCardSize,
                        onSelect = { onChange(config.copy(libraryCardSize = it)) },
                    )
                }

                EditorCategory.MINI_PLAYER -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("CAPSULE" to "Капсула", "BAR" to "Полоса", "ISLAND" to "Остров", "WITH_NAV" to "С навигацией"),
                        selected = config.miniPlayerShape,
                        onSelect = { onChange(config.copy(miniPlayerShape = it)) },
                    )
                    1 -> OptionChipRow(
                        items = listOf("SOLID" to "Сплошной", "GLASS" to "Стекло", "COVER_TINT" to "Тон обложки", "COVER" to "Обложка"),
                        selected = config.miniPlayerBg,
                        onSelect = { onChange(config.copy(miniPlayerBg = it)) },
                    )
                    else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleChip("Прогресс-бар", config.miniPlayerProgress) {
                            onChange(config.copy(miniPlayerProgress = !config.miniPlayerProgress))
                        }
                        ToggleChip("Свайп-переключение", config.miniPlayerSwipeSkip) {
                            onChange(config.copy(miniPlayerSwipeSkip = !config.miniPlayerSwipeSkip))
                        }
                    }
                }

                EditorCategory.PLAYER -> when (safeSub) {
                    0 -> LabeledSlider(
                        title = "Размер обложки",
                        valueLabel = "${(config.playerCoverScale * 100).roundToInt()}%",
                        value = config.playerCoverScale,
                        range = 0.54f..0.84f,
                        onValueChange = { onChange(config.copy(playerCoverScale = it)) },
                    )
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChipRow(
                            items = listOf("NONE" to "Нет", "THIN" to "Тонкая", "GLOW" to "Неон", "DOUBLE" to "Двойная"),
                            selected = config.playerCoverFrame,
                            onSelect = { onChange(config.copy(playerCoverFrame = it)) },
                        )
                        if (config.playerCoverFrame != "NONE") {
                            LabeledSlider(
                                title = "Толщина рамки",
                                valueLabel = "${config.playerCoverFrameWidth} dp",
                                value = config.playerCoverFrameWidth.toFloat(),
                                range = 1f..6f,
                                onValueChange = { onChange(config.copy(playerCoverFrameWidth = it.roundToInt())) },
                            )
                        }
                    }
                    2 -> OptionChipRow(
                        items = listOf("NONE" to "Нет", "SPARKLES" to "Искры", "HEARTS" to "Сердца", "SNOW" to "Снег", "NEON" to "Неон"),
                        selected = config.playerCoverDecor,
                        onSelect = { onChange(config.copy(playerCoverDecor = it)) },
                    )
                    3 -> OptionChipRow(
                        items = listOf("NONE" to "Нет", "TINT" to "Тон", "COMBINED" to "Комбо", "COVER" to "Обложка", "COLOR" to "Цвет"),
                        selected = config.playerBackdrop,
                        onSelect = { onChange(config.copy(playerBackdrop = it)) },
                    )
                    4 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChipRow(
                            items = listOf("CIRCLE" to "Круг", "SQUARE" to "Квадрат", "PLAIN" to "Без фона"),
                            selected = config.playerPlayShape,
                            onSelect = { onChange(config.copy(playerPlayShape = it)) },
                        )
                        OptionChipRow(
                            items = listOf("START" to "Слева", "CENTER" to "По центру", "END" to "Справа"),
                            selected = config.playerTitleAlign,
                            onSelect = { onChange(config.copy(playerTitleAlign = it)) },
                        )
                    }
                    else -> OptionChipRow(
                        items = listOf(
                            "DEFAULT" to "Классика",
                            "PLAIN" to "Тонкий",
                            "SMOOTH" to "Плавный",
                            "M3_EXPRESSIVE" to "Волна",
                            "FLOW" to "Поток",
                            "BARS" to "Полосы",
                            "M3_EXPRESSIVE_LINE" to "Живой",
                        ),
                        selected = config.playerSeekStyle,
                        onSelect = { onChange(config.copy(playerSeekStyle = it)) },
                    )
                }

                EditorCategory.LYRICS -> when (safeSub) {
                    0 -> LabeledSlider(
                        title = "Размер текста песен",
                        valueLabel = "${config.lyricsSizeSp} sp",
                        value = config.lyricsSizeSp.toFloat(),
                        range = 18f..34f,
                        onValueChange = { onChange(config.copy(lyricsSizeSp = it.roundToInt())) },
                    )
                    1 -> OptionChipRow(
                        items = listOf("500" to "Средний", "600" to "Полужирный", "700" to "Жирный"),
                        selected = config.lyricsWeight.toString(),
                        onSelect = { onChange(config.copy(lyricsWeight = it.toInt())) },
                    )
                    2 -> LabeledSlider(
                        title = "Трекинг строк",
                        valueLabel = if (config.lyricsTracking == 0) "Обычный" else "${if (config.lyricsTracking > 0) "+" else ""}${config.lyricsTracking}%",
                        value = config.lyricsTracking.toFloat(),
                        range = -4f..14f,
                        onValueChange = { onChange(config.copy(lyricsTracking = it.roundToInt())) },
                    )
                    else -> ToggleChip("Подсветка активной строки", config.lyricsGlow) {
                        onChange(config.copy(lyricsGlow = !config.lyricsGlow))
                    }
                }

                EditorCategory.NAVIGATION -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("PILL" to "Капсула", "GLASS" to "Стекло", "FLAT" to "Полоса"),
                        selected = config.navCapsuleStyle,
                        onSelect = { onChange(config.copy(navCapsuleStyle = it)) },
                    )
                    else -> ToggleChip("Подписи под иконками", config.navShowLabels) {
                        onChange(config.copy(navShowLabels = !config.navShowLabels))
                    }
                }

                EditorCategory.MATERIAL -> OptionChipRow(
                    items = listOf("FLAT" to "Плоский", "GLASS" to "Стекло", "PAPER" to "Бумага", "METAL" to "Металл"),
                    selected = config.surfaceMaterial,
                    onSelect = { onChange(config.copy(surfaceMaterial = it)) },
                )

                EditorCategory.COMPONENTS -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("CIRCLE" to "Круг", "BAR" to "Черта", "NONE" to "Без бегунка"),
                        selected = config.sliderThumb,
                        onSelect = { onChange(config.copy(sliderThumb = it)) },
                    )
                    else -> LabeledSlider(
                        title = "Толщина ползунка",
                        valueLabel = "${config.sliderThicknessDp} dp",
                        value = config.sliderThicknessDp.toFloat(),
                        range = 2f..10f,
                        onValueChange = { onChange(config.copy(sliderThicknessDp = it.roundToInt())) },
                    )
                }

                EditorCategory.MOTION -> when (safeSub) {
                    0 -> OptionChipRow(
                        items = listOf("SLIDE" to "Сдвиг", "FADE" to "Растворение", "SCALE" to "Масштаб", "COVER" to "Из обложки"),
                        selected = config.transitionStyle,
                        onSelect = { onChange(config.copy(transitionStyle = it)) },
                    )
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val haptic = LocalHapticFeedback.current
                        OptionChipRow(
                            items = listOf("SYSTEM" to "Как в системе", "CRISP" to "Чёткая", "SOFT" to "Мягкая", "MUTED" to "Глухая", "OFF" to "Нет"),
                            selected = config.hapticStyle,
                            onSelect = {
                                onChange(config.copy(hapticStyle = it))
                                if (it != "OFF") haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                        )
                        ToggleChip("Щелчки при перемотке", config.seekHapticTicks) {
                            onChange(config.copy(seekHapticTicks = !config.seekHapticTicks))
                        }
                    }
                    else -> OptionChipRow(
                        items = listOf("NORMAL" to "Обычный", "VOLUME" to "От громкости", "BREATHE" to "Дыхание"),
                        selected = config.livingFont,
                        onSelect = { onChange(config.copy(livingFont = it)) },
                    )
                }

                EditorCategory.PRESS -> when (safeSub) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OptionChipRow(
                            items = listOf("NORMAL" to "Как обычно", "PRESS_IN" to "Вдавить", "SQUISH" to "Сплющить", "SPRING" to "Пружина", "FLASH" to "Вспышка"),
                            selected = config.pressEffect,
                            onSelect = { onChange(config.copy(pressEffect = it)) },
                        )
                        PressTestButton(effect = config.pressEffect, strength = config.pressStrength)
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LabeledSlider(
                            title = "Сила отклика",
                            valueLabel = if (config.pressStrength > 0.7f) "Сильнее" else if (config.pressStrength < 0.35f) "Мягче" else "Обычно",
                            value = config.pressStrength,
                            range = 0.2f..1f,
                            onValueChange = { onChange(config.copy(pressStrength = it)) },
                        )
                        PressTestButton(effect = config.pressEffect, strength = config.pressStrength)
                    }
                }

                EditorCategory.ATMOSPHERE -> when (safeSub) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledSlider(
                            title = "Тёмные края",
                            valueLabel = "${(config.vignetteStrength * 100).roundToInt()}%",
                            value = config.vignetteStrength,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(vignetteStrength = it)) },
                        )
                        LabeledSlider(
                            title = "Дымка",
                            valueLabel = "${(config.hazeStrength * 100).roundToInt()}%",
                            value = config.hazeStrength,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(hazeStrength = it)) },
                        )
                    }
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabeledSlider(
                            title = "Туман",
                            valueLabel = if (config.fogStrength < 0.02f) "Нет" else "${(config.fogStrength * 100).roundToInt()}%",
                            value = config.fogStrength,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(fogStrength = it)) },
                        )
                        LabeledSlider(
                            title = "Горизонт",
                            valueLabel = if (config.horizonGlow < 0.02f) "Нет" else "${(config.horizonGlow * 100).roundToInt()}%",
                            value = config.horizonGlow,
                            range = 0f..1f,
                            onValueChange = { onChange(config.copy(horizonGlow = it)) },
                        )
                    }
                    2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChipRow(
                            items = listOf("NONE" to "Нет", "SNOW" to "Снег", "SPARKS" to "Искры", "RAIN" to "Капли", "STARS" to "Звёзды"),
                            selected = config.particlesKind,
                            onSelect = { onChange(config.copy(particlesKind = it)) },
                        )
                        if (config.particlesKind != "NONE") {
                            LabeledSlider(
                                title = "Густота частиц",
                                valueLabel = "${(config.particlesDensity * 100).roundToInt()}%",
                                value = config.particlesDensity,
                                range = 0.1f..1f,
                                onValueChange = { onChange(config.copy(particlesDensity = it)) },
                            )
                        }
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChipRow(
                            items = listOf("NONE" to "Нет", "DOTS" to "Точки", "WAVES" to "Волны", "STROKES" to "Штрихи"),
                            selected = config.patternKind,
                            onSelect = { onChange(config.copy(patternKind = it)) },
                        )
                        if (config.patternKind != "NONE") {
                            LabeledSlider(
                                title = "Плотность узора",
                                valueLabel = "${(config.patternDensity * 100).roundToInt()}%",
                                value = config.patternDensity,
                                range = 0.1f..1f,
                                onValueChange = { onChange(config.copy(patternDensity = it)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(colors: List<Int>, selected: Int, onPick: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
        colors.forEach { argb ->
            val on = argb == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (argb == 0) DockSurface else Color(argb))
                    .border(
                        width = if (on) 2.5.dp else 1.dp,
                        color = if (on) Color.White else Color.White.copy(alpha = 0.2f),
                        shape = CircleShape,
                    )
                    .clickable { onPick(argb) },
            ) {
                when {
                    argb == 0 -> Icon(Icons.Rounded.AutoAwesome, null, tint = if (on) Color.White else DockMuted, modifier = Modifier.size(18.dp))
                    on -> {
                        val tickColor = if (Color(argb).toArgb() == Color.White.toArgb() || argb == 0xFFF6F6F9.toInt() || argb == 0xFFF3EFE6.toInt() || argb == 0xFFEBE6DC.toInt()) Color.Black else Color.White
                        Icon(Icons.Rounded.Check, null, tint = tickColor, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FontPresetRow(selected: String, onPick: (String) -> Unit) {
    val fonts = listOf(
        Triple("INTER", "Inter", FontFamily.SansSerif),
        Triple("CLAUDE", "Serif", ClaudeSerif),
        Triple("MONO", "Mono", FontFamily.Monospace),
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
        fonts.forEach { (id, label, family) ->
            val on = id == selected
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (on) Color.White else DockSurface)
                    .clickable { onPick(id) }
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            ) {
                Text("Aa", fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (on) Color.Black else Color.White)
                Text(label, fontFamily = family, fontSize = 12.sp, color = if (on) Color.Black.copy(alpha = 0.7f) else DockMuted)
            }
        }
    }
}

@Composable
private fun OptionChipRow(
    items: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
        items.forEach { (id, label) ->
            val on = id == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (on) Color.White else DockSurface)
                    .clickable { onSelect(id) }
                    .padding(horizontal = 15.dp, vertical = 10.dp),
            ) {
                Text(
                    text = label,
                    fontSize = 13.5.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) Color.Black else Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ToggleChip(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) Color.White else DockSurface)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (checked) OrangeDot else DockMuted.copy(alpha = 0.5f)),
        )
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
            color = if (checked) Color.Black else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LabeledSlider(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(title, fontSize = 13.sp, color = DockMuted)
            Text(valueLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f),
            ),
            modifier = Modifier.fillMaxWidth().height(34.dp),
        )
    }
}

@Composable
private fun PressTestButton(effect: String, strength: Float) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scaleX by animateFloatAsState(
        targetValue = when {
            !pressed -> 1f
            effect == "PRESS_IN" -> 1f - 0.08f * strength
            effect == "SQUISH" -> 1f + 0.08f * strength
            effect == "SPRING" -> 1f - 0.12f * strength
            else -> 0.98f
        },
        animationSpec = spring(dampingRatio = if (effect == "SPRING") Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy),
        label = "pressX",
    )
    val scaleY by animateFloatAsState(
        targetValue = when {
            !pressed -> 1f
            effect == "PRESS_IN" -> 1f - 0.08f * strength
            effect == "SQUISH" -> 1f - 0.14f * strength
            effect == "SPRING" -> 1f - 0.12f * strength
            else -> 0.98f
        },
        animationSpec = spring(dampingRatio = if (effect == "SPRING") Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy),
        label = "pressY",
    )
    val bg = if (pressed && effect == "FLASH") Color.White else DockSurface
    val fg = if (pressed && effect == "FLASH") Color.Black else Color.White
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
    ) {
        Text("Нажми", color = fg, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}
