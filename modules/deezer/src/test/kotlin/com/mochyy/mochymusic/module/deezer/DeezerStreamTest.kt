package com.mochyy.mochymusic.module.deezer

import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.TrackQuery
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.URI

/** the download → decrypt → cache path, with pieces small enough to see it work across many of them */
class DeezerStreamTest {

    private val song = TrackQuery("Harder, Better, Faster, Stronger", listOf("Daft Punk"), durationMs = 224_000)

    private fun provider(host: FakeHost, pieceBytes: Int): Pair<DeezerStreamProvider, DeezerCache> {
        val api = DeezerApi(host, "ARL", pieceBytes = pieceBytes)
        val cache = DeezerCache(host.folder)
        return DeezerStreamProvider(apiFor = { api }, cache = { cache }) to cache
    }

    private fun fileOf(url: String) = File(URI(url))

    @Test
    fun `a file in many pieces, cut mid-chunk, is decrypted whole`() = runBlocking {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(2048 * 20 + 333))
        val host = FakeHost(deezer::route)
        // 5000 isn't a multiple of 2048: chunks are cut between pieces
        val (provider, _) = provider(host, pieceBytes = 5000)
        val found = provider.resolve(song, DeezerApi.Quality.MP3_320) {} as ResolveResult.Found
        assertTrue(deezer.cdnHits.size > 5)
        assertArrayEquals(deezer.plain, fileOf(found.stream.url).readBytes())
    }

    @Test
    fun `the pieces are written as they come, and the streaming download counts every byte`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(30_000))
        val api = DeezerApi(FakeHost(deezer::route), "ARL", pieceBytes = 6144)
        val pieces = ArrayList<Int>()
        val total = api.downloadEncryptedStream("https://cdn.example.dzcdn.net/media/1/abc", null) { pieces += it.size }
        assertEquals(30_000L, total)
        assertEquals(listOf(6144, 6144, 6144, 6144, 5424), pieces)
    }

    @Test
    fun `a kept mp3 128 isn't played as the mp3 320 the chip asks for`() = runBlocking {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(9000), format = "MP3_128")
        val host = FakeHost(deezer::route)
        val (provider, cache) = provider(host, DeezerApi.PIECE_BYTES)
        val low = provider.resolve(song, DeezerApi.Quality.MP3_128) {} as ResolveResult.Found
        assertEquals("MP3 128", low.stream.qualityLabel)

        // the 320 chip: the 128 file on disk must not come back labelled MP3 320
        deezer.format = "MP3_320"
        val high = provider.resolve(song, DeezerApi.Quality.MP3_320) {} as ResolveResult.Found
        assertEquals("MP3 320", high.stream.qualityLabel)
        assertEquals(2, deezer.mediaBodies.size)
        assertTrue(low.stream.url != high.stream.url)
        assertEquals(setOf("3135556_mp3_128.mp3", "3135556_mp3_320.mp3"), cache.dir.list()!!.toSet())
    }

    @Test
    fun `when Deezer only has the 128, the kept 128 plays without a second download`() = runBlocking {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(9000), format = "MP3_128")
        val host = FakeHost(deezer::route)
        val (provider, cache) = provider(host, DeezerApi.PIECE_BYTES)
        provider.resolve(song, DeezerApi.Quality.MP3_128) {} as ResolveResult.Found
        val downloads = deezer.cdnHits.size

        // the 320 chip asks again, Deezer answers 128 for this track: the file on disk is that 128
        val again = provider.resolve(song, DeezerApi.Quality.MP3_320) {} as ResolveResult.Found
        assertEquals("MP3 128", again.stream.qualityLabel)
        assertEquals(downloads, deezer.cdnHits.size)
        assertEquals(setOf("3135556_mp3_128.mp3"), cache.dir.list()!!.toSet())
    }

    @Test
    fun `a file that doesn't decrypt to its format leaves nothing in the cache`() = runBlocking {
        // not an mp3 at all, so after decrypting it doesn't look like one
        val deezer = FakeDeezer(ByteArray(2048 * 12) { 0x11 })
        val host = FakeHost(deezer::route)
        val (provider, cache) = provider(host, pieceBytes = 6144)
        val result = provider.resolve(song, DeezerApi.Quality.MP3_320) {}
        assertTrue(result is ResolveResult.Unavailable)
        assertTrue((result as ResolveResult.Unavailable).reason, result.reason.contains("isn't MP3"))
        // the first piece already showed it: the rest wasn't downloaded
        assertEquals(1, deezer.cdnHits.size)
        assertTrue(cache.dir.list().orEmpty().isEmpty())
    }
    @Test
    fun `trimming never deletes another song's download still being written`() {
        val cache = DeezerCache(kotlin.io.path.createTempDirectory("cache").toFile(), maxBytes = 10_000)
        cache.dir.mkdirs()
        val writing = File(cache.dir, "1_mp3_320.mp3.123.part").apply { writeBytes(ByteArray(8_000)) }
        val stale = File(cache.dir, "2_mp3_320.mp3.456.part").apply {
            writeBytes(ByteArray(8_000))
            setLastModified(System.currentTimeMillis() - 2 * 60 * 60 * 1000)
        }
        cache.writeTrack(3, ByteArray(6_000), DeezerApi.Quality.MP3_320)
        assertTrue(writing.exists())
        assertTrue(!stale.exists())
    }
}
