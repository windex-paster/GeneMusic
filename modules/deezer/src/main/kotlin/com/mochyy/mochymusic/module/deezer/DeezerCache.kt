package com.mochyy.mochymusic.module.deezer

import java.io.File

/**
 * Disk cache for decrypted Deezer tracks, in the folder Mochy gives this module
 * ([com.mochyy.mochymusic.module.ModuleHost.folder], `files/module_data/deezer` in the app).
 *
 * Keyed by track id and format (`3135556_mp3_320.mp3`, `3135556_flac.flac`), so a replay or a
 * seek back doesn't download and decrypt again, and an MP3 128 kept from a weaker moment is never
 * taken for the MP3 320 the chip asks for (both used to be `3135556.mp3`).
 * Kept under [maxBytes] by dropping the least recently used files.
 */
class DeezerCache(root: File, private val maxBytes: Long = DEFAULT_MAX_BYTES) {

    val dir: File = File(root, DIR_NAME)

    /**
     * Writes decrypted bytes and returns the file. Written to a temp name first and renamed, so a
     * half-written file is never mistaken for a cached track.
     */
    fun writeTrack(trackId: Long, data: ByteArray, quality: DeezerApi.Quality): File =
        writeTrack(trackId, quality) { it.write(data) }

    /**
     * The same, with the bytes written by [write] as they come (the download, decrypted piece by
     * piece). When [write] throws, the half-written temp file is removed and nothing is cached.
     */
    fun writeTrack(trackId: Long, quality: DeezerApi.Quality, write: (java.io.OutputStream) -> Unit): File {
        dir.mkdirs()
        val file = fileFor(trackId, quality)
        // a name of its own per write: the player and a download can fetch the same song at once
        val temp = File.createTempFile("${file.name}.", ".part", dir)
        try {
            temp.outputStream().buffered().use(write)
        } catch (e: Throwable) {
            temp.delete()
            throw e
        }
        if (!temp.renameTo(file)) {
            file.delete()
            if (!temp.renameTo(file)) {
                temp.delete()
                throw java.io.IOException("Couldn't save ${file.name} in the module folder")
            }
        }
        trimIfNeeded(keep = file)
        return file
    }

    /** the cached file, touched as just used; null when it isn't there */
    fun getCached(trackId: Long, quality: DeezerApi.Quality): File? {
        val file = fileFor(trackId, quality)
        if (!file.isFile || file.length() == 0L) return null
        file.setLastModified(System.currentTimeMillis())
        return file
    }

    /** removes every cached track */
    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
    }

    fun sizeBytes(): Long = dir.listFiles()?.sumOf { it.length() } ?: 0L

    private fun fileFor(trackId: Long, quality: DeezerApi.Quality) =
        File(dir, "${trackId}_${quality.apiFormat.lowercase()}.${quality.extension}")

    /** drops the oldest files (least recently written or used) until under [maxBytes] */
    private fun trimIfNeeded(keep: File) {
        val now = System.currentTimeMillis()
        // another song's download still being written (a .part of its own) isn't trimmed under it; one
        // left by a killed app (older than an hour) is
        val files = dir.listFiles()?.filter {
            it.isFile && it != keep && !(it.name.endsWith(".part") && now - it.lastModified() < STALE_PART_MS)
        } ?: return
        var total = files.sumOf { it.length() } + keep.length()
        if (total <= maxBytes) return
        for (file in files.sortedBy { it.lastModified() }) {
            if (total <= maxBytes) break
            total -= file.length()
            file.delete()
        }
    }

    companion object {
        const val DIR_NAME = "deezer_audio"
        const val DEFAULT_MAX_BYTES = 500L * 1024 * 1024
        private const val STALE_PART_MS = 60L * 60 * 1000
    }
}
