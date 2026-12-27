import SwiftData
import SwiftUI

struct FavoritesView: View {
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var entitlements: EntitlementStore
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @Query(sort: \FavoriteEntry.createdAt, order: .reverse) private var favorites: [FavoriteEntry]
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @State private var selectedCard: SoundCard?
    @State private var pendingCard: SoundCard?
    @State private var isShowingPaywall = false
    @State private var isShowingSafetyAlert = false
    @State private var localError: String?
    @State private var section = SavedSection.favorites

    private enum SavedSection: String, CaseIterable, Identifiable {
        case favorites = "Favorites"
        case playlists = "Playlists"
        var id: String { rawValue }
    }

    private var cards: [SoundCard] {
        favorites.compactMap { catalog.card(withID: $0.soundID) }
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Picker("Saved section", selection: $section) {
                    ForEach(SavedSection.allCases) { item in
                        Text(item.rawValue).tag(item)
                    }
                }
                .pickerStyle(.segmented)
                .padding()

                if section == .playlists {
                    PlaylistsView(onPremiumRequired: { isShowingPaywall = true })
                } else {
                    Group {
                        if cards.isEmpty {
                            ContentUnavailableView(
                                "No favorites yet",
                                systemImage: "heart",
                                description: Text("Save the sounds your cat responds to most.")
                            )
                        } else {
                            ScrollView {
                                LazyVGrid(columns: [GridItem(.adaptive(minimum: 150), spacing: 12)], spacing: 12) {
                                    ForEach(cards) { card in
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
                                .padding()
                            }
                        }
                    }
                }
            }
            .navigationTitle("Favorites")
            .sheet(item: $selectedCard) { card in
                SoundDetailView(card: card)
                    .presentationDetents([.medium, .large])
            }
            .sheet(isPresented: $isShowingPaywall) { PaywallView() }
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
}
