import XCTest
@testable import MeowPlay

final class CatVoiceAnalyzerTests: XCTestCase {
    private let analyzer = CatVoiceAnalyzer()
    private let silence: Float = -50
    private let meow: Float = -20

    // MARK: - Feature extraction

    func testEmptySamplesReturnSilentFeatures() {
        let features = CatVoiceFeatureExtractor.features(fromMeters: [], duration: 1.0)

        XCTAssertEqual(features.burstCount, 0)
        XCTAssertEqual(features.longestBurst, 0)
        XCTAssertEqual(features.activeRatio, 0)
        XCTAssertEqual(features.peakLevel, -120)
        XCTAssertEqual(features.quietLevel, -120)
        XCTAssertEqual(features.duration, 1.0)
    }

    func testNonPositiveDurationReturnsSilentFeatures() {
        let features = CatVoiceFeatureExtractor.features(fromMeters: [silence, meow, silence], duration: 0)

        XCTAssertEqual(features.burstCount, 0)
        XCTAssertEqual(features.peakLevel, -120)
    }

    func testFlatLoudInputIsTreatedAsNoiseNotMeows() {
        let flat = Array(repeating: Float(-20), count: 40)
        let features = CatVoiceFeatureExtractor.features(fromMeters: flat, duration: 2.0)

        XCTAssertEqual(features.burstCount, 0)
        XCTAssertEqual(features.peakLevel, -20)
        XCTAssertEqual(features.quietLevel, -20)
    }

    func testSingleBurstIsMeasured() {
        let levels = samples([(silence, 20), (meow, 10), (silence, 20)])
        let features = CatVoiceFeatureExtractor.features(fromMeters: levels, duration: 2.5)

        XCTAssertEqual(features.burstCount, 1)
        XCTAssertEqual(features.longestBurst, 0.5, accuracy: 0.0001)
        XCTAssertEqual(features.activeRatio, 0.2, accuracy: 0.0001)
        XCTAssertEqual(features.peakLevel, -20)
        XCTAssertEqual(features.quietLevel, -50)
        XCTAssertEqual(features.duration, 2.5)
    }

    func testGapLongerThanToleranceSplitsBursts() {
        // Two 0.30s bursts separated by 0.50s of silence (10 frames) become two meows.
        let levels = samples([(silence, 10), (meow, 6), (silence, 10), (meow, 6), (silence, 10)])
        let features = CatVoiceFeatureExtractor.features(fromMeters: levels, duration: 2.1)

        XCTAssertEqual(features.burstCount, 2)
        XCTAssertEqual(features.longestBurst, 0.3, accuracy: 0.0001)
    }

    func testShortGapMergesIntoOneBurst() {
        // A 0.25s dip (5 frames) is within the 0.30s tolerance, so it stays one burst.
        let levels = samples([(silence, 10), (meow, 6), (silence, 5), (meow, 6), (silence, 10)])
        let features = CatVoiceFeatureExtractor.features(fromMeters: levels, duration: 1.85)

        XCTAssertEqual(features.burstCount, 1)
        XCTAssertEqual(features.longestBurst, 0.85, accuracy: 0.0001)
    }

    func testBlipShorterThanMinimumIsIgnored() {
        // One active 50ms frame is shorter than the 100ms minimum burst.
        let levels = samples([(silence, 20), (meow, 1), (silence, 20)])
        let features = CatVoiceFeatureExtractor.features(fromMeters: levels, duration: 2.05)

        XCTAssertEqual(features.burstCount, 0)
        XCTAssertEqual(features.longestBurst, 0)
    }

    func testExtractorClampsLevelsToValidRange() {
        let features = CatVoiceFeatureExtractor.features(fromMeters: [10, 10, -500, -500], duration: 0.2)

        XCTAssertEqual(features.peakLevel, 0)
        XCTAssertEqual(features.quietLevel, -120)
        XCTAssertEqual(features.burstCount, 1)
        XCTAssertEqual(features.longestBurst, 0.1, accuracy: 0.0001)
    }

    func testFourBurstsAreCounted() {
        let levels = samples([
            (silence, 6), (meow, 4), (silence, 8),
            (meow, 4), (silence, 8),
            (meow, 4), (silence, 8),
            (meow, 4), (silence, 6)
        ])
        let features = CatVoiceFeatureExtractor.features(fromMeters: levels, duration: 2.6)

        XCTAssertEqual(features.burstCount, 4)
    }

    // MARK: - Playful translation

    func testSilenceGetsSilentTreatment() {
        let features = makeFeatures(burstCount: 0, peakLevel: -50, quietLevel: -50)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.speech, "No meow detected")
        XCTAssertEqual(result.tone, "Silent treatment")
        XCTAssertEqual(result.meaning, "Not a single meow was detected. In cat, silence is also a statement.")
        XCTAssertEqual(result.chatterLevel, 1)
        XCTAssertNil(result.replyCategory)
    }

    func testSingleShortMeowIsPoliteDemand() {
        let features = makeFeatures(burstCount: 1, longestBurst: 0.5, peakLevel: -20, duration: 2.5)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.speech, "1 meow · 2.5s")
        XCTAssertEqual(result.tone, "Polite demand")
        XCTAssertEqual(result.meaning, "Human. Attention. Preferably in snack form.")
        XCTAssertEqual(result.chatterLevel, 1)
        XCTAssertEqual(result.chatterLabel, "One and done")
        XCTAssertEqual(result.replyCategory, .foodTime)
    }

    func testTwoMeowsAreFollowUpNegotiation() {
        let features = makeFeatures(burstCount: 2, longestBurst: 0.3, peakLevel: -20, duration: 2.1)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.speech, "2 meows · 2.1s")
        XCTAssertEqual(result.tone, "Follow-up negotiation")
        XCTAssertEqual(result.chatterLevel, 3)
        XCTAssertEqual(result.replyCategory, .foodTime)
    }

    func testThreeMeowsAreThreeActDrama() {
        let features = makeFeatures(burstCount: 3, longestBurst: 0.3, peakLevel: -20, duration: 3.0)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Three-act drama")
        XCTAssertEqual(result.chatterLevel, 4)
        XCTAssertEqual(result.replyCategory, .attention)
    }

    func testFourMeowsAreFullPresentation() {
        let features = makeFeatures(burstCount: 4, longestBurst: 0.3, peakLevel: -20, duration: 3.0)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Full presentation")
        XCTAssertEqual(result.chatterLevel, 5)
        XCTAssertEqual(result.chatterLabel, "Certified chatterbox")
        XCTAssertEqual(result.replyCategory, .foodTime)
    }

    func testLongSteadyMeowIsMaximumCozy() {
        let features = makeFeatures(
            burstCount: 1,
            longestBurst: 2.0,
            peakLevel: -15,
            levelVariation: 2.0,
            duration: 3.0
        )
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Maximum cozy")
        XCTAssertEqual(result.meaning, "I am comfortable. Do not move your lap for the next four hours.")
        XCTAssertEqual(result.chatterLevel, 2)
        XCTAssertEqual(result.replyCategory, .affection)
    }

    func testLongWobblyMeowIsDramaticMonologue() {
        let features = makeFeatures(
            burstCount: 1,
            longestBurst: 2.0,
            peakLevel: -15,
            levelVariation: 8.0,
            duration: 3.0
        )
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Long, dramatic monologue")
        XCTAssertEqual(result.chatterLevel, 4)
        XCTAssertEqual(result.replyCategory, .attention)
    }

    func testVeryLoudMeowIsDramaticAnnouncement() {
        let features = makeFeatures(burstCount: 1, longestBurst: 0.5, peakLevel: -5, duration: 1.5)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Dramatic announcement")
        XCTAssertEqual(result.meaning, "HUMAN. I have an urgent announcement. It is about dinner.")
        XCTAssertEqual(result.chatterLevel, 2)
        XCTAssertEqual(result.replyCategory, .attention)
    }

    func testTinySqueak() {
        let features = makeFeatures(burstCount: 1, longestBurst: 0.2, peakLevel: -20, duration: 1.0)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.tone, "Tiny squeak")
        XCTAssertEqual(result.chatterLevel, 1)
        XCTAssertEqual(result.replyCategory, .affection)
    }

    func testLongRecordingRaisesChatterLevelByOne() {
        let short = makeFeatures(burstCount: 2, longestBurst: 0.3, peakLevel: -20, duration: 2.0)
        let long = makeFeatures(burstCount: 2, longestBurst: 0.3, peakLevel: -20, duration: 6.0)

        XCTAssertEqual(analyzer.translate(short).chatterLevel, 3)
        XCTAssertEqual(analyzer.translate(long).chatterLevel, 4)
    }

    func testChatterLevelNeverExceedsFive() {
        let features = makeFeatures(burstCount: 5, longestBurst: 0.3, peakLevel: -20, duration: 9.0)
        let result = analyzer.translate(features)

        XCTAssertEqual(result.chatterLevel, 5)
        XCTAssertEqual(result.tone, "Full presentation")
    }

    func testSpeechSummaryPluralizesMeows() {
        let one = makeFeatures(burstCount: 1, longestBurst: 0.4, peakLevel: -20, duration: 1.2)
        let three = makeFeatures(burstCount: 3, longestBurst: 0.4, peakLevel: -20, duration: 2.4)

        XCTAssertEqual(CatVoiceAnalyzer.speechSummary(one), "1 meow · 1.2s")
        XCTAssertEqual(CatVoiceAnalyzer.speechSummary(three), "3 meows · 2.4s")
        XCTAssertEqual(CatVoiceAnalyzer.speechSummary(makeFeatures(burstCount: 0)), "No meow detected")
    }

    // MARK: - Helpers

    private func samples(_ segments: [(Float, Int)]) -> [Float] {
        segments.flatMap { pair in Array(repeating: pair.0, count: pair.1) }
    }

    private func makeFeatures(
        burstCount: Int,
        longestBurst: TimeInterval = 0.4,
        peakLevel: Float = -20,
        quietLevel: Float = -50,
        levelVariation: Float = 2.0,
        duration: TimeInterval = 2.0
    ) -> CatVoiceFeatures {
        CatVoiceFeatures(
            duration: duration,
            burstCount: burstCount,
            longestBurst: longestBurst,
            activeRatio: 0.3,
            peakLevel: peakLevel,
            quietLevel: quietLevel,
            levelVariation: levelVariation
        )
    }
}
