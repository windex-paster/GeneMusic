package com.mochyy.mochymusic.module.vkmusic

import com.mochyy.mochymusic.module.AccountState
import com.mochyy.mochymusic.module.EntryKind
import com.mochyy.mochymusic.module.HttpRequest
import com.mochyy.mochymusic.module.HttpResponse
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.ModuleStorage
import com.mochyy.mochymusic.module.ModuleUnavailable
import com.mochyy.mochymusic.module.PasswordAttempt
import com.mochyy.mochymusic.module.PasswordStep
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.StreamFormat
import com.mochyy.mochymusic.module.TrackQuery
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.net.URLDecoder
import kotlin.io.path.createTempDirectory

class VkMusicModuleTest {

    private fun resource(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "missing fixture $name" }.readText()

    private class FakeHost(val routes: (HttpRequest) -> HttpResponse) : ModuleHost {
        val requests = ArrayList<HttpRequest>()
        val stored = HashMap<String, String>()
        override val storage = object : ModuleStorage {
            override fun get(key: String) = stored[key]
            override fun set(key: String, value: String?) {
                if (value == null) stored.remove(key) else stored[key] = value
            }
        }
        override fun http(request: HttpRequest): HttpResponse {
            requests += request
            return routes(request)
        }
        override fun log(message: String) = Unit
        override val folder: File = createTempDirectory("vkmusic").toFile()
    }

    private fun ok(text: String) = HttpResponse(200, text.toByteArray())

    private val getById = """{"response":[{"id":456239017,"owner_id":-2001064727,"artist":"Кино","title":"Группа крови","duration":284,
        "url":"https://cs1-50v4.vkuseraudio.net/s/v1/acmp3/Fresh.mp3?siren=1","main_artists":[{"name":"Кино"}]}]}"""

    private fun module(routes: (HttpRequest) -> HttpResponse = { request ->
        when {
            request.url.endsWith("audio.search") || request.url.endsWith("audio.get") ||
                request.url.endsWith("audio.getRecommendations") -> ok(resource("search_kino.json"))
            request.url.endsWith("audio.getById") -> ok(getById)
            request.url.endsWith("audio.searchAlbums") || request.url.endsWith("audio.searchPlaylists") -> ok(resource("playlists.json"))
            request.url.endsWith("users.get") -> ok("""{"response":[{"id":1,"first_name":"Виктор","last_name":"Цой"}]}""")
            else -> HttpResponse(404, ByteArray(0))
        }
    }): Pair<VkMusicModule, FakeHost> {
        val host = FakeHost(routes)
        return VkMusicModule().also { it.attach(host) } to host
    }

    private fun VkMusicModule.paste(token: String, app: String = VkMusicModule.AppKate) =
        onFields(mapOf(VkMusicModule.FieldToken to token, VkMusicModule.FieldApp to app))

    private fun HttpRequest.form(): Map<String, String> = body!!.decodeToString().split('&').associate {
        URLDecoder.decode(it.substringBefore('='), "UTF-8") to URLDecoder.decode(it.substringAfter('='), "UTF-8")
    }

    private val gruppaKrovi = TrackQuery("Группа крови", listOf("Кино"), durationMs = 285_000)

    @Test
    fun `reads only the songs that play, with every credited artist and the version in the title`() {
        val (vk, _) = module()
        val songs = vk.songsIn(resource("search_kino.json"))
        assertEquals(2, songs.size)
        assertEquals("-2001064727_456239017_a1b2c3", songs[0].catalog.id)
        assertEquals("Группа крови", songs[0].catalog.title)
        assertEquals("Кино", songs[0].catalog.artist)
        assertEquals("Группа крови", songs[0].catalog.album)
        assertEquals(284_000L, songs[0].catalog.durationMs)
        assertEquals("https://sun9-1.userapi.com/album600.jpg", songs[0].artworkUrl)
        assertTrue(songs[0].isHls)
        assertEquals("Группа крови (Remix)", songs[1].catalog.title)
        assertEquals("Кино, DJ Someone", songs[1].catalog.artist)
        assertFalse(songs[1].isHls)
    }

    @Test
    fun `the search page gets VK's own songs with their pages`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val hits = vk.search("кино группа крови", 10)
        assertEquals(listOf("-2001064727_456239017_a1b2c3", "-2001064727_456239018"), hits.map { it.id })
        assertEquals("https://vk.com/audio-2001064727_456239017", hits[0].pageUrl)
        assertEquals("кино группа крови", host.requests.single().form()["q"])
    }

    @Test
    fun `my music lists the account's own songs`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        vk.search("Моя музыка", 50)
        assertTrue(host.requests.single().url.endsWith("audio.get"))
    }

    @Test
    fun `signed out the search says why instead of finding nothing`() = runBlocking {
        val (vk, host) = module()
        vk.paste("")
        try {
            vk.search("кино", 10)
            fail("expected ModuleUnavailable")
        } catch (e: ModuleUnavailable) {
            assertTrue(e.message!!.contains("Sign in"))
        }
        assertTrue(vk.resolve(gruppaKrovi, emptyMap()) is ResolveResult.Unavailable)
        assertTrue(host.requests.isEmpty())
    }

    @Test
    fun `a song of VK's own plays from a fresh link`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val found = vk.streamFor("-2001064727_456239017_a1b2c3", emptyMap()) as ResolveResult.Found
        assertEquals("https://cs1-50v4.vkuseraudio.net/s/v1/acmp3/Fresh.mp3?siren=1", found.stream.url)
        assertEquals(StreamFormat.Progressive, found.stream.format)
        assertEquals("-2001064727_456239017_a1b2c3", host.requests.single().form()["audios"])
    }

    @Test
    fun `when VK won't hand a fresh link the one the search showed still plays`() = runBlocking {
        var down = false
        val (vk, _) = module { request ->
            when {
                down -> throw java.io.IOException("offline")
                request.url.endsWith("audio.search") -> ok(resource("search_kino.json"))
                else -> HttpResponse(404, ByteArray(0))
            }
        }
        vk.paste("vk1.a.secret")
        val hit = vk.search("кино", 10).first()
        down = true
        val found = vk.streamFor(hit.id, emptyMap()) as ResolveResult.Found
        assertEquals(StreamFormat.Hls, found.stream.format)
        assertTrue(vk.streamFor("1_2", emptyMap()) is ResolveResult.Unavailable)
    }

    @Test
    fun `a radio from a song leaves that song out`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val related = vk.related("-2001064727_456239017_a1b2c3", 10)
        assertEquals(listOf("-2001064727_456239018"), related.map { it.id })
        assertEquals("-2001064727_456239017", host.requests.single().form()["target_audio"])
    }

    @Test
    fun `albums and playlists open with their access key`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val albums = vk.searchEntries("группа крови", EntryKind.Album, 10)
        assertEquals("-2000123456_87654321_ab12cd34", albums[0].id)
        assertEquals("Кино • 1988", albums[0].subtitle)
        assertEquals("https://sun9-1.userapi.com/c600.jpg", albums[0].artworkUrl)
        val playlists = vk.searchEntries("русский рок", EntryKind.Playlist, 10)
        assertEquals("777_5", playlists[1].id)
        assertEquals("120 tracks", playlists[1].subtitle)
        assertEquals("https://sun9-2.userapi.com/t300.jpg", playlists[1].artworkUrl)
        vk.entryTracks(EntryKind.Album, albums[0].id)
        val form = host.requests.last().form()
        assertEquals("-2000123456", form["owner_id"])
        assertEquals("87654321", form["album_id"])
        assertEquals("ab12cd34", form["access_key"])
    }

    @Test
    fun `a song from elsewhere is matched to the original recording, not the remix`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val found = vk.resolve(gruppaKrovi, emptyMap()) as ResolveResult.Found
        assertEquals("-2001064727_456239017_a1b2c3", found.stream.matched.id)
        assertEquals(StreamFormat.Hls, found.stream.format)
        assertEquals("VK Music", found.stream.sourceLabel)
        val search = host.requests.single()
        assertEquals("POST", search.method)
        assertFalse("the token stays out of the address", "secret" in search.url)
        assertEquals("vk1.a.secret", search.form()["access_token"])
        assertEquals("5.131", search.form()["v"])
        assertTrue(search.headers.getValue("User-Agent").startsWith("KateMobileAndroid"))
    }

    @Test
    fun `a token for the vk app goes out in the vk app's name`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret", VkMusicModule.AppVk)
        vk.resolve(gruppaKrovi, emptyMap())
        assertTrue(host.requests.single().headers.getValue("User-Agent").startsWith("VKAndroidApp"))
    }

    @Test
    fun `a song VK doesn't have is not found and isn't asked for again right away`() = runBlocking {
        val (vk, host) = module()
        vk.paste("vk1.a.secret")
        val other = TrackQuery("Bohemian Rhapsody", listOf("Queen"), durationMs = 354_000)
        assertTrue(vk.resolve(other, emptyMap()) is ResolveResult.NotFound)
        assertTrue(vk.resolve(other, emptyMap()) is ResolveResult.NotFound)
        assertEquals(1, host.requests.size)
    }

    @Test
    fun `a signed out token marks the account expired`() = runBlocking {
        val (vk, _) = module { ok("""{"error":{"error_code":5,"error_msg":"User authorization failed: invalid access_token (4)."}}""") }
        vk.paste("vk1.a.old")
        assertTrue(vk.resolve(gruppaKrovi, emptyMap()) is ResolveResult.Unavailable)
        assertTrue(vk.accountState() is AccountState.Expired)
        // a new token starts clean
        vk.paste("vk1.a.new")
        assertTrue(vk.accountState() is AccountState.SignedIn)
    }

    @Test
    fun `verifying names the account`() = runBlocking {
        val (vk, _) = module()
        vk.paste("vk1.a.secret")
        assertEquals(AccountState.SignedIn("Виктор Цой"), vk.verifyAccount())
        assertEquals(AccountState.SignedIn("Виктор Цой"), vk.accountState())
    }

    @Test
    fun `signing in keeps the token from VK's blank page and nothing else`() {
        val (vk, host) = module()
        vk.paste("")
        assertFalse(vk.onSignInHeader("authorization", "Bearer x", "https://oauth.vk.com/"))
        assertFalse(vk.onSignInHeader(VkMusicModule.SignInPageHeader, "https://oauth.vk.com/authorize?client_id=2685278", ""))
        assertFalse(vk.onSignInHeader(VkMusicModule.SignInPageHeader, "https://evil.example/blank.html#access_token=x", ""))
        val page = "https://oauth.vk.com/blank.html#access_token=vk1.a.fromPage&expires_in=0&user_id=1"
        assertTrue(vk.onSignInHeader(VkMusicModule.SignInPageHeader, page, page))
        assertEquals("vk1.a.fromPage", host.storage.get("token"))
        assertTrue(vk.accountState() is AccountState.SignedIn)
    }

    @Test
    fun `VK sends the sign-in back to vk ru too`() {
        val (vk, host) = module()
        vk.paste("")
        val page = "https://oauth.vk.ru/blank.html#access_token=vk1.a.fromRu&expires_in=0&user_id=1"
        assertTrue(vk.onSignInHeader(VkMusicModule.SignInPageHeader, page, page))
        assertEquals("vk1.a.fromRu", host.storage.get("token"))
        assertFalse(VkMusicModule.isBlankPage("https://oauth.vk.ru.evil.example/blank.html#access_token=x"))
        assertFalse(VkMusicModule.isBlankPage("http://oauth.vk.ru/blank.html#access_token=x"))
        assertTrue(vk.signIn.sessionOrigins.contains("https://oauth.vk.ru"))
    }

    private fun tokenRoute(answers: List<Pair<Int, String>>): (HttpRequest) -> HttpResponse {
        var next = 0
        return { request ->
            when {
                request.url == "https://oauth.vk.com/token" -> answers[minOf(next++, answers.lastIndex)].let { HttpResponse(it.first, it.second.toByteArray()) }
                request.url.endsWith("auth.validatePhone") -> ok("""{"response":{"sid":"123","delay":60}}""")
                request.url.endsWith("audio.search") -> ok(resource("search_kino.json"))
                else -> HttpResponse(404, ByteArray(0))
            }
        }
    }

    private val tokenAnswer = 200 to """{"access_token":"vk1.a.fromLogin","expires_in":0,"user_id":1}"""

    @Test
    fun `signing in with the VK login goes out as VK's own app and keeps only the token`() = runBlocking {
        val (vk, host) = module(tokenRoute(listOf(tokenAnswer)))
        vk.paste("", VkMusicModule.AppKate) // the pasted token's app doesn't change how the login goes in
        assertEquals(PasswordStep.Done, vk.signInWithPassword(PasswordAttempt("+79990001122", "hunter2pass")))
        val login = host.requests.single()
        val form = login.form()
        assertEquals("password", form["grant_type"])
        assertEquals("2274003", form["client_id"])
        assertEquals("+79990001122", form["username"])
        assertEquals("1", form["2fa_supported"])
        assertTrue(login.headers.getValue("User-Agent").startsWith("VKAndroidApp"))
        assertEquals("vk1.a.fromLogin", host.storage.get("token"))
        assertTrue(host.stored.values.none { "hunter2pass" in it })
        vk.search("кино", 5)
        assertTrue(host.requests.last().headers.getValue("User-Agent").startsWith("VKAndroidApp"))
    }

    @Test
    fun `a code VK asks for is sent for once and goes into the next try`() = runBlocking {
        val need = 401 to """{"error":"need_validation","error_description":"sms sent","validation_type":"2fa_sms",
            "validation_sid":"2fa_123","phone_mask":"+7 *** *** ** 22"}"""
        val wrong = 401 to """{"error":"invalid_request","error_description":"wrong code","error_type":"wrong_otp"}"""
        val (vk, host) = module(tokenRoute(listOf(need, wrong, tokenAnswer)))
        val first = vk.signInWithPassword(PasswordAttempt("me@example.com", "pass12345"))
        assertTrue(first is PasswordStep.NeedCode && "+7 *** *** ** 22" in first.message)
        assertEquals("2fa_123", host.requests.single { it.url.endsWith("auth.validatePhone") }.form()["sid"])
        assertTrue(vk.signInWithPassword(PasswordAttempt("me@example.com", "pass12345", code = "000000")) is PasswordStep.NeedCode)
        assertEquals(PasswordStep.Done, vk.signInWithPassword(PasswordAttempt("me@example.com", "pass12345", code = "123456")))
        assertEquals("123456", host.requests.last { it.url.endsWith("/token") }.form()["code"])
        assertEquals(1, host.requests.count { it.url.endsWith("auth.validatePhone") })
    }

    @Test
    fun `VK's robot check opens on VK's own page and its token goes into the next try`() = runBlocking {
        val check = 401 to """{"error":"need_captcha","redirect_uri":"https://id.vk.ru/not_robot_captcha?domain=vk.com&session_token=x"}"""
        val (vk, host) = module(tokenRoute(listOf(check, tokenAnswer)))
        val step = vk.signInWithPassword(PasswordAttempt("me", "pass12345"))
        assertEquals(PasswordStep.NeedCheckPage("https://id.vk.ru/not_robot_captcha?domain=vk.com&session_token=x", "success_token"), step)
        assertEquals(PasswordStep.Done, vk.signInWithPassword(PasswordAttempt("me", "pass12345", checkToken = "solved")))
        assertEquals("solved", host.requests.last().form()["success_token"])
        // a check somewhere else than VK isn't opened
        val elsewhere = vk.passwordStep("""{"error":"need_captcha","redirect_uri":"https://vk.ru.evil.example/captcha"}""", PasswordAttempt("me", "p"))
        assertTrue(elsewhere is PasswordStep.Failed)
        val picture = vk.passwordStep("""{"error":"need_captcha","captcha_sid":"77","captcha_img":"https://api.vk.com/captcha.php?sid=77"}""", PasswordAttempt("me", "p"))
        assertEquals(PasswordStep.NeedCaptcha("https://api.vk.com/captcha.php?sid=77", "77"), picture)
    }

    @Test
    fun `a wrong password and too many tries say so`() {
        val (vk, host) = module()
        val wrong = vk.passwordStep("""{"error":"invalid_client","error_description":"Username or password is incorrect"}""", PasswordAttempt("me", "p"))
        assertTrue(wrong is PasswordStep.Failed && "login or password" in wrong.message)
        val flood = vk.passwordStep("""{"error":"9;Flood control","error_type":"password_bruteforce_attempt"}""", PasswordAttempt("me", "p"))
        assertTrue(flood is PasswordStep.Failed && "few hours" in flood.message)
        assertNull(host.storage.get("token"))
    }

    @Test
    fun `a refusal names VK's own error`() {
        val (vk, _) = module()
        val reason = vk.explain(VkMusicModule.Reply.Failed(15, "Access denied"))
        assertTrue(reason, "VK error 15: Access denied" in reason)
    }

    @Test
    fun `signing out sets a pasted token aside until another is pasted`() {
        val (vk, _) = module()
        vk.paste("vk1.a.secret")
        assertTrue(vk.accountState() is AccountState.SignedIn)
        vk.signOut()
        vk.paste("vk1.a.secret") // the app hands the same values over again
        assertEquals(AccountState.SignedOut, vk.accountState())
        vk.paste("vk1.a.other")
        assertTrue(vk.accountState() is AccountState.SignedIn)
    }

    @Test
    fun `a pasted link gives its token`() {
        assertEquals("vk1.a.abc", VkMusicModule.tokenFrom("https://oauth.vk.com/blank.html#access_token=vk1.a.abc&expires_in=0&user_id=7"))
        assertEquals("vk1.a.abc", VkMusicModule.tokenFrom("  vk1.a.abc  "))
        assertNull(VkMusicModule.tokenFrom(""))
        assertNull(VkMusicModule.tokenFrom("https://vk.com/music"))
        assertEquals("-1_2", VkMusicModule.ownerAndId("-1_2_key"))
        assertNull(VkMusicModule.ownerAndId("nope"))
    }
}
