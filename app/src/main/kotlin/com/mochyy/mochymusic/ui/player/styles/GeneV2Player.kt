package com.mochyy.mochymusic.ui.player.styles

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.media3.exoplayer.offline.Download
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalArtworkColor
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalDownloadUtil
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.constants.GeneSeekBarStyleKey
import com.mochyy.mochymusic.constants.GeneV2SlotsKey
import com.mochyy.mochymusic.db.entities.LyricsEntity.Companion.LYRICS_NOT_FOUND
import com.mochyy.mochymusic.extensions.toggleRepeatMode
import com.mochyy.mochymusic.lyrics.LyricsEntry
import com.mochyy.mochymusic.lyrics.LyricsTranslationHelper
import com.mochyy.mochymusic.lyrics.LyricsUtils
import com.mochyy.mochymusic.modules.SourceModules
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.appearance.AppearanceFonts
import com.mochyy.mochymusic.ui.appearance.ColorToken
import com.mochyy.mochymusic.ui.appearance.LocalGeneAppearance
import com.mochyy.mochymusic.ui.appearance.colorInspectTarget
import com.mochyy.mochymusic.ui.component.GlassPillBackground
import com.mochyy.mochymusic.ui.component.GlassState
import com.mochyy.mochymusic.ui.component.RemoteFocus
import com.mochyy.mochymusic.ui.component.SeekBarStyle
import com.mochyy.mochymusic.ui.component.SeekBarTrack
import com.mochyy.mochymusic.ui.component.glassRoot
import com.mochyy.mochymusic.ui.player.LyricsReadings
import com.mochyy.mochymusic.ui.player.info.ProviderLogo
import com.mochyy.mochymusic.ui.screens.search.searchRoute
import com.mochyy.mochymusic.ui.theme.AppPalette
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberEnumPreference
import com.mochyy.mochymusic.utils.rememberPreference
import com.mochyy.mochymusic.viewmodels.LyricsScreenViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.abs

@Composable
internal fun GeneV2PlayerStyle(
    actions: StyleActions,
    modifier: Modifier = Modifier,
    preview: Boolean = false,
) {
    val context = LocalContext.current
    val connection = LocalPlayerConnection.current
    val downloadUtil = LocalDownloadUtil.current
    val track = rememberStyleTrack()
    val seed = LocalArtworkColor.current
    val appearance = LocalGeneAppearance.current
    val seekStyle by rememberEnumPreference(GeneSeekBarStyleKey, SeekBarStyle.DEFAULT)
    var savedPlaces by rememberPreference(GeneV2SlotsKey, defaultValue = "")
    val places = remember(savedPlaces) { parseGeneV2Slots(savedPlaces) }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showSourcePicker by remember { mutableStateOf(false) }
    var customizerSlot by remember { mutableStateOf<String?>(null) }

    val anySheetOpen = !preview && (showMoreMenu || showSourcePicker || customizerSlot != null)
    DisposableEffect(anySheetOpen) {
        GeneV2OverlayState.sheetOpen = anySheetOpen
        onDispose {
            if (anySheetOpen) {
                GeneV2OverlayState.sheetOpen = false
                GeneV2OverlayState.markDismissed()
            }
        }
    }

    if (!preview && (showMoreMenu || showSourcePicker || customizerSlot != null)) {
        BackHandler {
            when {
                customizerSlot != null -> customizerSlot = null
                showSourcePicker -> showSourcePicker = false
                showMoreMenu -> showMoreMenu = false
            }
            GeneV2OverlayState.markDismissed()
        }
    }

    val noBool = remember { MutableStateFlow(false) }
    val noInt = remember { MutableStateFlow(0) }
    val noText = remember { MutableStateFlow<String?>(null) }
    val noMeta = remember { MutableStateFlow<com.mochyy.mochymusic.models.MediaMetadata?>(null) }

    val playing by (connection?.isEffectivelyPlaying ?: noBool).collectAsState()
    val shuffle by (connection?.shuffleModeEnabled ?: noBool).collectAsState()
    val repeat by (connection?.repeatMode ?: noInt).collectAsState()
    val queueTitle by (connection?.queueTitle ?: noText).collectAsState()
    val mediaMetadata by (connection?.mediaMetadata ?: noMeta).collectAsState()
    val song by remember(connection) {
        connection?.currentSong ?: kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)
    val liked = song?.song?.liked == true
    val currentMediaId = mediaMetadata?.id ?: song?.id.orEmpty()

    val downloads by downloadUtil.downloads.collectAsState()
    val downloaded = currentMediaId.isNotEmpty() && downloads[currentMediaId]?.state == Download.STATE_COMPLETED
    var dislikedIds by remember { mutableStateOf(emptySet<String>()) }
    val disliked = currentMediaId.isNotEmpty() && currentMediaId in dislikedIds

    val playingFrom by remember(connection, currentMediaId) {
        val service = connection?.service
        if (service != null && currentMediaId.isNotEmpty()) {
            service.playingFrom.map { it[currentMediaId] }.distinctUntilChanged()
        } else {
            MutableStateFlow<com.mochyy.mochymusic.playback.PlayingFrom?>(null)
        }
    }.collectAsState(initial = null)
    val currentProviderId = playingFrom?.providerId
        ?: if (preview) "spotify" else null
    val currentProviderName = playingFrom?.name
        ?: currentProviderId?.let { connection?.service?.sourceModules?.nameOf(it) }
        ?: if (preview) "Spotify" else null

    val streamFacts by remember(connection, currentMediaId) {
        if (connection != null && currentMediaId.isNotEmpty()) connection.streamFacts(currentMediaId)
        else kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)
    val formatLabel = com.mochyy.mochymusic.ui.player.streamBadgeText(streamFacts, showSampleRate = false)
        ?: "Базовое"
    val playbackSpeed = connection?.player?.playbackParameters?.speed ?: 1f
    val speedLabel = if (abs(playbackSpeed - 1f) < 0.02f) "Обычная" else "${"%.2f".format(playbackSpeed).trimEnd('0').trimEnd('.')}x"

    val lyricsOpen = !preview && actions.page() == 1

    // Smooth 60fps progress + live scrubbing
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

    val effectiveDuration = if (preview) 240_000L else (duration.takeIf { it > 0L } ?: metadataDurationMs)
    val displayedPosition = if (scrub >= 0f && effectiveDuration > 0L) {
        (effectiveDuration * scrub).toLong()
    } else if (effectiveDuration > 0L) {
        displayPosition.coerceIn(0L, effectiveDuration)
    } else {
        displayPosition
    }

    // Colors & Glassmorphism bound directly to existing theme store + dynamic cover seed
    val customSolidBg = appearance.playerColorArgb != 0
    val bgTop = remember(seed, appearance.playerColorArgb) {
        if (appearance.playerColorArgb != 0) Color(appearance.playerColorArgb)
        else lerp(seed, Color(0xFF1F211B), 0.72f)
    }
    val bgBottom = remember(seed, appearance.playerColorArgb) {
        if (appearance.playerColorArgb != 0) lerp(Color(appearance.playerColorArgb), Color.Black, 0.28f)
        else lerp(seed, Color(0xFF121310), 0.86f)
    }
    val glassCardTint = remember(seed, appearance.glassColorArgb, appearance.sheetColorArgb) {
        val base = appearance.glassColorArgb.takeIf { it != 0 }?.let(::Color)
            ?: appearance.sheetColorArgb.takeIf { it != 0 }?.let(::Color)
            ?: lerp(seed, Color(0xFF141517), 0.72f)
        base.copy(alpha = 0.46f)
    }
    val glassPillTint = remember(seed, appearance.glassColorArgb) {
        val base = appearance.glassColorArgb.takeIf { it != 0 }?.let(::Color)
            ?: lerp(seed, Color(0xFF16171A), 0.70f)
        base.copy(alpha = 0.50f)
    }
    val glassBorderColor = remember(appearance.glassStrokeColorArgb) {
        appearance.glassStrokeColorArgb.takeIf { it != 0 }?.let(::Color)
            ?: Color.White.copy(alpha = 0.10f)
    }
    val coverTitleColor = appearance.coverTextColorArgb.takeIf { it != 0 }?.let(::Color) ?: Color.White
    val coverSubtitleColor = appearance.coverCaptionColorArgb.takeIf { it != 0 }?.let(::Color)
        ?: Color.White.copy(alpha = 0.72f)
    val progressActiveColor = appearance.accentColorArgb.takeIf { it != 0 }?.let(::Color) ?: Color.White

    val playerHeadFamily = remember(appearance.headingFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.headingFont, appearance.customFontPath)
    }
    val playerBodyFamily = remember(appearance.bodyFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.bodyFont, appearance.customFontPath)
    }
    val playerNumbersFamily = remember(appearance.numbersFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.numbersFont, appearance.customFontPath)
    }

    val artistId = mediaMetadata?.artists?.firstOrNull { !it.id.isNullOrBlank() }?.id
        ?: song?.artists?.firstOrNull { it.id.isNotBlank() }?.id
    val primaryArtistName = mediaMetadata?.artists?.firstOrNull()?.name?.takeIf { it.isNotBlank() }
        ?: track.artist.substringBefore(',').trim()
    val canOpenArtist = !preview && (artistId != null || primaryArtistName.isNotBlank())

    fun openArtistProfile() {
        if (!canOpenArtist) return
        if (artistId != null) {
            actions.onOpenArtist(artistId)
        } else if (primaryArtistName.isNotBlank()) {
            actions.onOpenRoute(searchRoute(primaryArtistName))
        }
    }

    fun pressButton(button: GeneV2Button) {
        if (preview) return
        if (button == GeneV2Button.DISLIKE && currentMediaId.isNotEmpty()) {
            dislikedIds = if (currentMediaId in dislikedIds) dislikedIds - currentMediaId else dislikedIds + currentMediaId
        } else if (button == GeneV2Button.LIKE && currentMediaId.isNotEmpty()) {
            dislikedIds = dislikedIds - currentMediaId
        }
        runGeneV2Button(button, connection, actions, downloadUtil, context)
    }

    fun isButtonActive(button: GeneV2Button?): Boolean = when (button) {
        GeneV2Button.SHUFFLE -> shuffle
        GeneV2Button.REPEAT -> repeat != 0
        GeneV2Button.LIKE -> liked
        GeneV2Button.DISLIKE -> disliked
        GeneV2Button.DOWNLOAD -> downloaded
        GeneV2Button.LYRICS -> lyricsOpen
        else -> false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .colorInspectTarget(ColorToken.PLAYER_BACKDROP),
    ) {
        // Crossfade / slide smoothly between Main Player and Integrated Lyrics Screen
        AnimatedContent(
            targetState = lyricsOpen,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 10 }) togetherWith
                        (fadeOut(tween(180)))
                } else {
                    (fadeIn(tween(240))) togetherWith
                        (fadeOut(tween(180)) + slideOutVertically(tween(260)) { it / 10 })
                }
            },
            label = "gene_v2_lyrics_transition",
            modifier = Modifier.fillMaxSize(),
        ) { showingLyrics ->
            if (!showingLyrics) {
                // ===============================================================
                // MAIN PLAYER SCREEN (Frosted Glass over Blurred Cover Backdrop)
                // ===============================================================
                val mainGlassState = remember { GlassState() }
                Box(modifier = Modifier.fillMaxSize()) {
                    GeneV2DynamicBackdrop(
                        artwork = track.artwork,
                        seed = seed,
                        bgTop = bgTop,
                        bgBottom = bgBottom,
                        customSolidBg = customSolidBg,
                        modifier = Modifier
                            .fillMaxSize()
                            .glassRoot(mainGlassState),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp),
                    ) {
                    // 1. Top Header Bar: [▾] | [Playlist centered] | [Cast] [⋮]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = RemoteFocus,
                                ) { if (!preview) actions.onClose() },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.expand_more),
                                contentDescription = "Свернуть",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 88.dp),
                        ) {
                            Text(
                                text = queueTitle?.takeIf { it.isNotBlank() } ?: "Очередь",
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterEnd),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = RemoteFocus,
                                    ) { if (!preview) actions.onOpenSheet?.invoke(SheetKind.Devices) },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.cast),
                                    contentDescription = "Устройства",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = RemoteFocus,
                                    ) { if (!preview) showMoreMenu = true },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.more_vert),
                                    contentDescription = "Меню",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // 2. Centered Rounded Square Cover + Source Badge
                    BoxWithConstraints(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp),
                    ) {
                        val coverSide = minOf(maxWidth * 0.82f, maxHeight * 0.94f)
                        val radius = appearance.playerCoverRadiusDp.coerceIn(12, 36).dp
                        var dragX by remember { mutableFloatStateOf(0f) }

                        Box(
                            modifier = Modifier
                                .size(coverSide)
                                .clip(RoundedCornerShape(radius))
                                .background(Color.White.copy(alpha = 0.08f))
                                .pointerInput(preview) {
                                    if (preview) return@pointerInput
                                    detectHorizontalDragGestures(
                                        onDragStart = { dragX = 0f },
                                        onDragEnd = {
                                            if (abs(dragX) > 100f) {
                                                if (dragX < 0f) connection?.seekToNext() else connection?.seekToPrevious()
                                            }
                                            dragX = 0f
                                        },
                                        onHorizontalDrag = { change, amount ->
                                            change.consume()
                                            dragX += amount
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

                            if (currentProviderId != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.58f))
                                        .clickable(enabled = !preview) { showSourcePicker = true }
                                        .padding(4.dp),
                                ) {
                                    ProviderLogo(
                                        providerId = currentProviderId,
                                        name = currentProviderName ?: currentProviderId,
                                        size = 24.dp,
                                    )
                                }
                            }
                        }
                    }

                    // 3. Title + Dislike thumb-down + Clickable Artist badge row
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = AppearanceFonts.applyCase(track.title.ifBlank { "Без названия" }, appearance.headingCase),
                                fontFamily = playerHeadFamily,
                                fontSize = 23.sp,
                                lineHeight = 27.sp,
                                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, appearance.headingWeightDelta),
                                letterSpacing = appearance.headingTracking.em,
                                color = coverTitleColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .colorInspectTarget(ColorToken.COVER_TEXT)
                                    .padding(end = 10.dp)
                                    .basicMarquee(iterations = Int.MAX_VALUE),
                            )

                            places["top"]?.let { topBtn ->
                                GeneV2SlotButton(
                                    slot = "top",
                                    button = topBtn,
                                    active = isButtonActive(topBtn),
                                    boxSize = 40.dp,
                                    iconSize = 21.dp,
                                    preview = preview,
                                    onTap = { pressButton(topBtn) },
                                    onHold = { customizerSlot = "top" },
                                    onPullClear = {
                                        savedPlaces = saveGeneV2Slots(places + ("top" to null))
                                        customizerSlot = "top"
                                    },
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .then(
                                    if (canOpenArtist) Modifier.clickable { openArtistProfile() } else Modifier,
                                )
                                .padding(vertical = 2.dp, horizontal = 2.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.90f)),
                            ) {
                                Text(
                                    text = primaryArtistName.take(1).uppercase().ifBlank { "♪" },
                                    color = Color(0xFF141512),
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = AppearanceFonts.applyCase(track.artist, appearance.bodyCase),
                                fontFamily = playerBodyFamily,
                                fontSize = 16.sp,
                                lineHeight = 20.sp,
                                fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Normal, appearance.bodyWeightDelta),
                                letterSpacing = appearance.bodyTracking.em,
                                color = coverSubtitleColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .colorInspectTarget(ColorToken.COVER_CAPTION)
                                    .basicMarquee(iterations = Int.MAX_VALUE),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 4. Frosted Glass Playback Card (Seekbar + Time + 5-slot Transport)
                    GeneV2GlassSurface(
                        glassState = mainGlassState,
                        shape = RoundedCornerShape(26.dp),
                        tint = glassCardTint,
                        borderColor = glassBorderColor,
                        blurDp = 18.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .pointerInput(effectiveDuration, preview) {
                                    if (preview) return@pointerInput
                                    detectTapGestures { at ->
                                        if (effectiveDuration > 0L) {
                                            val f = (at.x / size.width).coerceIn(0f, 1f)
                                            val targetMs = (effectiveDuration * f).toLong()
                                            smoothFraction = f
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
                        ) {
                            SeekBarTrack(
                                style = seekStyle,
                                fractionProvider = { if (scrub >= 0f) scrub else if (preview) 0.04f else smoothFraction },
                                activeColor = progressActiveColor,
                                inactiveColor = Color.White.copy(alpha = 0.25f),
                                animateWave = playing,
                                active = scrub >= 0f,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = if (preview) "0:05" else makeTimeString(displayedPosition),
                                fontFamily = playerNumbersFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                            Text(
                                text = if (effectiveDuration > 0L) makeTimeString(effectiveDuration) else "--:--",
                                fontFamily = playerNumbersFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // Transport row: t0, t1, [FIXED PLAY/PAUSE], t3, t4
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            GeneV2SlotButton(
                                slot = "t0",
                                button = places["t0"],
                                active = isButtonActive(places["t0"]),
                                boxSize = 42.dp,
                                iconSize = 21.dp,
                                preview = preview,
                                onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "t0" },
                                onHold = { customizerSlot = "t0" },
                                onPullClear = {
                                    savedPlaces = saveGeneV2Slots(places + ("t0" to null))
                                    customizerSlot = "t0"
                                },
                            )
                            GeneV2SlotButton(
                                slot = "t1",
                                button = places["t1"],
                                active = isButtonActive(places["t1"]),
                                boxSize = 48.dp,
                                iconSize = 28.dp,
                                preview = preview,
                                onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "t1" },
                                onHold = { customizerSlot = "t1" },
                                onPullClear = {
                                    savedPlaces = saveGeneV2Slots(places + ("t1" to null))
                                    customizerSlot = "t1"
                                },
                            )
                            // LOCKED / FIXED Play-Pause button
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = RemoteFocus,
                                    ) { if (!preview) connection?.togglePlayPause() },
                            ) {
                                Icon(
                                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                                    contentDescription = if (playing) "Пауза" else "Играть",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            GeneV2SlotButton(
                                slot = "t3",
                                button = places["t3"],
                                active = isButtonActive(places["t3"]),
                                boxSize = 48.dp,
                                iconSize = 28.dp,
                                preview = preview,
                                onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "t3" },
                                onHold = { customizerSlot = "t3" },
                                onPullClear = {
                                    savedPlaces = saveGeneV2Slots(places + ("t3" to null))
                                    customizerSlot = "t3"
                                },
                            )
                            GeneV2SlotButton(
                                slot = "t4",
                                button = places["t4"],
                                active = isButtonActive(places["t4"]),
                                boxSize = 42.dp,
                                iconSize = 21.dp,
                                preview = preview,
                                onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "t4" },
                                onHold = { customizerSlot = "t4" },
                                onPullClear = {
                                    savedPlaces = saveGeneV2Slots(places + ("t4" to null))
                                    customizerSlot = "t4"
                                },
                            )
                        }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 5. Two Separated Frosted Bottom Pills (Left: Like + Radio; Right: Eq, Cast, Lyrics, Download, Queue)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        // Left Pill (2 slots with subtle center divider)
                        GeneV2GlassSurface(
                            glassState = mainGlassState,
                            shape = RoundedCornerShape(27.dp),
                            tint = glassPillTint,
                            borderColor = glassBorderColor,
                            blurDp = 18.dp,
                            modifier = Modifier.height(54.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .height(54.dp)
                                    .padding(horizontal = 6.dp),
                            ) {
                                GeneV2SlotButton(
                                    slot = "l0",
                                    button = places["l0"],
                                    active = isButtonActive(places["l0"]),
                                    boxSize = 46.dp,
                                    iconSize = 22.dp,
                                    preview = preview,
                                    onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "l0" },
                                    onHold = { customizerSlot = "l0" },
                                    onPullClear = {
                                        savedPlaces = saveGeneV2Slots(places + ("l0" to null))
                                        customizerSlot = "l0"
                                    },
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(22.dp)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                )
                                GeneV2SlotButton(
                                    slot = "l1",
                                    button = places["l1"],
                                    active = isButtonActive(places["l1"]),
                                    boxSize = 46.dp,
                                    iconSize = 22.dp,
                                    preview = preview,
                                    onTap = { btn -> if (btn != null) pressButton(btn) else customizerSlot = "l1" },
                                    onHold = { customizerSlot = "l1" },
                                    onPullClear = {
                                        savedPlaces = saveGeneV2Slots(places + ("l1" to null))
                                        customizerSlot = "l1"
                                    },
                                )
                            }
                        }

                        // Right Pill (5 customizable slots, no comments / no profile)
                        GeneV2GlassSurface(
                            glassState = mainGlassState,
                            shape = RoundedCornerShape(27.dp),
                            tint = glassPillTint,
                            borderColor = glassBorderColor,
                            blurDp = 18.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .padding(horizontal = 6.dp),
                            ) {
                                GeneV2RightPillSlots.forEach { slot ->
                                    val btn = places[slot]
                                    GeneV2SlotButton(
                                        slot = slot,
                                        button = btn,
                                        active = isButtonActive(btn),
                                        boxSize = 42.dp,
                                        iconSize = 21.dp,
                                        preview = preview,
                                        onTap = { picked -> if (picked != null) pressButton(picked) else customizerSlot = slot },
                                        onHold = { customizerSlot = slot },
                                        onPullClear = {
                                            savedPlaces = saveGeneV2Slots(places + (slot to null))
                                            customizerSlot = slot
                                        },
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            } else {
                // ===============================================================
                // INTEGRATED SLIDING LYRICS SCREEN (Dynamic Blurred Backdrop + Frosted Controls)
                // ===============================================================
                GeneV2IntegratedLyricsView(
                    track = track,
                    artistName = track.artist,
                    canOpenArtist = canOpenArtist,
                    onOpenArtist = ::openArtistProfile,
                    onCloseLyrics = { actions.onCloseLyrics?.invoke() },
                    onOpenTranslateSheet = { actions.onOpenSheet?.invoke(SheetKind.LyricsTranslation) },
                    onOpenQueue = { actions.onQueue?.invoke() },
                    playing = playing,
                    shuffle = shuffle,
                    duration = effectiveDuration,
                    displayedPosition = displayedPosition,
                    scrub = scrub,
                    smoothFraction = smoothFraction,
                    onScrubChange = { scrub = it },
                    onSeekCommit = { targetMs, f ->
                        smoothFraction = f
                        displayPosition = targetMs
                        connection?.seekTo(targetMs)
                    },
                    onToggleShuffle = { connection?.let { it.player.shuffleModeEnabled = !it.player.shuffleModeEnabled } },
                    onPrev = { connection?.seekToPrevious() },
                    onPlayPause = { connection?.togglePlayPause() },
                    onNext = { connection?.seekToNext() },
                    onSeekTo = { ms -> connection?.seekTo(ms) },
                    seekStyle = seekStyle,
                    progressActiveColor = progressActiveColor,
                    seed = seed,
                    bgTop = bgTop,
                    bgBottom = bgBottom,
                    customSolidBg = customSolidBg,
                    glassCardTint = glassCardTint,
                    glassPillTint = glassPillTint,
                    glassBorderColor = glassBorderColor,
                    playerHeadFamily = playerHeadFamily,
                    playerBodyFamily = playerBodyFamily,
                    playerNumbersFamily = playerNumbersFamily,
                    appearance = appearance,
                )
            }
        }

        // ---- Menus & Sheets
        if (showMoreMenu && !preview) {
            GeneV2MoreMenuSheet(
                track = track,
                metadata = mediaMetadata,
                currentProviderId = currentProviderId,
                currentProviderName = currentProviderName,
                formatLabel = formatLabel,
                speedLabel = speedLabel,
                downloaded = downloaded,
                canOpenArtist = canOpenArtist,
                onOpenArtist = ::openArtistProfile,
                onDownloadClick = { pressButton(GeneV2Button.DOWNLOAD) },
                onOpenSourcePicker = { showSourcePicker = true },
                onOpenButtonCustomizer = { customizerSlot = "t0" },
                actions = actions,
                connection = connection,
                onDismiss = { showMoreMenu = false },
            )
        }

        if (showSourcePicker && !preview) {
            GeneV2DynamicSourceSheet(
                song = mediaMetadata,
                currentProviderId = currentProviderId,
                connection = connection,
                onDismiss = { showSourcePicker = false },
            )
        }

        customizerSlot?.let { slot ->
            GeneV2ButtonCustomizerSheet(
                initialSlot = slot,
                places = places,
                onUpdateSlot = { targetSlot, newButton ->
                    savedPlaces = saveGeneV2Slots(places + (targetSlot to newButton))
                },
                onDismiss = { customizerSlot = null },
            )
        }
    }
}

@Composable
private fun GeneV2SlotButton(
    slot: String,
    button: GeneV2Button?,
    active: Boolean,
    boxSize: Dp,
    iconSize: Dp,
    preview: Boolean,
    onTap: (GeneV2Button?) -> Unit,
    onHold: () -> Unit,
    onPullClear: () -> Unit,
) {
    var dragAccumY by remember(slot) { mutableFloatStateOf(0f) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(boxSize)
            .clip(CircleShape)
            .pointerInput(slot, button, preview) {
                if (preview) return@pointerInput
                detectTapGestures(
                    onTap = { onTap(button) },
                    onLongPress = { onHold() },
                )
            }
            .pointerInput(slot, preview) {
                if (preview) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = { dragAccumY = 0f },
                    onDragEnd = {
                        if (dragAccumY < -28f) onPullClear()
                        dragAccumY = 0f
                    },
                    onDragCancel = { dragAccumY = 0f },
                    onVerticalDrag = { change, amount ->
                        dragAccumY += amount
                        if (amount < -4f) change.consume()
                    },
                )
            },
    ) {
        if (button != null) {
            val isToggle = button == GeneV2Button.SHUFFLE || button == GeneV2Button.REPEAT
            val tint = if (active || !isToggle) Color.White else Color.White.copy(alpha = 0.56f)
            GeneV2Glyph(button = button, active = active, tint = tint, size = iconSize)
        } else {
            Icon(
                painter = painterResource(R.drawable.add_circle),
                contentDescription = "Назначить кнопку",
                tint = Color.White.copy(alpha = 0.28f),
                modifier = Modifier.size(iconSize * 0.85f),
            )
        }
    }
}

@Composable
private fun GeneV2IntegratedLyricsView(
    track: StyleTrack,
    artistName: String,
    canOpenArtist: Boolean,
    onOpenArtist: () -> Unit,
    onCloseLyrics: () -> Unit,
    onOpenTranslateSheet: () -> Unit,
    onOpenQueue: () -> Unit,
    playing: Boolean,
    shuffle: Boolean,
    duration: Long,
    displayedPosition: Long,
    scrub: Float,
    smoothFraction: Float,
    onScrubChange: (Float) -> Unit,
    onSeekCommit: (Long, Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    seekStyle: SeekBarStyle,
    progressActiveColor: Color,
    seed: Color,
    bgTop: Color,
    bgBottom: Color,
    customSolidBg: Boolean,
    glassCardTint: Color,
    glassPillTint: Color,
    glassBorderColor: Color,
    playerHeadFamily: androidx.compose.ui.text.font.FontFamily?,
    playerBodyFamily: androidx.compose.ui.text.font.FontFamily?,
    playerNumbersFamily: androidx.compose.ui.text.font.FontFamily?,
    appearance: com.mochyy.mochymusic.ui.appearance.GeneAppearance,
) {
    val connection = LocalPlayerConnection.current
    val database = LocalDatabase.current
    val metadata by (connection?.mediaMetadata ?: remember { MutableStateFlow<com.mochyy.mochymusic.models.MediaMetadata?>(null) }).collectAsState()
    val lyricsEntity by (connection?.currentLyrics ?: remember { MutableStateFlow<com.mochyy.mochymusic.db.entities.LyricsEntity?>(null) }).collectAsState(initial = null)
    val lyricsLoader: LyricsScreenViewModel = hiltViewModel()

    LaunchedEffect(metadata?.id) {
        metadata?.let(lyricsLoader::ensureLyricsLoaded)
    }

    val allLines = remember(lyricsEntity?.lyrics) {
        val raw = lyricsEntity?.lyrics
        if (raw.isNullOrBlank() || raw == LYRICS_NOT_FOUND) emptyList()
        else runCatching { LyricsUtils.parseLyricsCached(raw) }.getOrDefault(emptyList())
    }
    if (allLines.isNotEmpty()) {
        LyricsReadings(allLines, metadata?.id, database, lyricsEntity)
    }
    val visibleLines = remember(allLines) { allLines.filter { !it.isBackground && it.text.isNotBlank() } }
    val synced = remember(visibleLines) { visibleLines.isNotEmpty() && !LyricsUtils.isUnsynced(visibleLines) }
    val translationOn by LyricsTranslationHelper.translationOn.collectAsState()
    val lyricsFontFamily = remember(appearance.lyricsFont, appearance.customFontPath) {
        AppearanceFonts.resolve(appearance.lyricsFont, appearance.customFontPath)
    }

    val listState = rememberLazyListState()
    val activeIdx = remember(visibleLines, displayedPosition, synced) {
        if (!synced || visibleLines.isEmpty()) -1
        else {
            var idx = -1
            for (i in visibleLines.indices) {
                if (visibleLines[i].time <= displayedPosition) idx = i else break
            }
            idx
        }
    }

    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0 && !listState.isScrollInProgress) {
            listState.animateScrollToItem((activeIdx - 1).coerceAtLeast(0))
        }
    }

    var controlsHidden by remember { mutableStateOf(false) }
    val lyricsGlassState = remember { GlassState() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1 (recorded inside lyricsGlassState): Dynamic blurred cover backdrop + top bar + scrollable lyrics
        Box(
            modifier = Modifier
                .fillMaxSize()
                .glassRoot(lyricsGlassState),
        ) {
            GeneV2DynamicBackdrop(
                artwork = track.artwork,
                seed = seed,
                bgTop = bgTop,
                bgBottom = bgBottom,
                customSolidBg = customSolidBg,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp),
            ) {
                // Top Bar: Cover + Title/Clickable Artist + [Перевод] + [▾]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                ) {
                    AsyncImage(
                        model = track.artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onCloseLyrics),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = AppearanceFonts.applyCase(track.title, appearance.headingCase),
                            fontFamily = playerHeadFamily,
                            color = Color.White,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        )
                        Text(
                            text = AppearanceFonts.applyCase(artistName, appearance.bodyCase),
                            fontFamily = playerBodyFamily,
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .then(if (canOpenArtist) Modifier.clickable(onClick = onOpenArtist) else Modifier)
                                .basicMarquee(iterations = Int.MAX_VALUE),
                        )
                    }

                    // Перевод pill (tap toggles translation, hold opens translation settings)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (translationOn) Color.White else Color.White.copy(alpha = 0.16f))
                            .combinedClickable(
                                onClick = {
                                    if (translationOn) {
                                        LyricsTranslationHelper.triggerClearTranslations()
                                    } else {
                                        LyricsTranslationHelper.triggerManualTranslation()
                                    }
                                },
                                onLongClick = onOpenTranslateSheet,
                            )
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = "Перевод",
                            color = if (translationOn) Color.Black else Color.White,
                            fontSize = 14.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    // Hide lyrics arrow button (▾) beside Перевод
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCloseLyrics),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.expand_more),
                            contentDescription = "Скрыть текст",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                // Center Lyrics Stream (scrolls underneath floating glass bar/pill)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    if (visibleLines.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Текст песни не найден",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                top = 18.dp,
                                bottom = if (controlsHidden) 88.dp else 188.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(22.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            itemsIndexed(visibleLines, key = { index, item -> "${index}_${item.time}" }) { idx, entry ->
                                val isActive = if (synced) idx == activeIdx else true
                                GeneV2LyricLineRow(
                                    entry = entry,
                                    isActive = isActive,
                                    showTranslation = translationOn,
                                    fontFamily = lyricsFontFamily,
                                    weightDelta = appearance.lyricsWeightDelta,
                                    textCase = appearance.lyricsCase,
                                    onClick = { if (synced) onSeekTo(entry.time) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Layer 2 (sibling OVERLAY, outside lyricsGlassState): Floating frosted glass playback card & compact mini-capsule
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            AnimatedVisibility(
                visible = !controlsHidden,
                enter = slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(220)) { it / 2 } + fadeOut(tween(160)),
            ) {
                GeneV2GlassSurface(
                    glassState = lyricsGlassState,
                    shape = RoundedCornerShape(26.dp),
                    tint = glassCardTint,
                    borderColor = glassBorderColor,
                    blurDp = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                val hideThreshold = 22.dp.toPx()
                                var draggedDown = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { draggedDown = 0f },
                                    onVerticalDrag = { change, amount ->
                                        change.consume()
                                        if (amount > 0f) {
                                            draggedDown += amount
                                            if (draggedDown > hideThreshold) {
                                                controlsHidden = true
                                            }
                                        } else {
                                            draggedDown = 0f
                                        }
                                    },
                                )
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 6.dp)
                                .size(width = 36.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f))
                                .clickable { controlsHidden = true },
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .pointerInput(duration) {
                                    detectTapGestures { at ->
                                        if (duration > 0) {
                                            val f = (at.x / size.width).coerceIn(0f, 1f)
                                            onSeekCommit((duration * f).toLong(), f)
                                        }
                                    }
                                }
                                .pointerInput(duration) {
                                    var dragFraction = -1f
                                    detectHorizontalDragGestures(
                                        onDragStart = { at ->
                                            dragFraction = (at.x / size.width).coerceIn(0f, 1f)
                                            onScrubChange(dragFraction)
                                        },
                                        onDragEnd = {
                                            if (duration > 0 && dragFraction >= 0f) {
                                                onSeekCommit((duration * dragFraction).toLong(), dragFraction)
                                            }
                                            dragFraction = -1f
                                            onScrubChange(-1f)
                                        },
                                        onDragCancel = {
                                            dragFraction = -1f
                                            onScrubChange(-1f)
                                        },
                                        onHorizontalDrag = { change, _ ->
                                            change.consume()
                                            dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                                            onScrubChange(dragFraction)
                                        },
                                    )
                                },
                        ) {
                            SeekBarTrack(
                                style = seekStyle,
                                fractionProvider = { if (scrub >= 0f) scrub else smoothFraction },
                                activeColor = progressActiveColor,
                                inactiveColor = Color.White.copy(alpha = 0.25f),
                                animateWave = playing,
                                active = scrub >= 0f,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = makeTimeString(displayedPosition),
                                fontFamily = playerNumbersFamily,
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                            Text(
                                text = if (duration > 0L) makeTimeString(duration) else "--:--",
                                fontFamily = playerNumbersFamily,
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onToggleShuffle),
                            ) {
                                Icon(
                                    painter = painterResource(if (shuffle) R.drawable.shuffle_on else R.drawable.shuffle),
                                    contentDescription = "Перемешать",
                                    tint = if (shuffle) Color.White else Color.White.copy(alpha = 0.56f),
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onPrev),
                            ) {
                                Icon(painterResource(R.drawable.skip_previous), "Назад", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onPlayPause),
                            ) {
                                Icon(
                                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                                    contentDescription = "Играть",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onNext),
                            ) {
                                Icon(painterResource(R.drawable.skip_next), "Вперёд", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onOpenQueue),
                            ) {
                                Icon(painterResource(R.drawable.queue_music), "Очередь", tint = Color.White, modifier = Modifier.size(21.dp))
                            }
                        }
                    }
                }
            }

            // Compact frosted 3-button mini-capsule (guaranteed expandable via tap OR swipe-up regardless of Play/Pause)
            AnimatedVisibility(
                visible = controlsHidden,
                enter = slideInVertically(tween(200)) { it / 2 } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140)),
            ) {
                GeneV2GlassSurface(
                    glassState = lyricsGlassState,
                    shape = RoundedCornerShape(24.dp),
                    tint = glassPillTint,
                    borderColor = glassBorderColor,
                    blurDp = 18.dp,
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .width(156.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                val expandThreshold = 14.dp.toPx()
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    val startY = down.position.y
                                    val startX = down.position.x
                                    var expanded = false
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) break
                                        val dyUp = startY - change.position.y
                                        val dx = kotlin.math.abs(change.position.x - startX)
                                        if (!expanded && dyUp > expandThreshold && dyUp > dx) {
                                            expanded = true
                                            change.consume()
                                            controlsHidden = false
                                        } else if (expanded) {
                                            change.consume()
                                        }
                                    }
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { controlsHidden = false }
                            .padding(top = 6.dp, bottom = 7.dp, start = 10.dp, end = 10.dp),
                    ) {
                        // Top drag pill indicator (replaces old expand_less arrow icon)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.78f)),
                            )
                        }
                        // 3 compact transport buttons: [|◀] [▶/▮▮] [▶|]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onPrev),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.skip_previous),
                                    contentDescription = "Назад",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .clickable(onClick = onPlayPause),
                            ) {
                                Icon(
                                    painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                                    contentDescription = if (playing) "Пауза" else "Играть",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onNext),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.skip_next),
                                    contentDescription = "Вперёд",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneV2DynamicBackdrop(
    artwork: Any?,
    seed: Color,
    bgTop: Color,
    bgBottom: Color,
    customSolidBg: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(Brush.verticalGradient(listOf(bgTop, bgBottom)))) {
        if (!customSolidBg && artwork != null) {
            AsyncImage(
                model = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(54.dp)
                    .graphicsLayer {
                        scaleX = 1.22f
                        scaleY = 1.22f
                        alpha = 0.56f
                    },
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to lerp(seed, bgTop, 0.45f).copy(alpha = 0.56f),
                            0.55f to seed.copy(alpha = 0.34f),
                            1f to bgBottom.copy(alpha = 0.88f),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun GeneV2GlassSurface(
    glassState: GlassState,
    shape: androidx.compose.ui.graphics.Shape,
    tint: Color,
    borderColor: Color,
    blurDp: Dp = 18.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val blurPx = with(LocalDensity.current) { blurDp.toPx() }
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, borderColor, shape),
    ) {
        GlassPillBackground(
            state = glassState,
            blurRadius = { blurPx },
            tint = tint,
            foundationColor = tint.copy(alpha = 0.78f),
            shape = shape,
            tileMode = null,
            bleed = true,
            fallbackBlur = true,
            modifier = Modifier.matchParentSize(),
        )
        content()
    }
}

@Composable
private fun GeneV2LyricLineRow(
    entry: LyricsEntry,
    isActive: Boolean,
    showTranslation: Boolean,
    fontFamily: androidx.compose.ui.text.font.FontFamily?,
    weightDelta: Int,
    textCase: String,
    onClick: () -> Unit,
) {
    val translated by entry.translatedTextFlow.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = AppearanceFonts.applyCase(entry.text, textCase),
            fontFamily = fontFamily,
            fontSize = 24.sp,
            lineHeight = 31.sp,
            fontWeight = AppearanceFonts.adjustedWeight(FontWeight.Bold, weightDelta),
            color = if (isActive) Color.White else Color.White.copy(alpha = 0.50f),
        )
        AnimatedVisibility(
            visible = showTranslation && !translated.isNullOrBlank(),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140)),
        ) {
            Text(
                text = translated.orEmpty(),
                fontFamily = fontFamily,
                fontSize = 15.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = if (isActive) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.36f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
