package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SizeCategory(
    val id: String,
    val label: String,
    val defaultValue: Float,
    val minValue: Float,
    val maxValue: Float,
    val snapThreshold: Float,
    val isDp: Boolean,
    val lowStatus: String,
    val defaultStatus: String,
    val highStatus: String,
) {
    TEXT("text", "Текст", 1.00f, 0.85f, 1.30f, 0.015f, false, "Меньше", "Обычный", "Крупнее"),
    DENSITY("density", "Плотность", 1.00f, 0.80f, 1.20f, 0.015f, false, "Компактно", "Обычно", "Просторно"),
    ROWS("rows", "Строки", 1.00f, 0.85f, 1.20f, 0.015f, false, "Ниже", "Обычные", "Выше"),
    COVERS("covers", "Обложки в списках", 1.00f, 0.80f, 1.25f, 0.015f, false, "Меньше", "Обычные", "Крупнее"),
    ICONS("icons", "Иконки", 2.00f, 1.50f, 3.00f, 0.03f, true, "Тоньше", "Обычные", "Жирнее"),
}

private val SizeMuted = Color(0xFF8E8E93)
private val SizeOrange = Color(0xFFE85A2A)
private val SizePanelBg = Color(0xFF0D0D0E)

fun GeneAppearance.sizeValue(cat: SizeCategory): Float = when (cat) {
    SizeCategory.TEXT -> textScale
    SizeCategory.DENSITY -> density
    SizeCategory.ROWS -> rowHeightScale
    SizeCategory.COVERS -> coverListScale
    SizeCategory.ICONS -> iconStrokeWidthDp
}

fun withSizeValue(a: GeneAppearance, cat: SizeCategory, value: Float): GeneAppearance = when (cat) {
    SizeCategory.TEXT -> a.copy(textScale = value.coerceIn(cat.minValue, cat.maxValue))
    SizeCategory.DENSITY -> a.copy(density = value.coerceIn(cat.minValue, cat.maxValue))
    SizeCategory.ROWS -> a.copy(rowHeightScale = value.coerceIn(cat.minValue, cat.maxValue))
    SizeCategory.COVERS -> a.copy(coverListScale = value.coerceIn(cat.minValue, cat.maxValue))
    SizeCategory.ICONS -> a.copy(iconStrokeWidthDp = value.coerceIn(cat.minValue, cat.maxValue))
}

fun resetAllSizeTokens(a: GeneAppearance): GeneAppearance {
    val d = GeneAppearance()
    return a.copy(
        textScale = d.textScale,
        density = d.density,
        rowHeightScale = d.rowHeightScale,
        coverListScale = d.coverListScale,
        iconStrokeWidthDp = d.iconStrokeWidthDp,
    )
}

fun isSizeCategoryModified(a: GeneAppearance, cat: SizeCategory): Boolean =
    abs(a.sizeValue(cat) - cat.defaultValue) > 0.002f

fun hasAnySizeModified(a: GeneAppearance): Boolean =
    SizeCategory.entries.any { isSizeCategoryModified(a, it) }

private fun formatSizeValue(cat: SizeCategory, value: Float): String =
    if (cat.isDp) {
        String.format(Locale.US, "%.2f dp", value)
    } else {
        "${(value * 100f).roundToInt()}%"
    }

private fun statusLabel(cat: SizeCategory, value: Float): String {
    val eps = if (cat.isDp) 0.015f else 0.006f
    return when {
        abs(value - cat.defaultValue) <= eps -> cat.defaultStatus
        value < cat.defaultValue -> cat.lowStatus
        else -> cat.highStatus
    }
}

@Composable
fun AppearanceSizesTab(
    draft: GeneAppearance,
    activeCategory: SizeCategory,
    onSelectCategory: (SizeCategory) -> Unit,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
    onResetSizes: () -> Unit,
) {
    val currentDraft by rememberUpdatedState(draft)
    val rowState = rememberLazyListState()
    val anyModified = remember(draft) { hasAnySizeModified(draft) }

    LaunchedEffect(activeCategory) {
        val idx = SizeCategory.entries.indexOf(activeCategory)
        if (idx >= 0) rowState.animateScrollToItem(idx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp),
    ) {
        // 1. Top horizontally scrollable category strip + sliding gradient "↻ Сбросить" button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = if (anyModified) 108.dp else 16.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(SizeCategory.entries, key = { it.id }) { cat ->
                    val selected = cat == activeCategory
                    val modified = remember(draft, cat) { isSizeCategoryModified(draft, cat) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectCategory(cat) }
                            .padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = cat.label,
                            color = if (selected) Color.White else SizeMuted,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        if (modified) {
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(SizeOrange),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = anyModified,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(140)),
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.28f to SizePanelBg.copy(alpha = 0.94f),
                                    1.0f to SizePanelBg,
                                ),
                            ),
                        )
                        .padding(start = 22.dp, end = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onResetSizes() }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        val resetTint = Color.White.copy(alpha = 0.65f)
                        EditorResetIcon(tint = resetTint, size = 14.dp)
                        Text(
                            text = "Сбросить",
                            color = resetTint,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 2. Unified slider block with smooth cross-fade when switching categories
        AnimatedContent(
            targetState = activeCategory,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "sizes_category_workspace",
        ) { cat ->
            val value = currentDraft.sizeValue(cat).coerceIn(cat.minValue, cat.maxValue)
            UnifiedSizeSliderBlock(
                category = cat,
                value = value,
                onValueChange = { nextVal ->
                    onUpdateAppearance(
                        withSizeValue(currentDraft, cat, nextVal),
                        "size_${cat.id}",
                    )
                },
            )
        }
    }
}

@Composable
private fun UnifiedSizeSliderBlock(
    category: SizeCategory,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    val latestOnChange by rememberUpdatedState(onValueChange)
    val density = LocalDensity.current
    var isDragging by remember(category) { mutableStateOf(false) }
    var showBubble by remember(category) { mutableStateOf(false) }
    var bubbleTick by remember(category) { mutableIntStateOf(0) }
    var bubbleWidthPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(isDragging, bubbleTick) {
        if (isDragging) {
            showBubble = true
        } else if (showBubble) {
            delay(950L)
            showBubble = false
        }
    }

    val bubbleAlpha by animateFloatAsState(
        targetValue = if (showBubble) 1f else 0f,
        animationSpec = tween(durationMillis = if (showBubble) 120 else 220),
        label = "size_bubble_alpha",
    )

    val range = (category.maxValue - category.minValue).coerceAtLeast(0.001f)
    val defaultFraction = ((category.defaultValue - category.minValue) / range).coerceIn(0f, 1f)
    val valueFraction = ((value - category.minValue) / range).coerceIn(0f, 1f)

    fun quantize(raw: Float): Float {
        val snapped = if (abs(raw - category.defaultValue) <= category.snapThreshold) {
            category.defaultValue
        } else {
            raw
        }
        return if (category.isDp) {
            ((snapped * 100f).roundToInt() / 100f).coerceIn(category.minValue, category.maxValue)
        } else {
            ((snapped * 100f).roundToInt() / 100f).coerceIn(category.minValue, category.maxValue)
        }
    }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 4.dp),
    ) {
        // Header: Left = Category label (#8E8E93), Right = Dynamic qualitative status (#FFFFFF)
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = category.label,
                color = SizeMuted,
                fontSize = 13.5.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            Text(
                text = statusLabel(category, value),
                color = Color.White,
                fontSize = 13.5.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }

        Spacer(Modifier.height(6.dp))

        // Track + Default Notch + Floating numeric badge directly above thumb
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            val totalWidthPx = with(density) { maxWidth.toPx() }
            val padPx = with(density) { 10.dp.toPx() }
            val usablePx = (totalWidthPx - padPx * 2f).coerceAtLeast(1f)
            val thumbXPx = padPx + valueFraction * usablePx
            val maxOffsetPx = (totalWidthPx - bubbleWidthPx).coerceAtLeast(0f)
            val bubbleXPx = (thumbXPx - bubbleWidthPx / 2f).coerceIn(0f, maxOffsetPx).roundToInt()

            // Floating numeric readout pill (% or dp) tracking thumb
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(bubbleXPx, 0) }
                    .onSizeChanged { bubbleWidthPx = it.width }
                    .graphicsLayer { alpha = bubbleAlpha }
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF232327))
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = formatSizeValue(category, value),
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Track + Notch + White Thumb
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(34.dp)
                    .pointerInput(category) {
                        fun emitAt(x: Float) {
                            if (size.width <= 0) return
                            val pad = 10.dp.toPx()
                            val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                            val t = ((x - pad) / usable).coerceIn(0f, 1f)
                            latestOnChange(quantize(category.minValue + t * range))
                        }
                        detectTapGestures { pos ->
                            emitAt(pos.x)
                            showBubble = true
                            bubbleTick++
                        }
                    }
                    .pointerInput(category) {
                        fun emitAt(x: Float) {
                            if (size.width <= 0) return
                            val pad = 10.dp.toPx()
                            val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                            val t = ((x - pad) / usable).coerceIn(0f, 1f)
                            latestOnChange(quantize(category.minValue + t * range))
                        }
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                isDragging = true
                                emitAt(start.x)
                            },
                            onDragEnd = {
                                isDragging = false
                                bubbleTick++
                            },
                            onDragCancel = {
                                isDragging = false
                                bubbleTick++
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                emitAt(change.position.x)
                            },
                        )
                    },
            ) {
                val pad = 10.dp.toPx()
                val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                val cy = size.height / 2f
                val trackStroke = 2.dp.toPx()
                val defaultX = pad + defaultFraction * usable
                val thumbX = pad + valueFraction * usable

                // Thin track rail: rgba(255, 255, 255, 0.25)
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(pad, cy),
                    end = Offset(pad + usable, cy),
                    strokeWidth = trackStroke,
                    cap = StrokeCap.Round,
                )
                // Vertical default tick (~12dp height, 1dp width)
                val halfTick = 6.dp.toPx()
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(defaultX, cy - halfTick),
                    end = Offset(defaultX, cy + halfTick),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                // Active white segment between default mark and thumb
                drawLine(
                    color = Color.White,
                    start = Offset(defaultX, cy),
                    end = Offset(thumbX, cy),
                    strokeWidth = trackStroke,
                    cap = StrokeCap.Round,
                )
                // Large round white thumb (~18dp)
                drawCircle(
                    color = Color.White,
                    radius = 9.dp.toPx(),
                    center = Offset(thumbX, cy),
                )
            }
        }
    }
}
