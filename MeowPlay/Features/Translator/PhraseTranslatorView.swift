import SwiftData
import SwiftUI

struct PhraseTranslatorView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @EnvironmentObject private var entitlements: EntitlementStore
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @State private var phrase = ""
    @State private var translation: PhraseTranslation?
    @State private var localError: String?
    @State private var isShowingSafetyAlert = false
    @State private var isShowingPaywall = false

    private let translator = PhraseTranslator()

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                ScrollView {
                    VStack(alignment: .leading, spacing: 22) {
                        intro
                        input
                        result
                        safetyNote
                    }
                    .padding()
                }
            }
            .navigationTitle("Cat Translator (for fun)")
            .alert("Start at low volume", isPresented: $isShowingSafetyAlert) {
                Button("Cancel", role: .cancel) {}
                Button("Play") {
                    didAcknowledgeSafety = true
                    requestPlay()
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

    private var intro: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                CatMascotView(mood: .curious, size: 84, animated: true)
                VStack(alignment: .leading, spacing: 4) {
                    Label("Just for fun", systemImage: "sparkles")
                        .font(MeowTheme.captionFont)
                        .foregroundStyle(MeowTheme.roseInk)
                    Text("Turn human words into a cat-sound moment.")
                        .font(MeowTheme.font(26, .heavy))
                        .foregroundStyle(MeowTheme.textPrimary)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
            Text("Type a phrase and MeowPlay will choose a playful sound based on its mood.")
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
        }
    }

    private var input: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("What do you want to say?")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            TextField("For example: Come here, little friend", text: $phrase, axis: .vertical)
                .font(MeowTheme.bodyFont)
                .lineLimit(1...4)
                .padding(12)
                .background(MeowTheme.card, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                .overlay {
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(MeowTheme.cardBorder, lineWidth: 1)
                }
                .submitLabel(.go)
                .onSubmit { translate() }
            Button {
                translate()
            } label: {
                Label("Make It Meow", systemImage: "wand.and.stars")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowPrimaryButtonStyle())
            .disabled(phrase.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || catalog.cards.isEmpty)
        }
    }

    @ViewBuilder
    private var result: some View {
        if let translation {
            VStack(alignment: .leading, spacing: 14) {
                Text("Playful interpretation")
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.roseInk)
                    .textCase(.uppercase)
                Text("“\(translation.phrase)”")
                    .font(MeowTheme.headlineFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                Text("becomes \(translation.mood):")
                    .font(MeowTheme.bodyFont)
                    .foregroundStyle(MeowTheme.textSecondary)
                HStack {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(translation.card.title)
                            .font(MeowTheme.font(20, .bold))
                            .foregroundStyle(MeowTheme.textPrimary)
                        Text(translation.card.category.rawValue)
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.categoryColor(translation.card.category))
                    }
                    Spacer()
                    Button {
                        requestPlay()
                    } label: {
                        Image(systemName: playButtonImage(for: translation.card))
                            .font(.title3.weight(.bold))
                            .frame(width: 48, height: 48)
                    }
                    .buttonStyle(.plain)
                    .foregroundStyle(.white)
                    .background(MeowTheme.accentGradient, in: Circle())
                    .shadow(color: MeowTheme.strawberry.opacity(0.3), radius: 8, x: 0, y: 4)
                    .opacity(audioPlayer.cooldownSoundID == translation.card.id && audioPlayer.playingSoundID != translation.card.id ? 0.45 : 1)
                    .disabled(audioPlayer.cooldownSoundID == translation.card.id && audioPlayer.playingSoundID != translation.card.id)
                    .accessibilityLabel(playButtonLabel(for: translation.card))
                    .accessibilityHint("Plays once and never loops")
                }
                if translation.card.isPremium && !entitlements.unlocksAllSounds {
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

    private func translate() {
        translation = translator.translate(
            phrase,
            cards: catalog.cards,
            prefersFreeCards: !entitlements.unlocksAllSounds
        )
    }

    private func requestPlay() {
        guard let translation else { return }
        if audioPlayer.playingSoundID == translation.card.id {
            audioPlayer.stop()
        } else if audioPlayer.cooldownSoundID == translation.card.id {
            return
        } else if translation.card.isPremium && !entitlements.unlocksAllSounds {
            isShowingPaywall = true
        } else if didAcknowledgeSafety {
            playTranslation()
        } else {
            isShowingSafetyAlert = true
        }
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

    private func playTranslation() {
        guard let translation else { return }
        var message: String?
        guard PlaybackRecorder.play(
            translation.card,
            audioPlayer: audioPlayer,
            modelContext: modelContext,
            error: &message
        ) else {
            localError = message ?? "The audio could not be played."
            return
        }
        successfulPlayCount += 1
    }
}
