package com.mochyy.mochymusic.module.deezer

import com.mochyy.mochymusic.module.AccountState
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.DiagnosticStep
import com.mochyy.mochymusic.module.EntryKind
import com.mochyy.mochymusic.module.MatchedTrack
import com.mochyy.mochymusic.module.FieldKind
import com.mochyy.mochymusic.module.ModuleChoice
import com.mochyy.mochymusic.module.ModuleField
import com.mochyy.mochymusic.module.ModuleFields
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.ModuleInfo
import com.mochyy.mochymusic.module.ModuleUnavailable
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.module.SourceEntry
import com.mochyy.mochymusic.module.StreamOption
import com.mochyy.mochymusic.module.TrackQuery
import com.mochyy.mochymusic.module.deezer.models.SearchTrack
import java.util.concurrent.ConcurrentHashMap

/**
 * Deezer as a built-in source, next to SoundCloud, Yandex Music and VK Music ([BrowsableSourceModule],
 * `:modules:api`, MODULE_API_VERSION 3).
 *
 * - Search page: Deezer's own songs, artists, albums and playlists from the public catalog
 *   ([DeezerCatalog], no account needed), played by Deezer's id ([streamFor]).
 * - Other songs: [resolve] finds the recording by ISRC or search + TrackMatcher, like any source.
 * - Sign-in: the `arl` cookie of a signed-in deezer.com, typed into the module's field ([ModuleFields]).
 *   It is kept in the module's private storage ([ModuleHost.storage], sealed by Mochy).
 * - Quality: a chip ([choices]) – FLAC, MP3 320 or MP3 128 – as a ceiling; the plan and the
 *   track decide what actually plays, and the player's label says which.
 * - Playback: [DeezerStreamProvider] gets the licence's file, decrypts the Blowfish-CBC stripes and
 *   hands Mochy a `file://` URI in [ModuleHost.folder]. ModuleUrlGuard lets such a stream through
 *   only when it is a file inside this module's own folder (ModuleUrlGuard.ownModuleFile).
 */
class DeezerModule : BrowsableSourceModule, ModuleFields {

    override val info = ModuleInfo(
        id = Id,
        name = "Deezer",
        version = "1.1.0",
        description = "Search and play Deezer with your own account (ARL in settings): MP3 128/320, FLAC on a HiFi plan",
    )

    override val searchLabel = "Deezer"

    private lateinit var host: ModuleHost
    private var api: DeezerApi? = null
    private var cache: DeezerCache? = null
    private var catalog: DeezerCatalog? = null

    // what the search page was shown, so playing one of them needs no second lookup for its name
    private val hits = ConcurrentHashMap<String, SearchHit>()

    private val provider = DeezerStreamProvider(
        apiFor = ::currentApi,
        cache = ::currentCache,
        onAuthRefused = { reason -> host.storage.set(KeyExpired, reason) },
    )

    override fun attach(host: ModuleHost) {
        this.host = host
        api = null
        cache = null
        catalog = DeezerCatalog(host)
    }

    // ── Settings ─────────────────────────────────────────────────

    override val fields = listOf(
        ModuleField(
            id = FieldArl,
            label = "Deezer ARL cookie",
            kind = FieldKind.Text,
            hint = "The arl cookie of a signed-in deezer.com",
            description = "deezer.com in a desktop browser → developer tools → Application → Cookies → " +
                "www.deezer.com → copy the value of arl here. It stays on this phone.",
        ),
    )

    /**
     * Mochy hands every field value over once at load and again on each change. Only a value that
     * differs from the last one seen counts, so signing out isn't undone by the unchanged field at
     * the next start.
     */
    override fun onFields(values: Map<String, String>) {
        val typed = values[FieldArl]?.trim() ?: return
        if (typed == host.storage.get(KeyLastField)) return
        host.storage.set(KeyLastField, typed)
        setArl(cleanArl(typed).ifEmpty { null })
    }

    override val choices = listOf(
        ModuleChoice(
            id = ChoiceQuality,
            label = "Stream",
            options = listOf(
                StreamOption(OptionFlac, "FLAC", "Lossless on a HiFi plan; MP3 where the plan or track has no FLAC"),
                StreamOption(Option320, "MP3 320", "Premium; 128 where the plan or track has no 320"),
                StreamOption(Option128, "MP3 128", "Least data"),
            ),
        ),
    )

    // ── Account ──────────────────────────────────────────────────

    override fun accountState(): AccountState {
        if (arl().isNullOrBlank()) return AccountState.SignedOut
        host.storage.get(KeyExpired)?.let { return AccountState.Expired(it) }
        return AccountState.SignedIn(label(host.storage.get(KeyWho), host.storage.get(KeyPlan)))
    }

    /** asks Deezer whose ARL it is and on what plan; a guest answer is an expired sign-in */
    override suspend fun verifyAccount(): AccountState {
        val api = currentApi() ?: return AccountState.SignedOut
        api.reset()
        return try {
            val session = api.login()
            host.storage.set(KeyWho, session.userName.ifBlank { null })
            host.storage.set(KeyPlan, session.plan)
            host.storage.set(KeyExpired, null)
            AccountState.SignedIn(label(session.userName, session.plan))
        } catch (e: DeezerAuthException) {
            val reason = e.message ?: "Deezer refused the ARL"
            host.storage.set(KeyExpired, reason)
            AccountState.Expired(reason)
        } catch (e: Exception) {
            // offline or Deezer down: not the ARL's fault, so the saved state stands
            AccountState.Expired("Deezer couldn't be reached: ${e.message ?: e.javaClass.simpleName}")
        }
    }

    override fun signOut() {
        setArl(null)
        currentCache().clear()
        hits.clear()
    }

    // ── Playback ─────────────────────────────────────────────────

    override suspend fun resolve(track: TrackQuery, picks: Map<String, String>): ResolveResult =
        diagnose(track, picks) {}

    override suspend fun diagnose(
        track: TrackQuery,
        picks: Map<String, String>,
        report: (DiagnosticStep) -> Unit,
    ): ResolveResult {
        return remember(provider.resolve(track, qualityOf(picks), report))
    }

    // ── Search page ──────────────────────────────────────────────

    override suspend fun search(query: String, limit: Int): List<SearchHit> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return ask("the search") { it.search(q, limit) }.map(::hitOf)
    }

    override suspend fun streamFor(id: String, picks: Map<String, String>): ResolveResult {
        val trackId = id.toLongOrNull()?.takeIf { it > 0 } ?: return ResolveResult.NotFound("Not a Deezer song id: $id")
        val result = provider.streamFor(trackId, qualityOf(picks), matched = { matchedFor(id) })
        return remember(result)
    }

    /** the song's artist radio, without the song itself */
    override suspend fun related(id: String, limit: Int): List<SearchHit> {
        val trackId = id.toLongOrNull() ?: return emptyList()
        val artistId = runCatching { currentCatalog().track(trackId)?.artist?.id }.getOrNull()?.takeIf { it > 0 } ?: return emptyList()
        return runCatching { currentCatalog().artistRadio(artistId, limit + 1) }.getOrDefault(emptyList())
            .filter { it.id != trackId }.take(limit).map(::hitOf)
    }

    override val entryKinds = listOf(EntryKind.Artist, EntryKind.Album, EntryKind.Playlist)

    override suspend fun searchEntries(query: String, kind: EntryKind, limit: Int): List<SourceEntry> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return when (kind) {
            EntryKind.Artist -> ask("the artist search") { it.searchArtists(q, limit) }.map {
                SourceEntry(kind, it.id.toString(), it.name, if (it.fans > 0) "${it.fans} fans" else "", it.pictureBig.ifBlank { null })
            }
            EntryKind.Album -> ask("the album search") { it.searchAlbums(q, limit) }.map {
                val by = listOfNotNull(it.artist.name.ifBlank { null }, if (it.tracks > 0) "${it.tracks} tracks" else null)
                SourceEntry(kind, it.id.toString(), it.title, by.joinToString(" • "), it.coverBig.ifBlank { null })
            }
            EntryKind.Playlist -> ask("the playlist search") { it.searchPlaylists(q, limit) }.map {
                val by = listOfNotNull(it.user.name.ifBlank { null }, if (it.tracks > 0) "${it.tracks} tracks" else null)
                SourceEntry(kind, it.id.toString(), it.title, by.joinToString(" • "), it.pictureBig.ifBlank { null })
            }
        }
    }

    override suspend fun entryTracks(kind: EntryKind, id: String): List<SearchHit> {
        val entryId = id.toLongOrNull() ?: return emptyList()
        val tracks = when (kind) {
            EntryKind.Artist -> ask("the artist's songs") { it.artistTop(entryId) }
            EntryKind.Album -> ask("the album's songs") { it.albumTracks(entryId) }
            EntryKind.Playlist -> ask("the playlist's songs") { it.playlistTracks(entryId) }
        }
        return tracks.map(::hitOf)
    }

    // ── Internals ────────────────────────────────────────────────

    private fun arl(): String? = host.storage.get(KeyArl)

    /**
     * The value as copied from the browser's cookie list or a Cookie header: `arl=…`, quoted, with a
     * trailing `;`, becomes the bare cookie value, or Deezer reads it as a guest's.
     */
    internal fun cleanArl(typed: String): String =
        typed.trim().removePrefix("arl=").trim().trim('"', '\'', ';').trim()

    private fun setArl(value: String?) {
        host.storage.set(KeyArl, value)
        listOf(KeyWho, KeyPlan, KeyExpired).forEach { host.storage.set(it, null) }
        api = null
    }

    private fun currentApi(): DeezerApi? {
        val arl = arl()?.takeIf { it.isNotBlank() } ?: return null
        return api ?: DeezerApi(host, arl).also { api = it }
    }

    private fun currentCache(): DeezerCache = cache ?: DeezerCache(host.folder).also { cache = it }

    private fun currentCatalog(): DeezerCatalog = catalog ?: DeezerCatalog(host).also { catalog = it }

    /** a catalog call; a failure is the search page's "couldn't ask Deezer", not an empty result */
    private fun <T> ask(what: String, call: (DeezerCatalog) -> T): T = try {
        call(currentCatalog())
    } catch (e: Exception) {
        throw ModuleUnavailable("Deezer didn't answer for $what (${e.message ?: e.javaClass.simpleName})")
    }

    private fun hitOf(track: SearchTrack): SearchHit = SearchHit(
        id = track.id.toString(),
        title = track.title,
        artist = track.artist.name,
        durationMs = track.duration.takeIf { it > 0 }?.times(1000L),
        artworkUrl = track.album.coverBig.ifBlank { null } ?: DeezerCatalog.coverUrl(track.md5Image),
        pageUrl = track.link.ifBlank { "https://www.deezer.com/track/${track.id}" },
    ).also {
        if (hits.size > MaxRememberedHits) hits.clear()
        hits[it.id] = it
    }

    /** what the player shows for a song played by id: the search page's line, else the catalog's */
    private fun matchedFor(id: String): MatchedTrack {
        val hit = hits[id] ?: id.toLongOrNull()?.let { runCatching { currentCatalog().track(it) }.getOrNull() }?.let(::hitOf)
        return MatchedTrack(id = id, title = hit?.title.orEmpty(), artist = hit?.artist.orEmpty(), album = null, durationMs = hit?.durationMs, confidence = 1f)
    }

    /** a working session refreshes the page's line (an ARL Deezer refused is marked by onAuthRefused) */
    private fun remember(result: ResolveResult): ResolveResult {
        if (result is ResolveResult.Found) {
            currentApi()?.current?.let {
                host.storage.set(KeyWho, it.userName.ifBlank { null })
                host.storage.set(KeyPlan, it.plan)
            }
            host.storage.set(KeyExpired, null)
        }
        return result
    }

    private fun label(who: String?, plan: String?): String =
        listOfNotNull(who?.takeIf { it.isNotBlank() }, plan?.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { "Deezer account" }

    companion object {
        const val Id = "deezer"
        const val FieldArl = "arl"
        const val ChoiceQuality = "quality"
        const val OptionFlac = "flac"
        const val Option320 = "320"
        const val Option128 = "128"

        private const val MaxRememberedHits = 2000

        private const val KeyArl = "arl"
        private const val KeyLastField = "arl_field_seen"
        private const val KeyWho = "who"
        private const val KeyPlan = "plan"
        private const val KeyExpired = "expired"

        internal fun qualityOf(picks: Map<String, String>): DeezerApi.Quality = when (picks[ChoiceQuality]) {
            Option320 -> DeezerApi.Quality.MP3_320
            Option128 -> DeezerApi.Quality.MP3_128
            else -> DeezerApi.Quality.FLAC
        }
    }
}
