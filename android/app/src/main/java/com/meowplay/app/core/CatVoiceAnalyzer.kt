package com.meowplay.app.core

import com.meowplay.app.model.SoundCategory
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** What the microphone recorder heard, reduced to a few shape features. Levels are dBFS (-120..0). */
data class CatVoiceFeatures(
    val duration: Double,
    val burstCount: Int,
    val longestBurst: Double,
    val activeRatio: Double,
    val peakLevel: Float,
    val quietLevel: Float,
    val levelVariation: Float,
)

/** Turns a stream of metering samples (one every 50 ms) into burst and loudness features. */
object CatVoiceFeatureExtractor {
    const val FRAME_INTERVAL: Double = 0.05

    fun features(
        samples: List<Float>,
        duration: Double,
        frameInterval: Double = FRAME_INTERVAL,
    ): CatVoiceFeatures {
        val silent = CatVoiceFeatures(
            duration = max(0.0, duration),
            burstCount = 0,
            longestBurst = 0.0,
            activeRatio = 0.0,
            peakLevel = -120f,
            quietLevel = -120f,
            levelVariation = 0f,
        )
        if (samples.isEmpty() || duration <= 0 || frameInterval <= 0) return silent

        val levels = samples.map { min(0f, max(-120f, it)) }
        val ordered = levels.sorted()
        val quietIndex = ((ordered.size - 1) * 0.2).toInt()
        val quiet = ordered[quietIndex]
        val peak = ordered[ordered.size - 1]

        if (peak - quiet < 8f) {
            return CatVoiceFeatures(
                duration = duration,
                burstCount = 0,
                longestBurst = 0.0,
                activeRatio = 0.0,
                peakLevel = peak,
                quietLevel = quiet,
                levelVariation = 0f,
            )
        }

        val threshold = max(quiet + 8f, peak - 24f)
        val gapTolerance = max(1, (0.30 / frameInterval).roundToInt())
        val minimumBurstFrames = max(2, (0.10 / frameInterval).roundToInt())

        val bursts = ArrayList<Pair<Int, Int>>()
        var currentStart: Int? = null
        var lastActive = -1
        for ((index, level) in levels.withIndex()) {
            if (level < threshold) continue
            val start = currentStart
            if (start != null) {
                if (index - lastActive > gapTolerance) {
                    bursts.add(start to lastActive)
                    currentStart = index
                }
            } else {
                currentStart = index
            }
            lastActive = index
        }
        currentStart?.let { start ->
            if (lastActive >= start) bursts.add(start to lastActive)
        }

        val meaningful = bursts.filter { it.second - it.first + 1 >= minimumBurstFrames }
        if (meaningful.isEmpty()) {
            return CatVoiceFeatures(
                duration = duration,
                burstCount = 0,
                longestBurst = 0.0,
                activeRatio = 0.0,
                peakLevel = peak,
                quietLevel = quiet,
                levelVariation = 0f,
            )
        }

        val activeValues = ArrayList<Float>()
        var longestFrames = 0
        for ((start, end) in meaningful) {
            val slice = levels.subList(start, end + 1)
            activeValues.addAll(slice)
            longestFrames = max(longestFrames, slice.size)
        }

        val mean = activeValues.sum() / activeValues.size.toFloat()
        val variance = activeValues.sumOf { v ->
            val d = (v - mean).toDouble()
            d * d
        }.toFloat() / activeValues.size.toFloat()

        return CatVoiceFeatures(
            duration = duration,
            burstCount = meaningful.size,
            longestBurst = longestFrames * frameInterval,
            activeRatio = min(1.0, activeValues.size.toDouble() / levels.size.toDouble()),
            peakLevel = peak,
            quietLevel = quiet,
            levelVariation = sqrt(variance.toDouble()).toFloat(),
        )
    }
}

/**
 * Maps recorded cat-sound features to a humorous human phrase, a 1...5 chatter level,
 * and an optional suggested reply card. It only looks at rhythm and loudness, on device.
 */
class CatVoiceAnalyzer {
    fun translate(features: CatVoiceFeatures): CatSpeechTranslation {
        val speech = speechSummary(features)
        if (features.burstCount <= 0) {
            return CatSpeechTranslation(
                speech = speech,
                meaning = "Not a single meow was detected. In cat, silence is also a statement.",
                tone = "Silent treatment",
                chatterLevel = 1,
                replyCategory = null,
            )
        }

        val tone: String
        val meaning: String
        val replyCategory: SoundCategory?
        val baseLevel: Int
        when {
            features.burstCount >= 4 -> {
                tone = "Full presentation"
                meaning = "I have prepared a twelve-part presentation about dinner, and you will hear every slide."
                replyCategory = SoundCategory.FOOD_TIME
                baseLevel = 5
            }
            features.burstCount == 3 -> {
                tone = "Three-act drama"
                meaning = "I have three points. You will hear all three, in order, with feeling."
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 4
            }
            features.burstCount == 2 -> {
                tone = "Follow-up negotiation"
                meaning = "I said it once. Now I've said it twice. This is a follow-up about the snack."
                replyCategory = SoundCategory.FOOD_TIME
                baseLevel = 3
            }
            features.longestBurst >= 1.6 && features.levelVariation <= 3.6f -> {
                tone = "Maximum cozy"
                meaning = "I am comfortable. Do not move your lap for the next four hours."
                replyCategory = SoundCategory.AFFECTION
                baseLevel = 2
            }
            features.longestBurst >= 1.6 -> {
                tone = "Long, dramatic monologue"
                meaning = "So much to say. I have been rehearsing this since you left the room."
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 4
            }
            features.peakLevel >= -6f -> {
                tone = "Dramatic announcement"
                meaning = "HUMAN. I have an urgent announcement. It is about dinner."
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 2
            }
            features.longestBurst < 0.35 -> {
                tone = "Tiny squeak"
                meaning = "A very small opinion, delivered with great confidence."
                replyCategory = SoundCategory.AFFECTION
                baseLevel = 1
            }
            else -> {
                tone = "Polite demand"
                meaning = "Human. Attention. Preferably in snack form."
                replyCategory = SoundCategory.FOOD_TIME
                baseLevel = 1
            }
        }

        val level = if (features.duration >= 6.0) min(5, baseLevel + 1) else baseLevel
        return CatSpeechTranslation(
            speech = speech,
            meaning = meaning,
            tone = tone,
            chatterLevel = max(1, level),
            replyCategory = replyCategory,
        )
    }

    companion object {
        fun speechSummary(features: CatVoiceFeatures): String {
            if (features.burstCount <= 0) return "No meow detected"
            val unit = if (features.burstCount == 1) "meow" else "meows"
            val seconds = String.format(Locale.US, "%.1f", features.duration)
            return "${features.burstCount} $unit · ${seconds}s"
        }
    }
}
