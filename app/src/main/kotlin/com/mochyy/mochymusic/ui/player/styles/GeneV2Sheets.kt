package com.mochyy.mochymusic.ui.player.styles

import android.content.Context
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Available customizable actions for Gene 2 player slots.
 * Comments and Profile are excluded; «Похоже» is renamed «Радио»;
 * Like is solid white when active, Download uses monochrome black-and-white checkmark when saved.
 */
internal enum class GeneV2Button(val id: String, val labelRu: String) {
    SHUFFLE("shuffle", "Перемешать"),
    PREVIOUS("previous", "Назад"),
    NEXT("next", "Вперёд"),
    REPEAT("repeat", "Повтор"),
    LIKE("like", "Лайк"),
    DISLIKE("dislike", "Не нравится"),
    LYRICS("lyrics", "Текст"),
    QUEUE("queue", "Очередь"),
    SHARE("share", "Поделиться"),
    ADD_TO_PLAYLIST("add", "В плейлист"),
    DOWNLOAD("download", "Скачать"),
    SLEEP_TIMER("sleep", "Таймер сна"),
    SPEED("speed", "Скорость"),
    QUALITY("quality", "Качество"),
    EQUALIZER("equalizer", "Эквалайзер"),
    RADIO("radio", "Радио"),
    DEVICES("devices", "Устройства"),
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
internal val GeneV2AllSlots = listOf("top") + GeneV2TransportSlots + GeneV2LeftPillSlots + GeneV2RightPillSlots

internal val GeneV2DefaultSlots: Map<String, GeneV2Button?> = mapOf(
    "top" to GeneV2Button.DISLIKE,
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

internal val GeneV2GreenCheck = Color(0xFF34C759)

@Composable
internal fun GeneV2Glyph(
    button: GeneV2Button,
    active: Boolean,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
) {
    when {
        button == GeneV2Button.LIKE && active -> Icon(
            imageVector = Icons.Filled.ThumbUp,
            contentDescription = button.labelRu,
            tint = Color.White,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.LIKE -> Icon(
            painter = painterResource(R.drawable.thumb_up),
            contentDescription = button.labelRu,
            tint = tint,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.DISLIKE && active -> Icon(
            imageVector = Icons.Filled.ThumbDown,
            contentDescription = button.labelRu,
            tint = Color.White,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.DISLIKE -> Icon(
            painter = painterResource(R.drawable.thumb_down),
            contentDescription = button.labelRu,
            tint = tint,
            modifier = Modifier.size(size),
        )
        button == GeneV2Button.DOWNLOAD && active -> Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.White),
        ) {
            Icon(
                painter = painterResource(R.drawable.check),
                contentDescription = button.labelRu,
                tint = Color(0xFF121212),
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
internal object GeneV2OverlayState {
    var sheetOpen by mutableStateOf(false)
    @Volatile var blockPlayerDragUntilMs: Long = 0L

    fun markDismissed(cooldownMs: Long = 400L) {
        blockPlayerDragUntilMs = android.os.SystemClock.elapsedRealtime() + cooldownMs
    }

    fun blocksPlayerDrag(): Boolean =
        sheetOpen || android.os.SystemClock.elapsedRealtime() < blockPlayerDragUntilMs
}

@Composable
private fun GeneV2CappedSheetOverlay(
    scrimAlpha: Float = 0.58f,
    surfaceColor: Color = SheetSurfaceDark,
    onDismiss: () -> Unit,
    scrollable: Boolean = true,
    contentPaddingHorizontal: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    fun dismissMenu() {
        if (dismissed) return
        dismissed = true
        GeneV2OverlayState.markDismissed()
        onDismiss()
    }

    fun finishDrag(velocityY: Float, dismissThresholdPx: Float) {
        if (dismissed) return
        if (offsetY.value > dismissThresholdPx || velocityY > 900f) {
            dismissed = true
            GeneV2OverlayState.markDismissed()
            scope.launch {
                val target = (offsetY.value + 520f).coerceAtLeast(with(density) { 260.dp.toPx() })
                offsetY.animateTo(target, tween(durationMillis = 150))
                onDismiss()
            }
        } else {
            scope.launch {
                offsetY.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 480f))
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
            .pointerInput(Unit) {
                val dismissThresholdPx = with(density) { 84.dp.toPx() }
                val tracker = VelocityTracker()
                detectVerticalDragGestures(
                    onDragStart = { tracker.resetTracking() },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        tracker.addPointerInputChange(change)
                        if (amount > 0f || offsetY.value > 0f) {
                            scope.launch { offsetY.snapTo((offsetY.value + amount).coerceAtLeast(0f)) }
                        }
                    },
                    onDragEnd = { finishDrag(tracker.calculateVelocity().y, dismissThresholdPx) },
                    onDragCancel = { finishDrag(0f, dismissThresholdPx) },
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = ::dismissMenu,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val maxSheetHeight = maxHeight * 0.70f
        val dismissThresholdPx = with(density) { 84.dp.toPx() }
        val sheetNestedScroll = remember(dismissThresholdPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (available.y < 0f && offsetY.value > 0f) {
                        val next = (offsetY.value + available.y).coerceAtLeast(0f)
                        val consumedY = next - offsetY.value
                        scope.launch { offsetY.snapTo(next) }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (available.y > 0f && source == NestedScrollSource.UserInput) {
                        scope.launch { offsetY.snapTo((offsetY.value + available.y).coerceAtLeast(0f)) }
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (offsetY.value > 0f) {
                        finishDrag(available.y, dismissThresholdPx)
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (offsetY.value > 0f) {
                        finishDrag(available.y, dismissThresholdPx)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .graphicsLayer { translationY = offsetY.value.coerceAtLeast(0f) }
                .clip(sheetShape)
                .background(surfaceColor)
                .border(1.dp, Color.White.copy(alpha = 0.10f), sheetShape)
                .pointerInput(Unit) {
                    val tracker = VelocityTracker()
                    detectVerticalDragGestures(
                        onDragStart = { tracker.resetTracking() },
                        onVerticalDrag = { change, amount ->
                            change.consume()
                            tracker.addPointerInputChange(change)
                            if (amount > 0f || offsetY.value > 0f) {
                                scope.launch { offsetY.snapTo((offsetY.value + amount).coerceAtLeast(0f)) }
                            }
                        },
                        onDragEnd = { finishDrag(tracker.calculateVelocity().y, dismissThresholdPx) },
                        onDragCancel = { finishDrag(0f, dismissThresholdPx) },
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {}
                .navigationBarsPadding(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        val tracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = { tracker.resetTracking() },
                            onVerticalDrag = { change, amount ->
                                change.consume()
                                tracker.addPointerInputChange(change)
                                if (amount > 0f || offsetY.value > 0f) {
                                    scope.launch { offsetY.snapTo((offsetY.value + amount).coerceAtLeast(0f)) }
                                }
                            },
                            onDragEnd = { finishDrag(tracker.calculateVelocity().y, dismissThresholdPx) },
                            onDragCancel = { finishDrag(0f, dismissThresholdPx) },
                        )
                    }
                    .padding(top = 10.dp, bottom = 12.dp),
            ) {
                Box(
                    Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.30f)),
                )
            }
            if (scrollable) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .nestedScroll(sheetNestedScroll)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = contentPaddingHorizontal, vertical = 2.dp),
                    content = content,
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = contentPaddingHorizontal, vertical = 2.dp),
                    content = content,
                )
            }
        }
    }
}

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

    GeneV2CappedSheetOverlay(
        scrimAlpha = 0.62f,
        surfaceColor = SheetSurfaceDark,
        onDismiss = onDismiss,
        scrollable = true,
        contentPaddingHorizontal = 16.dp,
    ) {

            // Track header row (cover + title/clickable artist)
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
                            modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.White),
                        ) {
                            Icon(painterResource(R.drawable.check), null, tint = Color(0xFF121212), modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Icon(painterResource(R.drawable.download), null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }

                QuickMenuPillTile(
                    label = "Отправить",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        metadata?.let { SongShare.open(it) }
                        onDismiss()
                    },
                ) {
                    Icon(painterResource(R.drawable.share), null, tint = Color.White, modifier = Modifier.size(23.dp))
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

    GeneV2CappedSheetOverlay(
        scrimAlpha = 0.62f,
        surfaceColor = SheetSurfaceDark,
        onDismiss = onDismiss,
        scrollable = true,
        contentPaddingHorizontal = 18.dp,
    ) {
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
            Spacer(Modifier.height(10.dp))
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
    var selectedSlot by remember { mutableStateOf(initialSlot.takeIf { it in GeneV2AllSlots } ?: "top") }
    val currentForSlot = places[selectedSlot]
    val usedElsewhere = remember(places, selectedSlot) {
        places.filterKeys { it != selectedSlot }.values.filterNotNull().toSet()
    }
    val gridRows = remember { GeneV2Button.entries.chunked(4) }

    GeneV2CappedSheetOverlay(
        scrimAlpha = 0.72f,
        surfaceColor = Color(0xFF141414),
        onDismiss = onDismiss,
        scrollable = false,
        contentPaddingHorizontal = 16.dp,
    ) {
            // Header: Кнопки плеера ....... [Готово]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            ) {
                Text(
                    text = "Кнопки плеера",
                    color = Color.White,
                    fontSize = 23.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Готово",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF323234))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            // Top Interactive Preview (matching Screenshot 14-14-49-84.jpg)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Row 1: Two skeleton bars on left + customizable "top" circle on right
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(
                            Modifier
                                .width(116.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                        )
                        Box(
                            Modifier
                                .width(78.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.10f)),
                        )
                    }
                    PreviewSlotChip(
                        slot = "top",
                        button = places["top"],
                        selected = selectedSlot == "top",
                        chipSize = 54.dp,
                        chipShape = CircleShape,
                        fillBackground = Color(0xFF1E1F1E),
                        onSelect = { selectedSlot = "top" },
                        onPullClear = {
                            selectedSlot = "top"
                            onUpdateSlot("top", null)
                        },
                    )
                }

                // Row 2: Centered dark transport pill [t0] [t1] [PLAY (fixed)] [t3] [t4]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF1D1E1D))
                        .padding(horizontal = 12.dp),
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
                    // Fixed uneditable Play/Pause center
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(painterResource(R.drawable.play), null, tint = Color.White, modifier = Modifier.size(26.dp))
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

                // Row 3: Two separated bottom dark pills (left 2 slots | right 5 slots)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0xFF1D1E1D))
                            .padding(horizontal = 6.dp),
                    ) {
                        PreviewSlotChip(
                            slot = "l0",
                            button = places["l0"],
                            selected = selectedSlot == "l0",
                            onSelect = { selectedSlot = "l0" },
                            onPullClear = {
                                selectedSlot = "l0"
                                onUpdateSlot("l0", null)
                            },
                        )
                        Box(
                            Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(Color.White.copy(alpha = 0.14f)),
                        )
                        PreviewSlotChip(
                            slot = "l1",
                            button = places["l1"],
                            selected = selectedSlot == "l1",
                            onSelect = { selectedSlot = "l1" },
                            onPullClear = {
                                selectedSlot = "l1"
                                onUpdateSlot("l1", null)
                            },
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0xFF1D1E1D))
                            .padding(horizontal = 6.dp),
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

            Spacer(Modifier.height(18.dp))

            // Instruction & Remove Row: "Выбери место, потом кнопку" .... [⊖ Убрать]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            ) {
                Text(
                    text = "Выбери место, потом кнопку",
                    color = Color(0xFF8E8E93),
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onUpdateSlot(selectedSlot, null) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (currentForSlot != null) 1f else 0.35f)),
                    ) {
                        Box(
                            Modifier
                                .width(8.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(Color(0xFF141414)),
                        )
                    }
                    Text(
                        text = "Убрать",
                        color = Color.White.copy(alpha = if (currentForSlot != null) 1f else 0.4f),
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 4-Column Button Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                gridRows.forEach { rowButtons ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowButtons.forEach { btn ->
                            val isCurrent = currentForSlot == btn
                            val isUsedElsewhere = btn in usedElsewhere
                            val iconTint = when {
                                isCurrent -> Color.White
                                isUsedElsewhere -> Color.White.copy(alpha = 0.36f)
                                else -> Color.White
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onUpdateSlot(selectedSlot, btn) }
                                    .padding(vertical = 4.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .then(
                                            if (isCurrent) {
                                                Modifier
                                                    .clip(CircleShape)
                                                    .border(2.dp, Color.White, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                ) {
                                    GeneV2Glyph(button = btn, active = false, tint = iconTint, size = 24.dp)
                                    if (isUsedElsewhere && !isCurrent) {
                                        Icon(
                                            painter = painterResource(R.drawable.check),
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.72f),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(6.dp)
                                                .size(12.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = btn.labelRu,
                                    color = when {
                                        isCurrent -> Color.White
                                        isUsedElsewhere -> Color(0xFF6E6E73)
                                        else -> Color(0xFF9E9EA4)
                                    },
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        repeat(4 - rowButtons.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PreviewSlotChip(
    slot: String,
    button: GeneV2Button?,
    selected: Boolean,
    chipSize: androidx.compose.ui.unit.Dp = 42.dp,
    chipShape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    fillBackground: Color = Color.Transparent,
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
        targetValue = if (selected) Color.White.copy(alpha = 0.08f) else fillBackground,
        animationSpec = tween(160),
        label = "slot_bg",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset { IntOffset(0, dragOffset.roundToInt()) }
            .size(chipSize)
            .clip(chipShape)
            .background(bgColor)
            .border(2.dp, borderColor, chipShape)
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
            GeneV2Glyph(button = button, active = false, tint = Color.White, size = 21.dp)
        } else {
            Icon(
                painter = painterResource(R.drawable.add_circle),
                contentDescription = "Пусто",
                tint = Color.White.copy(alpha = 0.36f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
