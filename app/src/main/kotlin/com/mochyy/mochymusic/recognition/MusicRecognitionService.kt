// MusicRecognitionService.kt
//
// Names a song playing nearby. The microphone is recorded straight at the 16 kHz the fingerprint wants (the
// system resamples it properly; where the phone refuses that, 44.1 kHz is recorded and brought down here), and
// the sound so far is tried on Shazam as it comes in, at 5 and 8 seconds, so a clear song is named without
// waiting out the whole recording. Whatever is left after 12 seconds is tried once more as the last attempt.

package com.mochyy.mochymusic.recognition

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.music.shazamkit.Shazam
import com.music.shazamkit.models.RecognitionStatus
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import java.io.ByteArrayOutputStream

object MusicRecognitionService {

    private const val TAG = "MusicRecognition"

    private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
    private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT

    // the rates tried for the microphone, the one the fingerprint needs first
    private val RECORDING_RATES = intArrayOf(VibraSignature.REQUIRED_SAMPLE_RATE, 44100)

    private const val MAX_RECORDING_MS = 12_000L

    // when the sound so far is tried on Shazam before the recording is over
    private val CHECKPOINTS_MS = longArrayOf(5_000L, 8_000L)

    // less than this is too little to name anything
    private const val MIN_AUDIO_MS = 3_000L

    private const val ANSWER_TIMEOUT_MS = 25_000L

    private val _recognitionStatus = MutableStateFlow<RecognitionStatus>(RecognitionStatus.Ready)
    val recognitionStatus: StateFlow<RecognitionStatus> = _recognitionStatus.asStateFlow()

    fun hasRecordPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun recognize(context: Context): RecognitionStatus = withContext(Dispatchers.IO) {
        if (!hasRecordPermission(context)) {
            return@withContext RecognitionStatus.Error("Microphone permission not granted")
        }

        _recognitionStatus.value = RecognitionStatus.Listening

        val outcome: RecognitionStatus = try {
            listenAndName()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag(TAG).w(e, "Recognition failed")
            RecognitionStatus.Error(e.message ?: "Recognition failed")
        }
        _recognitionStatus.value = outcome
        outcome
    }

    @SuppressLint("MissingPermission")
    private suspend fun listenAndName(): RecognitionStatus = coroutineScope {
        val (recorder, rate) = openRecorder() ?: return@coroutineScope RecognitionStatus.Error("Microphone is unavailable")

        val audio = ByteArrayOutputStream()
        val chunk = ByteArray(rate / 5 * 2) // a fifth of a second
        var nextCheckpoint = 0
        var inFlight: Deferred<RecognitionStatus>? = null
        var named: RecognitionStatus? = null

        try {
            recorder.startRecording()
            val started = SystemClock.elapsedRealtime()
            while (isActive) {
                val elapsed = SystemClock.elapsedRealtime() - started
                if (elapsed >= MAX_RECORDING_MS) break
                val read = recorder.read(chunk, 0, chunk.size)
                if (read < 0) break
                if (read > 0) audio.write(chunk, 0, read)

                // an attempt that finished while the recording went on: a name ends it, a miss just lets the next one try
                inFlight?.takeIf { it.isCompleted }?.let { done ->
                    val answer = done.await()
                    inFlight = null
                    if (answer is RecognitionStatus.Success) {
                        named = answer
                    }
                }
                if (named != null) break

                if (inFlight == null && nextCheckpoint < CHECKPOINTS_MS.size && elapsed >= CHECKPOINTS_MS[nextCheckpoint]) {
                    nextCheckpoint++
                    val snapshot = audio.toByteArray()
                    inFlight = async { identify(snapshot, rate) }
                }
            }
        } finally {
            runCatching { recorder.stop() }
            recorder.release()
        }

        named?.let { return@coroutineScope it }

        _recognitionStatus.value = RecognitionStatus.Processing
        val pending = inFlight?.await()
        if (pending is RecognitionStatus.Success) return@coroutineScope pending
        identify(audio.toByteArray(), rate)
    }

    /** the microphone at the first rate the phone gives it at, with that rate */
    @SuppressLint("MissingPermission")
    private fun openRecorder(): Pair<AudioRecord, Int>? {
        for (rate in RECORDING_RATES) {
            val minimum = AudioRecord.getMinBufferSize(rate, CHANNEL_CONFIG, AUDIO_FORMAT)
            if (minimum <= 0) continue
            // room for about a second, however small a buffer the phone says it can do with
            val bufferSize = maxOf(minimum, rate * 2)
            val record = runCatching {
                AudioRecord(MediaRecorder.AudioSource.MIC, rate, CHANNEL_CONFIG, AUDIO_FORMAT, bufferSize)
            }.getOrNull() ?: continue
            if (record.state == AudioRecord.STATE_INITIALIZED) {
                Timber.tag(TAG).d("Recording at $rate Hz")
                return record to rate
            }
            record.release()
        }
        return null
    }

    /** the sound in [pcm], recorded at [rate], through the fingerprint and to Shazam */
    private suspend fun identify(pcm: ByteArray, rate: Int): RecognitionStatus {
        val milliseconds = pcm.size / 2 * 1000L / rate
        if (milliseconds < MIN_AUDIO_MS) {
            return RecognitionStatus.NoMatch("Not enough sound to go on. Try again closer to the music.")
        }

        val audio16k = if (rate == VibraSignature.REQUIRED_SAMPLE_RATE) {
            pcm
        } else {
            AudioResampler.resample(
                DecodedAudio(data = pcm, channelCount = 1, sampleRate = rate, pcmEncoding = AUDIO_FORMAT),
                VibraSignature.REQUIRED_SAMPLE_RATE,
            ).getOrElse { error ->
                return RecognitionStatus.Error("Failed to resample audio: ${error.message}")
            }.data
        }
        if (audio16k.isEmpty() || audio16k.size % 2 != 0) {
            return RecognitionStatus.Error("Invalid audio for the fingerprint")
        }

        val signature = try {
            VibraSignature.fromI16(audio16k)
        } catch (e: Exception) {
            return RecognitionStatus.Error("Failed to generate fingerprint: ${e.message}")
        }

        val sampleDurationMs = audio16k.size / 2 * 1000L / VibraSignature.REQUIRED_SAMPLE_RATE
        Timber.tag(TAG).d("Trying $sampleDurationMs ms on Shazam")

        val result = withTimeoutOrNull(ANSWER_TIMEOUT_MS) { Shazam.recognize(signature, sampleDurationMs) }
            ?: return RecognitionStatus.Error("Shazam didn't answer")

        return result.fold(
            onSuccess = { RecognitionStatus.Success(it) },
            onFailure = { error ->
                val message = error.message ?: "Unknown error"
                if (message.contains("No match", ignoreCase = true)) {
                    RecognitionStatus.NoMatch("No matches found. Try again with clearer audio.")
                } else {
                    RecognitionStatus.Error(message)
                }
            },
        )
    }

    fun reset() {
        _recognitionStatus.value = RecognitionStatus.Ready
    }
}
