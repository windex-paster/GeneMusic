// GenePlayer.kt
//
// Gene's own player. A big rounded cover you can swipe, the title and artist with two buttons beside
// them, a seek bar, five transport places and two small groups of buttons along the bottom. Every
// button sits in a "place", and holding any of them opens a strip of every button there is to put in
// that place (or none). What's in each place, the background, the seek bar, the title's side and the
// play button's shape are all chosen on the customisation page and read only here.

package com.mochyy.mochymusic.ui.player.styles

import android.content.Context
import android.os.SystemClock
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalArtworkColor
import com.mochyy.mochymusic.LocalDownloadUtil
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.GeneBackdrop
import com.mochyy.mochymusic.constants.GeneBackdropKey
import com.mochyy.mochymusic.constants.GeneSeekBarStyleKey
import com.mochyy.mochymusic.constants.GeneSlotsKey
import com.mochyy.mochymusic.constants.PlayButtonShape
import com.mochyy.mochymusic.constants.PlayButtonShapeKey
import com.mochyy.mochymusic.constants.PlayerTitleAlign
import com.mochyy.mochymusic.constants.PlayerTitleAlignKey
import com.mochyy.mochymusic.extensions.toggleRepeatMode
import com.mochyy.mochymusic.modules.skin.ButtonKind
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.playback.ExoDownloadService
import com.mochyy.mochymusic.playback.PlayerConnection
import com.mochyy.mochymusic.ui.appearance.ColorToken
import com.mochyy.mochymusic.ui.appearance.colorInspectTarget
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.SeekBarStyle
import com.mochyy.mochymusic.ui.component.SeekBarTrack
import com.mochyy.mochymusic.ui.player.share.song.SongShare
import com.mochyy.mochymusic.ui.screens.search.searchRoute
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.abs

/** every button that can be put in a place of the Gene player */
internal enum class GeneButton(val id: String, @StringRes val label: Int) {
    SHUFFLE("shuffle", R.string.gene_btn_shuffle),
    PREVIOUS("previous", R.string.gene_btn_previous),
    NEXT("next", R.string.gene_btn_next),
    REPEAT("repeat", R.string.gene_btn_repeat),
    DISLIKE("dislike", R.string.gene_btn_dislike),
    LYRICS("lyrics", R.string.gene_btn_lyrics),
    QUEUE("queue", R.string.gene_btn_queue),
    SHARE("share", R.string.gene_btn_share),
    ADD_TO_PLAYLIST("add", R.string.gene_btn_add),
    DOWNLOAD("download", R.string.gene_btn_download),
    SLEEP_TIMER("sleep", R.string.gene_btn_sleep),
    SPEED("speed", R.string.gene_btn_speed),
    QUALITY("quality", R.string.gene_btn_quality),
    EQUALIZER("equalizer", R.string.gene_btn_equalizer),
    SIMILAR("similar", R.string.gene_btn_similar),
    DEVICES("devices", R.string.gene_btn_devices),
    LIKE("like", R.string.gene_btn_like),
    ;

    companion object {
        fun of(id: String?): GeneButton? = entries.firstOrNull { it.id == id }
    }
}

private fun geneIcon(button: GeneButton, on: Boolean): Int = when (button) {
    GeneButton.SHUFFLE -> iconForButton(ButtonKind.Shuffle, on)
    GeneButton.PREVIOUS -> iconForButton(ButtonKind.Previous, on)
    GeneButton.NEXT -> iconForButton(ButtonKind.Next, on)
    GeneButton.REPEAT -> iconForButton(ButtonKind.Repeat, on)
    GeneButton.DISLIKE -> R.drawable.thumb_down
    GeneButton.LYRICS -> iconForButton(ButtonKind.Lyrics, on)
    GeneButton.QUEUE -> iconForButton(ButtonKind.Queue, on)
    GeneButton.SHARE -> iconForButton(ButtonKind.Share, on)
    GeneButton.ADD_TO_PLAYLIST -> iconForButton(ButtonKind.AddToPlaylist, on)
    GeneButton.DOWNLOAD -> if (on) R.drawable.delete else iconForButton(ButtonKind.Download, false)
    GeneButton.SLEEP_TIMER -> iconForButton(ButtonKind.SleepTimer, on)
    GeneButton.SPEED -> iconForButton(ButtonKind.Speed, on)
    GeneButton.QUALITY -> R.drawable.graphic_eq
    GeneButton.EQUALIZER -> iconForButton(ButtonKind.Equalizer, on)
    GeneButton.SIMILAR -> iconForButton(ButtonKind.Radio, on)
    GeneButton.DEVICES -> iconForButton(ButtonKind.Devices, on)
    GeneButton.LIKE -> R.drawable.thumb_up
}

// the places, in the order they're saved
private val Places = listOf("like", "second", "t0", "t1", "t3", "t4", "b0", "b1", "b5", "b2", "b3", "b4")

private val DefaultPlaces = mapOf(
    "like" to GeneButton.LIKE,
    "second" to GeneButton.SHARE,
    "t0" to GeneButton.SHUFFLE,
    "t1" to GeneButton.PREVIOUS,
    "t3" to GeneButton.NEXT,
    "t4" to GeneButton.ADD_TO_PLAYLIST,
    "b0" to GeneButton.EQUALIZER,
    "b1" to GeneButton.DEVICES,
    "b5" to GeneButton.SLEEP_TIMER,
    "b2" to GeneButton.LYRICS,
    "b3" to GeneButton.DOWNLOAD,
    "b4" to GeneButton.QUEUE,
)

private fun parsePlaces(saved: String): Map<String, GeneButton?> {
    val picked = saved.split(';').mapNotNull { part ->
        val bits = part.split('=')
        if (bits.size != 2 || bits[0] !in Places) null else bits[0] to (if (bits[1] == "none") null else GeneButton.of(bits[1]))
    }.toMap()
    // a place that was never touched keeps the button it starts with
    return Places.associateWith { place -> if (place in picked) picked[place] else DefaultPlaces[place] }
}

private fun savePlaces(places: Map<String, GeneButton?>): String =
    Places.joinToString(";") { "$it=${places[it]?.id ?: "none"}" }

@Composable
internal fun GenePlayerStyle(actions: StyleActions, modifier: Modifier, preview: Boolean) {
    val context = LocalContext.current
    val connection = LocalPlayerConnection.current
    val downloadUtil = LocalDownloadUtil.current
    val track = rememberStyleTrack()
    val seed = LocalArtworkColor.current
    val appearance = com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance.current
    val backdrop by rememberEnumPreference(GeneBackdropKey, GeneBackdrop.TINT)
    val align by rememberEnumPreference(PlayerTitleAlignKey, PlayerTitleAlign.START)
    val seekStyle by rememberEnumPreference(GeneSeekBarStyleKey, SeekBarStyle.DEFAULT)
    val playShape by rememberEnumPreference(PlayButtonShapeKey, PlayButtonShape.CIRCLE)
    var savedPlaces by rememberPreference(GeneSlotsKey, defaultValue = "")
    val places = remember(savedPlaces) { parsePlaces(savedPlaces) }
    var picking by remember { mutableStateOf<String?>(null) }

    val noBool = remember { MutableStateFlow(false) }
    val noInt = remember { MutableStateFlow(0) }
    val noText = remember { MutableStateFlow<String?>(null) }
    val noMeta = remember { MutableStateFlow<com.mochyy.mochymusic.models.MediaMetadata?>(null) }
    val playing by (connection?.isEffectivelyPlaying ?: noBool).collectAsState()
    val shuffle by (connection?.shuffleModeEnabled ?: noBool).collectAsState()
    val repeat by (connection?.repeatMode ?: noInt).collectAsState()
    val queueTitle by (connection?.queueTitle ?: noText).collectAsState()
    val mediaMetadata by (connection?.mediaMetadata ?: noMeta).collectAsState()
    val song by remember(connection) { connection?.currentSong ?: kotlinx.coroutines.flow.flowOf(null) }.collectAsState(initial = null)
    val liked = song?.song?.liked == true
    val currentMediaId = mediaMetadata?.id ?: song?.id.orEmpty()
    val downloads by downloadUtil.downloads.collectAsState()
    val downloaded = currentMediaId.isNotEmpty() && downloads[currentMediaId]?.state == Download.STATE_COMPLETED
    var dislikedIds by remember { mutableStateOf(emptySet<String>()) }
    val disliked = currentMediaId.isNotEmpty() && currentMediaId in dislikedIds
    val streamFacts by remember(connection, currentMediaId) {
        if (connection != null && currentMediaId.isNotEmpty()) connection.streamFacts(currentMediaId)
        else kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)
    val formatBadge = com.mochyy.mochymusic.ui.player.streamBadgeText(streamFacts, showSampleRate = false)
        ?: if (preview) "OPUS" else null

    val metadataDurationMs = remember(mediaMetadata?.duration, song?.song?.duration) {
        val metaSec = mediaMetadata?.duration?.takeIf { it > 0 }
            ?: song?.song?.duration?.takeIf { it > 0 }
            ?: 0
        metaSec.toLong() * 1000L
    }
    fun readAccurateDurationMs(): Long {
        if (connection == null) return metadataDurationMs
        val playerItemMatches = currentMediaId.isEmpty() || connection.player.currentMediaItem?.mediaId == currentMediaId
        val rawPlayerDur = if (playerItemMatches) connection.player.duration else androidx.media3.common.C.TIME_UNSET
        if (rawPlayerDur != androidx.media3.common.C.TIME_UNSET && rawPlayerDur in 1L..86_400_000L) {
            return rawPlayerDur
        }
        val eff = connection.effectiveDurationMs
        if (eff in 1L..86_400_000L && playerItemMatches) return eff
        return metadataDurationMs
    }
    fun readAccuratePositionMs(durMs: Long): Long {
        if (connection == null) return 0L
        val playerItemMatches = currentMediaId.isEmpty() || connection.player.currentMediaItem?.mediaId == currentMediaId
        if (!playerItemMatches) return 0L
        val pos = connection.effectivePositionMs.coerceAtLeast(0L)
        return if (durMs > 0L) pos.coerceAtMost(durMs) else pos
    }

    var duration by remember { mutableLongStateOf(0L) }
    var displayPosition by remember { mutableLongStateOf(0L) }
    var smoothFraction by remember { mutableFloatStateOf(0f) }
    var scrub by remember { mutableFloatStateOf(-1f) }
    LaunchedEffect(currentMediaId) { scrub = -1f }
    LaunchedEffect(connection, preview, playing, currentMediaId, metadataDurationMs) {
        if (connection == null || preview) return@LaunchedEffect
        var dur = readAccurateDurationMs()
        var anchorPos = readAccuratePositionMs(dur)
        var anchorWall = SystemClock.elapsedRealtime()
        var lastSyncWall = anchorWall
        duration = dur
        displayPosition = anchorPos
        smoothFraction = if (dur > 0L) (anchorPos.toFloat() / dur).coerceIn(0f, 1f) else 0f
        if (!playing) {
            while (true) {
                val d = readAccurateDurationMs()
                val pos = readAccuratePositionMs(d)
                duration = d
                displayPosition = pos
                smoothFraction = if (d > 0L) (pos.toFloat() / d).coerceIn(0f, 1f) else 0f
                delay(200)
            }
        } else {
            while (true) {
                withFrameMillis {
                    val now = SystemClock.elapsedRealtime()
                    val activelyAdvancing = connection.isEffectivelyPlayingNow
                    val syncIntervalMs = if (dur <= 0L || !activelyAdvancing) 150L else 250L
                    if (now - lastSyncWall >= syncIntervalMs) {
                        val actualDur = readAccurateDurationMs()
                        if (actualDur != dur) {
                            dur = actualDur
                            duration = actualDur
                        }
                        val actualPos = readAccuratePositionMs(dur)
                        if (!activelyAdvancing) {
                            anchorPos = actualPos
                            anchorWall = now
                        } else {
                            val speed = connection.effectivePlaybackSpeed.coerceAtLeast(0.1f)
                            val predicted = anchorPos + ((now - anchorWall) * speed).toLong()
                            val diff = abs(actualPos - predicted)
                            if (diff > 200L) {
                                anchorPos = actualPos
                                anchorWall = now
                            } else if (diff > 25L) {
                                anchorPos = (predicted * 0.7f + actualPos * 0.3f).toLong()
                                anchorWall = now
                            }
                        }
                        lastSyncWall = now
                    }
                    val speed = if (activelyAdvancing) connection.effectivePlaybackSpeed.coerceAtLeast(0.1f) else 0f
                    val elapsedPos = (anchorPos + ((now - anchorWall) * speed).toLong())
                        .coerceIn(0L, if (dur > 0L) dur else Long.MAX_VALUE)
                    smoothFraction = if (dur > 0L) (elapsedPos.toFloat() / dur).coerceIn(0f, 1f) else 0f
                    if (elapsedPos / 1000L != displayPosition / 1000L || abs(elapsedPos - displayPosition) >= 1000L) {
                        displayPosition = elapsedPos
                    }
                }
            }
        }
    }

    fun press(button: GeneButton) {
        if (preview) return
        if (button == GeneButton.DISLIKE && currentMediaId.isNotEmpty()) {
            dislikedIds = if (currentMediaId in dislikedIds) dislikedIds - currentMediaId else dislikedIds + currentMediaId
        } else if (button == GeneButton.LIKE && currentMediaId.isNotEmpty()) {
            dislikedIds = dislikedIds - currentMediaId
        }
        runGeneButton(button, connection, actions, downloadUtil, context)
    }
    fun hold(place: String) {
        if (!preview) picking = place
    }
    fun isOn(button: GeneButton?): Boolean = when (button) {
        GeneButton.SHUFFLE -> shuffle
        GeneButton.REPEAT -> repeat != 0
        GeneButton.LIKE -> liked
        GeneButton.DISLIKE -> disliked
        GeneButton.DOWNLOAD -> downloaded
        else -> false
    }

    val deep = remember(seed, appearance.playerColorArgb) {
        if (appearance.playerColorArgb != 0) Color(appearance.playerColorArgb) else lerp(seed, Color.Black, 0.5f)
    }
    val hasCustomPlayerBg = appearance.playerColorArgb != 0
    val coverTitleColor = appearance.coverTextColorArgb.takeIf { it != 0 }?.let(::Color) ?: Color.White
    val coverSubtitleColor = appearance.coverCaptionColorArgb.takeIf { it != 0 }?.let(::Color)
        ?: Color.White.copy(alpha = 0.65f)
    val progressActiveColor = appearance.accentColorArgb.takeIf { it != 0 }?.let(::Color) ?: Color.White
    Box(modifier = modifier.fillMaxSize().colorInspectTarget(ColorToken.PLAYER_BACKDROP)) {
        // ---- what lies behind
        if (hasCustomPlayerBg) {
            Box(Modifier.fillMaxSize().background(deep))
        } else {
            when (backdrop) {
                GeneBackdrop.NONE -> Box(Modifier.fillMaxSize().background(Color(0xFF0A0A0A)))
                GeneBackdrop.TINT -> Box(
                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(lerp(seed, Color.Black, 0.25f), deep, Color(0xFF050505)))),
                )
                GeneBackdrop.COMBINED -> Box(
                    Modifier.fillMaxSize().background(Brush.linearGradient(listOf(lerp(seed, Color.Black, 0.3f), Color(0xFF060606), deep))),
                )
                GeneBackdrop.COVER -> {
                    AsyncImage(
                        model = track.artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().blur(48.dp),
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
                }
                GeneBackdrop.COLOR -> Box(Modifier.fillMaxSize().background(deep))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            // ---- the top: down, playlist/queue title centered on the exact same line, menu
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(64.dp)) {
                GeneTopIcon(R.drawable.expand_more, { if (!preview) actions.onClose() })
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    if (!queueTitle.isNullOrBlank()) {
                        Text(
                            queueTitle.orEmpty(),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                GeneTopIcon(R.drawable.more_horiz, { if (!preview) actions.onOtherMenu() })
            }

            // ---- the cover; a swipe sideways skips
            BoxWithConstraints(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val coverFraction = appearance.playerCoverScale.coerceIn(0.54f, 0.88f)
                val side = minOf(maxWidth * coverFraction, maxHeight)
                val coverShape = if (appearance.coverMaskShape != "RECT") {
                    com.mochyy.mochymusic.ui.appearance.maskShapeFor(appearance.coverMaskShape, appearance.playerCoverRadiusDp)
                } else {
                    RoundedCornerShape(appearance.playerCoverRadiusDp.coerceIn(0, 40).dp)
                }
                val accentColor = com.mochyy.mochymusic.ui.appearance.AppearanceStore.resolvedAccent(appearance, dark = true, artworkSeed = seed)
                var dragged by remember { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier
                        .size(side)
                        .clip(coverShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .pointerInput(preview) {
                            if (preview) return@pointerInput
                            detectHorizontalDragGestures(
                                onDragStart = { dragged = 0f },
                                onDragEnd = {
                                    if (abs(dragged) > 120f) {
                                        if (dragged < 0) connection?.seekToNext() else connection?.seekToPrevious()
                                    }
                                    dragged = 0f
                                },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    dragged += amount
                                },
                            )
                        },
                ) {
                    AsyncImage(
                        model = track.artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    com.mochyy.mochymusic.ui.appearance.CoverDecorationOverlay(
                        decor = appearance.playerCoverDecor,
                        accent = accentColor,
                        frame = appearance.playerCoverFrame,
                        frameWidthDp = appearance.playerCoverFrameWidth,
                        radiusDp = appearance.playerCoverRadiusDp,
                    )
                }
            }

            // ---- single-line marquee title aligned straight with the two buttons, clickable artist below
            val textAlign = when (align) {
                PlayerTitleAlign.START -> TextAlign.Start
                PlayerTitleAlign.CENTER -> TextAlign.Center
                PlayerTitleAlign.END -> TextAlign.End
            }
            val artistId = mediaMetadata?.artists?.firstOrNull { !it.id.isNullOrBlank() }?.id
                ?: song?.artists?.firstOrNull { it.id.isNotBlank() }?.id
            val primaryArtistName = mediaMetadata?.artists?.firstOrNull()?.name?.takeIf { it.isNotBlank() }
                ?: track.artist.substringBefore(',').trim()
            val canOpenArtist = !preview && (artistId != null || primaryArtistName.isNotBlank())
            val playerHeadFamily = remember(appearance.headingFont, appearance.customFontPath) {
                com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
            }
            val playerBodyFamily = remember(appearance.bodyFont, appearance.customFontPath) {
                com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.bodyFont, appearance.customFontPath)
            }
            val playerNumbersFamily = remember(appearance.numbersFont, appearance.customFontPath) {
                com.mochyy.mochymusic.ui.appearance.AppearanceFonts.resolve(appearance.numbersFont, appearance.customFontPath)
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 28.dp),
                ) {
                    Text(
                        com.mochyy.mochymusic.ui.appearance.AppearanceFonts.applyCase(track.title, appearance.headingCase),
                        fontFamily = playerHeadFamily,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(FontWeight.Bold, appearance.headingWeightDelta),
                        letterSpacing = appearance.headingTracking.em,
                        color = coverTitleColor,
                        textAlign = textAlign,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .weight(1f)
                            .colorInspectTarget(ColorToken.COVER_TEXT)
                            .padding(end = 12.dp)
                            .basicMarquee(iterations = Int.MAX_VALUE),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf("like", "second").forEach { place ->
                            val button = places[place]
                            GenePlaceButton(
                                button = button,
                                on = isOn(button),
                                box = 52.dp,
                                icon = 24.dp,
                                framed = true,
                                onTap = { if (button != null) press(button) else hold(place) },
                                onHold = { hold(place) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 28.dp),
                ) {
                    Text(
                        com.mochyy.mochymusic.ui.appearance.AppearanceFonts.applyCase(
                            listOf(track.artist, track.album).filter { it.isNotBlank() }.joinToString(" — "),
                            appearance.bodyCase,
                        ),
                        fontFamily = playerBodyFamily,
                        fontWeight = com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(FontWeight.Normal, appearance.bodyWeightDelta),
                        letterSpacing = appearance.bodyTracking.em,
                        fontSize = 18.sp,
                        color = coverSubtitleColor,
                        textAlign = textAlign,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .weight(1f)
                            .colorInspectTarget(ColorToken.COVER_CAPTION)
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (canOpenArtist) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = RemoteFocus,
                                    ) {
                                        if (artistId != null) {
                                            actions.onOpenArtist(artistId)
                                        } else if (primaryArtistName.isNotBlank()) {
                                            actions.onOpenRoute(searchRoute(primaryArtistName))
                                        }
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(vertical = 2.dp)
                            .basicMarquee(iterations = Int.MAX_VALUE),
                    )
                    if (!formatBadge.isNullOrBlank()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(114.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = RemoteFocus,
                                ) {
                                    if (!preview) {
                                        (actions.onStreamInfo ?: { actions.onOpenSheet?.invoke(SheetKind.StreamInfo) })()
                                    }
                                },
                        ) {
                            com.mochyy.mochymusic.ui.player.StreamFormatBadge(
                                text = formatBadge,
                                height = 26.dp,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }

            // ---- the seek bar and its times
            Spacer(Modifier.height(18.dp))
            val effectiveDuration = if (preview) 240_000L else (duration.takeIf { it > 0L } ?: metadataDurationMs)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .pointerInput(effectiveDuration, preview) {
                        if (preview) return@pointerInput
                        detectTapGestures { at ->
                            if (effectiveDuration > 0L) {
                                val targetFrac = (at.x / size.width).coerceIn(0f, 1f)
                                val targetMs = (effectiveDuration * targetFrac).toLong()
                                smoothFraction = targetFrac
                                displayPosition = targetMs
                                connection?.seekTo(targetMs)
                            }
                        }
                    }
                    .pointerInput(effectiveDuration, preview) {
                        if (preview) return@pointerInput
                        var dragFraction = -1f
                        detectHorizontalDragGestures(
                            onDragStart = { at ->
                                dragFraction = (at.x / size.width).coerceIn(0f, 1f)
                                scrub = dragFraction
                            },
                            onDragEnd = {
                                if (effectiveDuration > 0L && dragFraction >= 0f) {
                                    val targetMs = (effectiveDuration * dragFraction).toLong()
                                    smoothFraction = dragFraction
                                    displayPosition = targetMs
                                    connection?.seekTo(targetMs)
                                }
                                dragFraction = -1f
                                scrub = -1f
                            },
                            onDragCancel = {
                                dragFraction = -1f
                                scrub = -1f
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                                scrub = dragFraction
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                SeekBarTrack(
                    style = seekStyle,
                    fractionProvider = { if (scrub >= 0f) scrub else smoothFraction },
                    activeColor = progressActiveColor,
                    inactiveColor = Color.White.copy(alpha = 0.28f),
                    animateWave = playing,
                    active = scrub >= 0f,
                )
            }
            val displayedPosition = if (scrub >= 0f && effectiveDuration > 0L) {
                (effectiveDuration * scrub).toLong()
            } else if (effectiveDuration > 0L) {
                displayPosition.coerceIn(0L, effectiveDuration)
            } else {
                displayPosition
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    makeTimeString(displayedPosition),
                    fontFamily = playerNumbersFamily,
                    fontWeight = com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(FontWeight.Normal, appearance.numbersWeightDelta),
                    letterSpacing = appearance.numbersTracking.em,
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.6f),
                )
                Text(
                    if (effectiveDuration > 0L) "-" + makeTimeString((effectiveDuration - displayedPosition).coerceAtLeast(0L)) else "--:--",
                    fontFamily = playerNumbersFamily,
                    fontWeight = com.mochyy.mochymusic.ui.appearance.AppearanceFonts.adjustedWeight(FontWeight.Normal, appearance.numbersWeightDelta),
                    letterSpacing = appearance.numbersTracking.em,
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.6f),
                )
            }

            // ---- the transport: four places around the play button
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().height(84.dp),
            ) {
                GeneTransportPlace("t0", places, 28.dp, 34.dp, ::isOn, ::press, ::hold)
                GeneTransportPlace("t1", places, 40.dp, 56.dp, ::isOn, ::press, ::hold)
                GenePlayButton(playing, playShape) { if (!preview) connection?.togglePlayPause() }
                GeneTransportPlace("t3", places, 40.dp, 56.dp, ::isOn, ::press, ::hold)
                GeneTransportPlace("t4", places, 28.dp, 34.dp, ::isOn, ::press, ::hold)
            }

            // ---- two symmetric groups along the bottom (3 + 3 evenly aligned)
            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            ) {
                GeneBottomGroup(listOf("b0", "b1", "b5"), places, ::isOn, ::press, ::hold, modifier = Modifier.weight(1f))
                GeneBottomGroup(listOf("b2", "b3", "b4"), places, ::isOn, ::press, ::hold, modifier = Modifier.weight(1f))
            }
        }

        // ---- the strip of every button, for the place that was held
        picking?.let { place ->
            GeneButtonStrip(
                chosen = places[place],
                used = places.values.filterNotNull().toSet(),
                onPick = { button ->
                    savedPlaces = savePlaces(places + (place to button))
                    picking = null
                },
                onDone = { picking = null },
            )
        }
    }
}

@Composable
private fun GeneTopIcon(icon: Int, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick),
    ) {
        Icon(painterResource(icon), null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun GeneTransportPlace(
    place: String,
    places: Map<String, GeneButton?>,
    icon: Dp,
    box: Dp,
    isOn: (GeneButton?) -> Boolean,
    press: (GeneButton) -> Unit,
    hold: (String) -> Unit,
) {
    val button = places[place]
    GenePlaceButton(
        button = button,
        on = isOn(button),
        box = box,
        icon = icon,
        framed = false,
        onTap = { if (button != null) press(button) else hold(place) },
        onHold = { hold(place) },
    )
}

@Composable
private fun GeneBottomGroup(
    group: List<String>,
    places: Map<String, GeneButton?>,
    isOn: (GeneButton?) -> Boolean,
    press: (GeneButton) -> Unit,
    hold: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        group.forEach { place ->
            val button = places[place]
            GenePlaceButton(
                button = button,
                on = isOn(button),
                box = 48.dp,
                icon = 24.dp,
                framed = false,
                onTap = { if (button != null) press(button) else hold(place) },
                onHold = { hold(place) },
            )
        }
    }
}

/** one place: its button's icon, a tap that does what the button does and a hold that opens the strip; an empty place is a faint plus */
@Composable
private fun GenePlaceButton(
    button: GeneButton?,
    on: Boolean,
    box: Dp,
    icon: Dp,
    framed: Boolean,
    onTap: () -> Unit,
    onHold: () -> Unit,
) {
    val scale by animateFloatAsState(if (on) 1f else 0.98f, label = "geneButtonOn")
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(box)
            .clip(if (framed) RoundedCornerShape(18.dp) else CircleShape)
            .then(if (framed) Modifier.background(Color.White.copy(alpha = 0.14f)) else Modifier)
            .pointerInput(button) {
                detectTapGestures(onTap = { onTap() }, onLongPress = { onHold() })
            },
    ) {
        if (button != null) {
            when {
                button == GeneButton.LIKE && on -> Icon(
                    imageVector = Icons.Filled.ThumbUp,
                    contentDescription = stringResource(button.label),
                    tint = Color.White,
                    modifier = Modifier.size(icon * scale),
                )
                button == GeneButton.DISLIKE && on -> Icon(
                    imageVector = Icons.Filled.ThumbDown,
                    contentDescription = stringResource(button.label),
                    tint = Color.White,
                    modifier = Modifier.size(icon * scale),
                )
                else -> Icon(
                    painterResource(geneIcon(button, on)),
                    contentDescription = stringResource(button.label),
                    tint = Color.White.copy(alpha = if (on || button !in Toggles) 1f else 0.6f),
                    modifier = Modifier.size(icon * scale),
                )
            }
        } else {
            Icon(painterResource(R.drawable.add_circle), null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(icon))
        }
    }
}

// the buttons that read dim until they're switched on
private val Toggles = setOf(GeneButton.SHUFFLE, GeneButton.REPEAT, GeneButton.LIKE, GeneButton.DISLIKE)

@Composable
private fun GenePlayButton(playing: Boolean, shape: PlayButtonShape, onClick: () -> Unit) {
    val glyph = painterResource(if (playing) R.drawable.pause else R.drawable.play)
    val tap = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick)
    when (shape) {
        PlayButtonShape.PLAIN -> Box(Modifier.size(76.dp).clip(CircleShape).then(tap), contentAlignment = Alignment.Center) {
            Icon(glyph, null, tint = Color.White, modifier = Modifier.size(62.dp))
        }
        PlayButtonShape.CIRCLE -> Box(Modifier.size(76.dp).clip(CircleShape).background(Color.White).then(tap), contentAlignment = Alignment.Center) {
            Icon(glyph, null, tint = Color.Black, modifier = Modifier.size(40.dp))
        }
        PlayButtonShape.SQUARE -> Box(Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(Color.White).then(tap), contentAlignment = Alignment.Center) {
            Icon(glyph, null, tint = Color.Black, modifier = Modifier.size(40.dp))
        }
    }
}

/** the strip that comes down when a place is held: "none" first, then every button, a dot under the ones already in some place */
@Composable
private fun GeneButtonStrip(chosen: GeneButton?, used: Set<GeneButton>, onPick: (GeneButton?) -> Unit, onDone: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .pointerInput(Unit) { detectTapGestures { onDone() } },
    ) {
        // a window of its own on a solid surface, so the words in it never run into the player's behind it
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF151517))
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(top = 22.dp, bottom = 6.dp),
        ) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.gene_picker_title), fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    Text(stringResource(R.string.gene_picker_hint), fontSize = 17.sp, color = Color.White.copy(alpha = 0.6f))
                }
                Text(
                    stringResource(R.string.gene_picker_done),
                    fontSize = 24.sp,
                    color = Color.White,
                    modifier = Modifier.clickable(onClick = onDone).padding(8.dp),
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            ) {
                GeneStripItem(R.drawable.close, stringResource(R.string.gene_btn_remove), selected = chosen == null, dot = false) { onPick(null) }
                GeneButton.entries.forEach { button ->
                    GeneStripItem(geneIcon(button, false), stringResource(button.label), selected = chosen == button, dot = button in used) { onPick(button) }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun GeneStripItem(icon: Int, label: String, selected: Boolean, dot: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = RemoteFocus, onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Icon(painterResource(icon), null, tint = if (selected) Color.White else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(10.dp))
        Text(
            label,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.size(6.dp).clip(CircleShape).background(if (dot) Color.White.copy(alpha = 0.55f) else Color.Transparent))
    }
}

private fun runGeneButton(
    button: GeneButton,
    connection: PlayerConnection?,
    actions: StyleActions,
    downloadUtil: com.mochyy.mochymusic.playback.DownloadUtil,
    context: Context,
) {
    when (button) {
        GeneButton.SHUFFLE -> connection?.let { it.player.shuffleModeEnabled = !it.player.shuffleModeEnabled }
        GeneButton.PREVIOUS -> connection?.seekToPrevious()
        GeneButton.NEXT -> connection?.seekToNext()
        GeneButton.REPEAT -> connection?.player?.toggleRepeatMode()
        GeneButton.DISLIKE -> connection?.stopRecommendingCurrent()
        GeneButton.LYRICS -> actions.onLyrics?.invoke()
        GeneButton.QUEUE -> actions.onQueue?.invoke()
        GeneButton.SHARE -> connection?.mediaMetadata?.value?.let { SongShare.open(it) }
        GeneButton.ADD_TO_PLAYLIST -> actions.onOpenSheet?.invoke(SheetKind.AddToPlaylist)
        GeneButton.DOWNLOAD -> {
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
        GeneButton.SLEEP_TIMER -> actions.onOpenSheet?.invoke(SheetKind.SleepTimer)
        GeneButton.SPEED -> actions.onOpenSheet?.invoke(SheetKind.Speed)
        GeneButton.QUALITY -> actions.onOpenSheet?.invoke(SheetKind.StreamInfo)
        GeneButton.EQUALIZER -> actions.onEqualizer?.invoke() ?: actions.onOpenRoute("equalizer")
        GeneButton.SIMILAR -> connection?.startRadioSeamlessly()
        GeneButton.DEVICES -> actions.onOpenSheet?.invoke(SheetKind.Devices)
        GeneButton.LIKE -> connection?.toggleLike()
    }
}
