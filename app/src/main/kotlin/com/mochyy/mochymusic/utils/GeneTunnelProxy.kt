package com.mochyy.mochymusic.utils

import com.mochyy.mochymusic.BuildConfig
import timber.log.Timber
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ServerSocket
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Local loopback HTTP proxy that tunnels traffic to the configured GeneTunnel server
 * over an authenticated AES-256-GCM encrypted HTTP Upgrade stream so neither HTTP CONNECT
 * headers nor target TLS SNI (youtube.com / googlevideo.com) appear in plaintext on the wire.
 */
object GeneTunnelProxy {
    const val MAX_KEY_LENGTH = 16
    private const val MAX_FRAME_LEN = 16384
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val SOCKET_TIMEOUT_MS = 90_000
    private const val MAX_HEADER_BYTES = 16 * 1024

    val isServerConfigured: Boolean
        get() = BuildConfig.GENE_TUNNEL_HOST.isNotBlank() &&
            BuildConfig.GENE_TUNNEL_PORT in 1..65535

    fun isTunnelHost(host: String): Boolean =
        isServerConfigured && host.trim('[', ']').equals(BuildConfig.GENE_TUNNEL_HOST, ignoreCase = true)

    private val lock = Any()
    private val random = SecureRandom()

    @Volatile
    private var currentMasterKey: ByteArray? = null

    fun setSecret(secret: String) {
        val cleaned = secret.trim().take(MAX_KEY_LENGTH)
        currentMasterKey = if (cleaned.isEmpty()) {
            null
        } else {
            MessageDigest.getInstance("SHA-256").digest(cleaned.toByteArray(Charsets.UTF_8))
        }
    }

    private val executor = Executors.newCachedThreadPool { runnable ->
        Thread(runnable, "GeneTunnel-conn").apply { isDaemon = true }
    }

    @Volatile
    private var serverSocket: ServerSocket? = null

    @Volatile
    private var localAddress: InetSocketAddress? = null

    fun currentAddress(): InetSocketAddress? {
        val sock = serverSocket
        val addr = localAddress
        return if (sock != null && !sock.isClosed && addr != null) addr else null
    }

    fun ensureStarted(): InetSocketAddress? {
        if (!isServerConfigured || currentMasterKey == null) return null
        currentAddress()?.let { return it }
        synchronized(lock) {
            currentAddress()?.let { return it }
            return runCatching {
                val loopback = InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))
                val server = ServerSocket(0, 64, loopback)
                val addr = InetSocketAddress(loopback, server.localPort)
                serverSocket = server
                localAddress = addr
                Thread({ acceptLoop(server) }, "GeneTunnel-accept").apply {
                    isDaemon = true
                    start()
                }
                Timber.i("GeneTunnelProxy listening on 127.0.0.1:${server.localPort}")
                addr
            }.onFailure {
                Timber.e(it, "Failed to start GeneTunnelProxy")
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
            executor.execute { handleLocalClient(client) }
        }
    }

    private fun handleLocalClient(local: Socket) {
        var remote: Socket? = null
        try {
            local.tcpNoDelay = true
            local.soTimeout = SOCKET_TIMEOUT_MS
            val localIn = BufferedInputStream(local.getInputStream(), 16384)
            val localOut = local.getOutputStream()

            val headerBytes = readHttpHeaderBlock(localIn) ?: return
            val headerText = headerBytes.toString(Charsets.ISO_8859_1)
            val lines = headerText.split("\r\n")
            val requestLine = lines.firstOrNull().orEmpty()
            val parts = requestLine.split(' ')
            if (parts.size < 3) {
                localOut.write("HTTP/1.1 400 Bad Request\r\nConnection: close\r\n\r\n".toByteArray())
                localOut.flush()
                return
            }

            val method = parts[0].uppercase()
            val targetUri = parts[1]
            val httpVersion = parts[2]

            val targetAuthority: String
            val initialForwardBytes: ByteArray?
            if (method == "CONNECT") {
                targetAuthority = if (':' in targetUri) targetUri else "$targetUri:443"
                initialForwardBytes = null
            } else {
                val parsed = parseHttpProxyRequest(method, targetUri, httpVersion, lines.drop(1))
                    ?: run {
                        localOut.write("HTTP/1.1 400 Bad Request\r\nConnection: close\r\n\r\n".toByteArray())
                        localOut.flush()
                        return
                    }
                targetAuthority = parsed.first
                initialForwardBytes = parsed.second
            }

            val tunnel = openTunnel(targetAuthority)
            remote = tunnel.socket

            if (method == "CONNECT") {
                localOut.write("HTTP/1.1 200 Connection Established\r\n\r\n".toByteArray())
                localOut.flush()
            } else if (initialForwardBytes != null) {
                tunnel.writePlain(initialForwardBytes, 0, initialForwardBytes.size)
            }

            relayBidirectional(local, localIn, localOut, tunnel)
        } catch (e: IOException) {
            Timber.d(e, "GeneTunnelProxy session ended")
            runCatching {
                if (!local.isClosed && !local.isOutputShutdown) {
                    local.getOutputStream().write("HTTP/1.1 502 Bad Gateway\r\nConnection: close\r\n\r\n".toByteArray())
                }
            }
        } catch (e: Exception) {
            Timber.w(e, "GeneTunnelProxy error")
        } finally {
            runCatching { remote?.close() }
            runCatching { local.close() }
        }
    }

    private fun parseHttpProxyRequest(
        method: String,
        rawUrl: String,
        httpVersion: String,
        headerLines: List<String>,
    ): Pair<String, ByteArray>? {
        val uri = runCatching { java.net.URI(rawUrl) }.getOrNull() ?: return null
        val host = uri.host ?: return null
        val port = if (uri.port > 0) uri.port else if (uri.scheme.equals("https", true)) 443 else 80
        val path = buildString {
            append(uri.rawPath?.takeIf { it.isNotEmpty() } ?: "/")
            uri.rawQuery?.let { append('?').append(it) }
        }
        val authority = if (':' in host) "[$host]:$port" else "$host:$port"
        val hostHeader = if ((port == 80 && uri.scheme.equals("http", true)) || (port == 443 && uri.scheme.equals("https", true))) {
            host
        } else {
            authority
        }
        val sb = StringBuilder()
        sb.append(method).append(' ').append(path).append(' ').append(httpVersion).append("\r\n")
        var hasHost = false
        for (line in headerLines) {
            if (line.isEmpty()) continue
            val lower = line.lowercase()
            if (lower.startsWith("proxy-authorization:") || lower.startsWith("proxy-connection:")) continue
            if (lower.startsWith("host:")) hasHost = true
            sb.append(line).append("\r\n")
        }
        if (!hasHost) sb.append("Host: ").append(hostHeader).append("\r\n")
        sb.append("\r\n")
        return authority to sb.toString().toByteArray(Charsets.ISO_8859_1)
    }

    private fun openTunnel(targetAuthority: String): TunnelSession {
        val masterKey = currentMasterKey ?: throw IOException("GeneTunnel key is not set")
        val remoteHost = BuildConfig.GENE_TUNNEL_HOST
        val remotePort = BuildConfig.GENE_TUNNEL_PORT
        // Proxy.NO_PROXY avoids recursing into AppProxy's process-wide default ProxySelector
        val remote = Socket(Proxy.NO_PROXY)
        remote.connect(InetSocketAddress(remoteHost, remotePort), CONNECT_TIMEOUT_MS)
        remote.tcpNoDelay = true
        remote.soTimeout = SOCKET_TIMEOUT_MS

        val clientSalt = ByteArray(16).also { random.nextBytes(it) }
        val clientSaltHex = clientSalt.toHex()
        val timestamp = (System.currentTimeMillis() / 1000L).toString()
        val authHex = hmacSha256Hex(masterKey, "$clientSaltHex:$timestamp")

        val req = buildString {
            append("GET /stream HTTP/1.1\r\n")
            append("Host: ").append(remoteHost).append(':').append(remotePort).append("\r\n")
            append("Upgrade: websocket\r\n")
            append("Connection: Upgrade\r\n")
            append("X-Client-Salt: ").append(clientSaltHex).append("\r\n")
            append("X-Timestamp: ").append(timestamp).append("\r\n")
            append("X-Auth: ").append(authHex).append("\r\n")
            append("\r\n")
        }
        val remoteOut = remote.getOutputStream()
        remoteOut.write(req.toByteArray(Charsets.ISO_8859_1))
        remoteOut.flush()

        val remoteIn = BufferedInputStream(remote.getInputStream(), 32768)
        val respHeaders = readHttpHeaderBlock(remoteIn)?.toString(Charsets.ISO_8859_1)
            ?: throw IOException("Tunnel closed during upgrade")
        val respLines = respHeaders.split("\r\n")
        val statusLine = respLines.firstOrNull().orEmpty()
        if (!statusLine.startsWith("HTTP/1.1 101")) {
            throw IOException("Tunnel upgrade rejected: $statusLine")
        }
        val serverSaltHex = respLines
            .firstOrNull { it.startsWith("X-Server-Salt:", ignoreCase = true) }
            ?.substringAfter(':')
            ?.trim()
            ?: throw IOException("Missing X-Server-Salt header")
        val serverSalt = hexToBytes(serverSaltHex)

        val keyC2S = SecretKeySpec(sha256(masterKey, clientSalt, serverSalt, "c2s".toByteArray()), "AES")
        val keyS2C = SecretKeySpec(sha256(masterKey, clientSalt, serverSalt, "s2c".toByteArray()), "AES")
        val ivC2S = sha256(masterKey, clientSalt, serverSalt, "iv-c2s".toByteArray()).copyOfRange(0, 4)
        val ivS2C = sha256(masterKey, clientSalt, serverSalt, "iv-s2c".toByteArray()).copyOfRange(0, 4)

        val session = TunnelSession(
            socket = remote,
            input = DataInputStream(remoteIn),
            output = remoteOut,
            keyC2S = keyC2S,
            keyS2C = keyS2C,
            ivC2S = ivC2S,
            ivS2C = ivS2C,
        )

        val targetBytes = targetAuthority.toByteArray(Charsets.UTF_8)
        session.writePlain(targetBytes, 0, targetBytes.size)
        val ack = session.readPlain() ?: throw IOException("Tunnel closed waiting for connect ack")
        if (ack.isEmpty() || ack[0] != 0.toByte()) {
            val msg = if (ack.size > 1) String(ack, 1, ack.size - 1, Charsets.UTF_8) else "Target rejected"
            throw IOException("Tunnel target failed: $msg")
        }
        return session
    }

    private fun relayBidirectional(
        local: Socket,
        localIn: InputStream,
        localOut: OutputStream,
        tunnel: TunnelSession,
    ) {
        val done = AtomicBoolean(false)
        val downloadFuture = executor.submit {
            var failed = false
            try {
                while (!done.get()) {
                    val plain = tunnel.readPlain() ?: break
                    if (plain.isEmpty()) break
                    localOut.write(plain)
                    localOut.flush()
                }
            } catch (_: IOException) {
                failed = true
            } finally {
                if (failed) {
                    done.set(true)
                    runCatching { local.close() }
                } else {
                    runCatching { local.shutdownOutput() }
                }
            }
        }

        try {
            val buf = ByteArray(MAX_FRAME_LEN)
            while (!done.get()) {
                val n = localIn.read(buf)
                if (n < 0) {
                    runCatching { tunnel.writeEof() }
                    break
                }
                if (n > 0) {
                    tunnel.writePlain(buf, 0, n)
                }
            }
        } catch (_: IOException) {
            done.set(true)
            runCatching { tunnel.socket.close() }
        } finally {
            runCatching { downloadFuture.get() }
            done.set(true)
        }
    }

    private class TunnelSession(
        val socket: Socket,
        private val input: DataInputStream,
        private val output: OutputStream,
        private val keyC2S: SecretKeySpec,
        private val keyS2C: SecretKeySpec,
        private val ivC2S: ByteArray,
        private val ivS2C: ByteArray,
    ) {
        private var txSeq = 0L
        private var rxSeq = 0L

        @Synchronized
        fun writePlain(data: ByteArray, offset: Int, length: Int) {
            var pos = offset
            val end = offset + length
            while (pos < end) {
                val chunkLen = minOf(MAX_FRAME_LEN, end - pos)
                writeFrame(data, pos, chunkLen)
                pos += chunkLen
            }
            output.flush()
        }

        @Synchronized
        fun writeEof() {
            writeFrame(ByteArray(0), 0, 0)
            output.flush()
        }

        private fun writeFrame(data: ByteArray, offset: Int, len: Int) {
            val lenHeader = byteArrayOf(((len ushr 8) and 0xFF).toByte(), (len and 0xFF).toByte())
            val nonce = makeNonce(ivC2S, txSeq++)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, keyC2S, GCMParameterSpec(128, nonce))
            cipher.updateAAD(lenHeader)
            val encrypted = cipher.doFinal(data, offset, len)
            output.write(lenHeader)
            output.write(encrypted)
        }

        fun readPlain(): ByteArray? {
            val lenHeader = ByteArray(2)
            try {
                input.readFully(lenHeader)
            } catch (_: EOFException) {
                return null
            }
            val frameLen = ((lenHeader[0].toInt() and 0xFF) shl 8) or (lenHeader[1].toInt() and 0xFF)
            if (frameLen > MAX_FRAME_LEN) throw IOException("Frame too large: $frameLen")
            val ctAndTag = ByteArray(frameLen + 16)
            input.readFully(ctAndTag)
            val nonce = makeNonce(ivS2C, rxSeq++)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keyS2C, GCMParameterSpec(128, nonce))
            cipher.updateAAD(lenHeader)
            return try {
                cipher.doFinal(ctAndTag)
            } catch (e: Exception) {
                throw IOException("Frame authentication failed", e)
            }
        }
    }

    private fun readHttpHeaderBlock(input: InputStream): ByteArray? {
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

    private fun makeNonce(prefix4: ByteArray, seq: Long): ByteArray {
        val nonce = ByteArray(12)
        System.arraycopy(prefix4, 0, nonce, 0, 4)
        for (i in 0 until 8) {
            nonce[4 + i] = ((seq ushr (56 - i * 8)) and 0xFF).toByte()
        }
        return nonce
    }

    private fun sha256(vararg parts: ByteArray): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        for (part in parts) md.update(part)
        return md.digest()
    }

    private fun hmacSha256Hex(key: ByteArray, message: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(message.toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun ByteArray.toHex(): String = buildString(size * 2) {
        for (b in this@toHex) {
            val v = b.toInt() and 0xFF
            append(HEX_CHARS[v ushr 4])
            append(HEX_CHARS[v and 0x0F])
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        if (hex.length % 2 != 0) throw IOException("Invalid hex length")
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            if (hi < 0 || lo < 0) throw IOException("Invalid hex char")
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }

    private val HEX_CHARS = "0123456789abcdef".toCharArray()
}
