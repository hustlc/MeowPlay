package com.meowplay.app.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.meowplay.app.core.CatVoiceFeatureExtractor
import com.meowplay.app.core.CatVoiceFeatures
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Records a short clip of the cat through the microphone and extracts loudness features.
 * Audio is written to a cache file on this device, analyzed locally, and never uploaded.
 */
class CatVoiceRecorder(private val context: Context) {
    enum class Phase { IDLE, RECORDING, ANALYZING, FINISHED, DENIED, FAILED }

    var phase by mutableStateOf(Phase.IDLE)
        private set
    var failureMessage by mutableStateOf<String?>(null)
        private set
    var elapsed by mutableStateOf(0.0)
        private set
    var meterLevel by mutableStateOf(0f)
        private set
    var features by mutableStateOf<CatVoiceFeatures?>(null)
        private set
    var isPlayingBack by mutableStateOf(false)
        private set

    private var recordingFile: File? = null
    private var playbackPlayer: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var stopRequested = false
    @Volatile
    private var generation = 0

    fun markDenied() {
        mainHandler.post { phase = Phase.DENIED }
    }

    fun start() {
        if (phase == Phase.RECORDING || phase == Phase.ANALYZING) return
        stopPlayback()
        val sampleRate = SAMPLE_RATE
        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val bufferSize = maxOf(minBuffer, 800 * 2 * 4)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
        } catch (e: Exception) {
            null
        }
        if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder?.release()
            failureMessage = "The microphone could not start recording. Please try again."
            phase = Phase.FAILED
            return
        }
        val file = File(context.cacheDir, "meowplay-cat-note.wav")
        if (file.exists()) file.delete()
        recordingFile = file
        features = null
        failureMessage = null
        elapsed = 0.0
        meterLevel = 0f
        stopRequested = false
        val myGeneration = ++generation
        try {
            recorder.startRecording()
        } catch (e: Exception) {
            recorder.release()
            failureMessage = "The microphone could not start recording. Please try again."
            phase = Phase.FAILED
            return
        }
        phase = Phase.RECORDING
        Thread { recordLoop(recorder, file, sampleRate, myGeneration) }.start()
    }

    fun stop() {
        if (phase != Phase.RECORDING) return
        stopRequested = true
        phase = Phase.ANALYZING
    }

    fun reset() {
        generation++
        stopRequested = true
        stopPlayback()
        recordingFile?.let { if (it.exists()) it.delete() }
        recordingFile = null
        phase = Phase.IDLE
        features = null
        failureMessage = null
        elapsed = 0.0
        meterLevel = 0f
    }

    fun togglePlayback() {
        if (isPlayingBack) {
            stopPlayback()
            return
        }
        val file = recordingFile ?: return
        if (!file.exists()) return
        try {
            val player = MediaPlayer()
            player.setDataSource(context, Uri.fromFile(file))
            player.prepare()
            player.setOnCompletionListener { finished ->
                if (finished === playbackPlayer) {
                    playbackPlayer = null
                    isPlayingBack = false
                }
                finished.release()
            }
            player.start()
            playbackPlayer = player
            isPlayingBack = true
        } catch (e: Exception) {
            isPlayingBack = false
        }
    }

    fun stopPlayback() {
        playbackPlayer?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
            it.release()
        }
        playbackPlayer = null
        isPlayingBack = false
    }

    private fun recordLoop(recorder: AudioRecord, file: File, sampleRate: Int, myGeneration: Int) {
        val chunk = ShortArray(800)
        val pcm = ByteArrayOutputStream()
        val samples = ArrayList<Float>()
        val startedAt = SystemClock.elapsedRealtime()
        try {
            while (!stopRequested) {
                val read = recorder.read(chunk, 0, chunk.size)
                if (read <= 0) break
                var sumSquares = 0.0
                for (i in 0 until read) {
                    val s = chunk[i].toDouble()
                    sumSquares += s * s
                }
                val rms = sqrt(sumSquares / read)
                val db = if (rms <= 1.0) -120f else (20.0 * log10(rms / 32768.0)).toFloat().coerceIn(-120f, 0f)
                samples.add(db)
                for (i in 0 until read) {
                    val s = chunk[i].toInt()
                    pcm.write(s and 0xFF)
                    pcm.write((s shr 8) and 0xFF)
                }
                val elapsedSeconds = (SystemClock.elapsedRealtime() - startedAt) / 1000.0
                val level = ((db + 55f) / 50f).coerceIn(0f, 1f)
                mainHandler.post {
                    if (myGeneration == generation) {
                        elapsed = elapsedSeconds
                        meterLevel = level
                    }
                }
                if (elapsedSeconds >= MAX_DURATION) break
            }
        } catch (_: Exception) {
        } finally {
            try {
                recorder.stop()
            } catch (_: Exception) {
            }
            recorder.release()
        }
        val duration = ((SystemClock.elapsedRealtime() - startedAt) / 1000.0).coerceAtLeast(0.0)
        if (myGeneration != generation) return
        if (duration < MIN_DURATION || samples.isEmpty()) {
            mainHandler.post {
                if (myGeneration == generation) {
                    elapsed = duration
                    meterLevel = 0f
                    features = null
                    failureMessage = "That was too quick. Tap the microphone and give your cat a moment to speak."
                    phase = Phase.FAILED
                }
            }
            return
        }
        try {
            writeWav(file, pcm.toByteArray(), sampleRate)
        } catch (_: Exception) {
        }
        val result = CatVoiceFeatureExtractor.features(samples, duration, FRAME_INTERVAL)
        mainHandler.post {
            if (myGeneration == generation) {
                elapsed = duration
                meterLevel = 0f
                features = result
                phase = Phase.FINISHED
            }
        }
    }

    private fun writeWav(file: File, pcm: ByteArray, sampleRate: Int) {
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(36 + pcm.size)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)
        header.putShort(1)
        header.putShort(1)
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(pcm.size)
        file.outputStream().use { out ->
            out.write(header.array())
            out.write(pcm)
        }
    }

    companion object {
        const val MAX_DURATION = 10.0
        const val SAMPLE_RATE = 16000
        const val FRAME_INTERVAL = 0.05
        private const val MIN_DURATION = 0.5
    }
}
