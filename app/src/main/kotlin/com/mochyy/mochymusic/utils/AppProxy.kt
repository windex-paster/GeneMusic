// the proxy from settings for everything that talks to youtube, read on each request so a change needs no restart

package com.mochyy.mochymusic.utils

import androidx.datastore.preferences.core.Preferences
import com.mochyy.mochymusic.constants.GeneTunnelKey
import com.mochyy.mochymusic.constants.ProxyAllKey
import com.mochyy.mochymusic.constants.ProxyEnabledKey
import com.mochyy.mochymusic.constants.ProxyPasswordKey
import com.mochyy.mochymusic.constants.ProxyTypeKey
import com.mochyy.mochymusic.constants.ProxyUrlKey
import com.mochyy.mochymusic.constants.ProxyUsernameKey
import com.mochyy.mochymusic.backend.CatalogBackend
import com.mochyy.mochymusic.extensions.toEnum
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.Credentials
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.Authenticator
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.PasswordAuthentication
import java.net.Proxy
import java.net.ProxySelector
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketAddress
import java.net.URI
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

data class ProxyConfig(
    val type: Proxy.Type,
    val address: InetSocketAddress,
    val username: String,
    val password: String,
    // false keeps it to youtube, true sends the whole app through it
    val everything: Boolean = true,
    val useBuiltInTunnel: Boolean = false,
    val tunnelSecret: String = "",
) {
    val hasLogin: Boolean get() = username.isNotEmpty() || password.isNotEmpty()
}

object AppProxy {
    @Volatile
    var current: ProxyConfig? = null
        private set

    // one pool and dispatcher for every client in the app, so dozens of helpers don't each spin up their own thread pools
    internal val connectionPool = ConnectionPool()
    // The youtube client (ktor) shuts its dispatcher's thread pool down whenever it is rebuilt, which happens each time the
    // proxy or another setting changes. On a shared dispatcher that killed every request in the app afterwards
    // ("executor rejected"), so the shutdown is ignored here: this pool lives as long as the process does.
    private class KeepAlivePool(private val inner: java.util.concurrent.ExecutorService) :
        java.util.concurrent.ExecutorService by inner {
        override fun shutdown() = Unit
        override fun shutdownNow(): MutableList<Runnable> = mutableListOf()
    }

    internal val dispatcher = Dispatcher(
        KeepAlivePool(
            java.util.concurrent.ThreadPoolExecutor(
                0, Int.MAX_VALUE, 60L, TimeUnit.SECONDS, java.util.concurrent.SynchronousQueue(),
            ) { task -> Thread(task, "OkHttp Dispatcher").apply { isDaemon = true } },
        ),
    ).apply {
        maxRequests = 64
        maxRequestsPerHost = 10
    }

    // shared base client so callers can use newBuilder() instead of allocating fresh pools and executors
    val sharedClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectionPool(connectionPool)
            .followSslRedirects(false)
            .followAppProxy()
            .build()
    }

    // the phone's own proxy setting, read before ours takes over as the process-wide one
    private val system: ProxySelector? = ProxySelector.getDefault()

    @Volatile
    private var bootPrefs: android.content.SharedPreferences? = null

    fun installDefaultSelector() {
        installed
    }

    fun warmFromBootCache(context: android.content.Context) {
        installDefaultSelector()
        val prefs = context.getSharedPreferences(BootPrefsName, android.content.Context.MODE_PRIVATE)
        bootPrefs = prefs
        if (!prefs.getBoolean(KeyHasConfig, false)) return
        val useTunnel = prefs.getBoolean(KeyUseTunnel, false)
        val everything = prefs.getBoolean(KeyEverything, true)
        val config = if (useTunnel) {
            val secret = prefs.getString(KeySecret, null)?.let { SecretVault.open(it, BootVaultDomain) }.orEmpty()
            builtInTunnelConfig(secret, everything)
        } else {
            val type = prefs.getString(KeyType, null).toEnum(defaultValue = Proxy.Type.HTTP)
            val host = prefs.getString(KeyHost, "").orEmpty()
            val port = prefs.getInt(KeyPort, 0)
            if (host.isBlank() || port !in 1..65535) return
            val user = prefs.getString(KeyUser, null)?.let { SecretVault.open(it, BootVaultDomain) }.orEmpty()
            val pass = prefs.getString(KeyPass, null)?.let { SecretVault.open(it, BootVaultDomain) }.orEmpty()
            ProxyConfig(type, InetSocketAddress.createUnresolved(host, port), user, pass, everything)
        } ?: return
        apply(config)
    }

    private fun saveBootCache(config: ProxyConfig?) {
        val prefs = bootPrefs ?: return
        prefs.edit().apply {
            if (config == null) {
                clear()
            } else {
                putBoolean(KeyHasConfig, true)
                putBoolean(KeyUseTunnel, config.useBuiltInTunnel)
                putBoolean(KeyEverything, config.everything)
                if (config.useBuiltInTunnel) {
                    putString(KeySecret, SecretVault.seal(config.tunnelSecret, BootVaultDomain))
                    remove(KeyType)
                    remove(KeyHost)
                    remove(KeyPort)
                    remove(KeyUser)
                    remove(KeyPass)
                } else {
                    putString(KeyType, config.type.name)
                    putString(KeyHost, config.address.hostString)
                    putInt(KeyPort, config.address.port)
                    putString(KeyUser, if (config.username.isEmpty()) "" else SecretVault.seal(config.username, BootVaultDomain))
                    putString(KeyPass, if (config.password.isEmpty()) "" else SecretVault.seal(config.password, BootVaultDomain))
                    remove(KeySecret)
                }
            }
        }.apply()
    }

    private fun viaProxy(uri: URI?): List<Proxy>? {
        val config = current ?: return null
        val host = uri?.host ?: return null
        // the TV, the car and other phones sit on the home network, never behind the proxy
        if (isLocalHost(host)) return listOf(Proxy.NO_PROXY)
        // never route the tunnel's own upstream host back into itself
        if (config.useBuiltInTunnel && GeneTunnelProxy.isTunnelHost(host)) return listOf(Proxy.NO_PROXY)
        // yandex answers 451 to an address outside its countries, so a proxy abroad would shut it out
        if (isYandexHost(host)) return listOf(Proxy.NO_PROXY)
        val proxy = when {
            config.useBuiltInTunnel -> {
                val addr = GeneTunnelProxy.currentAddress() ?: GeneTunnelProxy.ensureStarted() ?: return null
                Proxy(Proxy.Type.HTTP, addr)
            }
            config.type == Proxy.Type.HTTP && config.hasLogin -> {
                val addr = HttpAuthProxyRelay.currentAddress() ?: HttpAuthProxyRelay.ensureStarted(config) ?: return null
                Proxy(Proxy.Type.HTTP, addr)
            }
            else -> Proxy(config.type, config.address)
        }
        return listOf(proxy)
    }

    // with no proxy of ours the phone's own proxy setting still counts, as it did before
    internal val selector = object : ProxySelector() {
        override fun select(uri: URI?): List<Proxy> =
            viaProxy(uri)
                ?: CatalogBackend.proxy?.let { listOf(it) }
                ?: system?.select(uri)
                ?: listOf(Proxy.NO_PROXY)

        override fun connectFailed(uri: URI?, address: SocketAddress?, error: IOException?) = Unit
    }

    // every client in the process that never asked for the proxy by name: modules, lyrics, covers, updates, media streams
    private val everywhere = object : ProxySelector() {
        override fun select(uri: URI?): List<Proxy> {
            val cfg = current
            val host = uri?.host
            val shouldProxy = cfg != null && (cfg.everything || (host != null && isYouTubeHost(host)))
            return (if (shouldProxy) viaProxy(uri) else null) ?: system?.select(uri) ?: listOf(Proxy.NO_PROXY)
        }

        override fun connectFailed(uri: URI?, address: SocketAddress?, error: IOException?) = Unit
    }

    private val installed by lazy { ProxySelector.setDefault(everywhere) }

    private val privateIpv4 = Regex("""^(127\.|10\.|192\.168\.|169\.254\.|172\.(1[6-9]|2\d|3[01])\.)""")

    private val yandexDomains = listOf("yandex.net", "yandex.ru", "yandex.com", "yandex.by", "yandex.kz", "ya.ru")

    private val youtubeDomains = listOf(
        "youtube.com",
        "youtu.be",
        "googlevideo.com",
        "ytimg.com",
        "googleapis.com",
        "ggpht.com",
        "gstatic.com",
        "google.com",
    )

    internal fun isYandexHost(host: String): Boolean {
        val h = host.lowercase()
        return yandexDomains.any { h == it || h.endsWith(".$it") }
    }

    internal fun isYouTubeHost(host: String): Boolean {
        val h = host.trim('[', ']').lowercase()
        return youtubeDomains.any { h == it || h.endsWith(".$it") }
    }

    /** True when [hostname] is the currently configured proxy endpoint (including loopback relays) so ModuleUrlGuard allows DNS lookup for it. */
    fun isActiveProxyHost(hostname: String): Boolean {
        val cfg = current ?: return false
        val normalized = hostname.trim('[', ']').lowercase()
        if ((cfg.useBuiltInTunnel || (cfg.type == Proxy.Type.HTTP && cfg.hasLogin)) &&
            normalized in setOf("127.0.0.1", "localhost", "::1")
        ) {
            return true
        }
        val targetHost = cfg.address.hostString.trim('[', ']')
        return targetHost.isNotBlank() && normalized.equals(targetHost, ignoreCase = true)
    }

    private const val BootPrefsName = "app_proxy_boot"
    private const val BootVaultDomain = "proxy_boot"
    private const val KeyHasConfig = "has_config"
    private const val KeyUseTunnel = "use_tunnel"
    private const val KeyEverything = "everything"
    private const val KeyType = "type"
    private const val KeyHost = "host"
    private const val KeyPort = "port"
    private const val KeyUser = "user"
    private const val KeyPass = "pass"
    private const val KeySecret = "secret"

    private fun isLocalHost(host: String): Boolean {
        val h = host.trim('[', ']').lowercase()
        return h == "localhost" || h.endsWith(".local") || h == "::1" || h.startsWith("fe80:") || h.startsWith("fd") && ':' in h ||
            privateIpv4.containsMatchIn(h)
    }

    /** built-in encrypted tunnel config when server endpoint is built in and the user entered a key */
    fun builtInTunnelConfig(secret: String, everything: Boolean = true): ProxyConfig? {
        val cleaned = secret.trim().take(GeneTunnelProxy.MAX_KEY_LENGTH)
        if (!GeneTunnelProxy.isServerConfigured || cleaned.isEmpty()) return null
        return ProxyConfig(
            type = Proxy.Type.HTTP,
            address = InetSocketAddress.createUnresolved("127.0.0.1", 0),
            username = "",
            password = "",
            everything = everything,
            useBuiltInTunnel = true,
            tunnelSecret = cleaned,
        )
    }

    /** what the settings say, with or without the switch on, falling back to the built-in tunnel when a key is entered */
    fun configFrom(settings: Preferences, requireEnabled: Boolean = true): ProxyConfig? {
        val everything = settings[ProxyAllKey] ?: true
        val customAddress = parseAddress(settings[ProxyUrlKey].orEmpty())
        if (customAddress != null) {
            if (requireEnabled && settings[ProxyEnabledKey] != true) return null
            return ProxyConfig(
                type = settings[ProxyTypeKey].toEnum(defaultValue = Proxy.Type.HTTP),
                address = customAddress,
                username = settings[ProxyUsernameKey].orEmpty(),
                password = settings[ProxyPasswordKey].orEmpty(),
                everything = everything,
            )
        }
        val key = settings[GeneTunnelKey].orEmpty().trim().take(GeneTunnelProxy.MAX_KEY_LENGTH)
        if (GeneTunnelProxy.isServerConfigured && key.isNotEmpty()) {
            if (requireEnabled && settings[ProxyEnabledKey] == false) return null
            return builtInTunnelConfig(key, everything)
        }
        return null
    }

    /** sends youtube through config, or straight out when it's null, false when nothing changed */
    fun apply(config: ProxyConfig?): Boolean {
        installed
        if (config == current) return false
        val effectiveProxy = if (config?.useBuiltInTunnel == true) {
            HttpAuthProxyRelay.stop()
            CatalogBackend.proxyAuth = null
            useSocksLogin(null)
            GeneTunnelProxy.setSecret(config.tunnelSecret)
            GeneTunnelProxy.ensureStarted()?.let { Proxy(Proxy.Type.HTTP, it) }
        } else if (config != null && config.type == Proxy.Type.HTTP && config.hasLogin) {
            GeneTunnelProxy.setSecret("")
            GeneTunnelProxy.stop()
            CatalogBackend.proxyAuth = Credentials.basic(config.username, config.password)
            useSocksLogin(null)
            HttpAuthProxyRelay.ensureStarted(config)?.let { Proxy(Proxy.Type.HTTP, it) }
                ?: Proxy(config.type, config.address)
        } else {
            GeneTunnelProxy.setSecret("")
            GeneTunnelProxy.stop()
            HttpAuthProxyRelay.stop()
            CatalogBackend.proxyAuth = null
            useSocksLogin(config)
            config?.let { Proxy(it.type, it.address) }
        }
        CatalogBackend.proxy = effectiveProxy
        current = config
        saveBootCache(config)
        connectionPool.evictAll()
        return true
    }

    /** reads "1.2.3.4:8080", "proxy.example.com:1080" or "[2001:db8::1]:3128", skipping a pasted scheme or login in front */
    fun parseAddress(text: String): InetSocketAddress? {
        val hostPort = text.trim().substringAfter("://").substringAfterLast('@').trimEnd('/')
        val port = hostPort.substringAfterLast(':', "").toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
        val host = if (hostPort.startsWith("[")) {
            hostPort.substringAfter('[').substringBefore(']')
        } else {
            hostPort.substringBeforeLast(':')
        }
        if (host.isBlank()) return null
        // unresolved: the proxy's name is looked up when connecting, never here on the main thread
        return InetSocketAddress.createUnresolved(host, port)
    }

    /** the address as people write it, an ipv6 host in brackets so its port stays readable */
    fun addressLabel(address: InetSocketAddress): String =
        if (':' in address.hostString) "[${address.hostString}]:${address.port}" else "${address.hostString}:${address.port}"

    /** asks youtube for an empty page through config, how many ms it took or why it failed */
    suspend fun check(config: ProxyConfig): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val targetProxy = if (config.useBuiltInTunnel) {
                GeneTunnelProxy.setSecret(config.tunnelSecret)
                val localAddr = GeneTunnelProxy.ensureStarted()
                    ?: throw IOException("Built-in tunnel unavailable")
                useSocksLogin(null)
                Proxy(Proxy.Type.HTTP, localAddr)
            } else {
                useSocksLogin(config)
                Proxy(config.type, config.address)
            }
            val client = sharedClient.newBuilder()
                .proxy(targetProxy)
                .proxyAuthenticator { _, response ->
                    if (config.useBuiltInTunnel || config.type != Proxy.Type.HTTP || !config.hasLogin || response.request.header(ProxyAuthHeader) != null) {
                        null
                    } else {
                        response.request.newBuilder().header(ProxyAuthHeader, Credentials.basic(config.username, config.password)).build()
                    }
                }
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val started = System.nanoTime()
            client.newCall(Request.Builder().url("https://connectivitycheck.gstatic.com/generate_204").build()).execute().use { response ->
                if (!response.isSuccessful) throw ProxyRefusedException(response.code)
            }
            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
        }
    }

    /** what one service answered through the proxy: a code means the tunnel works, no code means it never got through */
    data class SiteCheck(val name: String, val millis: Long?, val code: Int?, val problem: String?)

    // the places the app talks to: any answer at all (even a 404) proves the proxy lets the connection through
    private val sites = listOf(
        "YouTube Music" to "https://music.youtube.com/",
        "YouTube audio" to "https://redirector.googlevideo.com/",
        "SoundCloud" to "https://api-v2.soundcloud.com/",
        "Apple Music" to "https://amp-api.music.apple.com/",
    )

    /** asks each service in [sites] through the proxy at once, so it shows which ones get through and which don't */
    suspend fun checkSites(config: ProxyConfig): List<SiteCheck> = withContext(Dispatchers.IO) {
        val targetProxy = if (config.useBuiltInTunnel) {
            GeneTunnelProxy.setSecret(config.tunnelSecret)
            val localAddr = GeneTunnelProxy.ensureStarted()
            useSocksLogin(null)
            localAddr?.let { Proxy(Proxy.Type.HTTP, it) }
        } else {
            useSocksLogin(config)
            Proxy(config.type, config.address)
        }
        if (targetProxy == null) {
            return@withContext sites.map { (name, _) -> SiteCheck(name, null, null, "tunnel unavailable") }
        }
        val client = OkHttpClient.Builder()
            .proxy(targetProxy)
            .proxyAuthenticator { _, response ->
                if (config.useBuiltInTunnel || config.type != Proxy.Type.HTTP || !config.hasLogin || response.request.header(ProxyAuthHeader) != null) {
                    null
                } else {
                    response.request.newBuilder().header(ProxyAuthHeader, Credentials.basic(config.username, config.password)).build()
                }
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        sites.map { (name, url) ->
            async {
                val started = System.nanoTime()
                runCatching {
                    client.newCall(Request.Builder().url(url).build()).execute().use { it.code }
                }.fold(
                    onSuccess = { SiteCheck(name, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started), it, null) },
                    onFailure = { SiteCheck(name, null, null, it.javaClass.simpleName.removeSuffix("Exception").ifBlank { "error" }) },
                )
            }
        }.awaitAll()
    }

    // socks has no header for a login so java asks this one global authenticator instead, strictly scoped to proxy challenges matching the configured socks host and port so credentials never leak to http 401 servers
    private fun useSocksLogin(config: ProxyConfig?) {
        val login = config?.takeIf { it.type == Proxy.Type.SOCKS && it.hasLogin }
        Authenticator.setDefault(
            login?.let { cfg ->
                val expectedHost = cfg.address.hostString
                val expectedPort = cfg.address.port
                object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication? {
                        // the JDK asks for a SOCKS login as a SERVER-type request with the protocol "SOCKS5", not as a PROXY one,
                        // so refusing everything but PROXY made every SOCKS proxy with a login fail; HTTP 401 servers stay refused
                        val isSocks = requestingProtocol?.startsWith("SOCKS", ignoreCase = true) == true
                        if (requestorType != RequestorType.PROXY && !isSocks) return null
                        if (requestingPort != expectedPort) return null
                        val hostMatches = requestingHost?.equals(expectedHost, ignoreCase = true) == true ||
                            requestingSite?.hostAddress?.equals(expectedHost, ignoreCase = true) == true
                        if (!hostMatches) return null
                        return PasswordAuthentication(cfg.username, cfg.password.toCharArray())
                    }
                }
            },
        )
    }
}

private const val ProxyAuthHeader = "Proxy-Authorization"

// the proxy or youtube answered the check with an error code, 407 means the proxy wants a sign-in
class ProxyRefusedException(val code: Int) : IOException("HTTP $code")

/** sends this client through the proxy from settings, read on every request */
fun OkHttpClient.Builder.followAppProxy(): OkHttpClient.Builder =
    proxySelector(AppProxy.selector)
        .proxyAuthenticator { _, response ->
            val auth = CatalogBackend.proxyAuth
            // already sent once and still refused, asking again would only loop
            if (auth == null || response.request.header(ProxyAuthHeader) != null) {
                null
            } else {
                response.request.newBuilder().header(ProxyAuthHeader, auth).build()
            }
        }
        .dispatcher(AppProxy.dispatcher)
        .connectionPool(AppProxy.connectionPool)

/**
 * Local loopback HTTP proxy that injects `Proxy-Authorization` when forwarding to an
 * authenticated upstream HTTP proxy, so packed/sandboxed OkHttp clients work without a custom ProxyAuthenticator.
 */
private object HttpAuthProxyRelay {
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val SOCKET_TIMEOUT_MS = 60_000
    private const val MAX_HEADER_BYTES = 16 * 1024

    private val lock = Any()
    private val executor = Executors.newCachedThreadPool { r ->
        Thread(r, "HttpAuthProxyRelay").apply { isDaemon = true }
    }

    @Volatile private var serverSocket: ServerSocket? = null
    @Volatile private var localAddress: InetSocketAddress? = null
    @Volatile private var targetHost: String = ""
    @Volatile private var targetPort: Int = 0
    @Volatile private var authHeaderValue: String = ""

    fun currentAddress(): InetSocketAddress? {
        val s = serverSocket
        val a = localAddress
        return if (s != null && !s.isClosed && a != null) a else null
    }

    fun ensureStarted(config: ProxyConfig): InetSocketAddress? {
        val nextHost = config.address.hostString
        val nextPort = config.address.port
        val nextAuth = Credentials.basic(config.username, config.password)
        targetHost = nextHost
        targetPort = nextPort
        authHeaderValue = nextAuth
        currentAddress()?.let { return it }
        synchronized(lock) {
            currentAddress()?.let { return it }
            return runCatching {
                val loopback = InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))
                val server = ServerSocket(0, 32, loopback)
                val addr = InetSocketAddress(loopback, server.localPort)
                serverSocket = server
                localAddress = addr
                Thread({ acceptLoop(server) }, "HttpAuthProxyRelay-accept").apply {
                    isDaemon = true
                    start()
                }
                addr
            }.getOrNull()
        }
    }

    fun stop() {
        synchronized(lock) {
            runCatching { serverSocket?.close() }
            serverSocket = null
            localAddress = null
        }
    }

    private fun acceptLoop(server: ServerSocket) {
        while (!server.isClosed) {
            val client = try {
                server.accept()
            } catch (_: IOException) {
                break
            }
            executor.execute { handleClient(client) }
        }
    }

    private fun handleClient(local: Socket) {
        var remote: Socket? = null
        try {
            local.tcpNoDelay = true
            local.soTimeout = SOCKET_TIMEOUT_MS
            val localIn = BufferedInputStream(local.getInputStream(), 16384)
            val localOut = local.getOutputStream()
            val headerBytes = readHeaderBlock(localIn) ?: return
            val lines = headerBytes.toString(Charsets.ISO_8859_1).split("\r\n")
            val requestLine = lines.firstOrNull().orEmpty()
            if (requestLine.isBlank()) return

            val upstreamHost = targetHost
            val upstreamPort = targetPort
            val auth = authHeaderValue
            if (upstreamHost.isBlank() || upstreamPort !in 1..65535) return

            remote = Socket(Proxy.NO_PROXY).apply {
                connect(InetSocketAddress(upstreamHost, upstreamPort), CONNECT_TIMEOUT_MS)
                tcpNoDelay = true
                soTimeout = SOCKET_TIMEOUT_MS
            }
            val remoteOut = remote.getOutputStream()
            val remoteIn = remote.getInputStream()

            val sb = StringBuilder()
            sb.append(requestLine).append("\r\n")
            for (line in lines.drop(1)) {
                if (line.isEmpty()) continue
                if (line.startsWith("Proxy-Authorization:", ignoreCase = true)) continue
                sb.append(line).append("\r\n")
            }
            if (auth.isNotEmpty()) sb.append("Proxy-Authorization: ").append(auth).append("\r\n")
            sb.append("\r\n")
            remoteOut.write(sb.toString().toByteArray(Charsets.ISO_8859_1))
            remoteOut.flush()

            relayBidirectional(local, localIn, localOut, remote, remoteIn, remoteOut)
        } catch (_: Exception) {
            runCatching {
                if (!local.isClosed && !local.isOutputShutdown) {
                    local.getOutputStream().write("HTTP/1.1 502 Bad Gateway\r\nConnection: close\r\n\r\n".toByteArray())
                }
            }
        } finally {
            runCatching { remote?.close() }
            runCatching { local.close() }
        }
    }

    private fun relayBidirectional(
        a: Socket,
        aIn: InputStream,
        aOut: OutputStream,
        b: Socket,
        bIn: InputStream,
        bOut: OutputStream,
    ) {
        val done = AtomicBoolean(false)
        val downstream = executor.submit {
            try {
                copyStream(bIn, aOut)
                runCatching { a.shutdownOutput() }
            } catch (_: IOException) {
                done.set(true)
                runCatching { a.close() }
            }
        }
        try {
            copyStream(aIn, bOut)
            runCatching { b.shutdownOutput() }
        } catch (_: IOException) {
            done.set(true)
            runCatching { b.close() }
        } finally {
            runCatching { downstream.get() }
        }
    }

    private fun copyStream(input: InputStream, output: OutputStream) {
        val buf = ByteArray(16384)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            if (n > 0) {
                output.write(buf, 0, n)
                output.flush()
            }
        }
    }

    private fun readHeaderBlock(input: InputStream): ByteArray? {
        val out = ByteArrayOutputStream(512)
        var state = 0
        while (out.size() < MAX_HEADER_BYTES) {
            val b = input.read()
            if (b == -1) return null
            out.write(b)
            state = when {
                state == 0 && b == '\r'.code -> 1
                state == 1 && b == '\n'.code -> 2
                state == 2 && b == '\r'.code -> 3
                state == 3 && b == '\n'.code -> return out.toByteArray()
                b == '\r'.code -> 1
                else -> 0
            }
        }
        throw IOException("HTTP header too large")
    }
}
