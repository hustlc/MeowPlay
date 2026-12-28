package com.meowplay.app.model

enum class SoundCategory(val raw: String) {
    GREETING("Greeting"),
    AFFECTION("Affection"),
    ATTENTION("Attention"),
    COME_HERE("Come Here"),
    FOOD_TIME("Food Time"),
    PLAY_TIME("Play Time"),
    CALM_AND_COZY("Calm & Cozy"),
    CURIOUS_AND_SOCIAL("Curious & Social");

    companion object {
        fun fromRaw(raw: String): SoundCategory =
            entries.firstOrNull { it.raw == raw } ?: error("Unknown category: $raw")
    }
}

enum class AccessTier(val raw: String) {
    FREE("free"),
    PREMIUM("premium");

    companion object {
        fun fromRaw(raw: String): AccessTier =
            entries.firstOrNull { it.raw == raw } ?: error("Unknown tier: $raw")
    }
}

enum class SoundSafetyTag(val raw: String) {
    GENTLE("gentle"),
    NEUTRAL("neutral");

    companion object {
        fun fromRaw(raw: String): SoundSafetyTag =
            entries.firstOrNull { it.raw == raw } ?: error("Unknown safety tag: $raw")
    }
}

data class SoundCard(
    val id: String,
    val title: String,
    val category: SoundCategory,
    val tier: AccessTier,
    val safetyTag: SoundSafetyTag,
    val assetName: String,
    val sortOrder: Int,
    val contentVersion: Int,
) {
    val isPremium: Boolean get() = tier == AccessTier.PREMIUM
}

class CatalogException(message: String) : Exception(message)

object CatalogLoader {
    /** Decodes and validates SoundCatalog.json the same way the iOS CatalogStore does. */
    fun decodeAndValidate(json: String): List<SoundCard> {
        val array = try {
            org.json.JSONArray(json)
        } catch (e: Exception) {
            throw CatalogException("The sound catalog could not be read: ${e.message}")
        }
        val cards = ArrayList<SoundCard>(array.length())
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            try {
                cards.add(
                    SoundCard(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        category = SoundCategory.fromRaw(o.getString("category")),
                        tier = AccessTier.fromRaw(o.getString("tier")),
                        safetyTag = SoundSafetyTag.fromRaw(o.getString("safetyTag")),
                        assetName = o.getString("assetName"),
                        sortOrder = o.getInt("sortOrder"),
                        contentVersion = o.getInt("contentVersion"),
                    )
                )
            } catch (e: Exception) {
                throw CatalogException("The sound catalog could not be read: ${e.message}")
            }
        }
        if (cards.isEmpty()) {
            throw CatalogException("Expected 1 sound card but found 0.")
        }
        val ids = HashSet<String>()
        val assets = HashSet<String>()
        val sortOrders = HashSet<Int>()
        for (card in cards) {
            if (!ids.add(card.id)) throw CatalogException("The sound catalog contains a duplicate id: ${card.id}.")
            if (!card.assetName.endsWith(".m4a") || card.assetName.contains("/")) {
                throw CatalogException("The sound catalog contains an invalid .m4a asset name: ${card.assetName}.")
            }
            if (!assets.add(card.assetName)) {
                throw CatalogException("The sound catalog contains a duplicate audio asset: ${card.assetName}.")
            }
            if (!sortOrders.add(card.sortOrder)) {
                throw CatalogException("The sound catalog contains a duplicate sort order: ${card.sortOrder}.")
            }
        }
        val freeCount = cards.count { it.tier == AccessTier.FREE }
        if (freeCount <= 0) throw CatalogException("Expected 1 free card but found $freeCount.")
        return cards.sortedBy { it.sortOrder }
    }
}
