package com.meowplay.app.model

enum class CatReaction(val raw: String, val label: String) {
    CAME_CLOSER("Came closer", "凑近了"),
    MEOWED("Meowed", "喵了一声"),
    LOOKED("Looked", "看了过来"),
    IGNORED("Ignored", "没理我"),
    MOVED_AWAY("Moved away", "走开了");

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
