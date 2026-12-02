package com.mochyy.mochymusic.module.deezer

import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.EntryKind
import com.mochyy.mochymusic.module.HttpResponse
import com.mochyy.mochymusic.module.ModuleUnavailable
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.deezer.FakeDeezer.Companion.ok
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.net.URI

/** The search page's side of the module: Deezer's own songs, artists, albums and playlists, played by id. */
class DeezerBrowseTest {

    private fun module(deezer: FakeDeezer, arl: String? = "ARL123"): Pair<DeezerModule, FakeHost> {
        val host = FakeHost(deezer::route)
        val module = DeezerModule()
        module.attach(host)
        if (arl != null) module.onFields(mapOf(DeezerModule.FieldArl to arl))
        return module to host
    }

    private fun mp3() = FakeDeezer.fakeMp3(3 * 2048 * 5 + 100)

    @Test
    fun `is a browsable source with its own chip`() {
        val module: BrowsableSourceModule = DeezerModule()
        assertEquals("Deezer", module.searchLabel)
        assertEquals(listOf(EntryKind.Artist, EntryKind.Album, EntryKind.Playlist), module.entryKinds)
    }

    @Test
    fun `search lists deezer's songs without an arl`() = runBlocking {
        val (module, host) = module(FakeDeezer(mp3()), arl = null)
        val hits = module.search("daft punk harder", 10)
        assertEquals(1, hits.size)
        val hit = hits.single()
        assertEquals("3135556", hit.id)
        assertEquals("Harder, Better, Faster, Stronger", hit.title)
        assertEquals("Daft Punk", hit.artist)
        assertEquals(224_000L, hit.durationMs)
        assertEquals("https://e-cdns-images.dzcdn.net/x.jpg", hit.artworkUrl)
        assertEquals("https://www.deezer.com/track/3135556", hit.pageUrl)
        assertTrue(host.requests.single().url.startsWith("https://api.deezer.com/search?q=daft+punk+harder&limit=10"))
        assertTrue(host.requests.none { it.url.contains("gw-light") })
    }

    @Test
    fun `a blank query asks nothing`() = runBlocking {
        val (module, host) = module(FakeDeezer(mp3()))
        assertEquals(emptyList<Any>(), module.search("   ", 10))
        assertEquals(0, host.requests.size)
    }

    @Test
    fun `a searched song plays by its id, decrypted, with no matching`() = runBlocking {
        val plain = mp3()
        val deezer = FakeDeezer(plain)
        val (module, host) = module(deezer)
        module.search("daft punk", 10)
        host.requests.clear()
        val result = module.streamFor("3135556", emptyMap())
        assertTrue(result.toString(), result is ResolveResult.Found)
        val stream = (result as ResolveResult.Found).stream
        assertArrayEquals(plain, File(URI(stream.url)).readBytes())
        assertEquals("Harder, Better, Faster, Stronger", stream.matched.title)
        assertEquals("Daft Punk", stream.matched.artist)
        assertEquals("MP3 320", stream.qualityLabel)
        // played by id: neither the search nor the isrc lookup is asked again
        assertTrue(host.requests.none { it.url.startsWith("https://api.deezer.com/") })
    }

    @Test
    fun `a song never shown in search gets its name from the catalog`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["track/3135556"] = ok(
            """{"id":3135556,"title":"Harder, Better, Faster, Stronger","duration":224,"artist":{"id":27,"name":"Daft Punk"},"album":{"id":302127,"title":"Discovery"}}"""
        )
        val (module, _) = module(deezer)
        val stream = (module.streamFor("3135556", emptyMap()) as ResolveResult.Found).stream
        assertEquals("Harder, Better, Faster, Stronger", stream.matched.title)
        assertEquals(224_000L, stream.matched.durationMs)
    }

    @Test
    fun `playing by id without an arl says to sign in`() = runBlocking {
        val (module, _) = module(FakeDeezer(mp3()), arl = null)
        val result = module.streamFor("3135556", emptyMap())
        assertTrue(result is ResolveResult.Unavailable)
        assertTrue((result as ResolveResult.Unavailable).reason.contains("no ARL"))
    }

    @Test
    fun `a bad id is not found and asks nothing`() = runBlocking {
        val (module, host) = module(FakeDeezer(mp3()))
        assertTrue(module.streamFor("abc", emptyMap()) is ResolveResult.NotFound)
        assertEquals(0, host.requests.size)
    }

    @Test
    fun `an unreachable catalog is unavailable, not an empty search`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["search"] = HttpResponse(503, ByteArray(0))
        val (module, _) = module(deezer)
        try {
            module.search("x", 10)
            fail("expected ModuleUnavailable")
        } catch (e: ModuleUnavailable) {
            assertTrue(e.message!!, e.message!!.contains("HTTP 503"))
        }
    }

    @Test
    fun `deezer's refusal in the body is unavailable too`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["search"] = ok("""{"error":{"type":"Exception","message":"Quota limit exceeded","code":4}}""")
        val (module, _) = module(deezer)
        try {
            module.search("x", 10)
            fail("expected ModuleUnavailable")
        } catch (e: ModuleUnavailable) {
            assertTrue(e.message!!, e.message!!.contains("Quota limit exceeded"))
        }
    }

    @Test
    fun `artists, albums and playlists come from their own searches`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["search/artist"] = ok("""{"data":[{"id":4505880,"name":"Кино","picture_big":"https://cdn/a.jpg","nb_fan":150000}]}""")
        deezer.publicAnswers["search/album"] = ok(
            """{"data":[{"id":73014732,"title":"Zona","cover_big":"https://cdn/z.jpg","nb_tracks":6,"artist":{"id":51309872,"name":"Grupa Krovi"}}]}"""
        )
        deezer.publicAnswers["search/playlist"] = ok(
            """{"data":[{"id":16009265883,"title":"ROCK","picture_big":"https://cdn/p.jpg","nb_tracks":20,"user":{"id":1,"name":"Fabiane"}}]}"""
        )
        val (module, _) = module(deezer, arl = null)
        val artist = module.searchEntries("кино", EntryKind.Artist, 5).single()
        assertEquals(listOf("4505880", "Кино", "150000 fans", "https://cdn/a.jpg"), listOf(artist.id, artist.title, artist.subtitle, artist.artworkUrl))
        val album = module.searchEntries("zona", EntryKind.Album, 5).single()
        assertEquals(listOf("73014732", "Zona", "Grupa Krovi • 6 tracks"), listOf(album.id, album.title, album.subtitle))
        val playlist = module.searchEntries("rock", EntryKind.Playlist, 5).single()
        assertEquals(listOf("16009265883", "ROCK", "Fabiane • 20 tracks"), listOf(playlist.id, playlist.title, playlist.subtitle))
    }

    @Test
    fun `an album's songs get the cover from md5_image`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["album/73014732/tracks"] = ok(
            """{"data":[{"id":553817982,"title":"The Edge","duration":429,"link":"https://www.deezer.com/track/553817982",
               "md5_image":"c8f5c562cde3a694ac5d3367ccc5ba41","artist":{"id":51309872,"name":"Grupa Krovi"}}],"total":6}"""
        )
        val (module, host) = module(deezer, arl = null)
        val song = module.entryTracks(EntryKind.Album, "73014732").single()
        assertEquals("The Edge", song.title)
        assertEquals("https://cdn-images.dzcdn.net/images/cover/c8f5c562cde3a694ac5d3367ccc5ba41/500x500-000000-80-0-0.jpg", song.artworkUrl)
        assertTrue(host.requests.single().url.startsWith("https://api.deezer.com/album/73014732/tracks?limit="))
    }

    @Test
    fun `an artist's songs are its top, a playlist's its list`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["artist/27/top"] = ok(FakeDeezer.searchJson(1, "One More Time", "Daft Punk", 320))
        deezer.publicAnswers["playlist/9/tracks"] = ok(FakeDeezer.searchJson(2, "Around the World", "Daft Punk", 429))
        val (module, _) = module(deezer, arl = null)
        assertEquals("One More Time", module.entryTracks(EntryKind.Artist, "27").single().title)
        assertEquals("Around the World", module.entryTracks(EntryKind.Playlist, "9").single().title)
    }

    @Test
    fun `related songs are the artist's radio without the song itself`() = runBlocking {
        val deezer = FakeDeezer(mp3())
        deezer.publicAnswers["track/3135556"] = ok(
            """{"id":3135556,"title":"Harder, Better, Faster, Stronger","duration":224,"artist":{"id":27,"name":"Daft Punk"}}"""
        )
        deezer.publicAnswers["artist/27/radio"] = ok(
            """{"data":[{"id":3135556,"title":"Harder, Better, Faster, Stronger","duration":224,"artist":{"id":27,"name":"Daft Punk"}},
               {"id":3135553,"title":"One More Time","duration":320,"artist":{"id":27,"name":"Daft Punk"}}]}"""
        )
        val (module, _) = module(deezer, arl = null)
        assertEquals(listOf("3135553"), module.related("3135556", 10).map { it.id })
    }

    @Test
    fun `related is empty when deezer doesn't know the song`() = runBlocking {
        val (module, _) = module(FakeDeezer(mp3()), arl = null)
        assertEquals(emptyList<Any>(), module.related("42", 10))
    }
}
