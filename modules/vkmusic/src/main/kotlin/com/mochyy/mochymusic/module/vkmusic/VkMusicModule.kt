package com.mochyy.mochymusic.module.vkmusic

import com.mochyy.mochymusic.module.AccountState
import com.mochyy.mochymusic.module.BrowsableSourceModule
import com.mochyy.mochymusic.module.CatalogTrack
import com.mochyy.mochymusic.module.DiagnosticStep
import com.mochyy.mochymusic.module.EntryKind
import com.mochyy.mochymusic.module.FieldKind
import com.mochyy.mochymusic.module.HttpRequest
import com.mochyy.mochymusic.module.MatchedTrack
import com.mochyy.mochymusic.module.PasswordAttempt
import com.mochyy.mochymusic.module.PasswordSignInModule
import com.mochyy.mochymusic.module.PasswordSignInSpec
import com.mochyy.mochymusic.module.PasswordStep
import com.mochyy.mochymusic.module.ModuleField
import com.mochyy.mochymusic.module.ModuleFields
import com.mochyy.mochymusic.module.ModuleHost
import com.mochyy.mochymusic.module.ModuleInfo
import com.mochyy.mochymusic.module.ModuleUnavailable
import com.mochyy.mochymusic.module.ResolveResult
import com.mochyy.mochymusic.module.SearchHit
import com.mochyy.mochymusic.module.SignInSpec
import com.mochyy.mochymusic.module.SourceEntry
import com.mochyy.mochymusic.module.SourceStream
import com.mochyy.mochymusic.module.StreamFormat
import com.mochyy.mochymusic.module.StreamOption
import com.mochyy.mochymusic.module.TrackMatcher
import com.mochyy.mochymusic.module.TrackQuery
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * VK Music (vk.com), searched and played with the listener's own VK account, like the SoundCloud and
 * Yandex sources: its own search chip, songs, albums and playlists, "my music", a radio from a song,
 * and the songs Mochy plays from elsewhere found on VK as well.
 *
 * VK opens its music api only to its own apps. Kate Mobile's tokens used to work too, until VK cut Kate
 * off in September 2026 (monthly api limits, undocumented methods like audio.* closed to others).
 * VK's own Android app can't sign in on VK's web page ("Unavailable for apps with direct auth"), only
 * with a login and password, so there are two ways in, both free:
 *  - sign in with the VK login and password in Mochy's own form, as VK's Android app, the way VK's apps
 *    do: the password goes to oauth.vk.com once, Mochy keeps only the token VK hands back. SMS or app
 *    codes and VK's robot check are answered on the way
 *  - paste an access token made for the VK app (or an old Kate Mobile one, the "App" setting says which)
 * A pasted token is used over the signed-in account while it's there. Streams are VK's own MP3, or HLS
 * the player opens itself. Whatever the account can't play on VK it can't play here either.
 */
class VkMusicModule : BrowsableSourceModule, ModuleFields, PasswordSignInModule {

    override val info = ModuleInfo(
        id = Id,
        name = "VK Music",
        version = "1.0",
        description = "Search and play VK Music with your own VK account: sign in with your VK login or paste an access token",
    )

    override val searchLabel = "VK Музыка"

    private lateinit var host: ModuleHost
    private val json = Json { ignoreUnknownKeys = true }

    // links of songs the search just showed, for when VK won't hand a fresh one; they stop working after a while
    private val links = ConcurrentHashMap<String, Pair<VkSong, Long>>()
    // what the songs from elsewhere were matched to, briefly, and what VK didn't have
    private val matches = ConcurrentHashMap<String, Pair<VkSong, Long>>()
    private val misses = ConcurrentHashMap<String, Long>()

    @Volatile private var pastedToken: String = ""
    @Volatile private var pastedApp: String = AppVk

    override fun attach(host: ModuleHost) {
        this.host = host
    }

    // ---- the two ways in ----------------------------------------------------------------------

    // the sign-in is Mochy's login form (below); VK's pages only open for a robot check or a confirmation it asks for
    override val signIn = SignInSpec(
        startUrl = "https://id.vk.com/",
        // VK is moving from vk.com to vk.ru, its pages are on either
        origins = VkHosts.flatMap { listOf("https://oauth.$it", "https://id.$it", "https://login.$it", "https://$it", "https://m.$it") },
        sessionOrigins = VkHosts.map { "https://oauth.$it" }.toSet(),
        desktopSite = false,
        title = "Sign in to VK",
        subtitle = "Your VK login, sent to VK as its own Android app. Mochy keeps only the access token VK gives back, never your password",
    )

    override val passwordSignIn = PasswordSignInSpec(
        about = "Your VK login and password go to VK once, as VK's own Android app: VK only opens its music to its own apps. " +
            "Mochy keeps just the access token VK hands back, never your password.",
        loginHint = "Phone or email",
    )

    override suspend fun signInWithPassword(attempt: PasswordAttempt): PasswordStep {
        val params = buildMap {
            put("grant_type", "password")
            put("client_id", VkClientId)
            put("client_secret", VkClientSecret)
            put("username", attempt.login.trim())
            put("password", attempt.password)
            put("scope", "audio,offline")
            put("2fa_supported", "1")
            put("force_sms", "1")
            put("v", ApiVersion)
            attempt.code?.trim()?.takeIf(String::isNotEmpty)?.let { put("code", it) }
            attempt.checkToken?.takeIf(String::isNotEmpty)?.let { put("success_token", it) }
            attempt.captchaSid?.let { sid -> put("captcha_sid", sid); put("captcha_key", attempt.captchaKey.orEmpty().trim()) }
        }
        // VK answers its errors here with 401 and a json body, so the body is read whatever the status
        val response = runCatching { post(TokenUrl, params, VkUserAgent) }.getOrElse { return PasswordStep.Failed("Couldn't reach VK. Check the connection and try again") }
        return passwordStep(response.text, attempt)
    }

    /** what VK's answer to a login try asks for next; a token is kept as the signed-in account */
    internal fun passwordStep(text: String, attempt: PasswordAttempt): PasswordStep {
        val root = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: return PasswordStep.Failed("VK's answer couldn't be read, try again in a moment")
        root.string("access_token")?.takeIf(String::isNotBlank)?.let { token ->
            keepSignedIn(token)
            return PasswordStep.Done
        }
        val error = root.string("error").orEmpty()
        val type = root.string("error_type").orEmpty()
        val description = root.string("error_description")?.takeIf(String::isNotBlank)
        return when {
            error == "need_captcha" -> {
                val page = root.string("redirect_uri")?.takeIf(::isVkPage)
                val image = root.string("captcha_img")?.takeIf(::isVkPage)
                val sid = root.string("captcha_sid")
                when {
                    page != null -> PasswordStep.NeedCheckPage(page, tokenField = "success_token")
                    image != null && sid != null -> PasswordStep.NeedCaptcha(image, sid)
                    else -> PasswordStep.Failed("VK asked for a robot check Mochy can't show. Try again in a while")
                }
            }
            error == "need_validation" -> {
                val validation = root.string("validation_type")
                val page = root.string("redirect_uri")?.takeIf(::isVkPage)
                when {
                    validation != null -> {
                        // the first time round VK is asked to send the SMS; again only on a wrong code would send another
                        if (attempt.code == null) root.string("validation_sid")?.let(::askForSms)
                        PasswordStep.NeedCode(codeMessage(validation, root.string("phone_mask")))
                    }
                    page != null -> PasswordStep.NeedPage(page)
                    else -> PasswordStep.Failed(description ?: "VK wants this sign-in confirmed. Try again in the VK app first")
                }
            }
            // a code was sent and VK didn't take it
            attempt.code != null && (error == "invalid_request" || type.contains("otp") || type.contains("code")) ->
                PasswordStep.NeedCode("That code didn't work. Check it and try again")
            error == "invalid_client" ->
                PasswordStep.Failed("That login or password didn't work. Check them and try again")
            error.startsWith("9;") || type == "password_bruteforce_attempt" ->
                PasswordStep.Failed("VK paused password sign-ins for this account after too many tries. Try again in a few hours, or paste a token")
            else -> PasswordStep.Failed("VK said: ${description ?: error.ifEmpty { "no" }}")
        }
    }

    private fun codeMessage(validation: String, phone: String?): String = when (validation) {
        "2fa_app" -> "Enter the code from your authenticator app, or the one VK sent you"
        "2fa_callreset" -> "VK is calling you: enter the last 4 digits of the number that calls"
        else -> "Enter the code VK sent by SMS" + (phone?.let { " to $it" } ?: "")
    }

    private fun askForSms(sid: String) {
        runCatching { post("${Api}auth.validatePhone", mapOf("sid" to sid, "v" to ApiVersion), VkUserAgent) }
    }

    private fun keepSignedIn(token: String) {
        host.storage.set(KeyToken, token)
        // signed in as VK's own app: the token only works in its name
        host.storage.set(KeyApp, AppVk)
        host.storage.set(KeyLabel, null)
        host.storage.set(KeyExpired, null)
        forget()
    }

    private fun post(url: String, params: Map<String, String>, userAgent: String) = host.http(
        HttpRequest(
            url = url,
            method = "POST",
            headers = mapOf("User-Agent" to userAgent, "Accept" to "application/json"),
            body = params.entries.joinToString("&") { "${enc(it.key)}=${enc(it.value)}" }.toByteArray(),
            contentType = "application/x-www-form-urlencoded",
        )
    )

    override val fields = listOf(
        ModuleField(
            id = FieldToken,
            label = "Access token",
            kind = FieldKind.Text,
            hint = "vk1.a.… or the whole blank.html#access_token=… link",
            description = "Optional, instead of signing in: a VK token made for the VK app. " +
                "While it's here it's used over the signed-in account. " +
                "Keep it private, it opens your VK account. To see your own music, search VK for \"my music\" (or \"моя музыка\").",
        ),
        ModuleField(
            id = FieldApp,
            label = "Pasted token's app",
            kind = FieldKind.Select,
            options = listOf(
                StreamOption(AppVk, "VK for Android", "VK's own app"),
                StreamOption(AppKate, "Kate Mobile", "VK cut Kate Mobile off in September 2026, its tokens rarely play now"),
            ),
            default = AppVk,
            description = "The app a pasted token was made for: VK only answers a token in the name of its app. " +
                "Signing in always goes in as the VK app",
        ),
    )

    override fun onFields(values: Map<String, String>) {
        val token = tokenFrom(values[FieldToken].orEmpty()).orEmpty()
        val app = values[FieldApp]?.takeIf { it == AppKate || it == AppVk } ?: AppVk
        pastedToken = token
        pastedApp = app
        // what was learnt about an older token (its name, that it stopped working) doesn't hold for a new one
        val print = if (token.isEmpty()) null else fingerprint("$app:$token")
        if (print != host.storage.get(KeyPastedPrint)) {
            host.storage.set(KeyPastedPrint, print)
            host.storage.set(KeyPastedLabel, null)
            host.storage.set(KeyPastedExpired, null)
            // pasting a token again after signing out of it means using it again
            host.storage.set(KeyPastedIgnored, null)
            forget()
        }
    }

    /** the account the next call goes out as: a pasted token first, then the signed-in one */
    internal class Session(val token: String, val app: String, val pasted: Boolean) {
        val userAgent: String get() = if (app == AppVk) VkUserAgent else KateUserAgent
        val labelKey: String get() = if (pasted) KeyPastedLabel else KeyLabel
        val expiredKey: String get() = if (pasted) KeyPastedExpired else KeyExpired
    }

    private fun session(): Session? {
        val pasted = pastedToken
        if (pasted.isNotEmpty() && host.storage.get(KeyPastedIgnored) != host.storage.get(KeyPastedPrint)) {
            return Session(pasted, pastedApp, pasted = true)
        }
        val token = host.storage.get(KeyToken) ?: return null
        return Session(token, host.storage.get(KeyApp) ?: AppKate, pasted = false)
    }

    private fun sessionOrThrow(): Session =
        session() ?: throw ModuleUnavailable("Sign in to VK, or paste a token in VK Music's settings")

    override fun accountState(): AccountState {
        val session = session() ?: return AccountState.SignedOut
        host.storage.get(session.expiredKey)?.let { return AccountState.Expired(it) }
        return AccountState.SignedIn(host.storage.get(session.labelKey) ?: if (session.pasted) "Access token" else "Signed in")
    }

    /**
     * when VK wants a sign-in confirmed on its own page, it hands the token back in the address of its blank
     * page (#access_token=…), which no request carries, so Mochy's sign-in sheet passes this module every
     * page address it opens under [SignInPageHeader]
     */
    override fun onSignInHeader(name: String, value: String, url: String): Boolean {
        if (!name.equals(SignInPageHeader, ignoreCase = true)) return false
        if (!isBlankPage(value)) return false
        val token = tokenFrom(value) ?: return false
        // those pages only open on the way through the login form, which goes in as VK's own app
        keepSignedIn(token)
        return true
    }

    override suspend fun verifyAccount(): AccountState {
        val session = session() ?: return AccountState.SignedOut
        val label = when (val me = call(session, "users.get", emptyMap())) {
            is Reply.Offline -> return accountState()
            is Reply.Failed -> return if (me.code in TokenErrors) expire(session, explain(me)) else accountState()
            is Reply.Ok -> nameIn(me.body) ?: "Signed in"
        }
        // a token can be fine for VK itself and still be refused music, so music is asked too
        when (val probe = call(session, "audio.search", mapOf("q" to "test", "count" to "1"))) {
            is Reply.Offline -> return accountState()
            is Reply.Failed -> if (probe.code in TokenErrors) return expire(session, explain(probe))
            is Reply.Ok -> Unit
        }
        host.storage.set(session.labelKey, label)
        host.storage.set(session.expiredKey, null)
        return AccountState.SignedIn(label)
    }

    override fun signOut() {
        listOf(KeyToken, KeyApp, KeyLabel, KeyExpired, KeyPastedLabel, KeyPastedExpired).forEach { host.storage.set(it, null) }
        // a pasted token stays in its field, it's set aside until a different one is pasted
        host.storage.get(KeyPastedPrint)?.let { host.storage.set(KeyPastedIgnored, it) }
        forget()
    }

    private fun forget() {
        links.clear()
        matches.clear()
        misses.clear()
    }

    private fun expire(session: Session, reason: String): AccountState {
        host.storage.set(session.expiredKey, reason)
        return AccountState.Expired(reason)
    }

    // ---- search, radio, albums and playlists --------------------------------------------------

    override suspend fun search(query: String, limit: Int): List<SearchHit> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val session = sessionOrThrow()
        val count = limit.coerceIn(1, MaxCount).toString()
        val body = if (q.lowercase() in MyMusicWords) {
            ask(session, "your music", "audio.get", mapOf("count" to count))
        } else {
            ask(session, "the search", "audio.search", mapOf("q" to q, "count" to count, "auto_complete" to "1"))
        }
        return hitsOf(songsIn(body)).take(limit)
    }

    override suspend fun related(id: String, limit: Int): List<SearchHit> {
        val session = session() ?: return emptyList()
        val target = ownerAndId(id) ?: return emptyList()
        val body = runCatching {
            ask(session, "similar songs", "audio.getRecommendations", mapOf("target_audio" to target, "count" to limit.coerceIn(1, MaxCount).toString()))
        }.getOrNull() ?: return emptyList()
        return hitsOf(songsIn(body)).filter { ownerAndId(it.id) != target }.take(limit)
    }

    override val entryKinds = listOf(EntryKind.Album, EntryKind.Playlist)

    override suspend fun searchEntries(query: String, kind: EntryKind, limit: Int): List<SourceEntry> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val method = when (kind) {
            EntryKind.Album -> "audio.searchAlbums"
            EntryKind.Playlist -> "audio.searchPlaylists"
            EntryKind.Artist -> return emptyList()
        }
        val body = ask(sessionOrThrow(), "the search", method, mapOf("q" to q, "count" to limit.coerceIn(1, 100).toString()))
        return entriesIn(kind, body).take(limit)
    }

    override suspend fun entryTracks(kind: EntryKind, id: String): List<SearchHit> {
        // an album or playlist is owner_id_playlistId, with its access key after when it has one
        val parts = id.split('_')
        val owner = parts.getOrNull(0)?.toLongOrNull() ?: return emptyList()
        val playlist = parts.getOrNull(1)?.toLongOrNull() ?: return emptyList()
        val params = buildMap {
            put("owner_id", owner.toString())
            put("album_id", playlist.toString())
            put("count", MaxCount.toString())
            parts.getOrNull(2)?.takeIf { it.isNotEmpty() }?.let { put("access_key", it) }
        }
        return hitsOf(songsIn(ask(sessionOrThrow(), "the songs", "audio.get", params)))
    }

    // ---- playing a song of VK's own -----------------------------------------------------------

    override suspend fun streamFor(id: String, picks: Map<String, String>): ResolveResult {
        val session = session() ?: return ResolveResult.Unavailable("VK Music isn't signed in")
        // a fresh link each time: VK's links stop working after a while
        var problem: ResolveResult = ResolveResult.Unavailable("VK didn't answer")
        val fresh = when (val reply = call(session, "audio.getById", mapOf("audios" to id))) {
            is Reply.Ok -> songsIn(reply.body).firstOrNull()
                .also { if (it == null) problem = ResolveResult.NotFound("VK doesn't play this song here") }
            is Reply.Offline -> null
            is Reply.Failed -> {
                val reason = explain(reply)
                if (reply.code in TokenErrors) {
                    expire(session, reason)
                    return ResolveResult.Unavailable(reason)
                }
                problem = ResolveResult.Unavailable(reason)
                null
            }
        }
        // the link the search just showed, while it still works
        val song = fresh ?: links[id]?.takeIf { System.currentTimeMillis() - it.second < LinkMemoryMs }?.first ?: return problem
        return ResolveResult.Found(streamOf(session, song, confidence = 1f))
    }

    // ---- the songs Mochy plays from elsewhere, found on VK -------------------------------------

    override suspend fun resolve(track: TrackQuery, picks: Map<String, String>): ResolveResult =
        diagnose(track, picks) {}

    override suspend fun diagnose(track: TrackQuery, picks: Map<String, String>, report: (DiagnosticStep) -> Unit): ResolveResult {
        val session = session()
        if (session == null) {
            report(DiagnosticStep("Account", false, "Not signed in"))
            return ResolveResult.Unavailable("VK Music isn't signed in")
        }
        report(DiagnosticStep("Account", true, if (session.pasted) "Access token" else "Signed in"))

        val key = "${track.title}|${track.artists.joinToString(",")}"
        val now = System.currentTimeMillis()
        misses[key]?.let { missedAt ->
            if (now - missedAt < MissMemoryMs) {
                report(DiagnosticStep("Find the song", false, "Not on VK Music"))
                return ResolveResult.NotFound("Not on VK Music")
            }
        }

        report(DiagnosticStep("Find the song", null, "Searching VK Music…"))
        val remembered = matches[key]?.takeIf { now - it.second < LinkMemoryMs }?.first
        val song = remembered ?: run {
            val query = "${track.artists.firstOrNull().orEmpty()} ${TrackMatcher.core(track.title)}".trim()
            val songs = when (val reply = call(session, "audio.search", mapOf("q" to query, "count" to "30", "auto_complete" to "1"))) {
                is Reply.Offline -> {
                    report(DiagnosticStep("Find the song", false, "VK didn't answer"))
                    return ResolveResult.Unavailable("VK didn't answer")
                }
                is Reply.Failed -> {
                    val reason = explain(reply)
                    if (reply.code in TokenErrors) expire(session, reason)
                    report(DiagnosticStep("Find the song", false, reason))
                    return ResolveResult.Unavailable(reason)
                }
                is Reply.Ok -> songsIn(reply.body)
            }
            val best = TrackMatcher.ranked(track, songs.map { it.catalog }).firstOrNull()
                ?.let { scored -> songs.first { it.catalog === scored.track } }
            if (best == null) {
                misses[key] = now
                report(DiagnosticStep("Find the song", false, "No matching recording of “${track.title}”"))
                return ResolveResult.NotFound("No matching recording on VK Music")
            }
            matches[key] = best to now
            best
        }
        report(DiagnosticStep("Find the song", true, "${song.catalog.title} · ${song.catalog.artist}"))
        report(DiagnosticStep("Stream", true, if (song.isHls) "MP3 over HLS" else "MP3"))
        return ResolveResult.Found(streamOf(session, song, TrackMatcher.score(track, song.catalog)))
    }

    private fun streamOf(session: Session, song: VkSong, confidence: Float) = SourceStream(
        url = song.url,
        format = if (song.isHls) StreamFormat.Hls else StreamFormat.Progressive,
        headers = mapOf("User-Agent" to session.userAgent),
        sourceLabel = "VK Music",
        qualityLabel = "MP3",
        codec = "MP3",
        matched = MatchedTrack(
            id = song.catalog.id,
            title = song.catalog.title,
            artist = song.catalog.artist,
            album = song.catalog.album,
            durationMs = song.catalog.durationMs,
            confidence = confidence,
        ),
    )

    // ---- VK's api -----------------------------------------------------------------------------

    /** a song with a link that plays; [VkSong.catalog]'s id is VK's owner_id_id, with the access key after when it has one */
    internal class VkSong(val catalog: CatalogTrack, val url: String, val artworkUrl: String? = null) {
        val isHls: Boolean get() = ".m3u8" in url.substringBefore('?')
    }

    internal sealed interface Reply {
        class Ok(val body: JsonElement) : Reply
        class Failed(val code: Int, val message: String) : Reply
        data object Offline : Reply
    }

    /** [call] for the search page: the answer, or [ModuleUnavailable] saying why there's none */
    private fun ask(session: Session, what: String, method: String, params: Map<String, String>): JsonElement =
        when (val reply = call(session, method, params)) {
            is Reply.Ok -> reply.body
            is Reply.Offline -> throw ModuleUnavailable("VK didn't answer for $what")
            is Reply.Failed -> {
                val reason = explain(reply)
                if (reply.code in TokenErrors) expire(session, reason)
                throw ModuleUnavailable(reason)
            }
        }

    // a post, so the token stays out of addresses that end up in logs
    private fun call(session: Session, method: String, params: Map<String, String>): Reply {
        val form = (params + mapOf("access_token" to session.token, "v" to ApiVersion, "https" to "1"))
            .entries.joinToString("&") { "${enc(it.key)}=${enc(it.value)}" }
        val response = runCatching {
            host.http(
                HttpRequest(
                    url = "$Api$method",
                    method = "POST",
                    headers = mapOf("User-Agent" to session.userAgent, "Accept" to "application/json"),
                    body = form.toByteArray(),
                    contentType = "application/x-www-form-urlencoded",
                )
            )
        }.getOrElse { return Reply.Offline }
        if (!response.ok) return Reply.Failed(0, "VK answered ${response.code}")
        return reply(response.text)
    }

    internal fun reply(text: String): Reply {
        val root = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: return Reply.Failed(0, "VK's answer couldn't be read")
        (root["error"] as? JsonObject)?.let { error ->
            return Reply.Failed(error.long("error_code")?.toInt() ?: 0, error.string("error_msg") ?: "VK refused")
        }
        return root["response"]?.let { Reply.Ok(it) } ?: Reply.Failed(0, "VK's answer couldn't be read")
    }

    /** the playable songs in a whole answer of VK's (audio.search, audio.get, audio.getById…) */
    internal fun songsIn(text: String): List<VkSong> = (reply(text) as? Reply.Ok)?.let { songsIn(it.body) }.orEmpty()

    private fun songsIn(body: JsonElement): List<VkSong> {
        // lists come as {count, items}, audio.getById as a bare array
        val items = (body as? JsonArray) ?: ((body as? JsonObject)?.get("items") as? JsonArray) ?: return emptyList()
        return items.mapNotNull { (it as? JsonObject)?.let(::songOf) }
    }

    private fun songOf(item: JsonObject): VkSong? {
        // songs a label pulled or VK hides in the listener's country come without a link, or with VK's placeholder
        val url = item.string("url")?.takeIf { it.startsWith("https://") && "audio_api_unavailable" !in it } ?: return null
        if (item.containsKey("content_restricted")) return null
        val ownerId = item.long("owner_id") ?: return null
        val id = item.long("id") ?: return null
        val title = item.string("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        // VK keeps "Remix", "Live" and the like apart from the title; the matcher and the listener need to see them
        val subtitle = item.string("subtitle")?.trim().orEmpty()
        val credited = (names(item["main_artists"]) + names(item["featured_artists"])).distinct()
        val artist = credited.joinToString(", ").ifEmpty { item.string("artist")?.trim().orEmpty() }
        if (artist.isEmpty()) return null
        val key = item.string("access_key")?.takeIf { it.isNotBlank() }
        val album = item["album"] as? JsonObject
        return VkSong(
            catalog = CatalogTrack(
                id = listOfNotNull(ownerId.toString(), id.toString(), key).joinToString("_"),
                title = if (subtitle.isEmpty()) title else "$title ($subtitle)",
                artist = artist,
                album = album?.string("title"),
                durationMs = item.long("duration")?.times(1000),
            ),
            url = url,
            artworkUrl = (album?.get("thumb") as? JsonObject)?.let(::pictureOf),
        )
    }

    private fun hitsOf(songs: List<VkSong>): List<SearchHit> {
        val now = System.currentTimeMillis()
        if (links.size > 2000) links.clear()
        return songs.map { song ->
            links[song.catalog.id] = song to now
            SearchHit(
                id = song.catalog.id,
                title = song.catalog.title,
                artist = song.catalog.artist,
                durationMs = song.catalog.durationMs,
                artworkUrl = song.artworkUrl,
                pageUrl = ownerAndId(song.catalog.id)?.let { "https://vk.com/audio$it" },
            )
        }
    }

    /** albums or playlists in an audio.searchAlbums / audio.searchPlaylists answer */
    internal fun entriesIn(kind: EntryKind, text: String): List<SourceEntry> =
        (reply(text) as? Reply.Ok)?.let { entriesIn(kind, it.body) }.orEmpty()

    private fun entriesIn(kind: EntryKind, body: JsonElement): List<SourceEntry> {
        val items = (body as? JsonObject)?.get("items") as? JsonArray ?: return emptyList()
        return items.mapNotNull { element ->
            val o = element as? JsonObject ?: return@mapNotNull null
            val owner = o.long("owner_id") ?: return@mapNotNull null
            val id = o.long("id") ?: return@mapNotNull null
            val title = o.string("title")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val key = o.string("access_key")?.takeIf { it.isNotBlank() }
            val by = names(o["main_artists"]).joinToString(", ")
            val count = o.long("count")?.let { "$it tracks" }
            val subtitle = when (kind) {
                EntryKind.Album -> listOfNotNull(by.takeIf { it.isNotEmpty() }, o.long("year")?.toString())
                else -> listOfNotNull(by.takeIf { it.isNotEmpty() }, count)
            }.joinToString(" • ")
            val art = (o["photo"] as? JsonObject)?.let(::pictureOf)
                ?: ((o["thumbs"] as? JsonArray)?.firstOrNull() as? JsonObject)?.let(::pictureOf)
            SourceEntry(kind, listOfNotNull(owner.toString(), id.toString(), key).joinToString("_"), title, subtitle, art)
        }
    }

    // VK's pictures come in a few sizes, photo_600 and the like; the biggest up to 600 is plenty for a cover
    private fun pictureOf(o: JsonObject): String? =
        listOf("photo_600", "photo_300", "photo_270", "photo_1200", "photo_135").firstNotNullOfOrNull { o.string(it) }
            ?.takeIf { it.startsWith("https://") }

    private fun names(element: JsonElement?): List<String> =
        (element as? JsonArray)?.mapNotNull { (it as? JsonObject)?.string("name")?.trim()?.takeIf(String::isNotEmpty) }.orEmpty()

    private fun nameIn(body: JsonElement): String? {
        val me = (body as? JsonArray)?.firstOrNull() as? JsonObject ?: return null
        return listOfNotNull(me.string("first_name"), me.string("last_name")).joinToString(" ").trim().ifEmpty { null }
    }

    internal fun explain(failure: Reply.Failed): String = when (failure.code) {
        5, 1114, 1116, 1117 -> "VK signed this token out, sign in again"
        25 -> "VK wants this token confirmed: sign in again"
        3, 15, 201, 203 -> "VK won't open its music to this token. Sign in with your VK login, " +
            "or paste a token made for the VK app (VK cut Kate Mobile off in September 2026)"
        6, 9, 29 -> "VK is busy or limiting this app, try again later"
        14 -> "VK asked for a captcha, try again later"
        else -> "VK answered"
    } + if (failure.code != 0) " (VK error ${failure.code}: ${failure.message})" else " (${failure.message})"

    private fun JsonObject.string(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.long(name: String): Long? = (this[name] as? JsonPrimitive)?.longOrNull

    private fun enc(text: String) = URLEncoder.encode(text, "UTF-8")

    companion object {
        const val Id = "vkmusic"

        /** the made-up header name Mochy's sign-in sheet passes the page address under */
        const val SignInPageHeader = "x-mochy-sign-in-page"

        const val FieldToken = "token"
        const val FieldApp = "token_app"
        const val AppKate = "kate"
        const val AppVk = "vk"

        private const val Api = "https://api.vk.com/method/"
        private const val ApiVersion = "5.131"
        private const val MaxCount = 200

        // the public app id of VK's own Android app: VK's music api answers its tokens
        private const val VkClientId = "2274003"
        // VK's Android app's public secret, the one every library signing in as it sends (vkpymusic, vk-audio-token)
        private const val VkClientSecret = "hHbZxrka2uZ6jB1inYsH"
        private const val TokenUrl = "https://oauth.vk.com/token"
        private val VkHosts = listOf("vk.com", "vk.ru")

        /** a page on VK's own sites, the only ones VK's answers may send the form to */
        internal fun isVkPage(url: String): Boolean {
            val uri = runCatching { java.net.URI(url) }.getOrNull() ?: return false
            val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
            return uri.scheme.equals("https", ignoreCase = true) && VkHosts.any { host == it || host.endsWith(".$it") }
        }

        /** VK's blank page the sign-in ends on, on vk.com or vk.ru: VK sends either back */
        internal fun isBlankPage(url: String): Boolean {
            val uri = runCatching { java.net.URI(url) }.getOrNull() ?: return false
            val host = uri.host?.lowercase() ?: return false
            return uri.scheme.equals("https", ignoreCase = true) && host in VkHosts.map { "oauth.$it" } && uri.path == "/blank.html"
        }

        // VK checks a token is used by the app it was made for, by its name
        private const val KateUserAgent =
            "KateMobileAndroid/56 lite-460 (Android 4.4.2; SDK 19; x86; unknown Android SDK built for x86; en)"
        private const val VkUserAgent = "VKAndroidApp/4.13.1-1206 (Android 4.4.3; SDK 19; armeabi; ; ru)"

        // errors that mean this token won't play anything until something changes; the module steps aside till then
        private val TokenErrors = setOf(3, 5, 15, 25, 201, 203, 1114, 1116, 1117)

        private val MyMusicWords = setOf("my music", "my songs", "likes", "моя музыка", "мои аудио", "мои аудиозаписи", "мне нравится")

        private const val LinkMemoryMs = 20L * 60 * 1000
        private const val MissMemoryMs = 30L * 60 * 1000

        private const val KeyToken = "token"
        private const val KeyApp = "signed_in_app"
        private const val KeyLabel = "account_label"
        private const val KeyExpired = "expired"
        private const val KeyPastedPrint = "pasted_print"
        private const val KeyPastedLabel = "pasted_label"
        private const val KeyPastedExpired = "pasted_expired"
        private const val KeyPastedIgnored = "pasted_ignored"

        /** owner_id_id of a song's id, without its access key */
        internal fun ownerAndId(id: String): String? {
            val parts = id.split('_')
            if (parts.size < 2 || parts[0].toLongOrNull() == null || parts[1].toLongOrNull() == null) return null
            return "${parts[0]}_${parts[1]}"
        }

        /** a bare token, or the one in a pasted blank.html#access_token=… link; null when there's none */
        internal fun tokenFrom(text: String): String? {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return null
            if ("access_token=" !in trimmed) return trimmed.takeIf { it.none(Char::isWhitespace) && !it.contains('/') }
            val params = trimmed.substringAfter('#', trimmed.substringAfter('?', "")).split('&')
            val raw = params.firstOrNull { it.startsWith("access_token=") }?.substringAfter('=') ?: return null
            return URLDecoder.decode(raw, "UTF-8").takeIf { it.isNotBlank() }
        }

        private fun fingerprint(text: String): String =
            MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).take(12).joinToString("") { "%02x".format(it) }
    }
}
