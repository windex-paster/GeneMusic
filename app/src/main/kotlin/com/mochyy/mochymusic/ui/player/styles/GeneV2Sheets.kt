package com.mochyy.mochymusic.ui.player.styles

import android.content.Context
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.backend.CatalogBackend
import com.mochyy.mochymusic.constants.KeepScreenOn
import com.mochyy.mochymusic.extensions.toggleRepeatMode
import com.mochyy.mochymusic.floating.rememberFloatingLyricsSwitch
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.TrackQuery
import com.mochyy.mochymusic.module.catalog.SearchFilter
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.modules.SourceModules
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.playback.DownloadUtil
import com.mochyy.mochymusic.playback.ExoDownloadService
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.player.info.ProviderLogo
import com.mochyy.mochymusic.ui.player.share.song.SongShare
import com.mochyy.mochymusic.ui.theme.AppPalette
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Available customizable actions for Gene 2 player slots.
 * Comments and Profile are intentionally excluded per spec;
 * «Похоже» is renamed «Радио», Like is Thumbs-Up (red when active), Download shows blue check when saved.
 */
internal enum class GeneV2Button(val id: String, val labelRu: String) {
    SHUFFLE("shuffle", "Перемешать"),
    PREVIOUS("previous", "Назад"),
    NEXT("next", "Вперёд"),
    REPEAT("repeat", "Повтор"),
    LIKE("like", "Лайк"),
    DISLIKE("dislike", "Дизлайк"),
    RADIO("radio", "Радио"),
    EQUALIZER("equalizer", "Эквалайзер"),
    DEVICES("devices", "Устройства"),
    LYRICS("lyrics", "Текст песни"),
    DOWNLOAD("download", "Скачать"),
    QUEUE("queue", "Очередь"),
    ADD_TO_PLAYLIST("add", "В плейлист"),
    SHARE("share", "Поделиться"),
    QUALITY("quality", "Звук"),
    SPEED("speed", "Скорость"),
    SLEEP_TIMER("sleep", "Таймер сна"),
    ;

    companion object {
        fun of(id: String?): GeneV2Button? = when (id) {
            "similar" -> RADIO
            else -> entries.firstOrNull { it.id == id }
        }
    }
}

internal val GeneV2TransportSlots = listOf("t0", "t1", "t3", "t4")
internal val GeneV2LeftPillSlots = listOf("l0", "l1")
internal val GeneV2RightPillSlots = listOf("r0", "r1", "r2", "r3", "r4")
internal val GeneV2AllSlots = GeneV2TransportSlots + GeneV2LeftPillSlots + GeneV2RightPillSlots

internal val GeneV2DefaultSlots: Map<String, GeneV2Button?> = mapOf(
    "t0" to GeneV2Button.SHUFFLE,
    "t1" to GeneV2Button.PREVIOUS,
    "t3" to GeneV2Button.NEXT,
    "t4" to GeneV2Button.ADD_TO_PLAYLIST,
    "l0" to GeneV2Button.LIKE,
    "l1" to GeneV2Button.RADIO,
    "r0" to GeneV2Button.EQUALIZER,
    "r1" to GeneV2Button.DEVICES,
    "r2" to GeneV2Button.LYRICS,
    "r3" to GeneV2Button.DOWNLOAD,
    "r4" to GeneV2Button.QUEUE,
)

internal fun parseGeneV2Slots(saved: String): Map<String, GeneV2Button?> {
    if (saved.isBlank()) return GeneV2DefaultSlots
    val picked = saved.split(';').mapNotNull { part ->
        val bits = part.split('=')
        if (bits.size != 2 || bits[0] !in GeneV2AllSlots) null
        else bits[0] to (if (bits[1] == "none") null else GeneV2Button.of(bits[1]))
    }.toMap()
    return GeneV2AllSlots.associateWith { slot ->
        if (slot in picked) picked[slot] else GeneV2DefaultSlots[slot]
    }
}

internal fun saveGeneV2Slots(places: Map<String, GeneV2Button?>): String =
    GeneV2AllSlots.joinToString(";") { "$it=${places[it]?.id ?: "none"}" }

@DrawableRes
internal fun geneV2ButtonDrawable(button: GeneV2Button, active: Boolean): Int = when (button) {
    GeneV2Button.SHUFFLE -> if (active) R.drawable.shuffle_on else R.drawable.shuffle
    GeneV2Button.PREVIOUS -> R.drawable.skip_previous
    GeneV2Button.NEXT -> R.drawable.skip_next
    GeneV2Button.REPEAT -> if (active) R.drawable.repeat_on else R.drawable.repeat
    GeneV2Button.LIKE -> R.drawable.thumb_up
    GeneV2Button.DISLIKE -> R.drawable.thumb_down
    GeneV2Button.RADIO -> R.drawable.sparks
    GeneV2Button.EQUALIZER -> R.drawable.graphic_eq
    GeneV2Button.DEVICES -> R.drawable.cast
    GeneV2Button.LYRICS -> R.drawable.lyrics
    GeneV2Button.DOWNLOAD -> if (active) R.drawable.check else R.drawable.download
    GeneV2Button.QUEUE -> R.drawable.queue_music
    GeneV2Button.ADD_TO_PLAYLIST -> R.drawable.playlist_add
    GeneV2Button.SHARE -> R.drawable.share
    GeneV2Button.QUALITY -> R.drawable.tune
    GeneV2Button.SPEED -> R.drawable.speed
    GeneV2Button.SLEEP_TIMER -> R.drawable.sleep_timer
}

internal fun runGeneV2Button(
    button: GeneV2Button,
    connection: PlayerConnection?,
    actions: StyleActions,
    downloadUtil: DownloadUtil,
    context: Context,
) {
    when (button) {
        GeneV2Button.SHUFFLE -> connection?.let { it.player.shuffleModeEnabled = !it.player.shuffleModeEnabled }
        GeneV2Button.PREVIOUS -> connection?.seekToPrevious()
        GeneV2Button.NEXT -> connection?.seekToNext()
        GeneV2Button.REPEAT -> connection?.player?.toggleRepeatMode()
        GeneV2Button.LIKE -> connection?.toggleLike()
        GeneV2Button.DISLIKE -> connection?.stopRecommendingCurrent()
        GeneV2Button.RADIO -> connection?.startRadioSeamlessly()
        GeneV2Button.EQUALIZER -> actions.onEqualizer?.invoke() ?: actions.onOpenRoute("equalizer")
        GeneV2Button.DEVICES -> actions.onOpenSheet?.invoke(SheetKind.Devices)
        GeneV2Button.LYRICS -> actions.onLyrics?.invoke()
        GeneV2Button.DOWNLOAD -> {
            val song = connection?.mediaMetadata?.value ?: return
            if (song.localUri != null) return
            val existing = downloadUtil.downloads.value[song.id]?.state
            if (existing == Download.STATE_COMPLETED || existing == Download.STATE_DOWNLOADING || existing == Download.STATE_QUEUED) {
                DownloadService.sendRemoveDownload(context, ExoDownloadService::class.java, song.id, false)
            } else {
                val request = DownloadRequest.Builder(song.id, song.id.toUri())
                    .setCustomCacheKey(song.id)
                    .setData(song.title.toByteArray())
                    .build()
                DownloadService.sendAddDownload(context, ExoDownloadService::class.java, request, false)
            }
        }
        GeneV2Button.QUEUE -> actions.onQueue?.invoke()
        GeneV2Button.ADD_TO_PLAYLIST -> actions.onOpenSheet?.invoke(SheetKind.AddToPlaylist)
        GeneV2Button.SHARE -> connection?.mediaMetadata?.value?.let { SongShare.open(it) }
        GeneV2Button.QUALITY -> actions.onOpenSheet?.invoke(SheetKind.StreamInfo)
        GeneV2Button.SPEED -> actions.onOpenSheet?.invoke(SheetKind.Speed)
        GeneV2Button.SLEEP_TIMER -> actions.onOpenSheet?.invoke(SheetKind.SleepTimer)
    }
}

internal val GeneV2RedLike = Color(0xFFFF3B30)
internal val GeneV2BlueCheck = Color(0xFF2196F3)
internal val GeneV2GreenCheck = Color(0xFF34C759)

@Composable
internal fun GeneV2Glyph(
    button: GeneV2Button,
    active: Boolean,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
) {
    when {
        button == GeneV2Button.LIKE -> Icon(
            imageVector = Icons.Filled.ThumbUp,
            contentDescription = button.labelRu,
            tint = if (active) GeneV2RedLike else tint,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.DISLIKE -> Icon(
            imageVector = Icons.Filled.ThumbDown,
            contentDescription = button.labelRu,
            tint = if (active) Color.White else tint,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.DOWNLOAD && active -> Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(GeneV2BlueCheck),
        ) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = button.labelRu,
                tint = Color.White,
                modifier = Modifier.size(size * 0.64f),
            )
        }
        else -> Icon(
            painter = painterResource(geneV2ButtonDrawable(button, active)),
            contentDescription = button.labelRu,
            tint = tint,
            modifier = Modifier.size(size),
        )
    }
}

private val SheetSurfaceDark: Color
    get() = AppPalette.customSheet ?: Color(0xFF141416)

private val SheetCardDark: Color
    get() = AppPalette.customSurface ?: Color(0xFF1D1E21)

private val SheetHairline: Color
    get() = Color.White.copy(alpha = 0.08f)

private val SheetMuted: Color
    get() = AppPalette.customSecondaryInk ?: Color(0xFF8E8E93)

/**
 * Full dark minimal ⋮ menu matching Screenshot 1 + requirements 2 & 3:
 * - Header: cover, track title, clickable artist, Share arrow
 * - Quick 3-button card: В плейлист | Скачать (blue check when downloaded) | В чат
 * - Radio («Радио») + Не рекомендовать артиста
 * - Устройства, Источник (opens Dynamic Source sheet), Звук, Эквалайзер, Скорость, Таймер сна, Кнопки плеера
 * - New blocks below: Полное видео, Плавающие тексты, Не гасить экран, Изменить данные трека
 */
@Composable
internal fun GeneV2MoreMenuSheet(
    track: StyleTrack,
    metadata: MediaMetadata?,
    currentProviderId: String?,
    currentProviderName: String?,
    formatLabel: String,
    speedLabel: String,
    downloaded: Boolean,
    canOpenArtist: Boolean,
    onOpenArtist: () -> Unit,
    onDownloadClick: () -> Unit,
    onOpenSourcePicker: () -> Unit,
    onOpenButtonCustomizer: () -> Unit,
    actions: StyleActions,
    connection: PlayerConnection?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val (floatingLyricsOn, setFloatingLyricsOn) = rememberFloatingLyricsSwitch()
    var keepScreenOn by rememberPreference(KeepScreenOn, defaultValue = false)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SheetSurfaceDark)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {}
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Grab handle
            Box(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f)),
                )
            }

            // Track header row (cover + title/clickable artist + share)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                AsyncImage(
                    model = track.artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title.ifBlank { "Без названия" },
                        color = Color.White,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = track.artist,
                        color = SheetMuted,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .then(
                                if (canOpenArtist) {
                                    Modifier.clickable {
                                        onDismiss()
                                        onOpenArtist()
                                    }
                                } else Modifier,
                            ),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable {
                            metadata?.let { SongShare.open(it) }
                            onDismiss()
                        },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.share),
                        contentDescription = "Поделиться",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Card 1: Quick 3 actions (В плейлист | Скачать | В чат)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SheetCardDark)
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickMenuPillTile(
                    label = "В плейлист",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        actions.onOpenSheet?.invoke(SheetKind.AddToPlaylist)
                    },
                ) {
                    Icon(painterResource(R.drawable.playlist_add), null, tint = Color.White, modifier = Modifier.size(24.dp))
                }

                QuickMenuPillTile(
                    label = if (downloaded) "Скачано" else "Скачать",
                    modifier = Modifier.weight(1f),
                    onClick = onDownloadClick,
                ) {
                    if (downloaded) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(24.dp).clip(CircleShape).background(GeneV2BlueCheck),
                        ) {
                            Icon(painterResource(R.drawable.check), null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Icon(painterResource(R.drawable.download), null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                QuickMenuPillTile(
                    label = "В чат",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        metadata?.let { SongShare.open(it) }
                        onDismiss()
                    },
                ) {
                    Icon(painterResource(R.drawable.send_chat), null, tint = Color.White, modifier = Modifier.size(23.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Card 2: Радио + Не рекомендовать артиста
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SheetCardDark),
            ) {
                MenuActionRow(
                    title = "Радио",
                    trailingChevron = true,
                    onClick = {
                        connection?.startRadioSeamlessly()
                        onDismiss()
                    },
                ) {
                    Icon(painterResource(R.drawable.sparks), null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Не рекомендовать артиста",
                    trailingChevron = false,
                    onClick = {
                        connection?.stopRecommendingCurrent()
                        onDismiss()
                    },
                ) {
                    Icon(Icons.Filled.Block, null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Card 3: Settings rows (Устройства .. Кнопки плеера)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SheetCardDark),
            ) {
                MenuActionRow(
                    title = "Устройства",
                    onClick = {
                        onDismiss()
                        actions.onOpenSheet?.invoke(SheetKind.Devices)
                    },
                ) {
                    Icon(painterResource(R.drawable.cast), null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Источник",
                    value = currentProviderName ?: currentProviderId ?: "Авто",
                    onClick = {
                        onDismiss()
                        onOpenSourcePicker()
                    },
                ) {
                    Icon(Icons.Filled.SwapHoriz, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Звук",
                    value = formatLabel,
                    onClick = {
                        onDismiss()
                        (actions.onStreamInfo ?: { actions.onOpenSheet?.invoke(SheetKind.StreamInfo) })()
                    },
                ) {
                    Icon(painterResource(R.drawable.graphic_eq), null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Эквалайзер",
                    onClick = {
                        onDismiss()
                        actions.onEqualizer?.invoke() ?: actions.onOpenRoute("equalizer")
                    },
                ) {
                    Icon(painterResource(R.drawable.equalizer), null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Скорость",
                    value = speedLabel,
                    onClick = {
                        onDismiss()
                        actions.onOpenSheet?.invoke(SheetKind.Speed)
                    },
                ) {
                    Icon(painterResource(R.drawable.speed), null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Таймер сна",
                    onClick = {
                        onDismiss()
                        actions.onOpenSheet?.invoke(SheetKind.SleepTimer)
                    },
                ) {
                    Icon(painterResource(R.drawable.sleep_timer), null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Кнопки плеера",
                    onClick = {
                        onDismiss()
                        onOpenButtonCustomizer()
                    },
                ) {
                    Icon(painterResource(R.drawable.tune), null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            // Card 4: NEW blocks below player (Req 3):
            // Полное видео, Плавающие тексты, Не гасить экран, Изменить данные трека
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SheetCardDark),
            ) {
                MenuActionRow(
                    title = "Полное видео",
                    onClick = {
                        onDismiss()
                        actions.onFullVideo?.invoke()
                    },
                ) {
                    Icon(Icons.Filled.OndemandVideo, null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuToggleRow(
                    title = "Плавающие тексты",
                    checked = floatingLyricsOn,
                    onCheckedChange = setFloatingLyricsOn,
                ) {
                    Icon(Icons.Filled.Subtitles, null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuToggleRow(
                    title = "Не гасить экран",
                    checked = keepScreenOn,
                    onCheckedChange = {
                        keepScreenOn = it
                        Toast.makeText(
                            context,
                            if (it) "Экран не будет гаснуть" else "Автовыключение экрана включено",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                ) {
                    Icon(Icons.Filled.BrightnessHigh, null, tint = Color.White, modifier = Modifier.size(21.dp))
                }
                HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                MenuActionRow(
                    title = "Изменить данные трека",
                    onClick = {
                        onDismiss()
                        actions.onOpenSheet?.invoke(SheetKind.SongEdit)
                    },
                ) {
                    Icon(painterResource(R.drawable.edit), null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun QuickMenuPillTile(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        icon()
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 13.5.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun MenuActionRow(
    title: String,
    value: String? = null,
    trailingChevron: Boolean = true,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (!value.isNullOrBlank()) {
            Text(
                text = value,
                color = SheetMuted,
                fontSize = 14.5.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
        }
        if (trailingChevron) {
            Icon(
                painter = painterResource(R.drawable.navigate_next),
                contentDescription = null,
                tint = SheetMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun MenuToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color.White,
                uncheckedThumbColor = Color.White.copy(alpha = 0.75f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.18f),
            ),
        )
    }
}

// =========================================================================
// REQUIREMENT 4: Dynamic Source Picker Sheet
// =========================================================================

private sealed interface SourceProbeState {
    data object Checking : SourceProbeState
    data class Found(
        val title: String,
        val artist: String,
        val durationMs: Long?,
        val query: TrackQuery,
        val videoId: String? = null,
    ) : SourceProbeState
    data object NotFound : SourceProbeState
}

@Composable
internal fun GeneV2DynamicSourceSheet(
    song: MediaMetadata?,
    currentProviderId: String?,
    connection: PlayerConnection?,
    onDismiss: () -> Unit,
) {
    val service = connection?.service
    val modules = service?.sourceModules
    val order by (modules?.order ?: remember { kotlinx.coroutines.flow.MutableStateFlow<List<String>>(emptyList()) }).collectAsState()
    val entries by (modules?.entries ?: remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.mochyy.mochymusic.modules.ModuleEntry>>(emptyList()) }).collectAsState()
    val youTubeOn by (modules?.youTubeEnabled ?: remember { kotlinx.coroutines.flow.MutableStateFlow(false) }).collectAsState()

    val usableProviders = remember(order, entries, youTubeOn, currentProviderId) {
        val raw = if (modules != null) order.filter { modules.isUsable(it) } else emptyList()
        val ordered = if (currentProviderId != null && currentProviderId in raw) {
            listOf(currentProviderId) + raw.filter { it != currentProviderId }
        } else {
            raw
        }
        ordered
    }

    val probeStates = remember(song?.id) { mutableStateMapOf<String, SourceProbeState>() }

    LaunchedEffect(song?.id, usableProviders) {
        if (modules == null || song == null) return@LaunchedEffect
        modules.refresh()
        usableProviders.forEach { pid ->
            if (pid == currentProviderId) {
                probeStates[pid] = SourceProbeState.Found(
                    title = song.title,
                    artist = song.artists.joinToString { it.name },
                    durationMs = if (song.duration > 0) song.duration * 1000L else null,
                    query = TrackQuery(
                        title = song.title,
                        artists = song.artists.map { it.name },
                        album = song.album?.title,
                        durationMs = if (song.duration > 0) song.duration * 1000L else null,
                    ),
                )
            } else {
                probeStates[pid] = SourceProbeState.Checking
            }
        }
        val queryText = listOfNotNull(
            song.artists.firstOrNull()?.name?.takeIf { it.isNotBlank() },
            song.title.takeIf { it.isNotBlank() },
        ).joinToString(" ").ifBlank { song.title }
        val trackQuery = TrackQuery(
            title = song.title,
            artists = song.artists.map { it.name },
            album = song.album?.title,
            durationMs = if (song.duration > 0) song.duration * 1000L else null,
        )

        coroutineScope {
            usableProviders.filter { it != currentProviderId }.map { pid ->
                async(Dispatchers.IO) {
                    val result = withTimeoutOrNull(7_000L) {
                        probeSourceForTrack(modules, pid, queryText, trackQuery)
                    }
                    probeStates[pid] = result ?: SourceProbeState.NotFound
                }
            }.awaitAll()
        }
    }

    val checkingAny = probeStates.values.any { it is SourceProbeState.Checking }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SheetSurfaceDark)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.28f)))
            }
            Text(
                text = "Источники трека",
                color = Color.White,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Тапните по найденному источнику, чтобы переключиться",
                color = SheetMuted,
                fontSize = 13.sp,
                lineHeight = 16.sp,
            )
            Spacer(Modifier.height(14.dp))

            usableProviders.forEach { pid ->
                val state = probeStates[pid] ?: SourceProbeState.Checking
                val isCurrent = pid == currentProviderId
                val visible = isCurrent || state !is SourceProbeState.NotFound

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(240)),
                ) {
                    val providerName = modules?.nameOf(pid) ?: pid
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SheetCardDark)
                            .then(
                                if (isCurrent) Modifier.border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                else Modifier,
                            )
                            .clickable(enabled = state is SourceProbeState.Found) {
                                val found = state as? SourceProbeState.Found ?: return@clickable
                                if (isCurrent) {
                                    service?.providerSwitch?.force(pid)
                                } else {
                                    service?.providerSwitch?.forceWithQuery(
                                        providerId = pid,
                                        query = found.query,
                                        videoId = found.videoId,
                                        fromStart = false,
                                    )
                                }
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            ProviderLogo(providerId = pid, name = providerName, size = 32.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = providerName,
                                        color = Color.White,
                                        fontSize = 15.5.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (isCurrent) {
                                        Text(
                                            text = "Текущий",
                                            color = Color.Black,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color.White)
                                                .padding(horizontal = 7.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                when (state) {
                                    SourceProbeState.Checking -> Text(
                                        text = "Поиск совпадения...",
                                        color = SheetMuted,
                                        fontSize = 12.5.sp,
                                        lineHeight = 16.sp,
                                    )
                                    is SourceProbeState.Found -> {
                                        val durText = state.durationMs?.takeIf { it > 0 }?.let { " · ${makeTimeString(it)}" }.orEmpty()
                                        Text(
                                            text = "${state.title} — ${state.artist}$durText",
                                            color = Color.White.copy(alpha = 0.72f),
                                            fontSize = 12.5.sp,
                                            lineHeight = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    SourceProbeState.NotFound -> Unit
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            when {
                                isCurrent && checkingAny -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                                state is SourceProbeState.Checking -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White.copy(alpha = 0.65f),
                                    strokeWidth = 2.dp,
                                )
                                state is SourceProbeState.Found -> Icon(
                                    painter = painterResource(R.drawable.check),
                                    contentDescription = "Найден",
                                    tint = if (isCurrent) Color.White else GeneV2GreenCheck,
                                    modifier = Modifier.size(20.dp),
                                )
                                else -> Unit
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

private suspend fun probeSourceForTrack(
    modules: SourceModules,
    providerId: String,
    queryText: String,
    trackQuery: TrackQuery,
): SourceProbeState? = withContext(Dispatchers.IO) {
    runCatching {
        if (providerId == SourceModules.YouTubeId) {
            if (!CatalogBackend.isAvailable.value) return@withContext null
            val hit = CatalogBackend.search(queryText, SearchFilter.FILTER_SONG)
                .getOrNull()
                ?.items
                ?.filterIsInstance<SongItem>()
                ?.firstOrNull()
                ?: return@withContext null
            val artists = hit.artists.map { it.name }
            return@withContext SourceProbeState.Found(
                title = hit.title,
                artist = artists.joinToString(", "),
                durationMs = hit.duration?.takeIf { it > 0 }?.times(1000L),
                query = TrackQuery(title = hit.title, artists = artists, album = hit.album?.name, videoId = hit.id),
                videoId = hit.id,
            )
        }

        val browsable = modules.browsable(providerId)
        if (browsable != null) {
            val hit = browsable.search(queryText, limit = 1).firstOrNull()
            if (hit != null) {
                return@withContext SourceProbeState.Found(
                    title = hit.title,
                    artist = hit.artist,
                    durationMs = hit.durationMs,
                    query = TrackQuery(
                        title = hit.title,
                        artists = listOf(hit.artist).filter { it.isNotBlank() },
                        durationMs = hit.durationMs,
                        videoId = hit.youtubeId,
                    ),
                    videoId = hit.youtubeId,
                )
            }
        }

        val module = modules.module(providerId) ?: return@withContext null
        when (val resolved = module.resolve(trackQuery, modules.playbackPicks(providerId, module))) {
            is ResolveResult.Found -> {
                val m = resolved.stream.matched
                SourceProbeState.Found(
                    title = m.title,
                    artist = m.artist,
                    durationMs = m.durationMs,
                    query = trackQuery,
                )
            }
            else -> null
        }
    }.getOrNull()
}

// =========================================================================
// REQUIREMENT 2 & 6: Interactive Button Reassignment Sheet with Preview
// =========================================================================

@Composable
internal fun GeneV2ButtonCustomizerSheet(
    initialSlot: String,
    places: Map<String, GeneV2Button?>,
    onUpdateSlot: (slot: String, button: GeneV2Button?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedSlot by remember { mutableStateOf(initialSlot.takeIf { it in GeneV2AllSlots } ?: "t0") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.70f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SheetSurfaceDark)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(Modifier.fillMaxWidth().padding(bottom = 10.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.28f)))
            }

            // Header + Done button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Кнопки плеера",
                        color = Color.White,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Потяните список или нажмите слот, чтобы заменить",
                        color = SheetMuted,
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                    )
                }
                Text(
                    text = "Готово",
                    color = Color.White,
                    fontSize = 15.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            // Top Preview showing Play locked & selected slot highlighted + drag handle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF1A1B1E))
                    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Transport preview row (t0, t1, PLAY [LOCKED], t3, t4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PreviewSlotChip("t0", places["t0"], selected = selectedSlot == "t0", onSelect = { selectedSlot = "t0" }, onPullClear = {
                        selectedSlot = "t0"
                        onUpdateSlot("t0", null)
                    })
                    PreviewSlotChip("t1", places["t1"], selected = selectedSlot == "t1", onSelect = { selectedSlot = "t1" }, onPullClear = {
                        selectedSlot = "t1"
                        onUpdateSlot("t1", null)
                    })
                    // Locked fixed Play/Pause center preview
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                    ) {
                        Icon(painterResource(R.drawable.play), null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(20.dp))
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Зафиксировано",
                            tint = Color.White,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp).size(11.dp),
                        )
                    }
                    PreviewSlotChip("t3", places["t3"], selected = selectedSlot == "t3", onSelect = { selectedSlot = "t3" }, onPullClear = {
                        selectedSlot = "t3"
                        onUpdateSlot("t3", null)
                    })
                    PreviewSlotChip("t4", places["t4"], selected = selectedSlot == "t4", onSelect = { selectedSlot = "t4" }, onPullClear = {
                        selectedSlot = "t4"
                        onUpdateSlot("t4", null)
                    })
                }

                // Bottom pills preview (left 2-slot pill + right 5-slot pill)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        GeneV2LeftPillSlots.forEach { slot ->
                            PreviewSlotChip(
                                slot = slot,
                                button = places[slot],
                                selected = selectedSlot == slot,
                                onSelect = { selectedSlot = slot },
                                onPullClear = {
                                    selectedSlot = slot
                                    onUpdateSlot(slot, null)
                                },
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        GeneV2RightPillSlots.forEach { slot ->
                            PreviewSlotChip(
                                slot = slot,
                                button = places[slot],
                                selected = selectedSlot == slot,
                                onSelect = { selectedSlot = slot },
                                onPullClear = {
                                    selectedSlot = slot
                                    onUpdateSlot(slot, null)
                                },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Selected slot status + Reset/Empty action
            val currentForSlot = places[selectedSlot]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            ) {
                Text(
                    text = "Выбран слот: ${currentForSlot?.labelRu ?: "Пусто (выберите ниже)"}",
                    color = Color.White,
                    fontSize = 13.5.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Сбросить слот",
                    color = if (currentForSlot != null) GeneV2RedLike else SheetMuted,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onUpdateSlot(selectedSlot, null) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Spacer(Modifier.height(10.dp))

            // Action list (scrollable)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SheetCardDark),
            ) {
                item(key = "slot_empty") {
                    val isSelected = currentForSlot == null
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUpdateSlot(selectedSlot, null) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Icon(painterResource(R.drawable.close), null, tint = SheetMuted, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Пусто (убрать кнопку)",
                            color = if (isSelected) Color.White else SheetMuted,
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) {
                            Icon(painterResource(R.drawable.check), null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                }

                items(GeneV2Button.entries, key = { it.id }) { btn ->
                    val isSelected = currentForSlot == btn
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUpdateSlot(selectedSlot, btn) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        GeneV2Glyph(button = btn, active = false, tint = Color.White, size = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = btn.labelRu,
                            color = Color.White,
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) {
                            Icon(painterResource(R.drawable.check), null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = SheetHairline, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun PreviewSlotChip(
    slot: String,
    button: GeneV2Button?,
    selected: Boolean,
    onSelect: () -> Unit,
    onPullClear: () -> Unit,
) {
    var dragOffset by remember(slot) { mutableFloatStateOf(0f) }
    val borderColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Transparent,
        animationSpec = tween(160),
        label = "slot_hl",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
        animationSpec = tween(160),
        label = "slot_bg",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset { IntOffset(0, dragOffset.roundToInt()) }
            .size(38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.6.dp, borderColor, CircleShape)
            .pointerInput(slot) {
                detectVerticalDragGestures(
                    onDragStart = {
                        onSelect()
                        dragOffset = 0f
                    },
                    onDragEnd = {
                        if (abs(dragOffset) > 18f) onPullClear()
                        dragOffset = 0f
                    },
                    onDragCancel = { dragOffset = 0f },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        dragOffset = (dragOffset + amount).coerceIn(-26f, 26f)
                    },
                )
            }
            .clickable { onSelect() },
    ) {
        if (button != null) {
            GeneV2Glyph(button = button, active = false, tint = Color.White, size = 19.dp)
        } else {
            Icon(
                painter = painterResource(R.drawable.add_circle),
                contentDescription = "Пусто",
                tint = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(17.dp),
            )
        }
    }
}
