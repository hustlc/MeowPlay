package com.meowplay.app.core

import com.meowplay.app.model.SoundCard
import com.meowplay.app.model.SoundCategory
import com.meowplay.app.model.SoundSafetyTag

data class PhraseTranslation(val phrase: String, val card: SoundCard, val mood: String)

class PhraseTranslator {
    /** Maps a short human phrase to a playful, clearly non-literal sound choice. */
    fun translate(phrase: String, cards: List<SoundCard>): PhraseTranslation? {
        val trimmed = phrase.trim()
        if (trimmed.isEmpty() || cards.isEmpty()) return null
        val normalized = trimmed.lowercase()

        val match = matchedIntent(normalized, cards)
        if (match != null) return PhraseTranslation(trimmed, match.first, match.second)

        val fallback = gentleFallback(cards) ?: return null
        return PhraseTranslation(trimmed, fallback, "a gentle cat-sound guess")
    }

    private data class IntentRule(val words: List<String>, val category: SoundCategory, val mood: String)

    private val rules = listOf(
        IntentRule(listOf("come", "here", "follow", "join", "过来", "跟我", "来这里"), SoundCategory.COME_HERE, "a friendly invitation"),
        IntentRule(listOf("play", "fun", "toy", "玩", "游戏", "玩耍"), SoundCategory.PLAY_TIME, "a playful hello"),
        IntentRule(listOf("food", "eat", "dinner", "snack", "饭", "吃", "饿", "零食"), SoundCategory.FOOD_TIME, "a hopeful food-time sound"),
        IntentRule(listOf("love", "cute", "hug", "cuddle", "爱", "可爱", "抱", "摸"), SoundCategory.AFFECTION, "a soft affectionate sound"),
        IntentRule(listOf("look", "listen", "hear", "attention", "看", "听", "注意"), SoundCategory.ATTENTION, "a gentle attention call"),
        IntentRule(listOf("what", "who", "curious", "什么", "谁", "好奇"), SoundCategory.CURIOUS_AND_SOCIAL, "a curious social sound"),
    )

    private fun matchedIntent(normalized: String, cards: List<SoundCard>): Pair<SoundCard, String>? {
        val rule = rules.firstOrNull { r -> r.words.any { normalized.contains(it) } } ?: return null
        val card = cards
            .filter { it.category == rule.category }
            .sortedBy { it.sortOrder }
            .firstOrNull() ?: return null
        return card to rule.mood
    }

    private fun gentleFallback(cards: List<SoundCard>): SoundCard? {
        val safe = cards.filter { it.safetyTag == SoundSafetyTag.GENTLE || it.safetyTag == SoundSafetyTag.NEUTRAL }
        val pool = if (safe.isEmpty()) cards else safe
        return pool.sortedBy { it.sortOrder }.firstOrNull()
    }
}
