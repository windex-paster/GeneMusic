package com.mochyy.mochymusic.modules.security

import com.mochyy.mochymusic.module.MatchedTrack
import com.mochyy.mochymusic.module.SourceStream
import com.mochyy.mochymusic.module.StreamFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class OwnModuleFileTest {
    private val root = createTempDirectory("module_data").toFile().also { ModuleUrlGuard.moduleDataRoot = it }
    private val deezerFile = File(root, "deezer/deezer_audio/1.mp3").apply { parentFile!!.mkdirs(); writeBytes(byteArrayOf(1, 2, 3)) }
    private val otherFile = File(root, "other/secret.txt").apply { parentFile!!.mkdirs(); writeText("x") }

    private fun stream(url: String) = SourceStream(url, StreamFormat.Progressive, mapOf("Cookie" to "a=b"), null, "Deezer", "MP3 320",
        MatchedTrack("1", "t", "a", null, null, 1f))

    @Test fun `a module's own file plays, without headers`() {
        val safe = ModuleUrlGuard.sanitizeStream(stream("file://" + deezerFile.absolutePath), "deezer")
        assertNotNull(safe)
        assertEquals(emptyMap<String, String>(), safe!!.headers)
    }

    @Test fun `another module's file is refused`() =
        assertNull(ModuleUrlGuard.sanitizeStream(stream("file://" + otherFile.absolutePath), "deezer"))

    @Test fun `climbing out of the folder is refused`() =
        assertNull(ModuleUrlGuard.sanitizeStream(stream("file://" + root.absolutePath + "/deezer/../other/secret.txt"), "deezer"))

    @Test fun `a file without the module id is refused, as before`() =
        assertNull(ModuleUrlGuard.sanitizeStream(stream("file://" + deezerFile.absolutePath)))

    @Test fun `a missing file is refused`() =
        assertNull(ModuleUrlGuard.sanitizeStream(stream("file://" + root.absolutePath + "/deezer/nope.mp3"), "deezer"))

    @Test fun `https still goes through the old check`() {
        assertNotNull(ModuleUrlGuard.sanitizeStream(stream("https://cdn.example.com/a.mp3"), "deezer"))
        assertNull(ModuleUrlGuard.sanitizeStream(stream("http://127.0.0.1/a.mp3"), "deezer"))
    }
}
