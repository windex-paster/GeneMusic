// WaveQueue.kt
//
// A service's own endless radio as a queue: the batch the page already fetched plays first, and each time
// the player runs low it asks the service for the next batch, told what was played last so it carries on from there.

package com.mochyy.mochymusic.playback.queues

import androidx.media3.common.MediaItem
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.modules.BrowsedIds

class WaveQueue(
    private val module: BrowsableSourceModule,
    private val settings: Map<String, String>,
    first: List<SearchHit>,
    private val title: String,
) : Queue {
    private var played: List<String> = first.map { it.id }
    private var exhausted = false
    private val firstItems = first.map { BrowsedIds.metadataOf(module.info.id, it).toMediaItem() }

    override val preloadItem: MediaMetadata? = null

    override val firstSongId: String? get() = firstItems.firstOrNull()?.mediaId

    override suspend fun getInitialStatus() = Queue.Status(title, firstItems, 0)

    override fun hasNextPage(): Boolean = !exhausted

    override suspend fun nextPage(): List<MediaItem> {
        val more = runCatching { module.waveTracks(settings, played) }.getOrDefault(emptyList())
            .filter { it.id !in played }
        if (more.isEmpty()) {
            exhausted = true
            return emptyList()
        }
        played = (played + more.map { it.id }).takeLast(12)
        return more.map { BrowsedIds.metadataOf(module.info.id, it).toMediaItem() }
    }
}
