package com.mochyy.mochymusic.ui.appearance

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalArtworkColor
import com.mochyy.mochymusic.LocalPlayerConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

enum class QuickSubTool(val label: String, val token: ColorToken?) {
    BG("Фон", ColorToken.PAGE),
    TEXT("Текст", ColorToken.TEXT_PRIMARY),
    ACCENT("Акцент", ColorToken.ACCENT),
    FONT("Шрифт", null),
}

private const val QUICK_ROWS = 8
private const val QUICK_COLS = 19
private val QuickRowLightness = floatArrayOf(0.91f, 0.80f, 0.68f, 0.54f, 0.40f, 0.27f, 0.14f, 0.05f)
private val QuickNeutralLightness = floatArrayOf(1.00f, 0.84f, 0.69f, 0.54f, 0.40f, 0.27f, 0.14f, 0.04f)
private val QuickMuted = Color(0xFF8E8E93)

private fun quickMatrixColorAt(hueDegrees: Float, row: Int, col: Int): Color {
    val r = row.coerceIn(0, QUICK_ROWS - 1)
    val c = col.coerceIn(0, QUICK_COLS - 1)
    if (c == 0) {
        return hslToColor(0f, 0f, QuickNeutralLightness[r])
    }
    val sat = (c / (QUICK_COLS - 1).toFloat()).pow(0.95f).coerceIn(0.06f, 1f)
    return hslToColor(hueDegrees, sat, QuickRowLightness[r])
}

private fun nearestQuickCoords(color: Color): Triple<Int, Int, Int> {
    val hsl = rgbToHsl(color)
    var bestHue = 1
    var bestHueDist = Float.MAX_VALUE
    for (i in SpectrumHues.indices) {
        val raw = abs(SpectrumHues[i] - hsl.h)
        val dist = minOf(raw, 360f - raw)
        if (dist < bestHueDist) {
            bestHueDist = dist
            bestHue = i
        }
    }
    val col = if (hsl.s < 0.04f) {
        0
    } else {
        (hsl.s.pow(1f / 0.95f) * (QUICK_COLS - 1)).roundToInt().coerceIn(1, QUICK_COLS - 1)
    }
    val table = if (col == 0) QuickNeutralLightness else QuickRowLightness
    var bestRow = 3
    var bestRowDist = Float.MAX_VALUE
    for (r in table.indices) {
        val d = abs(table[r] - hsl.l)
        if (d < bestRowDist) {
            bestRowDist = d
            bestRow = r
        }
    }
    return Triple(bestHue, bestRow, col)
}

@Composable
fun AppearanceQuickTab(
    draft: GeneAppearance,
    isDarkNow: Boolean,
    activeTool: QuickSubTool?,
    onSelectTool: (QuickSubTool?) -> Unit,
    onPickColor: (ColorToken, Int) -> Unit,
    onPickFont: (String) -> Unit,
    onStartScreenSample: (ColorToken) -> Unit,
) {
    AnimatedContent(
        targetState = activeTool,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "quick_tab_content",
    ) { tool ->
        when (tool) {
            null -> QuickOverviewStrip(
                draft = draft,
                isDarkNow = isDarkNow,
                onSelectTool = onSelectTool,
            )
            QuickSubTool.FONT -> QuickFontPicker(
                selectedFontId = draft.headingFont,
                onBack = { onSelectTool(null) },
                onPickFont = onPickFont,
            )
            QuickSubTool.BG, QuickSubTool.TEXT, QuickSubTool.ACCENT -> {
                val token = tool.token ?: ColorToken.PAGE
                QuickFullColorPicker(
                    tool = tool,
                    token = token,
                    draft = draft,
                    isDarkNow = isDarkNow,
                    onBack = { onSelectTool(null) },
                    onPickColor = { argb -> onPickColor(token, argb) },
                    onStartScreenSample = { onStartScreenSample(token) },
                )
            }
        }
    }
}

@Composable
private fun QuickOverviewStrip(
    draft: GeneAppearance,
    isDarkNow: Boolean,
    onSelectTool: (QuickSubTool) -> Unit,
) {
    val headingFamily = remember(draft.headingFont, draft.customFontPath) {
        AppearanceFonts.resolve(draft.headingFont, draft.customFontPath)
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(QuickSubTool.entries, key = { it.name }) { tool ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelectTool(tool) },
            ) {
                val border = Color.White.copy(alpha = 0.18f)
                if (tool == QuickSubTool.FONT) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF222225))
                            .border(1.dp, border, CircleShape),
                    ) {
                        Text(
                            text = "Aa",
                            color = Color.White,
                            fontFamily = headingFamily,
                            fontSize = 18.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    val col = tool.token!!.resolvedColor(draft, isDarkNow)
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(1.dp, border, CircleShape),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tool.label,
                    color = Color(0xFFB8B8BE),
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun QuickFontPicker(
    selectedFontId: String,
    onBack: () -> Unit,
    onPickFont: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center)
    val scope = rememberCoroutineScope()
    val latestOnPickFont by rememberUpdatedState(onPickFont)
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ready = false
        val idx = AppearanceFonts.catalog.indexOfFirst { it.id == selectedFontId }.coerceAtLeast(0)
        listState.scrollToItem(idx)
        ready = true
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            if (!ready) return@snapshotFlow null
            val info = listState.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) return@snapshotFlow null
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            val centered = visible.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            } ?: return@snapshotFlow null
            centered.index to listState.isScrollInProgress
        }
            .filter { it != null && it.second }
            .map { it!!.first }
            .distinctUntilChanged()
            .collect { centeredIdx ->
                AppearanceFonts.catalog.getOrNull(centeredIdx)?.let { font ->
                    if (font.id != selectedFontId) {
                        latestOnPickFont(font.id)
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 10.dp),
    ) {
        // Header: <  Быстро / Шрифт
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .heightIn(min = 42.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .padding(end = 12.dp, top = 2.dp, bottom = 2.dp),
            ) {
                EditorBackArrowIcon(Color.White, size = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Быстро",
                        color = QuickMuted,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Шрифт",
                        color = Color.White,
                        fontSize = 17.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Horizontal font showcase carousel auto-selecting centered item
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val sidePad = (maxWidth / 2f - 60.dp).coerceAtLeast(24.dp)
            LazyRow(
                state = listState,
                flingBehavior = snapBehavior,
                contentPadding = PaddingValues(horizontal = sidePad),
                horizontalArrangement = Arrangement.spacedBy(26.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(AppearanceFonts.catalog.size, key = { AppearanceFonts.catalog[it].id }) { idx ->
                    val font = AppearanceFonts.catalog[idx]
                    val selected = font.id == selectedFontId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                latestOnPickFont(font.id)
                                scope.launch { listState.animateScrollToItem(idx) }
                            }
                            .padding(vertical = 2.dp),
                    ) {
                        Text(
                            text = font.name,
                            fontFamily = font.family,
                            fontSize = 24.sp,
                            lineHeight = 28.sp,
                            color = if (selected) Color.White else Color(0xFFA0A0A6),
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(5.5.dp)
                                .graphicsLayer { rotationZ = 45f }
                                .background(
                                    if (selected) Color(0xFFC8C8CE) else Color.Transparent,
                                ),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Текст и цифры подберутся в пару",
            color = QuickMuted,
            fontSize = 13.5.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun QuickFullColorPicker(
    tool: QuickSubTool,
    token: ColorToken,
    draft: GeneAppearance,
    isDarkNow: Boolean,
    onBack: () -> Unit,
    onPickColor: (Int) -> Unit,
    onStartScreenSample: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentColor = token.resolvedColor(draft, isDarkNow)
    val initial = remember(token.id) { nearestQuickCoords(currentColor) }
    var selectedHueIdx by remember(token.id) { mutableIntStateOf(initial.first) }
    var selectedRow by remember(token.id) { mutableIntStateOf(initial.second) }
    var selectedCol by remember(token.id) { mutableIntStateOf(initial.third) }

    val activeHue = SpectrumHues[selectedHueIdx]
    val hexText = remember(currentColor) { formatHex(currentColor.toArgb()) }
    val latestOnPickColor by rememberUpdatedState(onPickColor)
    var lastInternalPickArgb by remember(token.id) { mutableIntStateOf(currentColor.toArgb()) }

    LaunchedEffect(currentColor) {
        val argb = currentColor.toArgb()
        if (argb != lastInternalPickArgb) {
            val coords = nearestQuickCoords(currentColor)
            selectedHueIdx = coords.first
            selectedRow = coords.second
            selectedCol = coords.third
            lastInternalPickArgb = argb
        }
    }

    val pageColor = ColorToken.PAGE.resolvedColor(draft, isDarkNow)
    val textColor = ColorToken.TEXT_PRIMARY.resolvedColor(draft, isDarkNow)
    val accentColor = ColorToken.ACCENT.resolvedColor(draft, isDarkNow)
    val lc = remember(tool, pageColor, textColor, accentColor) {
        when (tool) {
            QuickSubTool.BG -> apcaLc(textColor, pageColor)
            QuickSubTool.TEXT -> apcaLc(textColor, pageColor)
            QuickSubTool.ACCENT -> apcaLc(accentColor, pageColor)
            QuickSubTool.FONT -> 90
        }
    }
    val readable = lc >= 45

    val artworkColor = LocalArtworkColor.current
    val connection = LocalPlayerConnection.current
    val mediaMeta by (connection?.mediaMetadata?.collectAsState() ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(null)
    }.collectAsState())
    val coverUrl = mediaMeta?.thumbnailUrl

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val extracted = withContext(Dispatchers.IO) {
                runCatching {
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    val bmp = context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    } ?: return@runCatching null
                    val pal = Palette.from(bmp).maximumColorCount(12).generate()
                    bmp.recycle()
                    pal.getVibrantColor(0).takeIf { it != 0 }
                        ?: pal.getDominantColor(0).takeIf { it != 0 }
                }.getOrNull()
            }
            if (extracted != null) {
                latestOnPickColor(extracted)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
    ) {
        // Top header: <  Быстро / [Tool] ....... (Large Swatch) #HEX
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .heightIn(min = 44.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .padding(end = 12.dp, top = 2.dp, bottom = 2.dp),
            ) {
                EditorBackArrowIcon(Color.White, size = 20.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Быстро",
                        color = QuickMuted,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = tool.label,
                        color = Color.White,
                        fontSize = 17.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                )
                Text(
                    text = hexText,
                    color = Color.White,
                    fontSize = 15.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 8 x 19 Shade Matrix
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(134.dp)
                .padding(horizontal = 12.dp)
                .pointerInput(token.id, selectedHueIdx) {
                    fun pickAt(pos: Offset) {
                        if (size.width <= 0 || size.height <= 0) return
                        val cellW = size.width / QUICK_COLS.toFloat()
                        val cellH = size.height / QUICK_ROWS.toFloat()
                        val c = (pos.x / cellW).toInt().coerceIn(0, QUICK_COLS - 1)
                        val r = (pos.y / cellH).toInt().coerceIn(0, QUICK_ROWS - 1)
                        selectedCol = c
                        selectedRow = r
                        val pickedArgb = quickMatrixColorAt(SpectrumHues[selectedHueIdx], r, c).toArgb()
                        lastInternalPickArgb = pickedArgb
                        latestOnPickColor(pickedArgb)
                    }
                    detectTapGestures { pickAt(it) }
                }
                .pointerInput(token.id, selectedHueIdx) {
                    fun pickAt(pos: Offset) {
                        if (size.width <= 0 || size.height <= 0) return
                        val cellW = size.width / QUICK_COLS.toFloat()
                        val cellH = size.height / QUICK_ROWS.toFloat()
                        val c = (pos.x / cellW).toInt().coerceIn(0, QUICK_COLS - 1)
                        val r = (pos.y / cellH).toInt().coerceIn(0, QUICK_ROWS - 1)
                        selectedCol = c
                        selectedRow = r
                        val pickedArgb = quickMatrixColorAt(SpectrumHues[selectedHueIdx], r, c).toArgb()
                        lastInternalPickArgb = pickedArgb
                        latestOnPickColor(pickedArgb)
                    }
                    detectDragGestures(
                        onDragStart = { pickAt(it) },
                        onDrag = { change, _ ->
                            change.consume()
                            pickAt(change.position)
                        },
                    )
                },
        ) {
            val cellW = size.width / QUICK_COLS.toFloat()
            val cellH = size.height / QUICK_ROWS.toFloat()
            val baseRadius = (minOf(cellW, cellH) * 0.36f).coerceAtLeast(3.dp.toPx())
            for (r in 0 until QUICK_ROWS) {
                for (c in 0 until QUICK_COLS) {
                    val cx = cellW * (c + 0.5f)
                    val cy = cellH * (r + 0.5f)
                    val dotColor = quickMatrixColorAt(activeHue, r, c)
                    val selected = (r == selectedRow && c == selectedCol)
                    val rad = if (selected) baseRadius * 1.48f else baseRadius
                    drawCircle(
                        color = dotColor,
                        radius = rad,
                        center = Offset(cx, cy),
                    )
                    if (r == 6 && !selected) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.24f),
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 0.7.dp.toPx()),
                        )
                    }
                    if (selected) {
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.4f),
                            radius = rad,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = rad + 1.5.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.2.dp.toPx()),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 19-dot Hue Spectrum Strip
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(horizontal = 12.dp)
                .pointerInput(token.id) {
                    fun pickHue(x: Float) {
                        if (size.width <= 0) return
                        val cellW = size.width / QUICK_COLS.toFloat()
                        val idx = (x / cellW).toInt().coerceIn(0, SpectrumHues.lastIndex)
                        selectedHueIdx = idx
                        val c = if (selectedCol == 0) 14 else selectedCol
                        selectedCol = c
                        val pickedArgb = quickMatrixColorAt(SpectrumHues[idx], selectedRow, c).toArgb()
                        lastInternalPickArgb = pickedArgb
                        latestOnPickColor(pickedArgb)
                    }
                    detectTapGestures { pickHue(it.x) }
                }
                .pointerInput(token.id) {
                    fun pickHue(x: Float) {
                        if (size.width <= 0) return
                        val cellW = size.width / QUICK_COLS.toFloat()
                        val idx = (x / cellW).toInt().coerceIn(0, SpectrumHues.lastIndex)
                        selectedHueIdx = idx
                        val c = if (selectedCol == 0) 14 else selectedCol
                        selectedCol = c
                        val pickedArgb = quickMatrixColorAt(SpectrumHues[idx], selectedRow, c).toArgb()
                        lastInternalPickArgb = pickedArgb
                        latestOnPickColor(pickedArgb)
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { pickHue(it.x) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            pickHue(change.position.x)
                        },
                    )
                },
        ) {
            val cellW = size.width / QUICK_COLS.toFloat()
            val cy = size.height / 2f
            val baseRadius = (minOf(cellW * 0.39f, size.height * 0.34f)).coerceAtLeast(3.5.dp.toPx())
            for (i in SpectrumHues.indices) {
                val cx = cellW * (i + 0.5f)
                val dotColor = hslToColor(SpectrumHues[i], 0.90f, 0.56f)
                val selected = i == selectedHueIdx
                val rad = if (selected) baseRadius * 1.45f else baseRadius
                drawCircle(
                    color = dotColor,
                    radius = rad,
                    center = Offset(cx, cy),
                )
                if (selected) {
                    drawCircle(
                        color = Color.White,
                        radius = rad + 1.5.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.2.dp.toPx()),
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Bottom Tools Row: [Обложка] [Экран] [Фото] ...... [Читается · Lc XX / Подправить]
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .heightIn(min = 42.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { latestOnPickColor(artworkColor.toArgb()) }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(artworkColor),
                    ) {
                        if (coverUrl != null) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Text(
                        text = "Обложка",
                        color = Color(0xFFD0D0D6),
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onStartScreenSample() }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                ) {
                    EditorPhoneIcon(Color(0xFFD0D0D6), size = 16.dp)
                    Text(
                        text = "Экран",
                        color = Color(0xFFD0D0D6),
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { photoLauncher.launch("image/*") }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                ) {
                    EditorPhotoPickerIcon(Color(0xFFD0D0D6), size = 16.dp)
                    Text(
                        text = "Фото",
                        color = Color(0xFFD0D0D6),
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (readable) "Читается · Lc $lc" else "Читается плохо · Lc $lc",
                    color = if (readable) Color(0xFFC8C8CE) else Color(0xFFD8D8DE),
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    softWrap = false,
                )
                if (lc < 72) {
                    Text(
                        text = "Подправить",
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                latestOnPickColor(autoFixColorForContrast(token, draft, isDarkNow))
                            }
                            .padding(vertical = 1.dp, horizontal = 2.dp),
                    )
                }
            }
        }
    }
}
