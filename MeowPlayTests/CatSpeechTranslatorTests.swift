import XCTest
@testable import MeowPlay

final class CatSpeechTranslatorTests: XCTestCase {
    private let translator = CatSpeechTranslator()

    func testBlankSpeechReturnsNoTranslation() {
        XCTAssertNil(translator.translate(""))
        XCTAssertNil(translator.translate("   \n  "))
    }

    func testSingleMeowIsPoliteDemand() {
        let result = translator.translate("meow")

        XCTAssertEqual(result?.speech, "meow")
        XCTAssertEqual(result?.tone, "Polite demand")
        XCTAssertEqual(result?.meaning, "Human. Attention. Preferably in snack form.")
        XCTAssertEqual(result?.chatterLevel, 1)
        XCTAssertEqual(result?.chatterLabel, "One and done")
        XCTAssertEqual(result?.replyCategory, .foodTime)
    }

    func testTwoMeowsAreFollowUpNegotiation() {
        let result = translator.translate("meow meow")

        XCTAssertEqual(result?.tone, "Follow-up negotiation")
        XCTAssertEqual(result?.chatterLevel, 2)
        XCTAssertEqual(result?.chatterLabel, "A little chatty")
    }

    func testThreeMeowsAreTalkative() {
        let result = translator.translate("meow meow meow")

        XCTAssertEqual(result?.tone, "Follow-up negotiation")
        XCTAssertEqual(result?.chatterLevel, 3)
        XCTAssertEqual(result?.chatterLabel, "Talkative")
    }

    func testFourMeowsAreFullPresentation() {
        let result = translator.translate("meow meow meow meow")

        XCTAssertEqual(result?.tone, "Full presentation")
        XCTAssertEqual(result?.chatterLevel, 4)
        XCTAssertEqual(result?.chatterLabel, "Very talkative")
        XCTAssertEqual(result?.replyCategory, .foodTime)
    }

    func testSixPlusMeowsCapChatterLevelAtFive() {
        let result = translator.translate("meow meow meow meow meow meow")

        XCTAssertEqual(result?.tone, "Full presentation")
        XCTAssertEqual(result?.chatterLevel, 5)
        XCTAssertEqual(result?.chatterLabel, "Certified chatterbox")
    }

    func testCaseAndWhitespaceAreNormalized() {
        let result = translator.translate("  MEOW  ")

        XCTAssertEqual(result?.speech, "MEOW")
        XCTAssertEqual(result?.tone, "Polite demand")
        XCTAssertEqual(result?.chatterLevel, 1)
    }

    func testChineseMeowsAreRecognized() {
        let result = translator.translate("喵喵喵喵")

        XCTAssertEqual(result?.tone, "Full presentation")
        XCTAssertEqual(result?.chatterLevel, 4)
    }

    func testPurrIsMaximumCozy() {
        let result = translator.translate("purrrr")

        XCTAssertEqual(result?.tone, "Maximum cozy")
        XCTAssertEqual(result?.meaning, "I am comfortable. Do not move your lap for the next four hours.")
        XCTAssertEqual(result?.replyCategory, .affection)
    }

    func testChinesePurrIsRecognized() {
        let result = translator.translate("呼噜呼噜")

        XCTAssertEqual(result?.tone, "Maximum cozy")
        XCTAssertEqual(result?.chatterLevel, 2)
        XCTAssertEqual(result?.replyCategory, .affection)
    }

    func testTrillIsFriendlyHello() {
        let result = translator.translate("mrrp")

        XCTAssertEqual(result?.tone, "Friendly hello")
        XCTAssertEqual(result?.replyCategory, .comeHere)
    }

    func testHissHasNoSuggestedReply() {
        let result = translator.translate("hiss")

        XCTAssertEqual(result?.tone, "Boundary time")
        XCTAssertNil(result?.replyCategory)
    }

    func testYowlIsDramatic() {
        let result = translator.translate("awoo")

        XCTAssertEqual(result?.tone, "Dramatic — possibly 3 a.m.")
        XCTAssertEqual(result?.replyCategory, .attention)
    }

    func testChineseYowlIsRecognized() {
        let result = translator.translate("嗷呜")

        XCTAssertEqual(result?.tone, "Dramatic — possibly 3 a.m.")
        XCTAssertEqual(result?.replyCategory, .attention)
    }

    func testChatterIsBirdPatrol() {
        let result = translator.translate("ekek ekek")

        XCTAssertEqual(result?.tone, "Bird patrol")
        XCTAssertEqual(result?.meaning, "Bird! Bird! Look at the bird! Why can't I reach the bird?")
        XCTAssertEqual(result?.replyCategory, .playTime)
        XCTAssertEqual(result?.chatterLevel, 2)
    }

    func testMostFrequentSoundWins() {
        let result = translator.translate("meow meow purrrr")

        XCTAssertEqual(result?.tone, "Follow-up negotiation")
        XCTAssertEqual(result?.chatterLevel, 3)
    }

    func testTiesKeepEarlierGroupOrder() {
        // hiss and purr both appear once; hiss comes first in Group.allCases.
        let result = translator.translate("hiss purr")

        XCTAssertEqual(result?.tone, "Boundary time")
        XCTAssertNil(result?.replyCategory)
    }

    func testUnknownSpeechIsACertifiedCatMonologue() {
        let result = translator.translate("blah blah blah")

        XCTAssertEqual(result?.tone, "Certified cat monologue")
        XCTAssertNil(result?.replyCategory)
        XCTAssertEqual(result?.chatterLevel, 3)
        XCTAssertEqual(result?.chatterLabel, "Talkative")
    }

    func testUnknownSingleWordHasAtLeastLevelOne() {
        let result = translator.translate("zzz")

        XCTAssertEqual(result?.tone, "Certified cat monologue")
        XCTAssertEqual(result?.chatterLevel, 1)
    }

    func testUnknownLongSpeechCapsAtLevelFive() {
        let result = translator.translate("one two three four five six seven")

        XCTAssertEqual(result?.tone, "Certified cat monologue")
        XCTAssertEqual(result?.chatterLevel, 5)
        XCTAssertEqual(result?.chatterLabel, "Certified chatterbox")
    }

    func testSoundTokensAreSixLowercaseWords() {
        XCTAssertEqual(CatSoundToken.allCases.map(\.word), ["meow", "mrrp", "purr", "ekekek", "hiss", "yowl"])
        XCTAssertEqual(Set(CatSoundToken.allCases.map(\.id)).count, 6)
    }

    func testChatterLabelsCoverAllLevels() {
        let expected = ["One and done", "A little chatty", "Talkative", "Very talkative", "Certified chatterbox"]

        for (index, label) in expected.enumerated() {
            let translation = CatSpeechTranslation(
                speech: "meow",
                meaning: "test",
                tone: "test",
                chatterLevel: index + 1,
                replyCategory: nil
            )
            XCTAssertEqual(translation.chatterLabel, label)
        }
    }
}
