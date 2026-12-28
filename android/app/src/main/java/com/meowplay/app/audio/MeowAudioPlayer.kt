package com.meowplay.app.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.meowplay.app.model.SoundCard

/**
 * Plays a bundled sound once, never loops, and enforces a 5 second cooldown per card
 * (mirrors the iOS AudioPlayer).
 */
class MeowAudioPlayer(private val context: Context) {
    var playingId by mutableStateOf<String?>(null)
        private set
    var cooldownId by mutableStateOf<String?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)

    private var player: MediaPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val clearCooldown = Runnable { cooldownId = null }

    fun play(card: SoundCard): Boolean {
        if (cooldownId == card.id) return false
        stop()
        return try {
            val player = MediaPlayer()
            context.assets.openFd("audio/${card.assetName}").use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            player.prepare()
            player.setOnCompletionListener { finished ->
                if (player === this.player) {
                    this.player = null
                    playingId = null
                }
                finished.release()
            }
            player.start()
            this.player = player
            playingId = card.id
            errorMessage = null
            mainHandler.removeCallbacks(clearCooldown)
            cooldownId = card.id
            mainHandler.postDelayed(clearCooldown, 5000)
            true
        } catch (e: Exception) {
            errorMessage = "This sound could not be played: ${e.message ?: "unknown error"}"
            playingId = null
            false
        }
    }

    fun stop() {
        player?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
            it.release()
        }
        player = null
        playingId = null
    }

    fun clearCooldownIf(id: String) {
        if (cooldownId == id) cooldownId = null
    }
}
