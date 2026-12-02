package com.mochyy.mochymusic.module.deezer

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DeezerApiTest {

    @Test
    fun `downloads a big file in ranged pieces under the cap`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(25_000))
        val host = FakeHost(deezer::route)
        val api = DeezerApi(host, "ARL", pieceBytes = 6144)
        val bytes = api.downloadEncryptedStream("https://cdn.example.dzcdn.net/media/1/abc", expectedSize = null)
        assertArrayEquals(deezer.encrypted, bytes)
        assertEquals(listOf("bytes=0-6143", "bytes=6144-12287", "bytes=12288-18431", "bytes=18432-24575", "bytes=24576-30719"), deezer.cdnHits)
    }

    @Test
    fun `a cdn that ignores the range is taken whole`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(10_000), honorRange = false)
        val api = DeezerApi(FakeHost(deezer::route), "ARL", pieceBytes = 4096)
        assertArrayEquals(deezer.encrypted, api.downloadEncryptedStream("https://cdn.example.dzcdn.net/media/1/abc", null))
        assertEquals(1, deezer.cdnHits.size)
    }

    @Test
    fun `an expected size a little too big is corrected by content-range`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(8192))
        val api = DeezerApi(FakeHost(deezer::route), "ARL", pieceBytes = 4096)
        // Content-Range corrects the total after the first piece, so no 416 is even needed
        assertArrayEquals(deezer.encrypted, api.downloadEncryptedStream("https://cdn.example.dzcdn.net/media/1/abc", 9000))
    }

    @Test
    fun `a csrf refusal signs in again once`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(100), csrfOnce = true)
        val host = FakeHost(deezer::route)
        val api = DeezerApi(host, "ARL")
        val track = api.getTrackInfo(3135556)
        assertEquals("TT3135556", track.trackToken)
        assertEquals(2, host.requests.count { it.url.contains("deezer.getUserData") })
    }

    @Test
    fun `getUserData goes out with the null token the web player uses`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(100))
        val host = FakeHost(deezer::route)
        DeezerApi(host, "ARL").login()
        val first = host.requests.first()
        assertTrue(first.url, first.url.contains("api_token=null") && first.url.contains("method=deezer.getUserData"))
        assertEquals("POST", first.method)
        assertEquals("arl=ARL", first.headers["Cookie"])
    }

    @Test
    fun `a blank arl never reaches the network`() {
        val host = FakeHost { fail("no request expected"); throw IllegalStateException() }
        try {
            DeezerApi(host, " ").login()
            fail("expected DeezerAuthException")
        } catch (e: DeezerAuthException) {
            assertTrue(host.requests.isEmpty())
        }
    }

    @Test
    fun `gw errors come back as deezer's words`() {
        val host = FakeHost { FakeDeezer.ok("""{"error":{"DATA_ERROR":"song not found"},"results":[]}""") }
        val api = DeezerApi(host, "ARL")
        try {
            api.gw("song.getData", kotlinx.serialization.json.JsonObject(emptyMap()), token = "T")
            fail("expected DeezerApiException")
        } catch (e: DeezerApiException) {
            assertTrue(e.message!!, e.message!!.contains("song not found"))
        }
    }
    // HTTP 422 on device ("Deezer: media api: HTTP 422"): kotlinx.serialization leaves out properties that equal
    // their default, so MediaRequestItem.type ("FULL") and MediaFormat.cipher ("BF_CBC_STRIPE") never went out
    @Test
    fun `the get_url body carries type FULL and a cipher for every format`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(100))
        val api = DeezerApi(FakeHost(deezer::route), "ARL")
        api.getStreamUrl("TT3135556", listOf(DeezerApi.Quality.MP3_320, DeezerApi.Quality.MP3_128))
        val body = deezer.mediaBodies.single()
        assertTrue(body, body.contains("\"type\":\"FULL\""))
        assertEquals(body, 2, Regex("\"cipher\":\"BF_CBC_STRIPE\"").findAll(body).count())
        assertTrue(body, body.contains("\"license_token\":\"LIC\"") && body.contains("\"track_tokens\":[\"TT3135556\"]"))
    }

    @Test
    fun `a refused get_url says Deezer's reason and leaks no token`() {
        val host = FakeHost { request ->
            if (request.url.contains("media.deezer.com")) {
                kotlinx.serialization.json.Json.parseToJsonElement(request.body!!.decodeToString()) // the body is JSON
                com.mochyy.mochymusic.module.HttpResponse(
                    422,
                    """{"errors":[{"code":1000,"message":"bad license_token LIC for track TT3135556"}]}""".toByteArray(),
                )
            } else {
                FakeDeezer(FakeDeezer.fakeMp3(100)).route(request)
            }
        }
        val api = DeezerApi(host, "ARL")
        try {
            api.getStreamUrl("TT3135556", listOf(DeezerApi.Quality.MP3_128))
            fail("expected DeezerStreamException")
        } catch (e: DeezerStreamException) {
            val message = e.message!!
            assertTrue(message, message.startsWith("media api: HTTP 422"))
            assertTrue(message, message.contains("bad license_token") && message.contains("code 1000"))
            assertTrue(message, !message.contains("LIC ") && !message.contains("TT3135556") && !message.contains("ARL"))
        }
    }

    @Test
    fun `a non-json refusal is cut short and cleaned`() {
        val html = "<html><body>" + "x".repeat(500) + " LIC </body></html>"
        val host = FakeHost { request ->
            if (request.url.contains("media.deezer.com")) com.mochyy.mochymusic.module.HttpResponse(422, html.toByteArray())
            else FakeDeezer(FakeDeezer.fakeMp3(100)).route(request)
        }
        try {
            DeezerApi(host, "ARL").getStreamUrl("TT3135556", listOf(DeezerApi.Quality.MP3_128))
            fail("expected DeezerStreamException")
        } catch (e: DeezerStreamException) {
            assertTrue(e.message!!, e.message!!.length < 220 && !e.message!!.contains("LIC") && !e.message!!.contains("<"))
        }
    }

    @Test
    fun `an expired licence token signs in again once`() {
        val deezer = FakeDeezer(FakeDeezer.fakeMp3(100), licenseExpiredOnce = true)
        val host = FakeHost(deezer::route)
        val api = DeezerApi(host, "ARL")
        api.login()
        val (url, quality) = api.getStreamUrl("TT3135556", listOf(DeezerApi.Quality.MP3_320))
        assertEquals("https://cdn.example.dzcdn.net/media/1/abc", url)
        assertEquals(DeezerApi.Quality.MP3_320, quality)
        assertEquals(2, host.requests.count { it.url.contains("deezer.getUserData") })
        assertEquals(2, deezer.mediaBodies.size)
    }
}
