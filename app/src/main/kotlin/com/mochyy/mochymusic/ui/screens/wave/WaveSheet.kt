// WaveSheet.kt
//
// What the wave plays, as a sheet: the service's own groups of settings. A group of many (genres) scrolls
// sideways as two rows of pills, languages wear their flags, and the moods are four dotted circles in their colours.

package com.mochyy.mochymusic.ui.screens.wave

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.module.WaveGroup
import com.mochyy.mochymusic.module.WaveOption
import com.mochyy.mochymusic.module.WaveSpec
import com.mochyy.mochymusic.ui.component.RemoteFocus
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** the sheet's colours, light or dark with the app */
private class SheetColors(dark: Boolean, val ink: Color) {
    val container = if (dark) Color(0xFF111111) else Color(0xFFF4F4F6)
    val pill = if (dark) Color(0xFF242424) else Color.White
    val pillOn = if (dark) Color(0xFF3A3A3D) else Color(0xFFDCDCE2)
    val title = ink.copy(alpha = 0.55f)
}

@Composable
private fun groupTitle(group: WaveGroup): String = when (group.key) {
    "diversity" -> stringResource(R.string.wave_group_diversity)
    "genre" -> stringResource(R.string.wave_group_genre)
    "moodEnergy" -> stringResource(R.string.wave_group_mood)
    "language" -> stringResource(R.string.wave_group_language)
    else -> group.label
}

@Composable
private fun optionLabel(group: WaveGroup, option: WaveOption): String = when (group.key) {
    "genre" -> when (option.id) {
        "rap" -> stringResource(R.string.wave_genre_rap)
        "rusrap" -> stringResource(R.string.wave_genre_rusrap)
        "pop" -> stringResource(R.string.wave_genre_pop)
        "ruspop" -> stringResource(R.string.wave_genre_ruspop)
        "dance" -> stringResource(R.string.wave_genre_dance)
        "electronics" -> stringResource(R.string.wave_genre_electronics)
        "rock" -> stringResource(R.string.wave_genre_rock)
        "indie" -> stringResource(R.string.wave_genre_indie)
        "metal" -> stringResource(R.string.wave_genre_metal)
        "jazz" -> stringResource(R.string.wave_genre_jazz)
        else -> option.label
    }
    else -> when (option.id) {
        "favorite" -> stringResource(R.string.wave_opt_favorite)
        "default" -> stringResource(R.string.wave_opt_default)
        "discover" -> stringResource(R.string.wave_opt_discover)
        "all" -> stringResource(R.string.wave_opt_all)
        "calm" -> stringResource(R.string.wave_opt_calm)
        "fun" -> stringResource(R.string.wave_opt_fun)
        "active" -> stringResource(R.string.wave_opt_active)
        "sad" -> stringResource(R.string.wave_opt_sad)
        "any" -> stringResource(R.string.wave_opt_any)
        "russian" -> stringResource(R.string.wave_opt_russian)
        "not-russian" -> stringResource(R.string.wave_opt_foreign)
        "without-words" -> stringResource(R.string.wave_opt_no_words)
        else -> option.label
    }
}

/** a genre's colours for its tile, the deep one and the light one */
private fun genreColors(id: String): Pair<Color, Color> = when (id) {
    "rap" -> Color(0xFF3A3F58) to Color(0xFF9AA6D6)
    "rusrap" -> Color(0xFF5B1E2B) to Color(0xFFE8708A)
    "pop" -> Color(0xFF8A2B6E) to Color(0xFFFF9AD5)
    "ruspop" -> Color(0xFF7A3A12) to Color(0xFFFFB36B)
    "dance" -> Color(0xFF6A1B9A) to Color(0xFFE08BFF)
    "electronics" -> Color(0xFF0B4F6C) to Color(0xFF5CE1FF)
    "rock" -> Color(0xFF4A1A12) to Color(0xFFFF6B4A)
    "indie" -> Color(0xFF2E5B2A) to Color(0xFFA8E07A)
    "metal" -> Color(0xFF1E1E1E) to Color(0xFFB8B8B8)
    "jazz" -> Color(0xFF6B4B12) to Color(0xFFFFD36B)
    else -> Color(0xFF333333) to Color(0xFFAAAAAA)
}

/** a mood's dot colours, from the light middle out to the edge */
private fun moodColors(id: String): Pair<Color, Color> = when (id) {
    "active" -> Color(0xFFFFC2B0) to Color(0xFFE5482A)
    "fun" -> Color(0xFFFFF0C2) to Color(0xFFF0A020)
    "calm" -> Color(0xFFC8F0EA) to Color(0xFF1E9E92)
    "sad" -> Color(0xFFD5DBFF) to Color(0xFF3C4FC8)
    else -> Color.White to Color.Gray
}

private fun picked(group: WaveGroup, value: String?): Set<String> =
    if (group.multi) value.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    else setOfNotNull(value?.takeIf { it.isNotBlank() && it != group.none })

/** what the group's value becomes when [option] is tapped */
private fun tapped(group: WaveGroup, value: String?, option: String): String {
    val now = picked(group, value)
    return when {
        group.multi -> group.options.map { it.id }.filter { if (it == option) it !in now else it in now }.joinToString(",")
        option in now && group.none != null -> group.none!!
        else -> option
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WaveSheet(
    spec: WaveSpec,
    settings: Map<String, String>,
    onChange: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = SheetColors(dark = scheme.background.luminance() < 0.5f, ink = scheme.onBackground)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.container,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
        ) {
            spec.groups.forEach { group ->
                val value = settings[group.key]
                val on = picked(group, value)
                val tap = { id: String -> onChange(group.key, tapped(group, value, id)) }
                val shown = group.options.filter { it.id != group.none }
                Text(
                    groupTitle(group),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.title,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(14.dp))
                when (group.key) {
                    "genre" -> GenreRows(group, shown, on, colors, tap)
                    "language" -> PillRow(shown, on, colors, tap) { option -> languageMark(option.id) to optionLabel(group, option) }
                    "moodEnergy" -> MoodRow(group, shown, on, colors, tap)
                    else -> PillRow(shown, on, colors, tap) { option -> null to optionLabel(group, option) }
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }
}

/** a rounded pill: a picture at its start (when it has one) and a name */
@Composable
private fun Pill(
    label: String,
    on: Boolean,
    colors: SheetColors,
    onClick: () -> Unit,
    height: Dp = 76.dp,
    mark: (@Composable () -> Unit)? = null,
) {
    val background by animateColorAsState(if (on) colors.pillOn else colors.pill, label = "pill")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2.6f))
            .background(background)
            .border(2.dp, if (on) colors.ink else Color.Transparent, RoundedCornerShape(height / 2.6f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick)
            .padding(start = if (mark != null) 10.dp else 22.dp, end = 22.dp),
    ) {
        if (mark != null) {
            mark()
            Spacer(Modifier.width(14.dp))
        }
        Text(
            label,
            fontSize = 19.sp,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PillRow(
    options: List<WaveOption>,
    on: Set<String>,
    colors: SheetColors,
    tap: (String) -> Unit,
    content: @Composable (WaveOption) -> Pair<(@Composable () -> Unit)?, String>,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        options.forEach { option ->
            val (mark, label) = content(option)
            Pill(label, option.id in on, colors, { tap(option.id) }, mark = mark)
        }
    }
}

/** many genres: two rows that scroll sideways together, any number picked or none */
@Composable
private fun GenreRows(group: WaveGroup, options: List<WaveOption>, on: Set<String>, colors: SheetColors, tap: (String) -> Unit) {
    val rows = listOf(options.filterIndexed { i, _ -> i % 2 == 0 }, options.filterIndexed { i, _ -> i % 2 == 1 })
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { option ->
                    Pill(
                        optionLabel(group, option),
                        option.id in on,
                        colors,
                        { tap(option.id) },
                        height = 84.dp,
                        mark = { GenreTile(option.id) },
                    )
                }
            }
        }
    }
}

/** a genre's square: its colour with a dotted light falling across it */
@Composable
private fun GenreTile(id: String) {
    val (deep, light) = genreColors(id)
    Canvas(
        Modifier
            .size(62.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(light.copy(alpha = 0.85f), deep, deep))),
    ) {
        val step = size.width / 9f
        for (row in 0 until 9) for (col in 0 until 9) {
            val x = (col + 0.5f) * step
            val y = (row + 0.5f) * step
            // bigger dots toward the top-left corner, fading out across the square
            val k = (1f - (x + y) / (size.width * 1.6f)).coerceIn(0f, 1f)
            if (k < 0.08f) continue
            drawCircle(light.copy(alpha = 0.25f + 0.55f * k), radius = step * 0.42f * k, center = Offset(x, y))
        }
    }
}

/** the flag a language is shown with, or a note for songs with no words */
private fun languageMark(id: String): (@Composable () -> Unit)? = when (id) {
    "russian" -> RussianMark
    "not-russian" -> BritishMark
    "without-words" -> NoWordsMark
    else -> null
}

private val RussianMark: @Composable () -> Unit = { RussianFlag() }
private val BritishMark: @Composable () -> Unit = { BritishFlag() }
private val NoWordsMark: @Composable () -> Unit = {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF6C6C70)),
    ) {
        Icon(painterResource(R.drawable.music_note), null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun RussianFlag() {
    Canvas(Modifier.size(56.dp).clip(CircleShape)) {
        val third = size.height / 3f
        drawRect(Color.White, size = size.copy(height = third))
        drawRect(Color(0xFF0039A6), topLeft = Offset(0f, third), size = size.copy(height = third))
        drawRect(Color(0xFFD52B1E), topLeft = Offset(0f, third * 2), size = size.copy(height = third + 1f))
    }
}

@Composable
private fun BritishFlag() {
    Canvas(Modifier.size(56.dp).clip(CircleShape)) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF012169))
        // the saltires: white, then the thinner red over them
        drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.2f)
        drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.2f)
        drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.07f)
        drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.07f)
        // the cross: white, then red
        drawRect(Color.White, topLeft = Offset(w * 0.4f, 0f), size = size.copy(width = w * 0.2f))
        drawRect(Color.White, topLeft = Offset(0f, h * 0.4f), size = size.copy(height = h * 0.2f))
        drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.45f, 0f), size = size.copy(width = w * 0.1f))
        drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.45f), size = size.copy(height = h * 0.1f))
    }
}

/** the four moods: a dotted circle each in its colour, its name below; tapping the picked one lets it go */
@Composable
private fun MoodRow(group: WaveGroup, options: List<WaveOption>, on: Set<String>, colors: SheetColors, tap: (String) -> Unit) {
    val time by rememberInfiniteTransition(label = "moods").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(durationMillis = 6_000, easing = LinearEasing), RepeatMode.Restart),
        label = "moodTime",
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        options.forEachIndexed { index, option ->
            val picked = option.id in on
            val dim = on.isNotEmpty() && !picked
            val scale by animateFloatAsState(if (picked) 1.08f else 1f, label = "moodScale")
            val fade by animateFloatAsState(if (dim) 0.4f else 1f, label = "moodFade")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { tap(option.id) }
                    .padding(vertical = 8.dp),
            ) {
                val (middle, edge) = moodColors(option.id)
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .padding(4.dp)
                        .scale(scale),
                ) {
                    val cells = 9
                    val step = size.width / cells
                    val radius = size.width / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    // each circle breathes a little, a beat apart from the next
                    val breath = 0.5f + 0.5f * sin(time + index * 1.6f)
                    for (row in 0 until cells) for (col in 0 until cells) {
                        val p = Offset((col + 0.5f) * step, (row + 0.5f) * step)
                        val dx = p.x - center.x
                        val dy = p.y - center.y
                        val d = sqrt(dx * dx + dy * dy) / radius
                        if (d > 1f) continue
                        val size01 = (1f - 0.6f * d * d) * (0.9f + 0.1f * breath)
                        drawCircle(
                            color = lerp(middle, edge, (d * 1.1f).coerceIn(0f, 1f)).copy(alpha = fade),
                            radius = step * 0.4f * size01,
                            center = p,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    optionLabel(group, option),
                    fontSize = 15.sp,
                    fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
                    color = colors.ink.copy(alpha = if (dim) 0.45f else 0.9f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
