// WaveQueue.kt
//
// A service's own endless radio as a queue: the batch the page already fetched plays first, and each time
// the player runs low it asks the service for the next batch, told what was played last so it carries on from there.
// What happens to each of its songs (started, played to the end, skipped) is told back to the service, so the
// wave picks the next ones by how they were listened to.

package com.mochyy.mochymusic.playback.queues

import androidx.media3.common.MediaItem
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.module.WaveEvent
import com.mochyy.mochymusic.modules.BrowsedIds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class WaveQueue(
    private val module: BrowsableSourceModule,
    private val settings: Map<String, String>,
    first: List<SearchHit>,
    private val title: String,
) : Queue {
    private var played: List<String> = first.map { it.id }
    private var exhausted = false
    private val firstItems = first.map { BrowsedIds.metadataOf(module.info.id, it).toMediaItem() }

    // each song's length, for a song that ends where the player can't say how far it got (a crossfade)
    private val lengths = ConcurrentHashMap<String, Long>().apply { remember(first) }

    override val preloadItem: MediaMetadata? = null

    override val firstSongId: String? get() = firstItems.firstOrNull()?.mediaId

    override suspend fun getInitialStatus() = Queue.Status(title, firstItems, 0)

    override fun hasNextPage(): Boolean = !exhausted

    override suspend fun nextPage(): List<MediaItem> {
        // the player asks from the main thread; the module's calls block, so they go to IO
        val more = runCatching { withContext(Dispatchers.IO) { module.waveTracks(settings, played) } }.getOrDefault(emptyList())
            .filter { it.id !in played }
        if (more.isEmpty()) {
            exhausted = true
            return emptyList()
        }
        lengths.remember(more)
        played = (played + more.map { it.id }).takeLast(12)
        return more.map { BrowsedIds.metadataOf(module.info.id, it).toMediaItem() }
    }

    // ---- telling the service what was listened to -------------------------------------------------

    private class Told(val event: WaveEvent, val id: String, val playedSeconds: Double?)

    // one at a time and in order, so a song's end always reaches the service before the next one's start
    private val told = Channel<Told>(Channel.UNLIMITED)

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            for (t in told) runCatching { module.waveFeedback(t.event, t.id, t.playedSeconds) }
        }
    }

    // the service's own id of the wave song playing now, null when what plays isn't one of this wave's
    private var playing: String? = null

    /**
     * The player moved to [mediaId]. The song before it, if it was this wave's, ended at [endedAtMs] as the
     * player said for [endedMediaId] (both null when it couldn't say): [naturally] when it played to its end,
     * a skip otherwise.
     */
    fun onSongChange(mediaId: String?, endedMediaId: String?, endedAtMs: Long?, naturally: Boolean) {
        playing?.let { id ->
            val said = endedAtMs?.takeIf { endedMediaId != null && BrowsedIds.parse(endedMediaId)?.second == id }
            val playedMs = said ?: if (naturally) lengths[id] else null
            tell(if (naturally) WaveEvent.TrackFinished else WaveEvent.Skip, id, (playedMs ?: 0L).coerceAtLeast(0L) / 1000.0)
        }
        playing = mediaId?.let(BrowsedIds::parse)?.takeIf { it.first == module.info.id }?.second
        playing?.let { tell(WaveEvent.TrackStarted, it, null) }
    }

    /**
     * The wave stops being the queue. Something else picked instead: the song that was on counts as skipped
     * at [positionMs]; null when that song plays on (a station taking over after it), so nothing is said of it.
     */
    fun onLeave(positionMs: Long?) {
        if (positionMs != null) playing?.let { tell(WaveEvent.Skip, it, positionMs.coerceAtLeast(0L) / 1000.0) }
        playing = null
        told.close()
    }

    private fun tell(event: WaveEvent, id: String, playedSeconds: Double?) {
        told.trySend(Told(event, id, playedSeconds))
    }

    private fun MutableMap<String, Long>.remember(hits: List<SearchHit>) {
        hits.forEach { hit -> hit.durationMs?.takeIf { it > 0 }?.let { put(hit.id, it) } }
    }
}
