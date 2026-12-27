import SwiftData
import SwiftUI

struct CatalogView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var entitlements: EntitlementStore
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @State private var searchText = ""
    @State private var selectedCategory: SoundCategory?
    @State private var selectedCard: SoundCard?
    @State private var pendingCard: SoundCard?
    @State private var isShowingPaywall = false
    @State private var isShowingSafetyAlert = false
    @State private var localError: String?

    private var filteredCards: [SoundCard] {
        catalog.cards.filter { card in
            let categoryMatches = selectedCategory == nil || card.category == selectedCategory
            let searchMatches = searchText.isEmpty || card.title.localizedCaseInsensitiveContains(searchText)
            return categoryMatches && searchMatches
        }
    }

    /// Only categories that actually ship sounds get a filter chip, so no chip opens an empty grid.
    private var availableCategories: [SoundCategory] {
        let present = Set(catalog.cards.map(\.category))
        return SoundCategory.allCases.filter { present.contains($0) }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                Group {
                    if let errorMessage = catalog.errorMessage {
                        MeowEmptyState(mood: .shocked, title: "The cats are napping", message: errorMessage)
                    } else {
                        ScrollView {
                            VStack(alignment: .leading, spacing: 18) {
                                welcomeHeader
                                tipCard
                                safetyBanner
                                categoryPicker
                                if successfulPlayCount >= 3 && !entitlements.unlocksAllSounds {
                                    premiumBanner
                                }
                                soundGrid
                            }
                            .padding(.vertical)
                        }
                    }
                }
            }
            .navigationTitle("Cat Sounds")
            .searchable(text: $searchText, prompt: "Search playful intents")
            .onChange(of: availableCategories) { _, categories in
                if let selectedCategory, !categories.contains(selectedCategory) {
                    self.selectedCategory = nil
                }
            }
            .sheet(item: $selectedCard) { card in
                SoundDetailView(card: card)
                .presentationDetents([.medium, .large])
            }
            .sheet(isPresented: $isShowingPaywall) {
                PaywallView()
            }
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
                Text("Your cat may react differently. Stop playback if they move away, flatten their ears, or seem uncomfortable.")
            }
            .alert("Couldn’t play that sound", isPresented: errorBinding) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(localError ?? "Please try again.")
            }
        }
    }

    private var errorBinding: Binding<Bool> {
        Binding(
            get: { localError != nil },
            set: { if !$0 { localError = nil } }
        )
    }

    private func quickPlay(_ card: SoundCard) {
        if card.isPremium && !entitlements.unlocksAllSounds {
            isShowingPaywall = true
            return
        }
        if audioPlayer.playingSoundID == card.id {
            audioPlayer.stop()
            return
        }
        if audioPlayer.cooldownSoundID == card.id {
            return
        }
        if didAcknowledgeSafety {
            play(card)
        } else {
            pendingCard = card
            isShowingSafetyAlert = true
        }
    }

    private func play(_ card: SoundCard) {
        var message: String?
        if PlaybackRecorder.play(card, audioPlayer: audioPlayer, modelContext: modelContext, error: &message) {
            successfulPlayCount += 1
        } else {
            localError = message ?? "The audio could not be played."
        }
    }

    private var welcomeHeader: some View {
        HStack(spacing: 12) {
            CatMascotView(mood: .happy, size: 66, animated: true)
            VStack(alignment: .leading, spacing: 3) {
                Text("Hi, I'm Sugar")
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.roseInk)
                    .textCase(.uppercase)
                Text("Tap a card. One meow, no fuss.")
                    .font(MeowTheme.font(19, .bold))
                    .foregroundStyle(MeowTheme.textPrimary)
                    .fixedSize(horizontal: false, vertical: true)
            }
            Spacer(minLength: 0)
        }
        .padding(14)
        .meowCard()
        .padding(.horizontal)
    }

    /// Prominent, optional tip entry on the home screen. Copy stays factual:
    /// no prices, no purchase wording, and it never hints at unlocking anything.
    @ViewBuilder
    private var tipCard: some View {
        if entitlements.allAccessFree {
            Link(destination: AppConfiguration.supportURL) {
                HStack(spacing: 12) {
                    CatMascotView(mood: .eating, size: 52)
                    VStack(alignment: .leading, spacing: 3) {
                        Text("Buy Sugar a salmon treat")
                            .font(MeowTheme.font(16, .bold))
                            .foregroundStyle(MeowTheme.textPrimary)
                        Text("MeowPlay is free. Tips are optional, unlock nothing, and just keep Sugar in salmon.")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.textSecondary)
                            .fixedSize(horizontal: false, vertical: true)
                            .multilineTextAlignment(.leading)
                    }
                    Spacer(minLength: 0)
                    Image(systemName: "arrow.up.right.circle.fill")
                        .font(.system(size: 24, weight: .semibold))
                        .foregroundStyle(MeowTheme.roseInk)
                        .accessibilityHidden(true)
                }
                .padding(14)
                .background {
                    RoundedRectangle(cornerRadius: MeowTheme.cardRadius, style: .continuous)
                        .fill(MeowTheme.butter.opacity(0.22))
                }
                .overlay {
                    RoundedRectangle(cornerRadius: MeowTheme.cardRadius, style: .continuous)
                        .stroke(MeowTheme.butter.opacity(0.6), lineWidth: 1)
                }
                .shadow(color: MeowTheme.butter.opacity(0.18), radius: 10, x: 0, y: 4)
                .contentShape(RoundedRectangle(cornerRadius: MeowTheme.cardRadius, style: .continuous))
            }
            .buttonStyle(.plain)
            .padding(.horizontal)
            .accessibilityElement(children: .combine)
            .accessibilityLabel("Buy Sugar a salmon treat. Tips are optional and unlock nothing. Opens the MeowPlay support page.")
            .accessibilityAddTraits(.isLink)
        }
    }

    private var safetyBanner: some View {
        Label("Start at low volume. Stop if your cat moves away or seems uncomfortable.", systemImage: "speaker.wave.1.fill")
            .font(MeowTheme.captionFont)
            .foregroundStyle(MeowTheme.mintInk)
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(MeowTheme.mint.opacity(0.20), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
            .padding(.horizontal)
    }

    private var categoryPicker: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 10) {
                CategoryChip(title: "All", systemImage: "square.grid.2x2.fill", isSelected: selectedCategory == nil) {
                    selectedCategory = nil
                }
                ForEach(availableCategories) { category in
                    CategoryChip(title: category.rawValue, systemImage: category.systemImage, isSelected: selectedCategory == category) {
                        selectedCategory = category
                    }
                }
            }
            .padding(.horizontal)
        }
    }

    private var soundGrid: some View {
        LazyVGrid(columns: [GridItem(.adaptive(minimum: 150), spacing: 12)], spacing: 12) {
            ForEach(filteredCards) { card in
                SoundCardTile(
                    card: card,
                    isLocked: card.isPremium && !entitlements.unlocksAllSounds,
                    isPlaying: audioPlayer.playingSoundID == card.id
                ) {
                    quickPlay(card)
                } onLongPress: {
                    if card.isPremium && !entitlements.unlocksAllSounds {
                        isShowingPaywall = true
                    } else {
                        selectedCard = card
                    }
                }
            }
        }
        .padding(.horizontal)
    }

    private var premiumBanner: some View {
        Button {
            isShowingPaywall = true
        } label: {
            HStack {
                Image(systemName: "sparkles")
                    .font(.title2)
                VStack(alignment: .leading) {
                    Text("Explore Premium sounds")
                        .font(.headline)
                    Text("Premium sounds, unlimited favorites, and reaction history")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                Spacer()
                Image(systemName: "chevron.right")
            }
            .padding()
            .background(MeowTheme.lavender.opacity(0.16), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(MeowTheme.lavender.opacity(0.35), lineWidth: 1)
            }
        }
        .buttonStyle(.plain)
        .padding(.horizontal)
    }
}

private struct CategoryChip: View {
    let title: String
    let systemImage: String
    let isSelected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Label(title, systemImage: systemImage)
                .font(MeowTheme.font(14, .semibold))
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .foregroundStyle(isSelected ? Color.white : MeowTheme.textPrimary)
                .background {
                    if isSelected {
                        Capsule().fill(MeowTheme.accentGradient)
                    } else {
                        Capsule().fill(MeowTheme.card)
                    }
                }
                .overlay {
                    Capsule()
                        .stroke(isSelected ? Color.clear : MeowTheme.cardBorder, lineWidth: 1)
                }
                .shadow(color: isSelected ? MeowTheme.strawberry.opacity(0.28) : .clear, radius: 6, x: 0, y: 3)
        }
        .buttonStyle(.plain)
    }
}

struct SoundCardTile: View {
    let card: SoundCard
    let isLocked: Bool
    var isPlaying: Bool = false
    let action: () -> Void
    var onLongPress: (() -> Void)?

    private var tint: Color {
        MeowTheme.categoryColor(card.category)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                ZStack {
                    Circle()
                        .fill(tint.opacity(0.16))
                        .frame(width: 42, height: 42)
                    Image(systemName: card.category.systemImage)
                        .font(.system(size: 18, weight: .bold))
                        .foregroundStyle(tint)
                }
                Spacer()
                if isLocked {
                    Image(systemName: "lock.fill")
                        .foregroundStyle(MeowTheme.textSecondary)
                        .accessibilityHidden(true)
                } else {
                    Image(systemName: isPlaying ? "waveform" : "play.circle.fill")
                        .font(.system(size: 26, weight: .semibold))
                        .foregroundStyle(isPlaying ? MeowTheme.roseInk : tint)
                        .symbolEffect(.variableColor.iterative, options: .repeating, isActive: isPlaying)
                        .accessibilityHidden(true)
                }
            }
            Text(card.title)
                .font(MeowTheme.font(16, .bold))
                .foregroundStyle(MeowTheme.textPrimary)
                .lineLimit(2)
                .minimumScaleFactor(0.85)
                .frame(maxWidth: .infinity, alignment: .leading)
            Text(isPlaying ? "Playing…" : card.category.rawValue)
                .font(MeowTheme.captionFont)
                .foregroundStyle(isPlaying ? MeowTheme.roseInk : MeowTheme.textSecondary)
        }
        .padding(14)
        .frame(minHeight: 132)
        .background {
            ZStack {
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .fill(MeowTheme.card)
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .fill(
                        LinearGradient(
                            colors: [tint.opacity(isPlaying ? 0.24 : 0.13), tint.opacity(0.02)],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
            }
        }
        .overlay {
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(
                    isPlaying ? MeowTheme.roseInk.opacity(0.75) : tint.opacity(0.25),
                    lineWidth: isPlaying ? 2 : 1
                )
        }
        .shadow(color: tint.opacity(isPlaying ? 0.30 : 0.12), radius: isPlaying ? 14 : 8, x: 0, y: 5)
        .scaleEffect(isPlaying ? 1.03 : 1)
        .animation(.spring(response: 0.28, dampingFraction: 0.62), value: isPlaying)
        .contentShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .onTapGesture { action() }
        .onLongPressGesture(minimumDuration: 0.45) { onLongPress?() }
        .accessibilityElement(children: .ignore)
        .accessibilityAddTraits(.isButton)
        .accessibilityLabel(accessibilityLabel)
        .accessibilityHint("Tap to play. Long press for details.")
        .accessibilityAction { action() }
        .accessibilityAction(named: "Details") { onLongPress?() }
    }

    private var accessibilityLabel: String {
        if isLocked { return "\(card.title), Premium locked" }
        if isPlaying { return "\(card.title), playing. Tap to stop." }
        return "\(card.title), tap to play"
    }
}

