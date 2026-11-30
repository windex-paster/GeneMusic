// CustomisationPlayerLook.kt
//
// The customisation page's "Player" block: the background behind the player, then four rows that each open a
// sheet of choices drawn as what they'd look like: how the queue's rows read, where the title sits, the seek bar
// and the shape behind the play button.

package com.mochyy.mochymusic.ui.screens.gesture

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.PlayButtonShape
import com.mochyy.mochymusic.constants.PlayButtonShapeKey
import com.mochyy.mochymusic.constants.PlayerBackgroundStyle
import com.mochyy.mochymusic.constants.PlayerBackgroundStyleKey
import com.mochyy.mochymusic.constants.PlayerQueueStyle
import com.mochyy.mochymusic.constants.PlayerQueueStyleKey
import com.mochyy.mochymusic.constants.PlayerTitleAlign
import com.mochyy.mochymusic.constants.PlayerTitleAlignKey
import com.mochyy.mochymusic.constants.SeekBarStyleKey
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.SeekBarStyle
import com.mochyy.mochymusic.ui.component.SeekBarTrack
import com.mochyy.mochymusic.utils.rememberEnumPreference

private val RowCard = Color(0xFF1C1C1E)
private val Tile = Color(0xFF262626)
private val Muted = Color(0xFF9A9A9E)

private enum class LookSheet { QUEUE, TITLE, SLIDER, PLAY }

private enum class BackdropKind { NONE, TINT, COMBINED, COVER, COLOR }

private class BackdropChoice(val style: PlayerBackgroundStyle, val kind: BackdropKind, @StringRes val label: Int)

// the five looks, each on the background the player already has that's nearest to it
private val Backdrops = listOf(
    BackdropChoice(PlayerBackgroundStyle.DARK_GRADIENT, BackdropKind.NONE, R.string.player_look_bg_none),
    BackdropChoice(PlayerBackgroundStyle.COVER_GRADIENT, BackdropKind.TINT, R.string.player_look_bg_tint),
    BackdropChoice(PlayerBackgroundStyle.AMBIENT, BackdropKind.COMBINED, R.string.player_look_bg_combined),
    BackdropChoice(PlayerBackgroundStyle.APPLE_MUSIC, BackdropKind.COVER, R.string.player_look_bg_cover),
    BackdropChoice(PlayerBackgroundStyle.SOLID, BackdropKind.COLOR, R.string.player_look_bg_color),
)

private class SeekChoice(val style: SeekBarStyle, @StringRes val label: Int)

private val SeekChoices = listOf(
    SeekChoice(SeekBarStyle.DEFAULT, R.string.player_look_seek_classic),
    SeekChoice(SeekBarStyle.PLAIN, R.string.player_look_seek_thin),
    SeekChoice(SeekBarStyle.SMOOTH, R.string.pc_seek_smooth),
    SeekChoice(SeekBarStyle.M3_EXPRESSIVE, R.string.player_look_seek_wavy),
    SeekChoice(SeekBarStyle.FLOW, R.string.pc_seek_flow),
    SeekChoice(SeekBarStyle.BARS, R.string.pc_seek_bars),
    SeekChoice(SeekBarStyle.M3_EXPRESSIVE_LINE, R.string.player_look_seek_live),
)

@Composable
internal fun PlayerLookSection() {
    var background by rememberEnumPreference(PlayerBackgroundStyleKey, PlayerBackgroundStyle.COVER_GRADIENT)
    var queue by rememberEnumPreference(PlayerQueueStyleKey, PlayerQueueStyle.NORMAL)
    var align by rememberEnumPreference(PlayerTitleAlignKey, PlayerTitleAlign.START)
    var seek by rememberEnumPreference(SeekBarStyleKey, SeekBarStyle.DEFAULT)
    var shape by rememberEnumPreference(PlayButtonShapeKey, PlayButtonShape.CIRCLE)
    var sheet by rememberSaveable { mutableStateOf<LookSheet?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.player_look_bg_title), style = CardLabelStyle, color = Muted)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(RowCard)
                .padding(vertical = 8.dp),
        ) {
            Backdrops.forEach { choice ->
                val on = choice.style == background
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { background = choice.style }
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                ) {
                    BackdropThumb(choice.kind)
                    Spacer(Modifier.width(24.dp))
                    Text(
                        stringResource(choice.label),
                        fontSize = 20.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (on) Color.White else Muted,
                        modifier = Modifier.weight(1f),
                    )
                    if (on) Icon(painterResource(R.drawable.check), null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(RowCard)
                .padding(vertical = 6.dp),
        ) {
            LookRow(R.string.player_look_queue, R.string.player_look_queue_sub, { sheet = LookSheet.QUEUE }) { QueuePreview(queue) }
            LookRow(R.string.player_look_title, R.string.player_look_title_sub, { sheet = LookSheet.TITLE }) { TitlePreview(align) }
            LookRow(R.string.player_look_seek, R.string.player_look_seek_sub, { sheet = LookSheet.SLIDER }) { SeekPreview(seek) }
            LookRow(R.string.player_look_play, R.string.player_look_play_sub, { sheet = LookSheet.PLAY }) { PlayPreview(shape) }
        }
    }

    when (sheet) {
        LookSheet.QUEUE -> ChoiceSheet(
            options = PlayerQueueStyle.entries.map {
                Choice(it, if (it == PlayerQueueStyle.NORMAL) R.string.player_look_queue_normal else R.string.player_look_queue_expanded) { QueuePreview(it) }
            },
            selected = queue,
            onSelect = { queue = it },
            onDismiss = { sheet = null },
        )
        LookSheet.TITLE -> ChoiceSheet(
            options = PlayerTitleAlign.entries.map {
                Choice(it, when (it) {
                    PlayerTitleAlign.START -> R.string.player_look_title_left
                    PlayerTitleAlign.CENTER -> R.string.player_look_title_center
                    PlayerTitleAlign.END -> R.string.player_look_title_right
                }) { TitlePreview(it) }
            },
            selected = align,
            onSelect = { align = it },
            onDismiss = { sheet = null },
        )
        LookSheet.SLIDER -> ChoiceSheet(
            options = SeekChoices.map { choice -> Choice(choice.style, choice.label) { SeekPreview(choice.style) } },
            selected = seek,
            onSelect = { seek = it },
            onDismiss = { sheet = null },
        )
        LookSheet.PLAY -> ChoiceSheet(
            options = PlayButtonShape.entries.map {
                Choice(it, when (it) {
                    PlayButtonShape.CIRCLE -> R.string.player_look_play_circle
                    PlayButtonShape.SQUARE -> R.string.player_look_play_square
                    PlayButtonShape.PLAIN -> R.string.player_look_play_plain
                }) { PlayPreview(it) }
            },
            selected = shape,
            onSelect = { shape = it },
            onDismiss = { sheet = null },
        )
        null -> Unit
    }
}

@Composable
private fun LookRow(@StringRes title: Int, @StringRes caption: Int, onClick: () -> Unit, preview: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(title), fontSize = 21.sp, fontWeight = FontWeight.Medium, color = Color.White)
            Text(stringResource(caption), fontSize = 15.sp, color = Muted)
        }
        Spacer(Modifier.width(12.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(width = 96.dp, height = 60.dp).clip(RoundedCornerShape(16.dp)).background(Tile),
        ) { preview() }
    }
}

// a little phone: the background's look with a cover and a bar on it
@Composable
private fun BackdropThumb(kind: BackdropKind) {
    val fill: Modifier = when (kind) {
        BackdropKind.NONE -> Modifier.background(Color(0xFF0B0B0B))
        BackdropKind.TINT -> Modifier.background(Brush.verticalGradient(0f to Color(0xFF9A9A9C), 0.55f to Color(0xFF0B0B0B)))
        BackdropKind.COMBINED -> Modifier.background(Brush.linearGradient(listOf(Color(0xFF6A6A6C), Color(0xFF0B0B0B), Color(0xFF4A4A4C))))
        BackdropKind.COVER -> Modifier.background(Color(0xFF7A7A7C))
        BackdropKind.COLOR -> Modifier.background(Color(0xFF444446))
    }
    Box(modifier = Modifier.size(width = 62.dp, height = 84.dp).clip(RoundedCornerShape(16.dp)).then(fill)) {
        Box(
            Modifier.align(Alignment.TopCenter).padding(top = 14.dp).size(26.dp).clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = if (kind == BackdropKind.NONE) 0.14f else 0.3f)),
        )
        if (kind == BackdropKind.COVER) {
            Box(Modifier.align(Alignment.CenterEnd).size(28.dp).clip(CircleShape).background(Color(0xFF2E2E30)))
        }
        Box(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp).size(width = 30.dp, height = 4.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = 0.45f)),
        )
    }
}

@Composable
private fun QueuePreview(style: PlayerQueueStyle) {
    val bar = Color.White.copy(alpha = 0.4f)
    if (style == PlayerQueueStyle.NORMAL) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(34.dp, 30.dp, 26.dp, 20.dp).forEach { w ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f)))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(width = w, height = 3.dp).clip(CircleShape).background(bar))
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(2) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.18f)))
                    Spacer(Modifier.width(7.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.size(width = 34.dp, height = 4.dp).clip(CircleShape).background(bar))
                        Box(Modifier.size(width = 22.dp, height = 3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun TitlePreview(align: PlayerTitleAlign) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalAlignment = when (align) {
            PlayerTitleAlign.START -> Alignment.Start
            PlayerTitleAlign.CENTER -> Alignment.CenterHorizontally
            PlayerTitleAlign.END -> Alignment.End
        },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(width = 44.dp, height = 5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.55f)))
        Box(Modifier.size(width = 28.dp, height = 4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.28f)))
    }
}

@Composable
private fun SeekPreview(style: SeekBarStyle) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(30.dp)) {
        SeekBarTrack(
            style = style,
            fraction = 0.5f,
            activeColor = Color.White,
            inactiveColor = Color.White.copy(alpha = 0.24f),
            animateWave = true,
        )
    }
}

@Composable
private fun PlayPreview(shape: PlayButtonShape) {
    when (shape) {
        PlayButtonShape.CIRCLE -> Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.play), null, tint = Color.Black, modifier = Modifier.size(17.dp))
        }
        PlayButtonShape.SQUARE -> Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF909092)), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.play), null, tint = Color.Black, modifier = Modifier.size(17.dp))
        }
        PlayButtonShape.PLAIN -> Icon(painterResource(R.drawable.play), null, tint = Color(0xFF909092), modifier = Modifier.size(26.dp))
    }
}

private class Choice<T>(val value: T, @StringRes val label: Int, val preview: @Composable () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChoiceSheet(options: List<Choice<T>>, selected: T, onSelect: (T) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF0B0B0B),
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            options.forEach { option ->
                val on = option.value == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(if (on) Color(0xFF1C1C1E) else Color(0xFF141414))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus) { onSelect(option.value) },
                ) { option.preview() }
                Text(
                    stringResource(option.label),
                    fontSize = 18.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) Color.White else Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp),
                )
            }
        }
    }
}
