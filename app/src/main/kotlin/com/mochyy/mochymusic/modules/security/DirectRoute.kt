package com.mochyy.mochymusic.modules.security

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import timber.log.Timber
import java.io.IOException
import java.net.InetAddress
import java.net.Proxy
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * A way around the phone's VPN for the services that only answer at home.
 *
 * Yandex Music answers 451 to anyone whose address isn't Russian, so with a VPN on, the wave and everything else
 * from it stops for people who are in Russia. While a VPN is up this sends such a module's calls straight over the
 * Wi-Fi or mobile network underneath it instead. Android only lets an app do that when the VPN allows apps to go
 * around it; when it doesn't, the first try fails at once, is remembered for a while, and calls go through the VPN
 * as before.
 */
internal object DirectRoute {
    private const val Tag = "DirectRoute"

    /** modules whose service only works from inside its own country */
    val HomeOnlyModules = setOf("yandex")

    /** how long a network that refused to be used directly is left alone before trying again */
    private const val RefusedForMs = 5 * 60_000L

    // one direct client per base client (the modules' sandbox, the player's), each tied to the network it was made for
    private val cached = java.util.concurrent.ConcurrentHashMap<OkHttpClient, Pair<Network, OkHttpClient>>()
    @Volatile private var refused: Pair<Network, Long>? = null

    /** the network under the VPN, null when there's no VPN up or nothing under it */
    fun underlying(context: Context): Network? {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val active = cm.activeNetwork ?: return null
        val activeCaps = cm.getNetworkCapabilities(active) ?: return null
        if (!activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return null
        @Suppress("DEPRECATION")
        val candidates = cm.allNetworks.mapNotNull { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@mapNotNull null
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return@mapNotNull null
            if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return@mapNotNull null
            network to caps
        }
        // a checked network first, Wi-Fi or ethernet before mobile data
        return candidates.sortedWith(
            compareByDescending<Pair<Network, NetworkCapabilities>> { it.second.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) }
                .thenByDescending { it.second.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || it.second.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) },
        ).firstOrNull()?.first
    }

    /**
     * a client like [sandboxed] whose sockets and lookups go over the network under the VPN, with no app proxy;
     * null when there's no VPN, nothing under it, or it refused us a moment ago
     */
    fun client(context: Context, sandboxed: OkHttpClient): OkHttpClient? {
        val network = underlying(context) ?: return null
        refused?.let { (net, at) ->
            if (net == network && System.currentTimeMillis() - at < RefusedForMs) return null
        }
        cached[sandboxed]?.let { (net, client) -> if (net == network) return client }
        val dns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
            if (!ModuleUrlGuard.isSafeHostName(hostname)) throw UnknownHostException("lol blocked host: $hostname")
            val resolved = try {
                network.getAllByName(hostname).toList()
            } catch (e: SecurityException) {
                throw UnknownHostException("the network under the VPN refused a lookup").apply { initCause(e) }
            }
            if (resolved.isEmpty() || resolved.any(ModuleUrlGuard::isBlockedAddress)) {
                throw UnknownHostException("lol blocked address for $hostname")
            }
            return resolved
            }
        }
        val client = sandboxed.newBuilder()
            .proxy(Proxy.NO_PROXY)
            .socketFactory(network.socketFactory)
            .dns(dns)
            // its own pool, so a connection made over the VPN is never handed to a call that has to avoid it
            .connectionPool(ConnectionPool(2, 1, TimeUnit.MINUTES))
            .connectTimeout(6, TimeUnit.SECONDS)
            .build()
        cached[sandboxed] = network to client
        return client
    }

    /** the network under the VPN wouldn't take our sockets (the VPN doesn't let apps around it): stop trying for a while */
    fun markRefused(context: Context, cause: Throwable) {
        val network = underlying(context) ?: return
        Timber.tag(Tag).w(cause, "can't go around the VPN, using it as before")
        refused = network to System.currentTimeMillis()
        cached.clear()
    }

    /**
     * For the player's client: Yandex's audio files are fetched around the VPN as well, so a track the wave found
     * also plays. Every other host (YouTube, SoundCloud and the rest) goes through the VPN exactly as before.
     * [base] is a client without this interceptor, the direct one is built from it.
     */
    fun interceptor(context: Context, base: () -> OkHttpClient): Interceptor = Interceptor { chain ->
        val request = chain.request()
        if (!com.mochyy.mochymusic.utils.AppProxy.isYandexHost(request.url.host)) return@Interceptor chain.proceed(request)
        val direct = client(context, base()) ?: return@Interceptor chain.proceed(request)
        try {
            direct.newCall(request).execute()
        } catch (e: IOException) {
            if (chain.call().isCanceled()) throw e
            markRefused(context, e)
            chain.proceed(request)
        } catch (e: SecurityException) {
            markRefused(context, e)
            chain.proceed(request)
        }
    }

    /**
     * runs [request] for a home-only module around the VPN when it can, and through the usual route otherwise or
     * when going around fails before an answer comes back
     */
    fun <T> run(context: Context, moduleId: String, sandboxed: OkHttpClient, request: (OkHttpClient) -> T): T {
        if (moduleId !in HomeOnlyModules) return request(sandboxed)
        val direct = client(context, sandboxed) ?: return request(sandboxed)
        return try {
            request(direct)
        } catch (e: IOException) {
            markRefused(context, e)
            request(sandboxed)
        } catch (e: SecurityException) {
            markRefused(context, e)
            request(sandboxed)
        }
    }
}
