import SwiftData
import SwiftUI

struct PhraseTranslatorView: View {
    private enum Direction: String, CaseIterable, Identifiable {
        case humanToCat = "Human → Cat"
        case catToHuman = "Cat → Human"

        var id: String { rawValue }

        var accessibilityLabel: String {
            self == .humanToCat ? "Human to cat" : "Cat to human"
        }
    }

    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @EnvironmentObject private var entitlements: EntitlementStore
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @State private var direction = Direction.humanToCat
    @State private var humanPhrase = ""
    @State private var catSpeech = ""
    @State private var humanResult: PhraseTranslation?
    @State private var catResult: CatSpeechTranslation?
    @State private var pendingCard: SoundCard?
    @State private var localError: String?
    @State private var isShowingSafetyAlert = false
    @State private var isShowingPaywall = false

    private let translator = PhraseTranslator()
    private let catTranslator = CatSpeechTranslator()

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                ScrollView {
                    VStack(alignment: .leading, spacing: 20) {
                        intro
                        directionPicker
                        if direction == .humanToCat {
                            humanInput
                            humanResultView
                        } else {
                            catInput
                            catResultView
                        }
                        safetyNote
                    }
                    .padding()
                }
            }
            .navigationTitle("Cat Translator (for fun)")
            .alert("Start at low volume", isPresented: $isShowingSafetyAlert) {
                Button("Cancel", role: .cancel) {
                    pendingCard = nil
                }
                Button("Play") {
                    didAcknowledgeSafety = true
                    if let card = pendingCard {
                        play(card)
                    }
                    pendingCard = nil
                }
            } message: {
                Text("This is a playful sound choice, not a real translation. Stop playback if your cat seems uncomfortable.")
            }
            .alert("Couldn’t play that sound", isPresented: errorBinding) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(localError ?? "Please try again.")
            }
            .sheet(isPresented: $isShowingPaywall) {
                PaywallView()
            }
        }
    }

    // MARK: - Intro and direction picker

    private var intro: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                CatMascotView(mood: direction == .humanToCat ? .curious : .smug, size: 84, animated: true)
                    .id(direction)
                VStack(alignment: .leading, spacing: 4) {
                    Label("Just for fun", systemImage: "sparkles")
                        .font(MeowTheme.captionFont)
                        .foregroundStyle(MeowTheme.roseInk)
                    Text(direction == .humanToCat ? "Turn human words into a cat-sound moment." : "Decode what your cat just said.")
                        .font(MeowTheme.font(26, .heavy))
                        .foregroundStyle(MeowTheme.textPrimary)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
            Text(direction == .humanToCat
                 ? "Type a phrase and MeowPlay will choose a playful sound based on its mood."
                 : "Type your cat's meows, or tap the sounds they made. Made for talkative cats and their confused humans.")
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)
        }
    }

    private var directionPicker: some View {
        HStack(spacing: 4) {
            ForEach(Direction.allCases) { option in
                Button {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.82)) {
                        direction = option
                    }
                } label: {
                    Text(option.rawValue)
                        .font(MeowTheme.font(14, .bold))
                        .foregroundStyle(direction == option ? Color.white : MeowTheme.textSecondary)
                        .padding(.vertical, 10)
                        .frame(maxWidth: .infinity)
                        .background {
                            if direction == option {
                                Capsule().fill(MeowTheme.accentGradient)
                            }
                        }
                }
                .buttonStyle(.plain)
                .accessibilityLabel(option.accessibilityLabel)
                .accessibilityAddTraits(direction == option ? [.isSelected] : [])
            }
        }
        .padding(4)
        .background(MeowTheme.card, in: Capsule())
        .overlay(Capsule().stroke(MeowTheme.cardBorder, lineWidth: 1))
    }

    private func phraseField(_ placeholder: String, text: Binding<String>) -> some View {
        TextField(placeholder, text: text, axis: .vertical)
            .font(MeowTheme.bodyFont)
            .lineLimit(1...4)
            .padding(12)
            .background(MeowTheme.card, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(MeowTheme.cardBorder, lineWidth: 1)
            }
            .submitLabel(.go)
            .onSubmit {
                if direction == .humanToCat {
                    translateHumanPhrase()
                } else {
                    decodeCatSpeech()
                }
            }
    }

    // MARK: - Human → Cat

    private var humanInput: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("What do you want to say?")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            phraseField("For example: Come here, little friend", text: $humanPhrase)
            Button {
                translateHumanPhrase()
            } label: {
                Label("Make It Meow", systemImage: "wand.and.stars")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowPrimaryButtonStyle())
            .disabled(humanPhrase.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || catalog.cards.isEmpty)
        }
    }

    @ViewBuilder
    private var humanResultView: some View {
        if let humanResult {
            VStack(alignment: .leading, spacing: 14) {
                Text("Playful interpretation")
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.roseInk)
                    .textCase(.uppercase)
                Text("“\(humanResult.phrase)”")
                    .font(MeowTheme.headlineFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                Text("becomes \(humanResult.mood):")
                    .font(MeowTheme.bodyFont)
                    .foregroundStyle(MeowTheme.textSecondary)
                HStack {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(humanResult.card.title)
                            .font(MeowTheme.font(20, .bold))
                            .foregroundStyle(MeowTheme.textPrimary)
                        Text(humanResult.card.category.rawValue)
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.categoryColor(humanResult.card.category))
                    }
                    Spacer()
                    playButton(for: humanResult.card)
                }
                if humanResult.card.isPremium && !entitlements.unlocksAllSounds {
                    Label("Premium sound. Unlock MeowPlay Premium to play this result.", systemImage: "lock.fill")
                        .font(.caption)
                        .foregroundStyle(MeowTheme.textSecondary)
                }
                Text("Keyword match only. Entertainment, not real translation.")
                    .font(.caption2)
                    .foregroundStyle(MeowTheme.textSecondary)
            }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .meowCard()
        } else {
            MeowEmptyState(
                mood: .curious,
                title: "Your result will appear here",
                message: "Try “过来陪我玩” or “I love you, cat.”"
            )
            .meowCard()
        }
    }

    // MARK: - Cat → Human

    private var catInput: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("What did your cat just say?")
                    .font(MeowTheme.headlineFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                Spacer()
                if !catSpeech.isEmpty {
                    Button("Clear") {
                        catSpeech = ""
                        catResult = nil
                    }
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.roseInk)
                    .accessibilityLabel("Clear what your cat said")
                }
            }
            phraseField("Type it out: meow, meow meow, mrrp…", text: $catSpeech)

            VStack(alignment: .leading, spacing: 8) {
                Text("Or tap each sound your cat made")
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.textSecondary)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(CatSoundToken.allCases) { token in
                            Button {
                                append(token)
                            } label: {
                                Text(token.rawValue)
                                    .font(MeowTheme.font(13, .bold))
                                    .foregroundStyle(MeowTheme.textPrimary)
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 8)
                                    .background(MeowTheme.card, in: Capsule())
                                    .overlay(Capsule().stroke(MeowTheme.cardBorder, lineWidth: 1))
                            }
                            .buttonStyle(.plain)
                            .accessibilityHint("Adds \(token.word) to what your cat said and decodes it")
                        }
                    }
                    .padding(.vertical, 2)
                }
            }

            Button {
                decodeCatSpeech()
            } label: {
                Label("Decode This Meow", systemImage: "ear.fill")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowPrimaryButtonStyle())
            .disabled(catSpeech.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || catalog.cards.isEmpty)
        }
    }

    @ViewBuilder
    private var catResultView: some View {
        if let catResult {
            VStack(alignment: .leading, spacing: 14) {
                Text("What your cat meant")
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.roseInk)
                    .textCase(.uppercase)
                Text("“\(catResult.speech)”")
                    .font(MeowTheme.headlineFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                    .fixedSize(horizontal: false, vertical: true)
                Text(catResult.tone)
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.textSecondary)
                Text(catResult.meaning)
                    .font(MeowTheme.font(20, .bold))
                    .foregroundStyle(MeowTheme.textPrimary)
                    .fixedSize(horizontal: false, vertical: true)
                chatterMeter(level: catResult.chatterLevel, label: catResult.chatterLabel)
                if let reply = replyCard(for: catResult) {
                    Divider().overlay(MeowTheme.cardBorder)
                    HStack(spacing: 12) {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("Suggested reply")
                                .font(MeowTheme.captionFont)
                                .foregroundStyle(MeowTheme.roseInk)
                                .textCase(.uppercase)
                            Text(reply.title)
                                .font(MeowTheme.font(17, .bold))
                                .foregroundStyle(MeowTheme.textPrimary)
                            Text(reply.category.rawValue)
                                .font(MeowTheme.captionFont)
                                .foregroundStyle(MeowTheme.categoryColor(reply.category))
                        }
                        Spacer(minLength: 0)
                        playButton(for: reply)
                    }
                }
                Text("Keyword matching only. Entertainment, not real translation. Cats remain a mystery.")
                    .font(.caption2)
                    .foregroundStyle(MeowTheme.textSecondary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .meowCard()
        } else {
            MeowEmptyState(
                mood: .smug,
                title: "Waiting for the meows",
                message: "Type “meow”, tap the sounds your cat made, or try “meow meow meow meow” for a talkative one."
            )
            .meowCard()
        }
    }

    private func chatterMeter(level: Int, label: String) -> some View {
        HStack(spacing: 8) {
            HStack(spacing: 4) {
                ForEach(1...5, id: \.self) { index in
                    Image(systemName: index <= level ? "bubble.left.fill" : "bubble.left")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(index <= level ? MeowTheme.roseInk : MeowTheme.cardBorder)
                }
            }
            Text(label)
                .font(MeowTheme.captionFont)
                .foregroundStyle(MeowTheme.textSecondary)
            Spacer(minLength: 0)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Chatterbox level \(level) of 5. \(label).")
    }

    private var safetyNote: some View {
        Label("Entertainment only. Cats may respond differently. Start quietly and stop if your cat seems uncomfortable.", systemImage: "speaker.wave.1.fill")
            .font(MeowTheme.captionFont)
            .foregroundStyle(MeowTheme.mintInk)
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(MeowTheme.mint.opacity(0.20), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }

    private var errorBinding: Binding<Bool> {
        Binding(
            get: { localError != nil },
            set: { if !$0 { localError = nil } }
        )
    }

    // MARK: - Actions

    private func translateHumanPhrase() {
        humanResult = translator.translate(
            humanPhrase,
            cards: catalog.cards,
            prefersFreeCards: !entitlements.unlocksAllSounds
        )
    }

    private func decodeCatSpeech() {
        catResult = catTranslator.translate(catSpeech)
    }

    private func append(_ token: CatSoundToken) {
        let trimmed = catSpeech.trimmingCharacters(in: .whitespacesAndNewlines)
        catSpeech = trimmed.isEmpty ? token.word : "\(trimmed) \(token.word)"
        decodeCatSpeech()
    }

    private func replyCard(for result: CatSpeechTranslation) -> SoundCard? {
        guard let category = result.replyCategory else { return nil }
        return catalog.cards(in: category).first
    }

    private func togglePlay(_ card: SoundCard) {
        if audioPlayer.playingSoundID == card.id {
            audioPlayer.stop()
        } else if audioPlayer.cooldownSoundID == card.id {
            return
        } else if card.isPremium && !entitlements.unlocksAllSounds {
            isShowingPaywall = true
        } else if didAcknowledgeSafety {
            play(card)
        } else {
            pendingCard = card
            isShowingSafetyAlert = true
        }
    }

    private func play(_ card: SoundCard) {
        var message: String?
        guard PlaybackRecorder.play(
            card,
            audioPlayer: audioPlayer,
            modelContext: modelContext,
            error: &message
        ) else {
            localError = message ?? "The audio could not be played."
            return
        }
        successfulPlayCount += 1
    }

    private func playButton(for card: SoundCard) -> some View {
        Button {
            togglePlay(card)
        } label: {
            Image(systemName: playButtonImage(for: card))
                .font(.title3.weight(.bold))
                .frame(width: 48, height: 48)
        }
        .buttonStyle(.plain)
        .foregroundStyle(.white)
        .background(MeowTheme.accentGradient, in: Circle())
        .shadow(color: MeowTheme.strawberry.opacity(0.3), radius: 8, x: 0, y: 4)
        .opacity(audioPlayer.cooldownSoundID == card.id && audioPlayer.playingSoundID != card.id ? 0.45 : 1)
        .disabled(audioPlayer.cooldownSoundID == card.id && audioPlayer.playingSoundID != card.id)
        .accessibilityLabel(playButtonLabel(for: card))
        .accessibilityHint("Plays once and never loops")
    }

    private func playButtonImage(for card: SoundCard) -> String {
        if audioPlayer.playingSoundID == card.id {
            return "stop.fill"
        }
        return card.isPremium && !entitlements.unlocksAllSounds ? "lock.fill" : "play.fill"
    }

    private func playButtonLabel(for card: SoundCard) -> String {
        if audioPlayer.playingSoundID == card.id {
            return "Stop sound"
        }
        return card.isPremium && !entitlements.unlocksAllSounds
            ? "Unlock Premium to play sound"
            : "Play cat sound"
    }
}
