package com.mochyy.mochymusic.module.yandex

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.security.MessageDigest

class YandexMusicModuleTest {

    @Test
    fun builds_the_direct_link_the_documented_way() {
        val xml = "<download-info><host>s1.storage.yandex.net</host><path>/rmusic/abc/1.mp3</path><ts>0005</ts><region>-1</region><s>deadbeef</s></download-info>"
        val md5 = MessageDigest.getInstance("MD5").digest(("XGRlBW9FXlekgbPrRHuSiA" + "rmusic/abc/1.mp3" + "deadbeef").toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals("https://s1.storage.yandex.net/get-mp3/$md5/0005/rmusic/abc/1.mp3", YandexMusicModule.directLink(xml))
        assertNull(YandexMusicModule.directLink("<download-info><host>h</host></download-info>"))
    }

    @Test
    fun picks_mp3_before_aac_and_the_highest_bitrate_and_skips_the_rest() {
        val listing = """{"result":[
            {"codec":"aac","bitrateInChannel":192,"downloadInfoUrl":"u/aac192"},
            {"codec":"mp3","bitrateInChannel":128,"downloadInfoUrl":"u/mp3128"},
            {"codec":"mp3","bitrateInChannel":320,"downloadInfoUrl":"u/mp3320"},
            {"codec":"flac","bitrateInChannel":900,"downloadInfoUrl":"u/flac"}]}"""
        val picked = YandexMusicModule().pickFile(listing)
        assertNotNull(picked)
        assertEquals("u/mp3320", picked!!.infoUrl)
        assertNull(YandexMusicModule().pickFile("""{"result":[{"codec":"flac","bitrateInChannel":900,"downloadInfoUrl":"x"}]}"""))
    }

    @Test
    fun search_reads_artists_album_and_cover() {
        val body = """{"result":{"tracks":{"results":[
            {"id":"111","title":"Song","durationMs":200000,"available":true,"artists":[{"name":"A"},{"name":"B"}],
             "albums":[{"id":222}],"coverUri":"avatars.yandex.net/get-music-content/1/x/%%"},
            {"id":"333","title":"Gone","available":false}]}}}"""
        val hits = YandexMusicModule().parseSearch(body)
        assertEquals(1, hits.size)
        assertEquals("111:222", hits[0].id)
        assertEquals("A, B", hits[0].artist)
        assertEquals("https://avatars.yandex.net/get-music-content/1/x/400x400", hits[0].artworkUrl)
    }

    @Test
    fun a_pasted_address_or_quoted_token_is_reduced_to_the_token() {
        val token = "y0__wgBEMebjJMHGN74BiCEsLTmGTC6m9uyAbCdEf"
        assertEquals(token, YandexMusicModule.cleanToken(token))
        assertEquals(token, YandexMusicModule.cleanToken("  OAuth $token\n"))
        assertEquals(token, YandexMusicModule.cleanToken("\"$token\""))
        assertEquals(token, YandexMusicModule.cleanToken("https://music.yandex.ru/#access_token=$token&token_type=bearer&expires_in=31535645"))
        assertNull(YandexMusicModule.cleanToken("short"))
        assertNull(YandexMusicModule.cleanToken(null))
    }

    @Test
    fun the_reason_is_read_from_what_yandex_sent() {
        assertEquals("session-expired", YandexMusicModule.reasonIn("""{"error":{"name":"session-expired","message":"session-expired"}}"""))
        assertNull(YandexMusicModule.reasonIn("<html></html>"))
    }

    @Test
    fun the_newer_answer_gives_a_plain_file_and_never_an_encrypted_one() {
        val ok = """{"result":{"downloadInfo":{"url":"https://x/y.m4a","codec":"aac-mp4","bitrate":192,"transport":"raw"}}}"""
        val file = YandexMusicModule().parseFileInfo(ok)
        assertEquals("https://x/y.m4a", file.url)
        assertEquals("aac-mp4", file.codec)
        val enc = """{"result":{"downloadInfo":{"url":"https://x/y","codec":"flac-mp4","transport":"encraw","key":"00"}}}"""
        assertNull(runCatching { YandexMusicModule().parseFileInfo(enc) }.getOrNull())
    }

    @Test
    fun the_file_info_sign_is_a_base64_hmac_without_its_padding() {
        val sign = YandexMusicModule.fileInfoSign(1700000000L, "123", "hq", listOf("aac", "mp3"), "raw")
        assertEquals(43, sign.length)
        assertEquals(sign, YandexMusicModule.fileInfoSign(1700000000L, "123", "hq", listOf("aac", "mp3"), "raw"))
    }

    @Test
    fun liked_ids_keep_their_album_and_order() {
        val body = """{"result":{"library":{"tracks":[{"id":"5","albumId":"50"},{"id":7,"albumId":70},{"id":"9"}]}}}"""
        assertEquals(listOf("5:50", "7:70", "9"), YandexMusicModule().parseLikedIds(body))
        assertEquals(emptyList<String>(), YandexMusicModule().parseLikedIds("nonsense"))
    }

    @Test
    fun data_saver_takes_the_smallest_file() {
        val listing = """{"result":[
            {"codec":"mp3","bitrateInChannel":128,"downloadInfoUrl":"u/128"},
            {"codec":"mp3","bitrateInChannel":320,"downloadInfoUrl":"u/320"}]}"""
        assertEquals("u/128", YandexMusicModule().pickFile(listing, saver = true)!!.infoUrl)
        assertEquals("u/320", YandexMusicModule().pickFile(listing)!!.infoUrl)
    }

    @Test
    fun wave_seeds_carry_only_the_settings_that_change_something() {
        assertEquals(listOf("user:onyourwave"), YandexMusicModule.waveSeeds(mapOf("diversity" to "default", "moodEnergy" to "all", "language" to "any")))
        assertEquals(listOf("user:onyourwave"), YandexMusicModule.waveSeeds(mapOf("genre" to "")))
        assertEquals(
            listOf("user:onyourwave", "settingMoodEnergy:fun", "genre:rock", "genre:rusrap"),
            YandexMusicModule.waveSeeds(mapOf("moodEnergy" to "fun", "genre" to "rock, rusrap,unknown,rock")),
        )
        assertEquals(
            listOf("user:onyourwave", "settingDiversity:discover", "settingMoodEnergy:calm", "settingLanguage:not-russian"),
            YandexMusicModule.waveSeeds(mapOf("diversity" to "discover", "moodEnergy" to "calm", "language" to "not-russian")),
        )
    }

    @Test
    fun wave_requests_are_the_session_api_shapes() {
        assertEquals(
            """{"seeds":["user:onyourwave","settingMoodEnergy:fun"],"queue":["1:2"],"includeTracksInResponse":true,"includeWaveModel":true,"interactive":true}""",
            YandexMusicModule.waveSessionBody(listOf("user:onyourwave", "settingMoodEnergy:fun"), listOf("1:2")),
        )
        assertEquals("""{"queue":["1:2","3:4"]}""", YandexMusicModule.waveTracksBody(listOf("1:2", "3:4")))
        assertEquals(
            """{"event":{"type":"radioStarted","timestamp":"1970-01-01T00:00:00.000Z"},"batchId":"b1"}""",
            YandexMusicModule.waveFeedbackBody("radioStarted", "b1", now = java.util.Date(0)),
        )
        assertEquals(
            """{"event":{"type":"radioStarted","timestamp":"1970-01-01T00:00:00.000Z"}}""",
            YandexMusicModule.waveFeedbackBody("radioStarted", null, now = java.util.Date(0)),
        )
    }

    @Test
    fun wave_reads_the_session_its_batch_and_songs() {
        val body = """{"invocationInfo":{},"result":{"radioSessionId":"s-1","batchId":"b-1","pumpkin":false,"sequence":[
            {"type":"track","liked":false,"track":{"id":"10","title":"One","available":true,"artists":[{"name":"A"}],"albums":[{"id":20}]}},
            {"type":"track","track":{"id":"11","title":"Gone","available":false}},
            {"type":"track","track":{"id":12,"title":"Two","albums":[{"id":"21"}]}}]}}"""
        val batch = YandexMusicModule().parseWave(body)
        assertEquals("s-1", batch.sessionId)
        assertEquals("b-1", batch.batchId)
        assertEquals(listOf("10:20", "12:21"), batch.hits.map { it.id })
        assertEquals(false, batch.unknownSession)
        assertEquals(true, YandexMusicModule().parseWave("""{"result":{"unknownSession":true,"sequence":[]}}""").unknownSession)
        assertEquals(0, YandexMusicModule().parseWave("not json").hits.size)
    }

    @Test
    fun track_feedback_carries_the_track_and_how_long_it_played() {
        assertEquals(
            """{"event":{"type":"trackStarted","timestamp":"1970-01-01T00:00:00.000Z","trackId":"10:20"},"batchId":"b1"}""",
            YandexMusicModule.waveFeedbackBody("trackStarted", "b1", trackId = "10:20", now = java.util.Date(0)),
        )
        assertEquals(
            """{"event":{"type":"skip","timestamp":"1970-01-01T00:00:00.000Z","trackId":"10:20","totalPlayedSeconds":12.3},"batchId":"b1"}""",
            YandexMusicModule.waveFeedbackBody("skip", "b1", trackId = "10:20", playedSeconds = 12.345, now = java.util.Date(0)),
        )
    }

    @Test
    fun the_wave_runs_in_one_session_and_tells_it_about_each_song() = kotlinx.coroutines.runBlocking {
        val sent = mutableListOf<Pair<String, String>>()
        val host = object : com.mochyy.mochymusic.module.ModuleHost {
            override val storage = object : com.mochyy.mochymusic.module.ModuleStorage {
                override fun get(key: String): String? = null
                override fun set(key: String, value: String?) {}
            }
            override val folder = java.io.File(System.getProperty("java.io.tmpdir"))
            override fun log(message: String) {}
            override fun http(request: com.mochyy.mochymusic.module.HttpRequest): com.mochyy.mochymusic.module.HttpResponse {
                sent += request.url to (request.body?.decodeToString() ?: "")
                val answer = when {
                    request.url.endsWith("/rotor/session/new") ->
                        """{"result":{"radioSessionId":"s1","batchId":"b1","sequence":[{"track":{"id":"1","title":"One","albums":[{"id":9}]}}]}}"""
                    request.url.endsWith("/rotor/session/s1/tracks") ->
                        """{"result":{"batchId":"b2","sequence":[{"track":{"id":"2","title":"Two","albums":[{"id":9}]}}]}}"""
                    else -> """{"result":"ok"}"""
                }
                return com.mochyy.mochymusic.module.HttpResponse(200, answer.toByteArray())
            }
        }
        val module = YandexMusicModule()
        module.attach(host)
        module.onFields(mapOf("token" to "y0_abcdefghijklmnopqrstuvwxyz"))

        val settings = mapOf("diversity" to "discover")
        assertEquals(listOf("1:9"), module.waveTracks(settings).map { it.id })
        assertEquals(listOf("2:9"), module.waveTracks(settings, listOf("1:9")).map { it.id })
        module.waveFeedback(com.mochyy.mochymusic.module.WaveEvent.Skip, "2:9", 30.0)
        module.waveFeedback(com.mochyy.mochymusic.module.WaveEvent.TrackStarted, "unknown:1")

        val calls = sent.map { it.first.substringAfter("api.music.yandex.net") }
        assertEquals(listOf("/rotor/session/new", "/rotor/session/s1/feedback", "/rotor/session/s1/tracks", "/rotor/session/s1/feedback"), calls)
        assertEquals(true, sent[0].second.contains("\"settingDiversity:discover\""))
        assertEquals(true, sent[1].second.contains("\"radioStarted\""))
        assertEquals("""{"queue":["1:9"]}""", sent[2].second)
        val skip = sent[3].second
        assertEquals(true, skip.contains("\"type\":\"skip\"") && skip.contains("\"trackId\":\"2:9\"") && skip.contains("\"totalPlayedSeconds\":30.0") && skip.contains("\"batchId\":\"b2\""))
    }
}
