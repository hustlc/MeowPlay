import Foundation

/// What the microphone recorder heard, reduced to a few shape features.
/// Levels are the dB values reported by AVAudioRecorder metering.
struct CatVoiceFeatures: Equatable {
    let duration: TimeInterval
    let burstCount: Int
    let longestBurst: TimeInterval
    let activeRatio: Double
    let peakLevel: Float
    let quietLevel: Float
    let levelVariation: Float
}

/// Turns a stream of metering samples (one every 50 ms) into burst and loudness features.
enum CatVoiceFeatureExtractor {
    static let frameInterval: TimeInterval = 0.05

    static func features(
        fromMeters samples: [Float],
        duration: TimeInterval,
        frameInterval: TimeInterval = CatVoiceFeatureExtractor.frameInterval
    ) -> CatVoiceFeatures {
        let silent = CatVoiceFeatures(
            duration: max(0, duration),
            burstCount: 0,
            longestBurst: 0,
            activeRatio: 0,
            peakLevel: -120,
            quietLevel: -120,
            levelVariation: 0
        )
        guard !samples.isEmpty, duration > 0, frameInterval > 0 else { return silent }

        let levels = samples.map { min(0, max(-120, $0)) }
        let ordered = levels.sorted()
        let quietIndex = Int(Double(ordered.count - 1) * 0.2)
        let quiet = ordered[quietIndex]
        let peak = ordered[ordered.count - 1]

        guard peak - quiet >= 8 else {
            return CatVoiceFeatures(
                duration: duration,
                burstCount: 0,
                longestBurst: 0,
                activeRatio: 0,
                peakLevel: peak,
                quietLevel: quiet,
                levelVariation: 0
            )
        }

        let threshold = max(quiet + 8, peak - 24)
        let gapTolerance = max(1, Int((0.30 / frameInterval).rounded()))
        let minimumBurstFrames = max(2, Int((0.10 / frameInterval).rounded()))

        var bursts: [(start: Int, end: Int)] = []
        var currentStart: Int?
        var lastActive = -1
        for (index, level) in levels.enumerated() where level >= threshold {
            if let start = currentStart {
                if index - lastActive > gapTolerance {
                    bursts.append((start, lastActive))
                    currentStart = index
                }
            } else {
                currentStart = index
            }
            lastActive = index
        }
        if let start = currentStart, lastActive >= start {
            bursts.append((start, lastActive))
        }

        let meaningful = bursts.filter { $0.end - $0.start + 1 >= minimumBurstFrames }
        guard !meaningful.isEmpty else {
            return CatVoiceFeatures(
                duration: duration,
                burstCount: 0,
                longestBurst: 0,
                activeRatio: 0,
                peakLevel: peak,
                quietLevel: quiet,
                levelVariation: 0
            )
        }

        var activeValues: [Float] = []
        var longestFrames = 0
        for burst in meaningful {
            let slice = Array(levels[burst.start...burst.end])
            activeValues.append(contentsOf: slice)
            longestFrames = max(longestFrames, slice.count)
        }

        let mean = activeValues.reduce(0, +) / Float(activeValues.count)
        let variance = activeValues.reduce(0) { $0 + ($1 - mean) * ($1 - mean) } / Float(activeValues.count)

        return CatVoiceFeatures(
            duration: duration,
            burstCount: meaningful.count,
            longestBurst: Double(longestFrames) * frameInterval,
            activeRatio: min(1, Double(activeValues.count) / Double(levels.count)),
            peakLevel: peak,
            quietLevel: quiet,
            levelVariation: variance.squareRoot()
        )
    }
}

/// Maps recorded cat-sound features to a humorous human phrase, a 1...5 chatter level,
/// and an optional suggested reply card. It only looks at rhythm and loudness, on device.
struct CatVoiceAnalyzer {
    func translate(_ features: CatVoiceFeatures) -> CatSpeechTranslation {
        let speech = Self.speechSummary(features)
        guard features.burstCount > 0 else {
            return CatSpeechTranslation(
                speech: speech,
                meaning: "Not a single meow was detected. In cat, silence is also a statement.",
                tone: "Silent treatment",
                chatterLevel: 1,
                replyCategory: nil
            )
        }

        let tone: String
        let meaning: String
        let replyCategory: SoundCategory?
        let baseLevel: Int
        switch features.burstCount {
        case 4...:
            tone = "Full presentation"
            meaning = "I have prepared a twelve-part presentation about dinner, and you will hear every slide."
            replyCategory = .foodTime
            baseLevel = 5
        case 3:
            tone = "Three-act drama"
            meaning = "I have three points. You will hear all three, in order, with feeling."
            replyCategory = .attention
            baseLevel = 4
        case 2:
            tone = "Follow-up negotiation"
            meaning = "I said it once. Now I've said it twice. This is a follow-up about the snack."
            replyCategory = .foodTime
            baseLevel = 3
        default:
            if features.longestBurst >= 1.6 && features.levelVariation <= 3.6 {
                tone = "Maximum cozy"
                meaning = "I am comfortable. Do not move your lap for the next four hours."
                replyCategory = .affection
                baseLevel = 2
            } else if features.longestBurst >= 1.6 {
                tone = "Long, dramatic monologue"
                meaning = "So much to say. I have been rehearsing this since you left the room."
                replyCategory = .attention
                baseLevel = 4
            } else if features.peakLevel >= -6 {
                tone = "Dramatic announcement"
                meaning = "HUMAN. I have an urgent announcement. It is about dinner."
                replyCategory = .attention
                baseLevel = 2
            } else if features.longestBurst < 0.35 {
                tone = "Tiny squeak"
                meaning = "A very small opinion, delivered with great confidence."
                replyCategory = .affection
                baseLevel = 1
            } else {
                tone = "Polite demand"
                meaning = "Human. Attention. Preferably in snack form."
                replyCategory = .foodTime
                baseLevel = 1
            }
        }

        let level = features.duration >= 6 ? min(5, baseLevel + 1) : baseLevel
        return CatSpeechTranslation(
            speech: speech,
            meaning: meaning,
            tone: tone,
            chatterLevel: max(1, level),
            replyCategory: replyCategory
        )
    }

    static func speechSummary(_ features: CatVoiceFeatures) -> String {
        guard features.burstCount > 0 else { return "No meow detected" }
        let unit = features.burstCount == 1 ? "meow" : "meows"
        let seconds = String(format: "%.1f", features.duration)
        return "\(features.burstCount) \(unit) · \(seconds)s"
    }
}
