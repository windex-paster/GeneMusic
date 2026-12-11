package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

private const val MATRIX_ROWS = 5
private const val MATRIX_COLS = 19
private val MatrixRowLightness = floatArrayOf(0.92f, 0.74f, 0.55f, 0.35f, 0.14f)
private val NeutralRowLightness = floatArrayOf(1.00f, 0.78f, 0.54f, 0.30f, 0.07f)

// 19 spectrum hues from red -> orange -> yellow -> olive -> green -> teal -> cyan -> blue -> purple -> pink
private val SpectrumHues = floatArrayOf(
    0f, 15f, 28f, 44f, 60f, 82f, 112f, 140f, 165f, 184f,
    202f, 220f, 242f, 266f, 286f, 306f, 326f, 342f, 354f,
)

private val ColorMuted = Color(0xFF8E8E93)
private val ColorOrangeDot = Color(0xFFE85A2A)
private val SwatchBorderColor = Color.White.copy(alpha = 0.18f)

private fun matrixColorAt(hueDegrees: Float, row: Int, col: Int): Color {
    val r = row.coerceIn(0, MATRIX_ROWS - 1)
    val c = col.coerceIn(0, MATRIX_COLS - 1)
    if (c == 0) {
        return hslToColor(0f, 0f, NeutralRowLightness[r])
    }
    val sat = (c / (MATRIX_COLS - 1).toFloat()).pow(0.95f).coerceIn(0.06f, 1f)
    val light = MatrixRowLightness[r]
    return hslToColor(hueDegrees, sat, light)
}

private fun nearestMatrixCoords(color: Color): Triple<Int, Int, Int> {
    val hsl = rgbToHsl(color)
    var bestHueIdx = 1
    var bestHueDist = Float.MAX_VALUE
    for (i in SpectrumHues.indices) {
        val rawDist = abs(SpectrumHues[i] - hsl.h)
        val dist = minOf(rawDist, 360f - rawDist)
        if (dist < bestHueDist) {
            bestHueDist = dist
            bestHueIdx = i
        }
    }
    val col = if (hsl.s < 0.04f) {
        0
    } else {
        (hsl.s.pow(1f / 0.95f) * (MATRIX_COLS - 1)).roundToInt().coerceIn(1, MATRIX_COLS - 1)
    }
    val lightTable = if (col == 0) NeutralRowLightness else MatrixRowLightness
    var bestRow = 2
    var bestRowDist = Float.MAX_VALUE
    for (r in lightTable.indices) {
        val d = abs(lightTable[r] - hsl.l)
        if (d < bestRowDist) {
            bestRowDist = d
            bestRow = r
        }
    }
    return Triple(bestHueIdx, bestRow, col)
}

@Composable
fun AppearanceColorTab(
    draft: GeneAppearance,
    isDarkNow: Boolean,
    activeSubCategory: ColorSubCategory,
    editingToken: ColorToken?,
    highlightedToken: ColorToken?,
    inspectorActive: Boolean,
    onSelectSubCategory: (ColorSubCategory) -> Unit,
    onToggleInspector: () -> Unit,
    onOpenTokenPicker: (ColorToken) -> Unit,
    onCloseTokenPicker: () -> Unit,
    onPickColor: (ColorToken, Int) -> Unit,
    onUnlockToken: (ColorToken) -> Unit,
) {
    val subRowState = rememberLazyListState()
    val swatchRowState = rememberLazyListState()
    val lockedSet = remember(draft.lockedColorTokens) { ColorToken.lockedSet(draft) }

    LaunchedEffect(activeSubCategory) {
        val idx = ColorSubCategory.entries.indexOf(activeSubCategory)
        if (idx >= 0) subRowState.animateScrollToItem(idx)
    }

    LaunchedEffect(activeSubCategory, highlightedToken) {
        val target = highlightedToken?.takeIf { it.subCategory == activeSubCategory } ?: return@LaunchedEffect
        val list = ColorToken.forSubCategory(activeSubCategory)
        val tokenIdx = list.indexOf(target)
        if (tokenIdx >= 0) {
            // Item 0 is "Найти", so token sits at index tokenIdx + 1
            swatchRowState.animateScrollToItem(tokenIdx + 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        // 1. Top horizontally scrollable subcategory text strip
        LazyRow(
            state = subRowState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(ColorSubCategory.entries, key = { it.id }) { sub ->
                val selected = sub == activeSubCategory
                val hasChanges = remember(draft, sub) { ColorToken.hasModifiedInSubCategory(draft, sub) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelectSubCategory(sub) }
                        .padding(vertical = 4.dp),
                ) {
                    Text(
                        text = sub.label,
                        color = if (selected) Color.White else ColorMuted,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                    if (hasChanges) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(ColorOrangeDot),
                        )
                    }
                }
            }
        }

        // 2. Smooth cross-fade between Token Swatches Row and Inline Color Picker
        AnimatedContent(
            targetState = editingToken,
            transitionSpec = {
                (fadeIn(tween(190))) togetherWith (fadeOut(tween(150)))
            },
            label = "color_tab_mode",
        ) { pickedToken ->
            if (pickedToken == null) {
                val tokens = remember(activeSubCategory) { ColorToken.forSubCategory(activeSubCategory) }
                LazyRow(
                    state = swatchRowState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // First item in EVERY category: Eyedropper ("Найти")
                    item(key = "find_${activeSubCategory.id}") {
                        InspectorFindItem(
                            active = inspectorActive,
                            onClick = onToggleInspector,
                        )
                    }
                    // Category color swatches (~52dp)
                    items(tokens, key = { it.id }) { token ->
                        val color = token.resolvedColor(draft, isDarkNow)
                        val isLocked = token.id in lockedSet
                        val isHighlighted = token == highlightedToken
                        TokenSwatchItem(
                            label = token.label,
                            color = color,
                            isLocked = isLocked,
                            isHighlighted = isHighlighted,
                            onTapSwatch = { onOpenTokenPicker(token) },
                            onTapLock = { onUnlockToken(token) },
                        )
                    }
                }
            } else {
                InlineTokenColorPicker(
                    token = pickedToken,
                    currentColor = pickedToken.resolvedColor(draft, isDarkNow),
                    isLocked = pickedToken.id in lockedSet,
                    onBack = onCloseTokenPicker,
                    onPickColor = { argb -> onPickColor(pickedToken, argb) },
                    onUnlock = {
                        onUnlockToken(pickedToken)
                        onCloseTokenPicker()
                    },
                )
            }
        }
    }
}

@Composable
private fun InspectorFindItem(
    active: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f),
        label = "find_scale",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(62.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(CircleShape)
                .background(if (active) Color.White else Color(0xFF2C2C2E))
                .border(
                    width = if (active) 2.dp else 1.dp,
                    color = if (active) ColorOrangeDot else SwatchBorderColor,
                    shape = CircleShape,
                ),
        ) {
            EditorEyedropperIcon(
                tint = if (active) Color.Black else Color.White,
                size = 22.dp,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Найти",
            color = if (active) Color.White else Color(0xFFB8B8BE),
            fontSize = 11.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TokenSwatchItem(
    label: String,
    color: Color,
    isLocked: Boolean,
    isHighlighted: Boolean,
    onTapSwatch: () -> Unit,
    onTapLock: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "swatch_hl",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(62.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        if (isHighlighted) {
                            Modifier
                                .border(2.dp, Color.White, CircleShape)
                                .padding(3.dp)
                        } else Modifier,
                    )
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, SwatchBorderColor, CircleShape)
                    .clickable(onClick = onTapSwatch),
            )
            if (isLocked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1E))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = onTapLock),
                ) {
                    EditorLockIcon(tint = Color.White, size = 10.dp)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (isHighlighted) Color.White else Color(0xFFB8B8BE),
            fontSize = 11.5.sp,
            fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun InlineTokenColorPicker(
    token: ColorToken,
    currentColor: Color,
    isLocked: Boolean,
    onBack: () -> Unit,
    onPickColor: (Int) -> Unit,
    onUnlock: () -> Unit,
) {
    val initialCoords = remember(token.id) { nearestMatrixCoords(currentColor) }
    var selectedHueIdx by remember(token.id) { mutableIntStateOf(initialCoords.first) }
    var selectedRow by remember(token.id) { mutableIntStateOf(initialCoords.second) }
    var selectedCol by remember(token.id) { mutableIntStateOf(initialCoords.third) }

    val activeHue = SpectrumHues[selectedHueIdx]
    val hexLabel = remember(currentColor) { formatHex(currentColor.toArgb()) }
    val currentOnPickColor by rememberUpdatedState(onPickColor)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        // Picker header: [< Back | Token name] ...... [color dot #HEX] [Lock/Auto chip]
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onBack)
                    .padding(end = 10.dp, top = 2.dp, bottom = 2.dp),
            ) {
                EditorBackArrowIcon(Color.White, size = 16.dp)
                Text(
                    text = token.label,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1D1D1F))
                        .border(0.8.dp, SwatchBorderColor, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(currentColor)
                            .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    )
                    Text(
                        text = hexLabel,
                        color = Color(0xFFE5E5EA),
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                    )
                }

                if (isLocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF242427))
                            .clickable(onClick = onUnlock)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        EditorLockIcon(Color.White.copy(alpha = 0.88f), size = 9.5.dp)
                        Text(
                            text = "Сброс",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Top 5 x 19 Shade Matrix
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .pointerInput(token.id, selectedHueIdx) {
                    fun updateAt(pos: Offset) {
                        if (size.width <= 0 || size.height <= 0) return
                        val cellW = size.width / MATRIX_COLS.toFloat()
                        val cellH = size.height / MATRIX_ROWS.toFloat()
                        val c = (pos.x / cellW).toInt().coerceIn(0, MATRIX_COLS - 1)
                        val r = (pos.y / cellH).toInt().coerceIn(0, MATRIX_ROWS - 1)
                        if (c != selectedCol || r != selectedRow) {
                            selectedCol = c
                            selectedRow = r
                        }
                        currentOnPickColor(matrixColorAt(SpectrumHues[selectedHueIdx], r, c).toArgb())
                    }
                    detectTapGestures { pos -> updateAt(pos) }
                }
                .pointerInput(token.id, selectedHueIdx) {
                    fun updateAt(pos: Offset) {
                        if (size.width <= 0 || size.height <= 0) return
                        val cellW = size.width / MATRIX_COLS.toFloat()
                        val cellH = size.height / MATRIX_ROWS.toFloat()
                        val c = (pos.x / cellW).toInt().coerceIn(0, MATRIX_COLS - 1)
                        val r = (pos.y / cellH).toInt().coerceIn(0, MATRIX_ROWS - 1)
                        selectedCol = c
                        selectedRow = r
                        currentOnPickColor(matrixColorAt(SpectrumHues[selectedHueIdx], r, c).toArgb())
                    }
                    detectDragGestures(
                        onDragStart = { start -> updateAt(start) },
                        onDrag = { change, _ ->
                            change.consume()
                            updateAt(change.position)
                        },
                    )
                },
        ) {
            val cellW = size.width / MATRIX_COLS.toFloat()
            val cellH = size.height / MATRIX_ROWS.toFloat()
            val baseRadius = (minOf(cellW, cellH) * 0.37f).coerceAtLeast(3.dp.toPx())
            for (r in 0 until MATRIX_ROWS) {
                for (c in 0 until MATRIX_COLS) {
                    val cx = cellW * (c + 0.5f)
                    val cy = cellH * (r + 0.5f)
                    val dotColor = matrixColorAt(activeHue, r, c)
                    val selected = (r == selectedRow && c == selectedCol)
                    val rad = if (selected) baseRadius * 1.24f else baseRadius
                    drawCircle(
                        color = dotColor,
                        radius = rad,
                        center = Offset(cx, cy),
                    )
                    if (selected) {
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.45f),
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = rad + 1.2.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Bottom 19-dot Hue Spectrum Strip
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .pointerInput(token.id) {
                    fun updateHueAt(x: Float) {
                        if (size.width <= 0) return
                        val cellW = size.width / MATRIX_COLS.toFloat()
                        val idx = (x / cellW).toInt().coerceIn(0, SpectrumHues.lastIndex)
                        selectedHueIdx = idx
                        val effectiveCol = if (selectedCol == 0) 14 else selectedCol
                        selectedCol = effectiveCol
                        currentOnPickColor(matrixColorAt(SpectrumHues[idx], selectedRow, effectiveCol).toArgb())
                    }
                    detectTapGestures { pos -> updateHueAt(pos.x) }
                }
                .pointerInput(token.id) {
                    fun updateHueAt(x: Float) {
                        if (size.width <= 0) return
                        val cellW = size.width / MATRIX_COLS.toFloat()
                        val idx = (x / cellW).toInt().coerceIn(0, SpectrumHues.lastIndex)
                        selectedHueIdx = idx
                        val effectiveCol = if (selectedCol == 0) 14 else selectedCol
                        selectedCol = effectiveCol
                        currentOnPickColor(matrixColorAt(SpectrumHues[idx], selectedRow, effectiveCol).toArgb())
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { start -> updateHueAt(start.x) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            updateHueAt(change.position.x)
                        },
                    )
                },
        ) {
            val cellW = size.width / MATRIX_COLS.toFloat()
            val cy = size.height / 2f
            val baseRadius = (minOf(cellW * 0.40f, size.height * 0.34f)).coerceAtLeast(3.5.dp.toPx())
            for (i in SpectrumHues.indices) {
                val cx = cellW * (i + 0.5f)
                val dotColor = hslToColor(SpectrumHues[i], 0.92f, 0.54f)
                val selected = i == selectedHueIdx
                val rad = if (selected) baseRadius * 1.24f else baseRadius
                drawCircle(
                    color = dotColor,
                    radius = rad,
                    center = Offset(cx, cy),
                )
                if (selected) {
                    drawCircle(
                        color = Color.White,
                        radius = rad + 1.2.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }
        }
    }
}
