package com.mochyy.mochymusic.module.deezer

import com.mochyy.mochymusic.module.HttpRequest
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.deezer.models.PublicAlbum
import com.mochyy.mochymusic.module.deezer.models.PublicArtist
import com.mochyy.mochymusic.module.deezer.models.PublicPage
import com.mochyy.mochymusic.module.deezer.models.PublicPlaylist
import com.mochyy.mochymusic.module.deezer.models.SearchTrack
import kotlinx.serialization.KSerializer
import java.net.URLEncoder

/**
 * Deezer's public catalog (api.deezer.com): search, artists, albums, playlists. It needs no account,
 * so the search page lists Deezer's songs even before an ARL is set; only playing one needs the ARL.
 * Every request goes through [ModuleHost.http] like the rest of the module.
 */
class DeezerCatalog(private val host: ModuleHost) {

    /** songs matching [query] */
    fun search(query: String, limit: Int = 25): List<SearchTrack> =
        page("search", "search?q=${enc(query)}&limit=$limit", SearchTrack.serializer())

    /** the one track with this ISRC, null when the public API has none */
    fun trackByIsrc(isrc: String): SearchTrack? = single("track/isrc:${enc(isrc.trim())}")

    /** one track by its id, null when Deezer has none */
    fun track(id: Long): SearchTrack? = single("track/$id")

    fun searchArtists(query: String, limit: Int = 20): List<PublicArtist> =
        page("artist search", "search/artist?q=${enc(query)}&limit=$limit", PublicArtist.serializer())

    fun searchAlbums(query: String, limit: Int = 20): List<PublicAlbum> =
        page("album search", "search/album?q=${enc(query)}&limit=$limit", PublicAlbum.serializer())

    fun searchPlaylists(query: String, limit: Int = 20): List<PublicPlaylist> =
        page("playlist search", "search/playlist?q=${enc(query)}&limit=$limit", PublicPlaylist.serializer())

    /** an artist's most played songs */
    fun artistTop(id: Long, limit: Int = 50): List<SearchTrack> =
        page("artist's songs", "artist/$id/top?limit=$limit", SearchTrack.serializer())

    /** songs Deezer plays after an artist's: the artist's radio */
    fun artistRadio(id: Long, limit: Int = 30): List<SearchTrack> =
        page("artist radio", "artist/$id/radio?limit=$limit", SearchTrack.serializer())

    /** an album's songs, in order (Deezer leaves the album out of each song; its cover is in md5_image) */
    fun albumTracks(id: Long): List<SearchTrack> =
        page("album's songs", "album/$id/tracks?limit=$ENTRY_LIMIT", SearchTrack.serializer())

    fun playlistTracks(id: Long): List<SearchTrack> =
        page("playlist's songs", "playlist/$id/tracks?limit=$ENTRY_LIMIT", SearchTrack.serializer())

    // ── Helpers ──────────────────────────────────────────────────

    private fun get(what: String, path: String): String {
        val response = host.http(HttpRequest("$PUBLIC_API/$path", headers = mapOf("User-Agent" to USER_AGENT)))
        if (!response.ok) throw DeezerApiException("$what: HTTP ${response.code}")
        return response.text
    }

    /** a list answer; Deezer reports a refusal (quota, bad id) as {"error":{...}} with HTTP 200 */
    private fun <T> page(what: String, path: String, item: KSerializer<T>): List<T> {
        val text = get(what, path)
        val page = runCatching { DeezerApi.json.decodeFromString(PublicPage.serializer(item), text) }.getOrElse {
            throw DeezerApiException("$what: unreadable answer")
        }
        page.error?.let { throw DeezerApiException("$what: ${it.message.ifBlank { it.type }}") }
        return page.data
    }

    private fun single(path: String): SearchTrack? {
        val response = host.http(HttpRequest("$PUBLIC_API/$path", headers = mapOf("User-Agent" to USER_AGENT)))
        if (!response.ok) return null
        val track = runCatching { DeezerApi.json.decodeFromString(SearchTrack.serializer(), response.text) }.getOrNull() ?: return null
        return track.takeIf { it.error == null && it.id != 0L }
    }

    private fun enc(value: String): String = URLEncoder.encode(value, "UTF-8")

    companion object {
        internal const val PUBLIC_API = "https://api.deezer.com"
        internal const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

        /** enough for any album and most playlists in one answer */
        private const val ENTRY_LIMIT = 300

        /** Deezer's covers by the md5 every song carries: the same address its own cover fields use */
        fun coverUrl(md5: String, size: Int = 500): String? =
            md5.takeIf { it.isNotBlank() }?.let { "https://cdn-images.dzcdn.net/images/cover/$it/${size}x$size-000000-80-0-0.jpg" }
    }
}
