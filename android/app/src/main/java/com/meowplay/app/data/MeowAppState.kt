package com.meowplay.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.meowplay.app.audio.CatVoiceRecorder
import com.meowplay.app.audio.MeowAudioPlayer
import com.meowplay.app.model.CatalogLoader
import com.meowplay.app.model.CatReaction
import com.meowplay.app.model.PlaybackEntry
import com.meowplay.app.model.ReactionEntry
import com.meowplay.app.model.SoundCard
import com.meowplay.app.model.SoundCategory
import com.meowplay.app.model.SoundPlaylist
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * App-wide observable state. Everything is local: SharedPreferences JSON + bundled assets.
 * No network calls, no accounts, no analytics.
 */
class MeowAppState(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("meowplay", Context.MODE_PRIVATE)

    val cards: List<SoundCard>
    val loadError: String?

    var hasCompletedOnboarding by mutableStateOf(prefs.getBoolean(KEY_ONBOARDING, false))
        private set
    var privacyAccepted by mutableStateOf(prefs.getBoolean(KEY_PRIVACY, false))
        private set
    var didAcknowledgeSafety by mutableStateOf(prefs.getBoolean(KEY_SAFETY, false))
        private set
    var successfulPlayCount by mutableIntStateOf(prefs.getInt(KEY_PLAY_COUNT, 0))
        private set

    val favorites = mutableStateListOf<String>()
    val playbacks = mutableStateListOf<PlaybackEntry>()
    val reactions = mutableStateListOf<ReactionEntry>()
    val playlists = mutableStateListOf<SoundPlaylist>()

    val audioPlayer = MeowAudioPlayer(appContext)
    val recorder = CatVoiceRecorder(appContext)

    /** Set when a play needs the first-run low-volume confirmation. */
    var pendingSafetyCard by mutableStateOf<SoundCard?>(null)

    init {
        var loaded: List<SoundCard> = emptyList()
        var error: String? = null
        try {
            loaded = CatalogLoader.decodeAndValidate(
                appContext.assets.open("SoundCatalog.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            )
        } catch (e: Exception) {
            error = e.message ?: "The sound catalog is missing from this build."
        }
        cards = loaded
        loadError = error
        loadLocalData()
    }

    fun cardById(id: String): SoundCard? = cards.firstOrNull { it.id == id }

    fun cardsIn(category: SoundCategory): List<SoundCard> =
        cards.filter { it.category == category }.sortedBy { it.sortOrder }

    fun completeOnboarding() {
        hasCompletedOnboarding = true
        prefs.edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    /** Records that the user accepted the first-launch privacy notice. */
    fun acceptPrivacy() {
        privacyAccepted = true
        prefs.edit().putBoolean(KEY_PRIVACY, true).apply()
    }

    fun acknowledgeSafety() {
        didAcknowledgeSafety = true
        prefs.edit().putBoolean(KEY_SAFETY, true).apply()
    }

    fun isFavorite(id: String): Boolean = favorites.contains(id)

    fun toggleFavorite(cardId: String) {
        if (!favorites.remove(cardId)) favorites.add(cardId)
        persistFavorites()
    }

    fun favoriteCards(): List<SoundCard> = favorites.reversed().mapNotNull { cardById(it) }

    fun requestPlay(card: SoundCard) {
        if (audioPlayer.playingId == card.id) {
            audioPlayer.stop()
            return
        }
        if (audioPlayer.cooldownId == card.id) return
        if (!didAcknowledgeSafety) {
            pendingSafetyCard = card
            return
        }
        performPlay(card)
    }

    /** Confirms the low-volume notice and plays the pending card. */
    fun confirmPendingSafetyPlay() {
        val card = pendingSafetyCard ?: return
        pendingSafetyCard = null
        acknowledgeSafety()
        performPlay(card)
    }

    fun cancelPendingSafetyPlay() {
        pendingSafetyCard = null
    }

    fun performPlay(card: SoundCard): Boolean {
        val ok = audioPlayer.play(card)
        if (ok) {
            successfulPlayCount += 1
            prefs.edit().putInt(KEY_PLAY_COUNT, successfulPlayCount).apply()
            playbacks.add(0, PlaybackEntry(UUID.randomUUID().toString(), card.id, System.currentTimeMillis()))
            while (playbacks.size > MAX_JOURNAL_ENTRIES) playbacks.removeAt(playbacks.size - 1)
            persistJournal()
        }
        return ok
    }

    fun recordReaction(soundId: String, reaction: CatReaction) {
        reactions.add(0, ReactionEntry(UUID.randomUUID().toString(), soundId, reaction.raw, System.currentTimeMillis()))
        while (reactions.size > MAX_JOURNAL_ENTRIES) reactions.removeAt(reactions.size - 1)
        persistJournal()
    }

    fun topReactionCounts(): List<Pair<CatReaction, Int>> =
        reactions.mapNotNull { it.reaction }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .take(3)
            .map { it.key to it.value }

    fun createPlaylist(name: String): SoundPlaylist? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val playlist = SoundPlaylist(id = UUID.randomUUID().toString(), name = trimmed)
        playlists.add(0, playlist)
        persistPlaylists()
        return playlist
    }

    fun toggleInPlaylist(playlistId: String, soundId: String) {
        val index = playlists.indexOfFirst { it.id == playlistId }
        if (index < 0) return
        val updated = playlists[index].copy(soundIds = playlists[index].soundIds.toMutableList())
        updated.toggle(soundId)
        playlists[index] = updated
        persistPlaylists()
    }

    fun deletePlaylist(playlistId: String) {
        playlists.removeAll { it.id == playlistId }
        persistPlaylists()
    }

    fun playlistCards(playlist: SoundPlaylist): List<SoundCard> =
        playlist.soundIds.mapNotNull { cardById(it) }
            .sortedBy { it.sortOrder }

    // MARK: - Persistence

    private fun loadLocalData() {
        try {
            val favArray = JSONArray(prefs.getString(KEY_FAVORITES, "[]"))
            for (i in 0 until favArray.length()) favorites.add(favArray.getString(i))

            val playbackArray = JSONArray(prefs.getString(KEY_PLAYBACKS, "[]"))
            for (i in 0 until playbackArray.length()) {
                val o = playbackArray.getJSONObject(i)
                playbacks.add(PlaybackEntry(o.getString("id"), o.getString("soundId"), o.getLong("playedAt")))
            }

            val reactionArray = JSONArray(prefs.getString(KEY_REACTIONS, "[]"))
            for (i in 0 until reactionArray.length()) {
                val o = reactionArray.getJSONObject(i)
                reactions.add(
                    ReactionEntry(o.getString("id"), o.getString("soundId"), o.getString("reaction"), o.getLong("createdAt"))
                )
            }

            val playlistArray = JSONArray(prefs.getString(KEY_PLAYLISTS, "[]"))
            for (i in 0 until playlistArray.length()) {
                val o = playlistArray.getJSONObject(i)
                val ids = ArrayList<String>()
                val idArray = o.optJSONArray("soundIds") ?: JSONArray()
                for (j in 0 until idArray.length()) ids.add(idArray.getString(j))
                playlists.add(
                    SoundPlaylist(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        soundIds = ids,
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                    )
                )
            }
        } catch (_: Exception) {
            // Corrupt local data is ignored rather than crashing the soundboard.
        }
    }

    private fun persistFavorites() {
        prefs.edit().putString(KEY_FAVORITES, JSONArray(favorites).toString()).apply()
    }

    private fun persistJournal() {
        val playbackArray = JSONArray()
        for (entry in playbacks) {
            playbackArray.put(JSONObject().put("id", entry.id).put("soundId", entry.soundId).put("playedAt", entry.playedAt))
        }
        val reactionArray = JSONArray()
        for (entry in reactions) {
            reactionArray.put(
                JSONObject().put("id", entry.id).put("soundId", entry.soundId).put("reaction", entry.reactionRaw)
                    .put("createdAt", entry.createdAt)
            )
        }
        prefs.edit()
            .putString(KEY_PLAYBACKS, playbackArray.toString())
            .putString(KEY_REACTIONS, reactionArray.toString())
            .apply()
    }

    private fun persistPlaylists() {
        val playlistArray = JSONArray()
        for (playlist in playlists) {
            val ids = JSONArray()
            for (id in playlist.soundIds) ids.put(id)
            playlistArray.put(
                JSONObject()
                    .put("id", playlist.id)
                    .put("name", playlist.name)
                    .put("soundIds", ids)
                    .put("createdAt", playlist.createdAt)
                    .put("updatedAt", playlist.updatedAt)
            )
        }
        prefs.edit().putString(KEY_PLAYLISTS, playlistArray.toString()).apply()
    }

    companion object {
        private const val KEY_ONBOARDING = "hasCompletedOnboarding"
        private const val KEY_PRIVACY = "privacyPolicyAccepted"
        private const val KEY_SAFETY = "didAcknowledgeSoundSafety"
        private const val KEY_PLAY_COUNT = "successfulPlayCount"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_PLAYBACKS = "playbacks"
        private const val KEY_REACTIONS = "reactions"
        private const val KEY_PLAYLISTS = "playlists"
        private const val MAX_JOURNAL_ENTRIES = 200
    }
}
