package com.meowplay.app.model

enum class SoundCategory(val raw: String, val label: String) {
    GREETING("Greeting", "打招呼"),
    AFFECTION("Affection", "撒娇"),
    ATTENTION("Attention", "求关注"),
    COME_HERE("Come Here", "过来"),
    FOOD_TIME("Food Time", "开饭"),
    PLAY_TIME("Play Time", "玩耍"),
    CALM_AND_COZY("Calm & Cozy", "安静陪伴"),
    CURIOUS_AND_SOCIAL("Curious & Social", "好奇社交");

    companion object {
        fun fromRaw(raw: String): SoundCategory =
            entries.firstOrNull { it.raw == raw } ?: error("未知分类：$raw")
    }
}

enum class AccessTier(val raw: String) {
    FREE("free"),
    PREMIUM("premium");

    companion object {
        fun fromRaw(raw: String): AccessTier =
            entries.firstOrNull { it.raw == raw } ?: error("未知档位：$raw")
    }
}

enum class SoundSafetyTag(val raw: String) {
    GENTLE("gentle"),
    NEUTRAL("neutral");

    companion object {
        fun fromRaw(raw: String): SoundSafetyTag =
            entries.firstOrNull { it.raw == raw } ?: error("未知安全标签：$raw")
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
            throw CatalogException("音效目录读取失败：${e.message}")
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
                throw CatalogException("音效目录读取失败：${e.message}")
            }
        }
        if (cards.isEmpty()) {
            throw CatalogException("至少需要 1 张音效卡片，当前为 0 张。")
        }
        val ids = HashSet<String>()
        val assets = HashSet<String>()
        val sortOrders = HashSet<Int>()
        for (card in cards) {
            if (!ids.add(card.id)) throw CatalogException("音效目录中存在重复的 id：${card.id}。")
            if (!card.assetName.endsWith(".m4a") || card.assetName.contains("/")) {
                throw CatalogException("音效目录中存在无效的 .m4a 音频文件名：${card.assetName}。")
            }
            if (!assets.add(card.assetName)) {
                throw CatalogException("音效目录中存在重复的音频文件：${card.assetName}。")
            }
            if (!sortOrders.add(card.sortOrder)) {
                throw CatalogException("音效目录中存在重复的排序值：${card.sortOrder}。")
            }
        }
        val freeCount = cards.count { it.tier == AccessTier.FREE }
        if (freeCount <= 0) throw CatalogException("至少需要 1 张免费卡片，当前为 $freeCount 张。")
        return cards.sortedBy { it.sortOrder }
    }
}
