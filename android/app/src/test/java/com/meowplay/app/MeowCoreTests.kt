package com.meowplay.app

import com.meowplay.app.core.CatSpeechTranslator
import com.meowplay.app.core.CatSoundToken
import com.meowplay.app.core.CatVoiceAnalyzer
import com.meowplay.app.core.CatVoiceFeatureExtractor
import com.meowplay.app.core.CatVoiceFeatures
import com.meowplay.app.core.PhraseTranslator
import com.meowplay.app.model.AccessTier
import com.meowplay.app.model.CatalogException
import com.meowplay.app.model.CatalogLoader
import com.meowplay.app.model.SoundCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogLoaderTest {
    private val json: String by lazy { File("src/main/assets/SoundCatalog.json").readText(Charsets.UTF_8) }

    @Test
    fun loadsBundledCatalog() {
        val cards = CatalogLoader.decodeAndValidate(json)
        assertEquals(29, cards.size)
        assertEquals(29, cards.map { it.id }.toSet().size)
        assertEquals(8, cards.count { it.tier == AccessTier.FREE })
        assertEquals(SoundCategory.entries.toSet(), cards.map { it.category }.toSet())
        assertEquals(5, cards.count { it.category == SoundCategory.GREETING })
        assertEquals(5, cards.count { it.category == SoundCategory.CALM_AND_COZY })
        assertTrue(cards.zipWithNext().all { (a, b) -> a.sortOrder < b.sortOrder })
    }

    @Test
    fun everyReferencedAssetExists() {
        val cards = CatalogLoader.decodeAndValidate(json)
        for (card in cards) {
            val audio = File("src/main/assets/audio/${card.assetName}")
            assertTrue("Missing asset ${card.assetName}", audio.exists())
        }
    }

    @Test(expected = CatalogException::class)
    fun rejectsEmptyCatalog() {
        CatalogLoader.decodeAndValidate("[]")
    }

    @Test(expected = CatalogException::class)
    fun rejectsDuplicateId() {
        val card = """{"id":"a","title":"A","category":"Affection","tier":"free","safetyTag":"gentle","assetName":"a.m4a","sortOrder":1,"contentVersion":1}"""
        CatalogLoader.decodeAndValidate("[$card,${card.replace("a.m4a", "b.m4a").replace("\"sortOrder\":1", "\"sortOrder\":2")}]")
    }

    @Test(expected = CatalogException::class)
    fun rejectsNonM4aAsset() {
        val card = """{"id":"a","title":"A","category":"Affection","tier":"free","safetyTag":"gentle","assetName":"a.mp3","sortOrder":1,"contentVersion":1}"""
        CatalogLoader.decodeAndValidate("[$card]")
    }

    @Test(expected = CatalogException::class)
    fun rejectsAllPremiumCatalog() {
        val card = """{"id":"a","title":"A","category":"Affection","tier":"premium","safetyTag":"gentle","assetName":"a.m4a","sortOrder":1,"contentVersion":1}"""
        CatalogLoader.decodeAndValidate("[$card]")
    }
}

class CatSpeechTranslatorTest {
    private val translator = CatSpeechTranslator()

    @Test
    fun emptyInputReturnsNull() {
        assertNull(translator.translate(""))
        assertNull(translator.translate("   "))
    }

    @Test
    fun singleMeowIsPoliteDemand() {
        val result = translator.translate("meow")!!
        assertEquals("礼貌要求", result.tone)
        assertEquals(SoundCategory.FOOD_TIME, result.replyCategory)
        assertEquals(1, result.chatterLevel)
    }

    @Test
    fun twoAndThreeMeowsAreFollowUpNegotiation() {
        assertEquals("连续谈判", translator.translate("meow meow")!!.tone)
        assertEquals("连续谈判", translator.translate("meow meow meow")!!.tone)
        assertEquals(3, translator.translate("meow meow meow")!!.chatterLevel)
    }

    @Test
    fun fourOrMoreMeowsAreFullPresentation() {
        val four = translator.translate("meow meow meow meow")!!
        assertEquals("完整汇报", four.tone)
        assertEquals(4, four.chatterLevel)
        assertEquals(5, translator.translate("meow meow meow meow meow meow")!!.chatterLevel)
    }

    @Test
    fun trimsAndIgnoresCase() {
        val result = translator.translate("  MeOw  ")!!
        assertEquals("MeOw", result.speech)
        assertEquals("礼貌要求", result.tone)
    }

    @Test
    fun recognisesChineseKeywords() {
        assertEquals("礼貌要求", translator.translate("喵")!!.tone)
        assertEquals("满格舒服", translator.translate("呼噜")!!.tone)
        assertEquals("戏精附体——可能是凌晨三点", translator.translate("嗷")!!.tone)
    }

    @Test
    fun recognisesEveryGroup() {
        assertEquals("哈气警告", translator.translate("hiss")!!.tone)
        assertNull(translator.translate("hiss")!!.replyCategory)
        assertEquals("戏精附体——可能是凌晨三点", translator.translate("yowl")!!.tone)
        assertEquals(SoundCategory.ATTENTION, translator.translate("yowl")!!.replyCategory)
        assertEquals("满格舒服", translator.translate("purr")!!.tone)
        assertEquals(SoundCategory.AFFECTION, translator.translate("purr")!!.replyCategory)
        assertEquals("小鸟巡逻", translator.translate("ekekek")!!.tone)
        assertEquals(SoundCategory.PLAY_TIME, translator.translate("ekekek")!!.replyCategory)
        assertEquals("友好打招呼", translator.translate("mrrp")!!.tone)
        assertEquals(SoundCategory.COME_HERE, translator.translate("mrrp")!!.replyCategory)
    }

    @Test
    fun majorityWinsAndTiesKeepEarlierGroup() {
        assertEquals("满格舒服", translator.translate("purr purr meow")!!.tone)
        // hiss comes before meow in group order, so a tie goes to hiss.
        assertEquals("哈气警告", translator.translate("hiss meow")!!.tone)
    }

    @Test
    fun unknownInputFallsBackToCatMonologue() {
        val single = translator.translate("blah")!!
        assertEquals("认证猫言猫语", single.tone)
        assertEquals(1, single.chatterLevel)
        assertNull(single.replyCategory)

        val threeWords = translator.translate("something very important")!!
        assertEquals(3, threeWords.chatterLevel)
        assertEquals(5, translator.translate("one two three four five six seven")!!.chatterLevel)
    }

    @Test
    fun tokenChipWordsAreChineseLabels() {
        assertEquals(listOf("喵", "咪呜", "呼噜", "咔咔", "哈气", "嗷呜"), CatSoundToken.entries.map { it.word })
        assertTrue(CatSoundToken.entries.all { it.word == it.label })
    }

    @Test
    fun chatterLabelsCoverAllFiveLevels() {
        val labels = (1..5).map { level ->
            translator.translate("meow".repeat(level).let { "meow ".repeat(level) })!!.chatterLabel
        }
        assertEquals(
            listOf("一声就够", "有点话痨", "挺能聊", "相当能聊", "认证话痨王"),
            labels,
        )
    }
}

class PhraseTranslatorTest {
    private val translator = PhraseTranslator()
    private val cards = CatalogLoader.decodeAndValidate(File("src/main/assets/SoundCatalog.json").readText())

    @Test
    fun mapsEachEnglishIntent() {
        assertEquals(SoundCategory.COME_HERE, translator.translate("Come here, little friend", cards)!!.card.category)
        assertEquals(SoundCategory.PLAY_TIME, translator.translate("let's play", cards)!!.card.category)
        assertEquals(SoundCategory.FOOD_TIME, translator.translate("dinner time", cards)!!.card.category)
        assertEquals(SoundCategory.AFFECTION, translator.translate("you are so cute", cards)!!.card.category)
        assertEquals(SoundCategory.ATTENTION, translator.translate("look at me", cards)!!.card.category)
        assertEquals(SoundCategory.CURIOUS_AND_SOCIAL, translator.translate("what is that", cards)!!.card.category)
    }

    @Test
    fun mapsChinesePhrases() {
        assertEquals(SoundCategory.COME_HERE, translator.translate("过来陪我玩", cards)!!.card.category)
        assertEquals(SoundCategory.FOOD_TIME, translator.translate("我饿了", cards)!!.card.category)
        assertEquals(SoundCategory.AFFECTION, translator.translate("抱抱", cards)!!.card.category)
    }

    @Test
    fun picksFirstCardOfCategoryBySortOrder() {
        val result = translator.translate("come here", cards)!!
        val expected = cards.filter { it.category == SoundCategory.COME_HERE }.minBy { it.sortOrder }
        assertEquals(expected.id, result.card.id)
        assertEquals("一份友好的邀请", result.mood)
    }

    @Test
    fun unknownPhraseFallsBackToGentleFirstCard() {
        val result = translator.translate("zzz", cards)!!
        assertEquals("一次温柔的猫叫猜测", result.mood)
        assertEquals(cards.minBy { it.sortOrder }.id, result.card.id)
    }

    @Test
    fun blankOrEmptyCardsReturnNull() {
        assertNull(translator.translate("   ", cards))
        assertNull(translator.translate("hello", emptyList()))
    }
}

class CatVoiceAnalyzerTest {
    private val analyzer = CatVoiceAnalyzer()

    private fun features(
        duration: Double = 3.0,
        bursts: Int = 1,
        longest: Double = 0.5,
        peak: Float = -20f,
        quiet: Float = -60f,
        variation: Float = 2f,
    ) = CatVoiceFeatures(duration, bursts, longest, 0.2, peak, quiet, variation)

    @Test
    fun silenceReportsNoMeow() {
        val result = analyzer.translate(features(bursts = 0))
        assertEquals("高冷沉默", result.tone)
        assertEquals("未检测到猫叫", result.speech)
        assertEquals(1, result.chatterLevel)
        assertNull(result.replyCategory)
    }

    @Test
    fun summaryUsesSingularAndPlural() {
        assertEquals("1 声喵叫 · 1.0 秒", CatVoiceAnalyzer.speechSummary(features(bursts = 1, duration = 1.0)))
        assertEquals("3 声喵叫 · 2.5 秒", CatVoiceAnalyzer.speechSummary(features(bursts = 3, duration = 2.5)))
        assertEquals("未检测到猫叫", CatVoiceAnalyzer.speechSummary(features(bursts = 0)))
    }

    @Test
    fun burstCountDrivesToneAndLevel() {
        val two = analyzer.translate(features(bursts = 2, duration = 2.0))
        assertEquals("连续谈判", two.tone)
        assertEquals(SoundCategory.FOOD_TIME, two.replyCategory)
        assertEquals(3, two.chatterLevel)

        val three = analyzer.translate(features(bursts = 3, duration = 2.0))
        assertEquals("三幕大戏", three.tone)
        assertEquals(SoundCategory.ATTENTION, three.replyCategory)
        assertEquals(4, three.chatterLevel)

        val four = analyzer.translate(features(bursts = 4, duration = 2.0))
        assertEquals("完整汇报", four.tone)
        assertEquals(SoundCategory.FOOD_TIME, four.replyCategory)
        assertEquals(5, four.chatterLevel)
    }

    @Test
    fun singleBurstBranches() {
        assertEquals("满格舒服", analyzer.translate(features(longest = 1.8, variation = 2f)).tone)
        assertEquals("长篇独白", analyzer.translate(features(longest = 1.8, variation = 5f)).tone)
        assertEquals("紧急宣布", analyzer.translate(features(longest = 0.8, peak = -3f)).tone)
        assertEquals("小声嘀咕", analyzer.translate(features(longest = 0.2, peak = -20f)).tone)
        assertEquals("礼貌要求", analyzer.translate(features(longest = 0.8, peak = -20f)).tone)
    }

    @Test
    fun longRecordingAddsOneLevelCappedAtFive() {
        assertEquals(2, analyzer.translate(features(bursts = 1, duration = 6.0, longest = 0.2, peak = -20f)).chatterLevel)
        assertEquals(5, analyzer.translate(features(bursts = 4, duration = 9.0)).chatterLevel)
        // Short recording stays at the base level.
        assertEquals(1, analyzer.translate(features(bursts = 1, duration = 2.0, longest = 0.2, peak = -20f)).chatterLevel)
    }

    @Test
    fun flatNoiseHasNoBursts() {
        val samples = List(40) { -40f }
        val result = CatVoiceFeatureExtractor.features(samples, duration = 2.0)
        assertEquals(0, result.burstCount)
        assertEquals(-40f, result.peakLevel)
        assertEquals(-40f, result.quietLevel)
    }

    @Test
    fun detectsOneBurstFromLoudMiddle() {
        // 20 quiet frames (-60) + 20 loud frames (-15) + 20 quiet frames, 50 ms frames = 3.0s
        val samples = List(20) { -60f } + List(20) { -15f } + List(20) { -60f }
        val result = CatVoiceFeatureExtractor.features(samples, duration = 3.0)
        assertEquals(1, result.burstCount)
        assertEquals(1.0, result.longestBurst, 0.001)
        assertEquals(0.333, result.activeRatio, 0.01)
    }

    @Test
    fun splitsBurstsSeparatedByLongGapAndMergesShortGap() {
        val loud = List(10) { -15f }
        val quiet = List(6) { -60f }
        // 5 quiet frames (0.25 s) still sits inside the 6-frame gap tolerance and keeps
        // at least 20% of frames quiet so the noise floor stays at -60 dB.
        val shortGap = List(5) { -60f }
        val twoBursts = CatVoiceFeatureExtractor.features(loud + quiet + loud, duration = 1.3)
        assertEquals(2, twoBursts.burstCount)

        val merged = CatVoiceFeatureExtractor.features(loud + shortGap + loud, duration = 1.25)
        assertEquals(1, merged.burstCount)
    }

    @Test
    fun filtersOutBurstsShorterThanOneHundredMilliseconds() {
        // A 1-frame (-0.05 s) blip followed by a long quiet tail must be ignored.
        val samples = listOf(-60f) + listOf(-10f) + List(40) { -60f }
        val result = CatVoiceFeatureExtractor.features(samples, duration = 2.1)
        assertEquals(0, result.burstCount)
    }

    @Test
    fun clampsOutOfRangeSamplesAndHandlesEmptyInput() {
        val empty = CatVoiceFeatureExtractor.features(emptyList(), duration = 2.0)
        assertEquals(0, empty.burstCount)
        assertEquals(-120f, empty.peakLevel)

        val clamped = CatVoiceFeatureExtractor.features(listOf(12f, -300f, -5f), duration = 0.15)
        assertNotNull(clamped)
        assertEquals(0f, clamped.peakLevel)
    }
}
