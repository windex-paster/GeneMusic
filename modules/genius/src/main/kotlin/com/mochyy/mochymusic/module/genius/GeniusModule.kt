package com.mochyy.mochymusic.module.genius

import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.DiagnosticStep
import com.mochyy.mochymusic.module.EntryKind
import com.mochyy.mochymusic.module.HttpRequest
import com.mochyy.mochymusic.module.ModuleFeature
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.ModuleInfo
import com.mochyy.mochymusic.module.ModuleUnavailable
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.module.SourceEntry
import com.mochyy.mochymusic.module.TrackQuery
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Genius, searched as a catalog: its songs and artists, with its own names, covers and pages.
 *
 * Genius has no audio of its own. What it does keep is the video each song is filed with, so a song is
 * offered here only when Genius links a YouTube video for it, and it plays from that video through
 * mochy's YouTube player. A song with no video on Genius is left out rather than shown unplayable.
 *
 * It talks to the same website api Genius's pages call, which answers without a key.
 */
class GeniusModule : BrowsableSourceModule {

    override val info = ModuleInfo(
        id = Id,
        name = "Genius",
        version = "1.0",
        description = "Search Genius's catalog of songs and artists. Genius has no audio of its own: " +
            "each song plays from the YouTube video Genius links to it, and songs without one are left out",
    )

    override val adds = setOf(ModuleFeature.AudioSource)

    override val searchLabel = "Genius"

    override val entryKinds = listOf(EntryKind.Artist)

    private lateinit var host: ModuleHost

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // the video Genius files with a song, by the song's id; "" is a song with none, remembered so it isn't asked again
    private val videos = ConcurrentHashMap<String, String>()

    private val pool = Executors.newFixedThreadPool(6) { task -> Thread(task, "genius-lookup").apply { isDaemon = true } }

    override fun attach(host: ModuleHost) {
        this.host = host
    }

    override suspend fun search(query: String, limit: Int): List<SearchHit> {
        val text = query.trim()
        if (text.isEmpty()) return emptyList()
        val perPage = limit.coerceIn(1, 20)
        // /api/search/multi caps per_page at 5 (higher values return HTTP 422) and returns both song and lyric matches
        val multi = get("$Api/search/multi?per_page=5&q=${enc(text)}")
        val seen = LinkedHashSet<String>()
        val combined = ArrayList<JsonObject>()
        fun addSongs(list: List<JsonObject>) {
            for (song in list) {
                val id = song.id() ?: continue
                if (song.artistName().startsWith("Genius ")) continue
                if (seen.add(id)) combined.add(song)
            }
        }
        addSongs(songResults(multi))
        if (combined.size < minOf(limit, MaxLookups)) {
            runCatching { get("$Api/search/song?per_page=$perPage&q=${enc(text)}") }
                .getOrNull()?.let { addSongs(results(it, "song")) }
        }
        if (combined.size < minOf(limit, MaxLookups)) {
            runCatching { get("$Api/search/lyric?per_page=$perPage&q=${enc(text)}") }
                .getOrNull()?.let { addSongs(results(it, "lyric")) }
        }
        return playable(combined).take(limit)
    }

    override suspend fun searchEntries(query: String, kind: EntryKind, limit: Int): List<SourceEntry> {
        if (kind != EntryKind.Artist) return emptyList()
        val text = query.trim()
        if (text.isEmpty()) return emptyList()
        val found = get("$Api/search/artist?per_page=${limit.coerceIn(1, 20)}&q=${enc(text)}")
        return results(found, "artist").mapNotNull { artist ->
            val id = artist.id() ?: return@mapNotNull null
            val name = artist.string("name") ?: return@mapNotNull null
            SourceEntry(EntryKind.Artist, id, name, artworkUrl = artist.string("image_url")?.takeIf { !it.contains("default_avatar") })
        }.take(limit)
    }

    override suspend fun entryTracks(kind: EntryKind, id: String): List<SearchHit> {
        if (kind != EntryKind.Artist) return emptyList()
        val found = get("$Api/artists/${enc(id)}/songs?per_page=20&sort=popularity")
        val songs = ((found["response"] as? JsonObject)?.get("songs") as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
        return playable(songs.filter { !it.artistName().startsWith("Genius ") })
    }

    // songs come from another service's video, never from Genius itself
    override suspend fun streamFor(id: String, picks: Map<String, String>): ResolveResult =
        ResolveResult.Unavailable("Genius has no audio of its own: its songs play from the YouTube video it links to them")

    override suspend fun resolve(track: TrackQuery, picks: Map<String, String>): ResolveResult =
        ResolveResult.NotFound("Genius has no audio of its own")

    override suspend fun diagnose(track: TrackQuery, picks: Map<String, String>, report: (DiagnosticStep) -> Unit): ResolveResult {
        report(DiagnosticStep("Search", null, "Asking Genius…"))
        val hits = try {
            search("${track.artists.firstOrNull().orEmpty()} ${track.title}".trim(), 5)
        } catch (e: ModuleUnavailable) {
            report(DiagnosticStep("Search", false, e.message ?: "Genius didn't answer"))
            return ResolveResult.Unavailable(e.message ?: "Genius didn't answer")
        }
        report(DiagnosticStep("Search", hits.isNotEmpty(), "${hits.size} songs with a video"))
        return ResolveResult.NotFound("Genius has no audio of its own")
    }

    // ---- reading the answers ------------------------------------------------------------------

    /** song results from a multi search: top song hits, direct song matches, and lyric matches */
    private fun songResults(found: JsonObject): List<JsonObject> {
        val sections = ((found["response"] as? JsonObject)?.get("sections") as? JsonArray).orEmpty()
            .mapNotNull { it as? JsonObject }
        val topHits = sections
            .filter { it.string("type") == "top_hit" }
            .flatMap { (it["hits"] as? JsonArray).orEmpty() }
            .mapNotNull { it as? JsonObject }
            .filter { it.string("index") == "song" || it.string("type") == "song" }
            .mapNotNull { it["result"] as? JsonObject }
        return (topHits + results(found, "song") + results(found, "lyric"))
            .filter { !it.artistName().startsWith("Genius ") }
    }

    private fun results(found: JsonObject, type: String): List<JsonObject> =
        ((found["response"] as? JsonObject)?.get("sections") as? JsonArray).orEmpty()
            .mapNotNull { it as? JsonObject }
            .filter { it.string("type") == type }
            .flatMap { (it["hits"] as? JsonArray).orEmpty() }
            .mapNotNull { (it as? JsonObject)?.get("result") as? JsonObject }

    /** the songs that have a video on Genius, each looked up at the same time, in the order they came */
    private fun playable(songs: List<JsonObject>): List<SearchHit> {
        val futures = songs.take(MaxLookups).map { song -> pool.submit<SearchHit?> { runCatching { hitOf(song) }.getOrNull() } }
        return futures.mapNotNull { runCatching { it.get(20, TimeUnit.SECONDS) }.getOrNull() }
    }

    private fun hitOf(song: JsonObject): SearchHit? {
        val id = song.id() ?: return null
        val video = videoOf(id) ?: return null
        val title = song.string("title") ?: return null
        return SearchHit(
            id = id,
            title = title,
            artist = song.artistName(),
            artworkUrl = song.string("song_art_image_thumbnail_url") ?: song.string("header_image_thumbnail_url"),
            pageUrl = song.string("url"),
            youtubeId = video,
        )
    }

    private fun videoOf(songId: String): String? {
        videos[songId]?.let { return it.ifEmpty { null } }
        val answer = get("$Api/songs/$songId?text_format=plain")
        val media = (((answer["response"] as? JsonObject)?.get("song") as? JsonObject)?.get("media") as? JsonArray).orEmpty()
            .mapNotNull { it as? JsonObject }
        val link = media.firstOrNull { it.string("provider") == "youtube" }?.string("url")
        val video = link?.let { YoutubeId.find(it)?.groupValues?.get(1) }
        videos[songId] = video.orEmpty()
        return video
    }

    private fun get(url: String): JsonObject {
        val response = try {
            host.http(HttpRequest(url, headers = mapOf("User-Agent" to UserAgent, "Accept" to "application/json")))
        } catch (e: Exception) {
            throw ModuleUnavailable("Genius didn't answer")
        }
        if (!response.ok) throw ModuleUnavailable("Genius answered ${response.code}")
        return try {
            json.parseToJsonElement(response.text) as JsonObject
        } catch (e: Exception) {
            throw ModuleUnavailable("Genius sent something unreadable")
        }
    }

    private fun enc(text: String) = URLEncoder.encode(text, "UTF-8")

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

    private fun JsonObject.id(): String? = (this["id"] as? JsonPrimitive)?.longOrNull?.toString()

    private fun JsonObject.artistName(): String =
        string("artist_names") ?: (this["primary_artist"] as? JsonObject)?.string("name").orEmpty()

    companion object {
        const val Id = "genius"
        private const val Api = "https://genius.com/api"
        private const val UserAgent = "Gene (Genius catalog module)"
        private const val MaxLookups = 12
        private val YoutubeId = Regex("""(?:v=|youtu\.be/|embed/)([A-Za-z0-9_-]{11})""")
    }
}
