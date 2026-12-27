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

    var body: some View {
        NavigationStack {
            Group {
                if let errorMessage = catalog.errorMessage {
                    ContentUnavailableView(
                        "Sounds unavailable",
                        systemImage: "exclamationmark.triangle",
                        description: Text(errorMessage)
                    )
                } else {
                    ScrollView {
                        VStack(alignment: .leading, spacing: 18) {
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
            .navigationTitle("Cat Sounds")
            .searchable(text: $searchText, prompt: "Search playful intents")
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

    private var safetyBanner: some View {
        Label("Start at low volume. Stop if your cat moves away or seems uncomfortable.", systemImage: "speaker.wave.1.fill")
            .font(.footnote)
            .foregroundStyle(.secondary)
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.orange.opacity(0.10), in: RoundedRectangle(cornerRadius: 14))
            .padding(.horizontal)
    }

    private var categoryPicker: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 10) {
                CategoryChip(title: "All", systemImage: "square.grid.2x2.fill", isSelected: selectedCategory == nil) {
                    selectedCategory = nil
                }
                ForEach(SoundCategory.allCases) { category in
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
            .background(.purple.opacity(0.12), in: RoundedRectangle(cornerRadius: 16))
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
                .font(.subheadline.weight(.medium))
                .padding(.horizontal, 13)
                .padding(.vertical, 9)
                .foregroundStyle(isSelected ? Color.white : Color.primary)
                .background(isSelected ? Color.purple : Color.secondary.opacity(0.12), in: Capsule())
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

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Image(systemName: card.category.systemImage)
                    .font(.title2)
                    .foregroundStyle(.purple)
                Spacer()
                if isLocked {
                    Image(systemName: "lock.fill")
                        .foregroundStyle(.secondary)
                        .accessibilityHidden(true)
                } else {
                    Image(systemName: isPlaying ? "waveform" : "play.circle.fill")
                        .font(.title2)
                        .foregroundStyle(.purple)
                        .symbolEffect(.variableColor.iterative, options: .repeating, isActive: isPlaying)
                        .accessibilityHidden(true)
                }
            }
            Text(card.title)
                .font(.headline)
                .foregroundStyle(.primary)
                .frame(maxWidth: .infinity, alignment: .leading)
            Text(isPlaying ? "Playing…" : card.category.rawValue)
                .font(.caption)
                .foregroundStyle(isPlaying ? Color.purple : Color.secondary)
        }
        .padding()
        .frame(minHeight: 128)
        .background(
            (isPlaying ? Color.purple.opacity(0.12) : Color.clear),
            in: RoundedRectangle(cornerRadius: 18)
        )
        .background(.thinMaterial, in: RoundedRectangle(cornerRadius: 18))
        .overlay {
            RoundedRectangle(cornerRadius: 18)
                .stroke(
                    isPlaying ? Color.purple.opacity(0.55) : Color.purple.opacity(0.12),
                    lineWidth: isPlaying ? 2 : 1
                )
        }
        .scaleEffect(isPlaying ? 1.02 : 1)
        .animation(.spring(response: 0.28, dampingFraction: 0.62), value: isPlaying)
        .contentShape(RoundedRectangle(cornerRadius: 18))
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

