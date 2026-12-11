package com.mochyy.mochymusic.ui.appearance

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FontTargetRole(val id: String, val label: String) {
    HEADING("heading", "Заголовки"),
    BODY("body", "Текст"),
    NUMBERS("numbers", "Цифры"),
    LYRICS("lyrics", "Текст песен"),
}

enum class FontSubParam(val id: String, val label: String) {
    FONT("font", "Шрифт"),
    WEIGHT("weight", "Насыщенность"),
    TRACKING("tracking", "Трекинг"),
    CASE("case", "Регистр"),
}

private val FontMuted = Color(0xFF8E8E93)
private val FontOrange = Color(0xFFE85A2A)

private fun GeneAppearance.roleFont(role: FontTargetRole): String = when (role) {
    FontTargetRole.HEADING -> headingFont
    FontTargetRole.BODY -> bodyFont
    FontTargetRole.NUMBERS -> numbersFont
    FontTargetRole.LYRICS -> lyricsFont
}

private fun GeneAppearance.roleWeight(role: FontTargetRole): Int = when (role) {
    FontTargetRole.HEADING -> headingWeightDelta
    FontTargetRole.BODY -> bodyWeightDelta
    FontTargetRole.NUMBERS -> numbersWeightDelta
    FontTargetRole.LYRICS -> lyricsWeightDelta
}

private fun GeneAppearance.roleTracking(role: FontTargetRole): Float = when (role) {
    FontTargetRole.HEADING -> headingTracking
    FontTargetRole.BODY -> bodyTracking
    FontTargetRole.NUMBERS -> numbersTracking
    FontTargetRole.LYRICS -> lyricsTracking
}

private fun GeneAppearance.roleCase(role: FontTargetRole): String = when (role) {
    FontTargetRole.HEADING -> headingCase
    FontTargetRole.BODY -> bodyCase
    FontTargetRole.NUMBERS -> numbersCase
    FontTargetRole.LYRICS -> lyricsCase
}

private fun withRoleFont(a: GeneAppearance, role: FontTargetRole, fontId: String): GeneAppearance = when (role) {
    FontTargetRole.HEADING -> a.copy(headingFont = fontId, playerTitleFont = fontId)
    FontTargetRole.BODY -> a.copy(bodyFont = fontId)
    FontTargetRole.NUMBERS -> a.copy(numbersFont = fontId)
    FontTargetRole.LYRICS -> a.copy(lyricsFont = fontId)
}

private fun withRoleWeight(a: GeneAppearance, role: FontTargetRole, delta: Int): GeneAppearance = when (role) {
    FontTargetRole.HEADING -> a.copy(headingWeightDelta = delta, playerTitleWeightDelta = delta)
    FontTargetRole.BODY -> a.copy(bodyWeightDelta = delta)
    FontTargetRole.NUMBERS -> a.copy(numbersWeightDelta = delta)
    FontTargetRole.LYRICS -> a.copy(lyricsWeightDelta = delta)
}

private fun withRoleTracking(a: GeneAppearance, role: FontTargetRole, tracking: Float): GeneAppearance = when (role) {
    FontTargetRole.HEADING -> a.copy(headingTracking = tracking, playerTitleTracking = tracking)
    FontTargetRole.BODY -> a.copy(bodyTracking = tracking)
    FontTargetRole.NUMBERS -> a.copy(numbersTracking = tracking)
    FontTargetRole.LYRICS -> a.copy(lyricsTracking = tracking)
}

private fun withRoleCase(a: GeneAppearance, role: FontTargetRole, textCase: String): GeneAppearance = when (role) {
    FontTargetRole.HEADING -> a.copy(headingCase = textCase)
    FontTargetRole.BODY -> a.copy(bodyCase = textCase)
    FontTargetRole.NUMBERS -> a.copy(numbersCase = textCase)
    FontTargetRole.LYRICS -> a.copy(lyricsCase = textCase)
}

private fun applyPairedFonts(a: GeneAppearance): GeneAppearance {
    val pairBody = AppearanceFonts.pairedBodyFontFor(a.headingFont)
    return a.copy(
        bodyFont = pairBody,
        numbersFont = pairBody,
        playerTitleFont = a.headingFont,
    )
}

fun resetAllFontTokens(a: GeneAppearance): GeneAppearance {
    val d = GeneAppearance()
    return a.copy(
        headingFont = d.headingFont,
        headingWeightDelta = d.headingWeightDelta,
        headingTracking = d.headingTracking,
        headingCase = d.headingCase,
        bodyFont = d.bodyFont,
        bodyWeightDelta = d.bodyWeightDelta,
        bodyTracking = d.bodyTracking,
        bodyCase = d.bodyCase,
        numbersFont = d.numbersFont,
        numbersWeightDelta = d.numbersWeightDelta,
        numbersTracking = d.numbersTracking,
        numbersCase = d.numbersCase,
        lyricsFont = d.lyricsFont,
        lyricsSizeSp = d.lyricsSizeSp,
        lyricsWeightDelta = d.lyricsWeightDelta,
        lyricsTracking = d.lyricsTracking,
        lyricsCase = d.lyricsCase,
        playerTitleFont = d.playerTitleFont,
        playerTitleWeightDelta = d.playerTitleWeightDelta,
        playerTitleTracking = d.playerTitleTracking,
        customFontPath = "",
        customFontName = "",
    )
}

private fun isRoleDirty(a: GeneAppearance, role: FontTargetRole): Boolean {
    val d = GeneAppearance()
    return a.roleFont(role) != d.roleFont(role) ||
        a.roleWeight(role) != d.roleWeight(role) ||
        abs(a.roleTracking(role) - d.roleTracking(role)) > 0.001f ||
        a.roleCase(role) != d.roleCase(role)
}

private fun isParamDirty(a: GeneAppearance, role: FontTargetRole, param: FontSubParam): Boolean {
    val d = GeneAppearance()
    return when (param) {
        FontSubParam.FONT -> a.roleFont(role) != d.roleFont(role)
        FontSubParam.WEIGHT -> a.roleWeight(role) != d.roleWeight(role)
        FontSubParam.TRACKING -> abs(a.roleTracking(role) - d.roleTracking(role)) > 0.001f
        FontSubParam.CASE -> a.roleCase(role) != d.roleCase(role)
    }
}

@Composable
fun AppearanceFontTab(
    draft: GeneAppearance,
    activeRole: FontTargetRole,
    activeParam: FontSubParam,
    onSelectRole: (FontTargetRole) -> Unit,
    onSelectParam: (FontSubParam) -> Unit,
    onUpdateAppearance: (next: GeneAppearance, coalesceKey: String?) -> Unit,
    onResetFonts: () -> Unit,
) {
    val currentDraft by rememberUpdatedState(draft)
    val roleRowState = rememberLazyListState()

    LaunchedEffect(activeRole) {
        val idx = FontTargetRole.entries.indexOf(activeRole)
        if (idx >= 0) roleRowState.animateScrollToItem(idx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 4.dp),
    ) {
        // 1. Top row: [Заголовки  Текст  Цифры  Текст песен] ....... [↻ Сбросить]
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .padding(horizontal = 14.dp),
        ) {
            LazyRow(
                state = roleRowState,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                items(FontTargetRole.entries, key = { it.id }) { role ->
                    val selected = role == activeRole
                    val dirty = remember(draft, role) { isRoleDirty(draft, role) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectRole(role) }
                            .padding(vertical = 3.dp),
                    ) {
                        Text(
                            text = role.label,
                            color = if (selected) Color.White else FontMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        if (dirty) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(FontOrange))
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onResetFonts() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                val resetTint = Color.White.copy(alpha = 0.6f)
                EditorResetIcon(tint = resetTint, size = 14.dp)
                Text(
                    text = "Сбросить",
                    color = resetTint,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }

        // 2. Central working area switching smoothly between Шрифт / Насыщенность / Трекинг / Регистр
        AnimatedContent(
            targetState = activeParam,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "font_param_workspace",
        ) { param ->
            when (param) {
                FontSubParam.FONT -> FontFamilyScrollList(
                    draft = draft,
                    role = activeRole,
                    onPickPaired = { fromScroll ->
                        onUpdateAppearance(applyPairedFonts(currentDraft), if (fromScroll) "font_scroll_${activeRole.id}" else null)
                    },
                    onPickFont = { fontId, fromScroll ->
                        onUpdateAppearance(
                            withRoleFont(currentDraft, activeRole, fontId),
                            if (fromScroll) "font_scroll_${activeRole.id}" else null,
                        )
                    },
                )
                FontSubParam.WEIGHT -> FontWeightEditor(
                    draft = draft,
                    role = activeRole,
                    onWeightChange = { delta ->
                        onUpdateAppearance(withRoleWeight(currentDraft, activeRole, delta), "weight_${activeRole.id}")
                    },
                )
                FontSubParam.TRACKING -> FontTrackingEditor(
                    draft = draft,
                    role = activeRole,
                    onTrackingChange = { trackingEm ->
                        onUpdateAppearance(withRoleTracking(currentDraft, activeRole, trackingEm), "tracking_${activeRole.id}")
                    },
                )
                FontSubParam.CASE -> FontCaseEditor(
                    draft = draft,
                    role = activeRole,
                    onPickCase = { textCase ->
                        onUpdateAppearance(withRoleCase(currentDraft, activeRole, textCase), null)
                    },
                )
            }
        }

        // 3. Parameter sub-category switcher bar pinned right above the bottom navigation strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
        ) {
            items(FontSubParam.entries, key = { it.id }) { param ->
                val selected = param == activeParam
                val dirty = remember(draft, activeRole, param) { isParamDirty(draft, activeRole, param) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Color(0xFF222226) else Color.Transparent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelectParam(param) }
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = param.label,
                        color = if (selected) Color.White else FontMuted,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                    if (dirty) {
                        Box(Modifier.size(4.5.dp).clip(CircleShape).background(FontOrange))
                    }
                    SmallDropTriangle(
                        tint = if (selected) Color.White else FontMuted.copy(alpha = 0.75f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallDropTriangle(tint: Color) {
    Canvas(Modifier.size(width = 8.dp, height = 6.dp)) {
        val p = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width / 2f, size.height)
            close()
        }
        drawPath(p, tint)
    }
}

@Composable
private fun FontFamilyScrollList(
    draft: GeneAppearance,
    role: FontTargetRole,
    onPickPaired: (fromScroll: Boolean) -> Unit,
    onPickFont: (fontId: String, fromScroll: Boolean) -> Unit,
) {
    val activeFontId = draft.roleFont(role)
    val weightDelta = draft.roleWeight(role)
    val trackingEm = draft.roleTracking(role)
    val textCase = draft.roleCase(role)
    val headFamily = remember(draft.headingFont, draft.customFontPath) {
        AppearanceFonts.resolve(draft.headingFont, draft.customFontPath)
    }
    val pairedBodyId = remember(draft.headingFont) { AppearanceFonts.pairedBodyFontFor(draft.headingFont) }
    val pairedFamily = remember(pairedBodyId) { AppearanceFonts.resolve(pairedBodyId) }
    val isPairedActive = (draft.headingFont != "inter" || draft.bodyFont != "inter") &&
        draft.bodyFont == pairedBodyId && draft.numbersFont == pairedBodyId

    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center)
    val scope = rememberCoroutineScope()
    val latestOnPickPaired by rememberUpdatedState(onPickPaired)
    val latestOnPickFont by rememberUpdatedState(onPickFont)
    var readyRole by remember { mutableStateOf<FontTargetRole?>(null) }

    LaunchedEffect(role) {
        readyRole = null
        val targetIdx = if (isPairedActive) {
            0
        } else {
            val found = AppearanceFonts.fontTabCatalog.indexOfFirst { it.id == activeFontId }
            if (found >= 0) found + 1 else 1
        }
        listState.scrollToItem(targetIdx)
        readyRole = role
    }

    // Automatically select whichever item sits in the vertical center while scrolling/snapping
    LaunchedEffect(listState, role) {
        snapshotFlow {
            if (readyRole != role) return@snapshotFlow null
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
                if (centeredIdx == 0) {
                    latestOnPickPaired(true)
                } else {
                    AppearanceFonts.fontTabCatalog.getOrNull(centeredIdx - 1)?.let { font ->
                        latestOnPickFont(font.id, true)
                    }
                }
            }
    }

    val titlePreview = remember(textCase) { AppearanceFonts.applyCase("WindeXXL", textCase) }
    val subPreview = remember(textCase) { AppearanceFonts.applyCase("Risk Analysis (Original Mix)", textCase) }
    val rowHeight = 56.dp

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val verticalPad = ((maxHeight - rowHeight) / 2f).coerceAtLeast(0.dp)

        // Centered focus capsule indicating active selection slot
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .height(rowHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.07f)),
        )

        LazyColumn(
            state = listState,
            flingBehavior = snapBehavior,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = verticalPad),
            modifier = Modifier.fillMaxSize(),
        ) {
            // First item (index 0): "• В паре"
            item(key = "paired_fonts") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            latestOnPickPaired(false)
                            scope.launch { listState.animateScrollToItem(0) }
                        }
                        .padding(horizontal = 8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titlePreview,
                            fontFamily = headFamily,
                            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, weightDelta),
                            letterSpacing = trackingEm.em,
                            fontSize = 19.sp,
                            lineHeight = 22.sp,
                            color = if (isPairedActive) Color.White else Color.White.copy(alpha = 0.56f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subPreview,
                            fontFamily = pairedFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = if (isPairedActive) Color.White.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.34f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isPairedActive) {
                            Box(
                                Modifier
                                    .size(5.dp)
                                    .graphicsLayer { rotationZ = 45f }
                                    .background(Color.White),
                            )
                        }
                        Text(
                            text = "В паре",
                            color = if (isPairedActive) Color.White else FontMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = if (isPairedActive) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }

            // All 20 bundled fonts (indices 1..20)
            items(AppearanceFonts.fontTabCatalog.size, key = { AppearanceFonts.fontTabCatalog[it].id }) { listIdx ->
                val font = AppearanceFonts.fontTabCatalog[listIdx]
                val selected = font.id == activeFontId && !isPairedActive
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            latestOnPickFont(font.id, false)
                            scope.launch { listState.animateScrollToItem(listIdx + 1) }
                        }
                        .padding(horizontal = 8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titlePreview,
                            fontFamily = font.family,
                            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, weightDelta),
                            letterSpacing = trackingEm.em,
                            fontSize = 19.sp,
                            lineHeight = 22.sp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.44f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subPreview,
                            fontFamily = font.family,
                            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Normal, weightDelta),
                            letterSpacing = trackingEm.em,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = if (selected) Color.White.copy(alpha = 0.66f) else Color.White.copy(alpha = 0.28f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (selected) {
                            Box(
                                Modifier
                                    .size(5.dp)
                                    .graphicsLayer { rotationZ = 45f }
                                    .background(Color.White),
                            )
                        }
                        Text(
                            text = font.name,
                            color = if (selected) Color.White else FontMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FontWeightEditor(
    draft: GeneAppearance,
    role: FontTargetRole,
    onWeightChange: (Int) -> Unit,
) {
    val weightDelta = draft.roleWeight(role).coerceIn(-300, 300)
    val fontFamily = remember(draft.roleFont(role), draft.customFontPath) {
        AppearanceFonts.resolve(draft.roleFont(role), draft.customFontPath)
    }
    val trackingEm = draft.roleTracking(role)
    val textCase = draft.roleCase(role)
    val valueText = when {
        weightDelta == 0 -> "Обычная"
        weightDelta > 0 -> "Жирнее +$weightDelta"
        else -> "Тоньше $weightDelta"
    }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
    ) {
        Text(
            text = AppearanceFonts.applyCase("WindeXXL", textCase),
            fontFamily = fontFamily,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, weightDelta),
            letterSpacing = trackingEm.em,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = AppearanceFonts.applyCase("Risk Analysis (Original Mix)", textCase),
            fontFamily = fontFamily,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Normal, weightDelta),
            letterSpacing = trackingEm.em,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            color = FontMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Насыщенность", color = FontMuted, fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = Color.White, fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        CenteredZeroSlider(
            value = weightDelta.toFloat(),
            min = -300f,
            max = 300f,
            snapZeroThreshold = 18f,
            onValueChange = { raw ->
                val snapped = ((raw / 25f).roundToInt() * 25).coerceIn(-300, 300)
                onWeightChange(snapped)
            },
        )
    }
}

@Composable
private fun FontTrackingEditor(
    draft: GeneAppearance,
    role: FontTargetRole,
    onTrackingChange: (Float) -> Unit,
) {
    val trackingEm = draft.roleTracking(role).coerceIn(-0.06f, 0.20f)
    val fontFamily = remember(draft.roleFont(role), draft.customFontPath) {
        AppearanceFonts.resolve(draft.roleFont(role), draft.customFontPath)
    }
    val weightDelta = draft.roleWeight(role)
    val textCase = draft.roleCase(role)
    val pct = (trackingEm * 100f).roundToInt()
    val valueText = when {
        pct == 0 -> "Обычный"
        pct > 0 -> "Свободнее +${pct}%"
        else -> "Плотнее ${pct}%"
    }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
    ) {
        Text(
            text = AppearanceFonts.applyCase("WindeXXL", textCase),
            fontFamily = fontFamily,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, weightDelta),
            letterSpacing = trackingEm.em,
            fontSize = 22.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = AppearanceFonts.applyCase("Risk Analysis (Original Mix)", textCase),
            fontFamily = fontFamily,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Normal, weightDelta),
            letterSpacing = trackingEm.em,
            fontSize = 12.5.sp,
            color = FontMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Трекинг", color = FontMuted, fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = Color.White, fontSize = 13.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        CenteredZeroSlider(
            value = trackingEm,
            min = -0.06f,
            max = 0.20f,
            snapZeroThreshold = 0.008f,
            onValueChange = { raw ->
                val snapped = (raw * 100f).roundToInt().coerceIn(-6, 20) / 100f
                onTrackingChange(snapped)
            },
        )
    }
}

@Composable
private fun CenteredZeroSlider(
    value: Float,
    min: Float,
    max: Float,
    snapZeroThreshold: Float,
    onValueChange: (Float) -> Unit,
) {
    val latestOnChange by rememberUpdatedState(onValueChange)
    val range = (max - min).coerceAtLeast(0.001f)
    val zeroFraction = ((0f - min) / range).coerceIn(0f, 1f)
    val valueFraction = ((value - min) / range).coerceIn(0f, 1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(min, max) {
                fun emitAt(x: Float) {
                    if (size.width <= 0) return
                    val pad = 10.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val t = ((x - pad) / usable).coerceIn(0f, 1f)
                    val v = min + t * range
                    latestOnChange(if (abs(v) <= snapZeroThreshold) 0f else v)
                }
                detectTapGestures { pos -> emitAt(pos.x) }
            }
            .pointerInput(min, max) {
                fun emitAt(x: Float) {
                    if (size.width <= 0) return
                    val pad = 10.dp.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val t = ((x - pad) / usable).coerceIn(0f, 1f)
                    val v = min + t * range
                    latestOnChange(if (abs(v) <= snapZeroThreshold) 0f else v)
                }
                detectHorizontalDragGestures(
                    onDragStart = { start -> emitAt(start.x) },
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
        val trackStroke = 2.5.dp.toPx()
        val zeroX = pad + zeroFraction * usable
        val thumbX = pad + valueFraction * usable

        // Inactive full horizontal rail
        drawLine(
            color = Color.White.copy(alpha = 0.20f),
            start = Offset(pad, cy),
            end = Offset(pad + usable, cy),
            strokeWidth = trackStroke,
            cap = StrokeCap.Round,
        )
        // Center zero notch
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(zeroX, cy - 6.dp.toPx()),
            end = Offset(zeroX, cy + 6.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Active highlight segment between 0 and current thumb
        drawLine(
            color = Color.White,
            start = Offset(zeroX, cy),
            end = Offset(thumbX, cy),
            strokeWidth = trackStroke,
            cap = StrokeCap.Round,
        )
        // White circular thumb
        drawCircle(
            color = Color.White,
            radius = 8.5.dp.toPx(),
            center = Offset(thumbX, cy),
        )
    }
}

@Composable
private fun FontCaseEditor(
    draft: GeneAppearance,
    role: FontTargetRole,
    onPickCase: (String) -> Unit,
) {
    val activeCase = draft.roleCase(role)
    val fontFamily = remember(draft.roleFont(role), draft.customFontPath) {
        AppearanceFonts.resolve(draft.roleFont(role), draft.customFontPath)
    }
    val weightDelta = draft.roleWeight(role)
    val trackingEm = draft.roleTracking(role)

    val options = listOf(
        Triple("DEFAULT", "WindeXXL", "Как есть"),
        Triple("UPPER", "WINDEXXL", "Прописные"),
        Triple("LOWER", "windexxl", "Строчные"),
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        options.forEach { (id, sample, caption) ->
            val selected = activeCase == id
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) Color(0xFF252529) else Color(0xFF17171A))
                    .border(
                        width = 1.dp,
                        color = if (selected) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable { onPickCase(id) }
                    .padding(horizontal = 8.dp, vertical = 12.dp),
            ) {
                Text(
                    text = sample,
                    fontFamily = fontFamily,
                    fontWeight = AppearanceFonts.adjustedWeight(FontWeight.SemiBold, weightDelta),
                    letterSpacing = trackingEm.em,
                    fontSize = 14.5.sp,
                    lineHeight = 18.sp,
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.58f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = caption,
                    color = if (selected) Color.White.copy(alpha = 0.88f) else FontMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .then(
                            if (selected) {
                                Modifier.background(Color.White)
                            } else {
                                Modifier.border(1.2.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            },
                        ),
                )
            }
        }
    }
}
