package com.meowplay.app.model

enum class CatReaction(val raw: String) {
    CAME_CLOSER("Came closer"),
    MEOWED("Meowed"),
    LOOKED("Looked"),
    IGNORED("Ignored"),
    MOVED_AWAY("Moved away");

    companion object {
        fun fromRaw(raw: String): CatReaction? = entries.firstOrNull { it.raw == raw }
    }
}

data class FavoriteEntry(val soundId: String, val createdAt: Long)

data class PlaybackEntry(val id: String, val soundId: String, val playedAt: Long)

data class ReactionEntry(val id: String, val soundId: String, val reactionRaw: String, val createdAt: Long) {
    val reaction: CatReaction? get() = CatReaction.fromRaw(reactionRaw)
}

data class SoundPlaylist(
    val id: String,
    val name: String,
    val soundIds: MutableList<String> = mutableListOf(),
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),
) {
    fun toggle(soundId: String) {
        if (!soundIds.remove(soundId)) soundIds.add(soundId)
        updatedAt = System.currentTimeMillis()
    }
}
