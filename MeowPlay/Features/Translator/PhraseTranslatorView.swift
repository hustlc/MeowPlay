import SwiftData
import SwiftUI
import UIKit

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
    @Environment(\.scenePhase) private var scenePhase
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @EnvironmentObject private var entitlements: EntitlementStore
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @StateObject private var recorder = CatVoiceRecorder()
    @State private var direction = Direction.humanToCat
    @State private var humanPhrase = ""
    @State private var catSpeech = ""
    @State private var humanResult: PhraseTranslation?
    @State private var catResult: CatSpeechTranslation?
    @State private var isTypedFallbackExpanded = false
    @State private var pendingCard: SoundCard?
    @State private var localError: String?
    @State private var isShowingSafetyAlert = false
    @State private var isShowingPaywall = false

    private let translator = PhraseTranslator()
    private let catTranslator = CatSpeechTranslator()
    private let voiceAnalyzer = CatVoiceAnalyzer()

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
                            typedFallback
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
            .onChange(of: direction) { _, newDirection in
                if newDirection == .humanToCat {
                    recorder.reset()
                }
            }
            .onChange(of: scenePhase) { _, newPhase in
                guard newPhase != .active else { return }
                if recorder.phase == .recording {
                    recorder.stop()
                }
                recorder.stopPlayback()
            }
            .onDisappear {
                recorder.reset()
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
                    Text(direction == .humanToCat ? "Turn human words into a cat-sound moment." : "Hear what your cat just said.")
                        .font(MeowTheme.font(26, .heavy))
                        .foregroundStyle(MeowTheme.textPrimary)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
            Text(direction == .humanToCat
                 ? "Type a phrase and MeowPlay will choose a playful sound based on its mood."
                 : "Record your cat's meows and MeowPlay turns their rhythm and loudness into a playful human phrase. On-device, for fun only.")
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
            Text("Catch your cat's meow")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            Text("Tap the microphone, let your cat talk for up to \(Int(CatVoiceRecorder.maxDuration)) seconds, then tap stop. MeowPlay reads the rhythm and loudness of the sound — not the words — and turns it into a playful human phrase.")
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)

            switch recorder.phase {
            case .idle:
                recordButton(
                    title: "Start Recording",
                    subtitle: "Tap to record your cat",
                    icon: "mic.fill"
                ) {
                    startRecording()
                }
            case .recording:
                recordingStage
            case .analyzing:
                HStack(spacing: 12) {
                    ProgressView()
                        .tint(MeowTheme.roseInk)
                    Text("Reading the meows…")
                        .font(MeowTheme.bodyFont.weight(.semibold))
                        .foregroundStyle(MeowTheme.textPrimary)
                }
                .frame(maxWidth: .infinity)
                .padding(18)
                .meowCard()
            case .finished:
                EmptyView()
            case .denied:
                microphoneDeniedCard
            case .failed(let message):
                recordingFailedCard(message)
            }
        }
    }

    private func recordButton(title: String, subtitle: String, icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(MeowTheme.accentGradient)
                        .frame(width: 88, height: 88)
                        .shadow(color: MeowTheme.strawberry.opacity(0.3), radius: 12, x: 0, y: 6)
                    Image(systemName: icon)
                        .font(.system(size: 32, weight: .bold))
                        .foregroundStyle(.white)
                }
                Text(title)
                    .font(MeowTheme.font(17, .bold))
                    .foregroundStyle(MeowTheme.textPrimary)
                Text(subtitle)
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.textSecondary)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 18)
            .background(MeowTheme.card, in: RoundedRectangle(cornerRadius: 24, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .stroke(MeowTheme.cardBorder, lineWidth: 1)
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .accessibilityHint(subtitle)
    }

    private var recordingStage: some View {
        VStack(spacing: 14) {
            HStack(spacing: 8) {
                Circle()
                    .fill(MeowTheme.strawberry)
                    .frame(width: 10, height: 10)
                Text("Recording…")
                    .font(MeowTheme.font(16, .bold))
                    .foregroundStyle(MeowTheme.strawberry)
                Spacer(minLength: 0)
                Text(String(format: "%.1f / %.0fs", recorder.elapsed, CatVoiceRecorder.maxDuration))
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.textSecondary)
                    .monospacedDigit()
            }
            waveform
                .frame(height: 64)
            Button {
                recorder.stop()
            } label: {
                VStack(spacing: 10) {
                    ZStack {
                        Circle()
                            .fill(MeowTheme.strawberry)
                            .frame(width: 84, height: 84)
                            .shadow(color: MeowTheme.strawberry.opacity(0.3), radius: 12, x: 0, y: 6)
                        Image(systemName: "stop.fill")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundStyle(.white)
                    }
                    Text("Stop & Translate")
                        .font(MeowTheme.font(17, .bold))
                        .foregroundStyle(MeowTheme.textPrimary)
                    Text("Tap to finish recording")
                        .font(MeowTheme.captionFont)
                        .foregroundStyle(MeowTheme.textSecondary)
                }
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Stop recording and translate")
        }
        .padding(16)
        .frame(maxWidth: .infinity)
        .meowCard()
    }

    @ViewBuilder
    private var waveform: some View {
        let level = CGFloat(max(0, min(1, recorder.meterLevel)))
        HStack(alignment: .center, spacing: 5) {
            ForEach(0..<20, id: \.self) { index in
                let wave = CGFloat(abs(sin(Double(index) * 0.8 + recorder.elapsed * 5)))
                Capsule()
                    .fill(MeowTheme.accentGradient)
                    .frame(width: 5, height: max(8, 10 + 54 * level * (0.3 + 0.7 * wave)))
                    .opacity(level > 0.02 ? 1 : 0.35)
            }
        }
        .frame(maxWidth: .infinity)
        .animation(.easeOut(duration: 0.08), value: recorder.meterLevel)
        .accessibilityHidden(true)
    }

    private var microphoneDeniedCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Label("Microphone access is off", systemImage: "mic.slash.fill")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            Text("Turn on microphone access for MeowPlay in Settings to record your cat. Recordings are processed on this device and never uploaded. You can still type or tap their sounds below.")
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)
            Button {
                openSystemSettings()
            } label: {
                Label("Open Settings", systemImage: "gearshape.fill")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowPrimaryButtonStyle())
            Button {
                startRecording()
            } label: {
                Text("Try Again")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowSoftButtonStyle())
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .meowCard()
    }

    private func recordingFailedCard(_ message: String) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Label("That didn’t record", systemImage: "exclamationmark.triangle.fill")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            Text(message)
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)
            Button {
                startRecording()
            } label: {
                Label("Try Again", systemImage: "mic.fill")
                    .frame(maxWidth: .infinity)
            }
            .buttonStyle(MeowPrimaryButtonStyle())
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .meowCard()
    }

    private var voiceResult: CatSpeechTranslation? {
        guard recorder.phase == .finished, let features = recorder.features else { return nil }
        return voiceAnalyzer.translate(features)
    }

    @ViewBuilder
    private var catResultView: some View {
        if let voiceResult {
            VStack(alignment: .leading, spacing: 10) {
                catResultCard(voiceResult, showsRecording: true)
                Button {
                    recordAgain()
                } label: {
                    Label("Record Another", systemImage: "arrow.counterclockwise")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(MeowSoftButtonStyle())
            }
        } else if let catResult {
            catResultCard(catResult, showsRecording: false)
        } else if recorder.phase == .idle || recorder.phase == .finished {
            MeowEmptyState(
                mood: .smug,
                title: "Waiting for the meows",
                message: "Tap the microphone and let your cat speak. No microphone? Type “meow” or tap the sounds they made below."
            )
            .meowCard()
        }
    }

    private func catResultCard(_ result: CatSpeechTranslation, showsRecording: Bool) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("What your cat meant")
                .font(MeowTheme.captionFont)
                .foregroundStyle(MeowTheme.roseInk)
                .textCase(.uppercase)
            HStack(alignment: .firstTextBaseline, spacing: 8) {
                Image(systemName: showsRecording ? "waveform" : "text.bubble.fill")
                    .foregroundStyle(MeowTheme.roseInk)
                Text(result.speech)
                    .font(MeowTheme.headlineFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Text(result.tone)
                .font(MeowTheme.captionFont)
                .foregroundStyle(MeowTheme.textSecondary)
            Text(result.meaning)
                .font(MeowTheme.font(20, .bold))
                .foregroundStyle(MeowTheme.textPrimary)
                .fixedSize(horizontal: false, vertical: true)
            chatterMeter(level: result.chatterLevel, label: result.chatterLabel)
            if showsRecording {
                Divider().overlay(MeowTheme.cardBorder)
                HStack(spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Your recording")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.roseInk)
                            .textCase(.uppercase)
                        Text("Tap to replay your cat")
                            .font(MeowTheme.font(17, .bold))
                            .foregroundStyle(MeowTheme.textPrimary)
                        Text("Kept only on this device")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.textSecondary)
                    }
                    Spacer(minLength: 0)
                    Button {
                        toggleRecordingPlayback()
                    } label: {
                        Image(systemName: recorder.isPlayingBack ? "stop.fill" : "play.fill")
                            .font(.title3.weight(.bold))
                            .frame(width: 48, height: 48)
                    }
                    .buttonStyle(.plain)
                    .foregroundStyle(.white)
                    .background(MeowTheme.accentGradient, in: Circle())
                    .shadow(color: MeowTheme.strawberry.opacity(0.3), radius: 8, x: 0, y: 4)
                    .accessibilityLabel(recorder.isPlayingBack ? "Stop your recording" : "Play your recording")
                }
            }
            if let reply = replyCard(for: result) {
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
            Text(showsRecording
                 ? "Rhythm and loudness only — not speech recognition. Recordings stay on this device and are never uploaded. Entertainment, not real translation."
                 : "Keyword matching only. Entertainment, not real translation. Cats remain a mystery.")
                .font(.caption2)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .meowCard()
    }

    private var typedFallback: some View {
        VStack(alignment: .leading, spacing: 12) {
            Button {
                withAnimation(.spring(response: 0.3, dampingFraction: 0.85)) {
                    isTypedFallbackExpanded.toggle()
                }
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "keyboard")
                    Text("No microphone? Type or tap instead")
                        .font(MeowTheme.font(15, .bold))
                    Spacer(minLength: 0)
                    Image(systemName: isTypedFallbackExpanded ? "chevron.up" : "chevron.down")
                        .font(.caption.weight(.bold))
                }
                .foregroundStyle(MeowTheme.roseInk)
                .padding(14)
                .background(MeowTheme.card, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                .overlay {
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(MeowTheme.cardBorder, lineWidth: 1)
                }
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Type or tap your cat's sounds instead")
            .accessibilityValue(isTypedFallbackExpanded ? "Expanded" : "Collapsed")

            if isTypedFallbackExpanded {
                VStack(alignment: .leading, spacing: 12) {
                    HStack {
                        Text("Or describe the sounds they made")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.textSecondary)
                        Spacer(minLength: 0)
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
                    Button {
                        decodeCatSpeech()
                    } label: {
                        Label("Decode This Meow", systemImage: "ear.fill")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(MeowPrimaryButtonStyle())
                    .disabled(catSpeech.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || catalog.cards.isEmpty)
                }
                .padding(14)
                .background(MeowTheme.card, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
                .overlay {
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(MeowTheme.cardBorder, lineWidth: 1)
                }
            }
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

    private func startRecording() {
        catResult = nil
        Task {
            await recorder.start()
        }
    }

    private func recordAgain() {
        recorder.reset()
        catResult = nil
    }

    private func toggleRecordingPlayback() {
        if !recorder.isPlayingBack, audioPlayer.playingSoundID != nil {
            audioPlayer.stop()
        }
        recorder.togglePlayback()
    }

    private func openSystemSettings() {
        guard let url = URL(string: UIApplication.openSettingsURLString) else { return }
        UIApplication.shared.open(url)
    }

    private func decodeCatSpeech() {
        if recorder.phase != .idle {
            recorder.reset()
        }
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
        recorder.stopPlayback()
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
