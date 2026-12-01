// LibraryBlocks.kt
//
// The cards on the Library's home (Songs, Playlists, Albums, Artists, Recently added, Liked,
// Dislikes) as blocks you can arrange: hold one and drag it past another to swap their places, and
// drag the corner of any block, while arranging, to make it wider or taller. The arrangement is
// remembered as a short string, "id:wide:levels" per block, in the order shown.

package com.mochyy.mochymusic.ui.screens.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.font.FontWeight
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.screens.search.SearchColors
import com.mochyy.mochymusic.ui.screens.search.SearchHorizontalPadding
import com.mochyy.mochymusic.utils.rememberPreference
import kotlin.math.roundToInt

/** one block: [content] draws the card and is told to fill the space it is given */
internal class LibraryBlock(val id: String, val content: @Composable (Modifier) -> Unit)

private data class BlockState(val id: String, val wide: Boolean, val levels: Int)

private val LayoutKey = stringPreferencesKey("libraryBlocksLayout")
private const val MaxLevels = 4

// what a block looks like before it's been touched: the four categories in pairs, the rest full width
private val DefaultBlocks = listOf(
    BlockState("songs", false, 1),
    BlockState("playlists", false, 1),
    BlockState("albums", false, 1),
    BlockState("artists", false, 1),
    BlockState("recent", true, 1),
    BlockState("liked", true, 1),
    BlockState("dislikes", true, 1),
)

private fun parseLayout(saved: String, available: List<String>): List<BlockState> {
    val fromSaved = saved.split(',').mapNotNull { part ->
        val bits = part.split(':')
        if (bits.size != 3 || bits[0] !in available) return@mapNotNull null
        BlockState(bits[0], bits[1] == "1", (bits[2].toIntOrNull() ?: 1).coerceIn(1, MaxLevels))
    }.distinctBy { it.id }
    // a block that wasn't in the saved string (a new one, or one that only shows up sometimes) goes where its default has it
    val missing = available.filter { id -> fromSaved.none { it.id == id } }
        .map { id -> DefaultBlocks.firstOrNull { it.id == id } ?: BlockState(id, true, 1) }
    return fromSaved + missing
}

private fun Offset.toIntOffset() = IntOffset(x.roundToInt(), y.roundToInt())

private fun serialize(blocks: List<BlockState>): String =
    blocks.joinToString(",") { "${it.id}:${if (it.wide) 1 else 0}:${it.levels}" }

@Composable
internal fun LibraryBlocksGrid(blocks: List<LibraryBlock>, modifier: Modifier = Modifier) {
    val ids = blocks.map { it.id }
    var saved by rememberPreference(LayoutKey, defaultValue = "")
    var working by remember(saved, ids) { mutableStateOf(parseLayout(saved, ids)) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var finger by remember { mutableStateOf(Offset.Zero) }
    var grab by remember { mutableStateOf(Offset.Zero) }
    val haptic = LocalHapticFeedback.current
    // where each block belongs in the grid, so a touch can be matched to a block
    val bounds = remember { HashMap<String, IntRect>() }
    var gridWidth by remember { mutableStateOf(0) }

    BackHandler(enabled = editing) { editing = false }

    androidx.compose.foundation.layout.Column(modifier = modifier.fillMaxWidth()) {
        if (editing) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = SearchHorizontalPadding).padding(bottom = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.library_blocks_hint),
                    color = SearchColors.Secondary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                )
                BlocksPill(stringResource(R.string.library_blocks_reset)) {
                    saved = ""
                    working = parseLayout("", ids)
                }
                BlocksPill(stringResource(R.string.library_blocks_done), filled = true) { editing = false }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SearchHorizontalPadding)
                .pointerInput(Unit) {
                    // a block held and let go is not a tap: its release is taken before the card under the finger can see it
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (draggingId != null) event.changes.forEach { if (it.changedToUpIgnoreConsumed()) it.consume() }
                        } while (event.changes.any { it.pressed })
                    }
                }
                .pointerInput(ids) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { pos ->
                            val hit = bounds.entries.firstOrNull { it.value.contains(pos.toIntOffset()) }?.key
                            if (hit != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                editing = true
                                draggingId = hit
                                finger = pos
                                grab = pos - bounds.getValue(hit).let { Offset(it.left.toFloat(), it.top.toFloat()) }
                            }
                        },
                        onDrag = { change, amount ->
                            val id = draggingId ?: return@detectDragGesturesAfterLongPress
                            change.consume()
                            finger += amount
                            val target = bounds.entries.firstOrNull { it.key != id && it.value.contains(finger.toIntOffset()) }?.key
                            if (target != null) {
                                val from = working.indexOfFirst { it.id == id }
                                val to = working.indexOfFirst { it.id == target }
                                if (from >= 0 && to >= 0 && from != to) {
                                    working = working.toMutableList().apply { add(to, removeAt(from)) }
                                }
                            }
                        },
                        onDragEnd = {
                            draggingId = null
                            saved = serialize(working)
                        },
                        onDragCancel = {
                            draggingId = null
                            saved = serialize(working)
                        },
                    )
                },
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.roundToPx() }
            gridWidth = widthPx
            // where every block is meant to be; the blocks glide there on springs instead of jumping
            val slots = remember(working, widthPx) { arrange(working, widthPx, density) }
            bounds.clear()
            bounds.putAll(slots.rects)
            val totalHeight by animateIntAsState(slots.height, spring(stiffness = Spring.StiffnessMediumLow), label = "blocksHeight")

            Box(Modifier.fillMaxWidth().height(with(density) { totalHeight.toDp() })) {
                draggingId?.let { id ->
                    slots.rects[id]?.let { slot -> DropPreview(slot) }
                }
                working.forEach { state ->
                    val block = blocks.firstOrNull { it.id == state.id } ?: return@forEach
                    val slot = slots.rects[state.id] ?: return@forEach
                    key(state.id) {
                        val lifted = draggingId == state.id
                        val glide = spring<Int>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                        val x by animateIntAsState(slot.left, glide, label = "blockX")
                        val y by animateIntAsState(slot.top, glide, label = "blockY")
                        val w by animateIntAsState(slot.width, glide, label = "blockW")
                        val h by animateIntAsState(slot.height, glide, label = "blockH")
                        Box(
                            modifier = Modifier
                                // the block in the hand is above every other block, wherever they glide to
                                .zIndex(if (lifted) 10f else 0f)
                                .offset { IntOffset(x, y) }
                                .size(with(density) { w.toDp() }, with(density) { h.toDp() })
                                .graphicsLayer {
                                    if (lifted) {
                                        translationX = finger.x - grab.x - x
                                        translationY = finger.y - grab.y - y
                                        scaleX = 1.03f
                                        scaleY = 1.03f
                                        shadowElevation = 24f
                                    }
                                    clip = false
                                },
                        ) {
                            block.content(Modifier.fillMaxSize())
                            if (editing) {
                                // taps on a block do nothing while arranging
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.5.dp, com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = if (lifted) 0.6f else 0.22f), RoundedCornerShape(18.dp))
                                        .pointerInput(Unit) { detectTapGestures { } },
                                )
                                ResizeHandle(
                                    modifier = Modifier.align(Alignment.BottomEnd),
                                    startState = { working.firstOrNull { it.id == state.id } },
                                    gridWidth = { gridWidth },
                                    onChange = { changed -> working = working.map { if (it.id == changed.id) changed else it } },
                                    onEnd = { saved = serialize(working) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** where the block in the hand lands if it's let go now: an outline that glides along as the other blocks make room */
@Composable
private fun DropPreview(slot: IntRect) {
    val density = LocalDensity.current
    val glide = spring<Int>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
    val x by animateIntAsState(slot.left, glide, label = "dropX")
    val y by animateIntAsState(slot.top, glide, label = "dropY")
    val w by animateIntAsState(slot.width, glide, label = "dropW")
    val h by animateIntAsState(slot.height, glide, label = "dropH")
    Box(
        Modifier
            .offset { IntOffset(x, y) }
            .size(with(density) { w.toDp() }, with(density) { h.toDp() })
            .clip(RoundedCornerShape(18.dp))
            .background(com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.07f))
            .border(1.5.dp, com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
    )
}

private class Slots(val rects: Map<String, IntRect>, val height: Int)

// the blocks in rows: a wide block has a row to itself, narrow ones go two to a row, and a row is as tall as its tallest block
private fun arrange(blocks: List<BlockState>, width: Int, density: androidx.compose.ui.unit.Density): Slots {
    val gap = with(density) { 10.dp.roundToPx() }
    val half = (width - gap) / 2
    val rects = LinkedHashMap<String, IntRect>()
    var y = 0
    var column = 0
    var rowHeight = 0
    for (state in blocks) {
        val h = heightOf(state, density).roundToInt()
        if (state.wide) {
            if (column == 1) { y += rowHeight + gap; column = 0; rowHeight = 0 }
            rects[state.id] = IntRect(0, y, width, y + h)
            y += h + gap
        } else {
            val x = if (column == 0) 0 else half + gap
            rects[state.id] = IntRect(x, y, x + half, y + h)
            rowHeight = maxOf(rowHeight, h)
            if (column == 0) {
                column = 1
            } else {
                y += rowHeight + gap; column = 0; rowHeight = 0
            }
        }
    }
    val total = (if (column == 1) y + rowHeight else y - gap).coerceAtLeast(0)
    return Slots(rects, total)
}

// a half-width card is 78dp tall and a full-width one 104dp, as they always were; each level above the first adds a row's worth
private fun heightOf(state: BlockState, density: androidx.compose.ui.unit.Density): Float = with(density) {
    val base = (if (state.wide) 104.dp else 78.dp).toPx()
    base + (state.levels - 1) * 88.dp.toPx()
}

// a block dragged by its corner: wide once it's pulled past three quarters of the grid's width, one more level for every row's worth of height added
private fun resized(start: BlockState, dx: Float, dy: Float, gridWidth: Int, density: androidx.compose.ui.unit.Density): BlockState = with(density) {
    val gap = 10.dp.toPx()
    val half = (gridWidth - gap) / 2f
    val startWidth = if (start.wide) gridWidth.toFloat() else half
    val wide = startWidth + dx > gridWidth * 0.75f
    val newBase = (if (wide) 104.dp else 78.dp).toPx()
    val levels = (1 + ((heightOf(start, density) + dy - newBase) / 88.dp.toPx()).roundToInt()).coerceIn(1, MaxLevels)
    BlockState(start.id, wide, levels)
}

@Composable
private fun BlocksPill(text: String, filled: Boolean = false, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (filled) com.mochyy.mochymusic.ui.theme.AppPalette.page else com.mochyy.mochymusic.ui.theme.AppPalette.ink,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (filled) com.mochyy.mochymusic.ui.theme.AppPalette.ink else com.mochyy.mochymusic.ui.theme.AppPalette.ink.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

/** the corner a block is stretched by while arranging */
@Composable
private fun ResizeHandle(
    modifier: Modifier,
    startState: () -> BlockState?,
    gridWidth: () -> Int,
    onChange: (BlockState) -> Unit,
    onEnd: () -> Unit,
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .pointerInput(Unit) {
                var start: BlockState? = null
                var accX = 0f
                var accY = 0f
                detectDragGestures(
                    onDragStart = { start = startState(); accX = 0f; accY = 0f },
                    onDrag = { change, amount ->
                        change.consume()
                        accX += amount.x
                        accY += amount.y
                        start?.let { onChange(resized(it, accX, accY, gridWidth(), this)) }
                    },
                    onDragEnd = onEnd,
                    onDragCancel = onEnd,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(16.dp)) {
            val stroke = 2.dp.toPx()
            drawLine(Color.White, Offset(size.width, size.height * 0.25f), Offset(size.width * 0.25f, size.height), stroke, StrokeCap.Round)
            drawLine(Color.White, Offset(size.width, size.height * 0.62f), Offset(size.width * 0.62f, size.height), stroke, StrokeCap.Round)
        }
    }
}
