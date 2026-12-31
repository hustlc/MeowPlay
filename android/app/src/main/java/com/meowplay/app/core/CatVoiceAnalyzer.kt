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
                meaning = "一声喵都没检测到。在猫的语言里，沉默也是一种表态。",
                tone = "高冷沉默",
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
                tone = "完整汇报"
                meaning = "我准备了一场关于晚饭的十二页汇报，每一页你都要听完。"
                replyCategory = SoundCategory.FOOD_TIME
                baseLevel = 5
            }
            features.burstCount == 3 -> {
                tone = "三幕大戏"
                meaning = "我有三点要讲。你会按顺序全部听完，而且带感情。"
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 4
            }
            features.burstCount == 2 -> {
                tone = "连续谈判"
                meaning = "我已经说过一遍了，现在又说了一遍。这是关于零食的后续沟通。"
                replyCategory = SoundCategory.FOOD_TIME
                baseLevel = 3
            }
            features.longestBurst >= 1.6 && features.levelVariation <= 3.6f -> {
                tone = "满格舒服"
                meaning = "我很舒服。接下来四个小时，请不要挪动你的大腿。"
                replyCategory = SoundCategory.AFFECTION
                baseLevel = 2
            }
            features.longestBurst >= 1.6 -> {
                tone = "长篇独白"
                meaning = "想说的话太多了。从你离开房间开始，我就一直在彩排。"
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 4
            }
            features.peakLevel >= -6f -> {
                tone = "紧急宣布"
                meaning = "人类！我有重要通知！是关于晚饭的。"
                replyCategory = SoundCategory.ATTENTION
                baseLevel = 2
            }
            features.longestBurst < 0.35 -> {
                tone = "小声嘀咕"
                meaning = "一个很小的意见，但说得非常有自信。"
                replyCategory = SoundCategory.AFFECTION
                baseLevel = 1
            }
            else -> {
                tone = "礼貌要求"
                meaning = "人类。注意我。最好是零食形式。"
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
            if (features.burstCount <= 0) return "未检测到猫叫"
            val seconds = String.format(Locale.US, "%.1f", features.duration)
            return "${features.burstCount} 声喵叫 · ${seconds} 秒"
        }
    }
}
