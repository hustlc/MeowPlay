package com.meowplay.app.core

import com.meowplay.app.model.SoundCategory

/** A quick-tap word the user can append when describing a talkative cat. */
enum class CatSoundToken(val raw: String, val label: String) {
    MEOW("Meow", "喵"),
    MRRP("Mrrp", "咪呜"),
    PURR("Purr", "呼噜"),
    CHATTER("Ekekek", "咔咔"),
    HISS("Hiss", "哈气"),
    YOWL("Yowl", "嗷呜");

    /** The word written into the text field when the chip is tapped. */
    val word: String get() = label
}

/** The playful "what your cat meant" result for the Cat -> Human direction. */
data class CatSpeechTranslation(
    val speech: String,
    val meaning: String,
    val tone: String,
    /** 1...5: how much your cat had to say. */
    val chatterLevel: Int,
    /** Category of a sound you could play back as a reply, when one fits. */
    val replyCategory: SoundCategory?,
) {
    val chatterLabel: String
        get() = when (chatterLevel) {
            1 -> "一声就够"
            2 -> "有点话痨"
            3 -> "挺能聊"
            4 -> "相当能聊"
            else -> "认证话痨王"
        }
}

/**
 * Maps typed or tapped cat sounds to a humorous human phrase.
 * Used as the no-microphone fallback for Cat -> Human: keyword matching only, clearly entertainment.
 */
class CatSpeechTranslator {
    private enum class Group { HISS, YOWL, PURR, CHATTER, TRILL, MEOW }

    private val patterns: Map<Group, List<String>> = mapOf(
        Group.HISS to listOf("hiss", "hss", "哈气", "哈", "嘶"),
        Group.YOWL to listOf("yowl", "howl", "awoo", "wail", "scream", "caterwaul", "嗷", "嚎", "尖叫"),
        Group.PURR to listOf("purr", "呼噜", "咕噜", "打呼"),
        Group.CHATTER to listOf("ekek", "chatter", "keke", "咔咔", "嘎嘎"),
        Group.TRILL to listOf("mrr", "brrp", "trill", "chirp", "唧", "啾", "咪呜"),
        Group.MEOW to listOf("meow", "mew", "miao", "喵"),
    )

    fun translate(speech: String): CatSpeechTranslation? {
        val trimmed = speech.trim()
        if (trimmed.isEmpty()) return null

        val normalized = trimmed.lowercase()
        val counts = Group.entries.associateWith { count(it, normalized) }
        val totalUnits = counts.values.sum()

        // Highest count wins; ties keep the earlier (more specific) group in Group.entries order.
        val maxCount = counts.values.maxOrNull() ?: 0
        val dominant: Group? = if (maxCount > 0) Group.entries.firstOrNull { counts[it] == maxCount } else null

        val tone: String
        val meaning: String
        val replyCategory: SoundCategory?
        when (dominant) {
            Group.HISS -> {
                tone = "哈气警告"
                meaning = "退后，人类。这个大腿今天不营业。"
                replyCategory = null
            }
            Group.YOWL -> {
                tone = "戏精附体——可能是凌晨三点"
                meaning = "现在是凌晨三点。某个地方有人正在睡觉——现在不是了。"
                replyCategory = SoundCategory.ATTENTION
            }
            Group.PURR -> {
                tone = "满格舒服"
                meaning = "我很舒服。接下来四个小时，请不要挪动你的大腿。"
                replyCategory = SoundCategory.AFFECTION
            }
            Group.CHATTER -> {
                tone = "小鸟巡逻"
                meaning = "鸟！鸟！快看那只鸟！为什么我够不到那只鸟？"
                replyCategory = SoundCategory.PLAY_TIME
            }
            Group.TRILL -> {
                tone = "友好打招呼"
                meaning = "你好。我决定承认你的存在了。"
                replyCategory = SoundCategory.COME_HERE
            }
            Group.MEOW -> {
                when {
                    totalUnits >= 4 -> {
                        tone = "完整汇报"
                        meaning = "我准备了一场关于晚饭的十二页汇报，每一页你都要听完。"
                    }
                    totalUnits >= 2 -> {
                        tone = "连续谈判"
                        meaning = "我已经说过一遍了，现在又说了一遍。这是关于零食的后续沟通。"
                    }
                    else -> {
                        tone = "礼貌要求"
                        meaning = "人类。注意我。最好是零食形式。"
                    }
                }
                replyCategory = SoundCategory.FOOD_TIME
            }
            null -> {
                tone = "认证猫言猫语"
                meaning = "非常重要的事，以十足的自信说了出来。翻译待定——猫咪依然是谜。"
                replyCategory = null
            }
        }

        val chatterLevel: Int = if (totalUnits > 0) {
            minOf(5, totalUnits)
        } else {
            val words = normalized.split(Regex("\\s+")).count { it.isNotEmpty() }
            minOf(5, maxOf(1, words))
        }

        return CatSpeechTranslation(
            speech = trimmed,
            meaning = meaning,
            tone = tone,
            chatterLevel = maxOf(1, chatterLevel),
            replyCategory = replyCategory,
        )
    }

    private fun count(group: Group, text: String): Int {
        val list = patterns[group] ?: return 0
        return list.sumOf { text.split(it).size - 1 }
    }
}
