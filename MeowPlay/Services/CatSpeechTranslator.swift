import Foundation

/// A quick-tap word the user can append when describing a talkative cat.
enum CatSoundToken: String, CaseIterable, Identifiable {
    case meow = "Meow"
    case mrrp = "Mrrp"
    case purr = "Purr"
    case chatter = "Ekekek"
    case hiss = "Hiss"
    case yowl = "Yowl"

    var id: String { rawValue }

    /// The word written into the text field when the chip is tapped.
    var word: String { rawValue.lowercased() }
}

/// The playful "what your cat meant" result for the Cat → Human direction.
struct CatSpeechTranslation: Equatable {
    let speech: String
    let meaning: String
    let tone: String
    /// 1...5: how much your cat had to say.
    let chatterLevel: Int
    /// Category of a sound you could play back as a reply, when one fits.
    let replyCategory: SoundCategory?

    var chatterLabel: String {
        switch chatterLevel {
        case 1: return "One and done"
        case 2: return "A little chatty"
        case 3: return "Talkative"
        case 4: return "Very talkative"
        default: return "Certified chatterbox"
        }
    }
}

/// Maps typed or tapped cat sounds to a humorous human phrase.
/// Used as the no-microphone fallback for Cat → Human: keyword matching only, clearly entertainment.
struct CatSpeechTranslator {
    private enum Group: String, CaseIterable, Hashable {
        case hiss
        case yowl
        case purr
        case chatter
        case trill
        case meow
    }

    // Base forms only, so one word is never counted twice by a longer alias.
    private static let patterns: [Group: [String]] = [
        .hiss: ["hiss", "hss", "哈气", "哈", "嘶"],
        .yowl: ["yowl", "howl", "awoo", "wail", "scream", "caterwaul", "嗷", "嚎", "尖叫"],
        .purr: ["purr", "呼噜", "咕噜", "打呼"],
        .chatter: ["ekek", "chatter", "keke", "咔咔", "嘎嘎"],
        .trill: ["mrr", "brrp", "trill", "chirp", "唧", "啾"],
        .meow: ["meow", "mew", "miao", "喵"]
    ]

    func translate(_ speech: String) -> CatSpeechTranslation? {
        let trimmed = speech.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }

        let normalized = trimmed.lowercased()
        let counts = Dictionary(uniqueKeysWithValues: Group.allCases.map { group in
            (group, Self.count(of: group, in: normalized))
        })
        let totalUnits = counts.values.reduce(0, +)

        // Highest count wins; ties keep the earlier (more specific) group in `Group.allCases`.
        let maxCount = counts.values.max() ?? 0
        let dominant: Group? = maxCount > 0 ? Group.allCases.first { counts[$0] == maxCount } : nil

        let meaning: String
        let tone: String
        let replyCategory: SoundCategory?
        switch dominant {
        case .some(.hiss):
            tone = "Boundary time"
            meaning = "Back off, human. This lap is closed."
            replyCategory = nil
        case .some(.yowl):
            tone = "Dramatic — possibly 3 a.m."
            meaning = "It is 3 a.m. Somewhere, a human was sleeping. Not anymore."
            replyCategory = .attention
        case .some(.purr):
            tone = "Maximum cozy"
            meaning = "I am comfortable. Do not move your lap for the next four hours."
            replyCategory = .affection
        case .some(.chatter):
            tone = "Bird patrol"
            meaning = "Bird! Bird! Look at the bird! Why can't I reach the bird?"
            replyCategory = .playTime
        case .some(.trill):
            tone = "Friendly hello"
            meaning = "Hello. I have decided to acknowledge your existence."
            replyCategory = .comeHere
        case .some(.meow):
            if totalUnits >= 4 {
                tone = "Full presentation"
                meaning = "I have prepared a twelve-part presentation about dinner, and you will hear every slide."
            } else if totalUnits >= 2 {
                tone = "Follow-up negotiation"
                meaning = "I said it once. Now I've said it twice. This is a follow-up about the snack."
            } else {
                tone = "Polite demand"
                meaning = "Human. Attention. Preferably in snack form."
            }
            replyCategory = .foodTime
        case .none:
            tone = "Certified cat monologue"
            meaning = "Something very important, delivered with total confidence. Translation pending — cats remain a mystery."
            replyCategory = nil
        }

        let chatterLevel: Int
        if totalUnits > 0 {
            chatterLevel = min(5, totalUnits)
        } else {
            let words = normalized.split { $0.isWhitespace || $0.isNewline }.count
            chatterLevel = min(5, max(1, words))
        }

        return CatSpeechTranslation(
            speech: trimmed,
            meaning: meaning,
            tone: tone,
            chatterLevel: max(1, chatterLevel),
            replyCategory: replyCategory
        )
    }

    private static func count(of group: Group, in text: String) -> Int {
        (patterns[group] ?? []).reduce(0) { total, pattern in
            total + text.components(separatedBy: pattern).count - 1
        }
    }
}
