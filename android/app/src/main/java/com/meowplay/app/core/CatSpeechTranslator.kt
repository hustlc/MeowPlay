package com.meowplay.app.core

import com.meowplay.app.model.SoundCategory

/** A quick-tap word the user can append when describing a talkative cat. */
enum class CatSoundToken(val raw: String) {
    MEOW("Meow"),
    MRRP("Mrrp"),
    PURR("Purr"),
    CHATTER("Ekekek"),
    HISS("Hiss"),
    YOWL("Yowl");

    /** The word written into the text field when the chip is tapped. */
    val word: String get() = raw.lowercase()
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
            1 -> "One and done"
            2 -> "A little chatty"
            3 -> "Talkative"
            4 -> "Very talkative"
            else -> "Certified chatterbox"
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
        Group.TRILL to listOf("mrr", "brrp", "trill", "chirp", "唧", "啾"),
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
                tone = "Boundary time"
                meaning = "Back off, human. This lap is closed."
                replyCategory = null
            }
            Group.YOWL -> {
                tone = "Dramatic — possibly 3 a.m."
                meaning = "It is 3 a.m. Somewhere, a human was sleeping. Not anymore."
                replyCategory = SoundCategory.ATTENTION
            }
            Group.PURR -> {
                tone = "Maximum cozy"
                meaning = "I am comfortable. Do not move your lap for the next four hours."
                replyCategory = SoundCategory.AFFECTION
            }
            Group.CHATTER -> {
                tone = "Bird patrol"
                meaning = "Bird! Bird! Look at the bird! Why can't I reach the bird?"
                replyCategory = SoundCategory.PLAY_TIME
            }
            Group.TRILL -> {
                tone = "Friendly hello"
                meaning = "Hello. I have decided to acknowledge your existence."
                replyCategory = SoundCategory.COME_HERE
            }
            Group.MEOW -> {
                when {
                    totalUnits >= 4 -> {
                        tone = "Full presentation"
                        meaning = "I have prepared a twelve-part presentation about dinner, and you will hear every slide."
                    }
                    totalUnits >= 2 -> {
                        tone = "Follow-up negotiation"
                        meaning = "I said it once. Now I've said it twice. This is a follow-up about the snack."
                    }
                    else -> {
                        tone = "Polite demand"
                        meaning = "Human. Attention. Preferably in snack form."
                    }
                }
                replyCategory = SoundCategory.FOOD_TIME
            }
            null -> {
                tone = "Certified cat monologue"
                meaning = "Something very important, delivered with total confidence. Translation pending — cats remain a mystery."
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
