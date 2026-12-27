import SwiftData
import SwiftUI

struct SoundDetailView: View {
    let card: SoundCard

    @Environment(\.dismiss) private var dismiss
    @Environment(\.modelContext) private var modelContext
    @EnvironmentObject private var audioPlayer: AudioPlayer
    @EnvironmentObject private var entitlements: EntitlementStore
    @Query private var favorites: [FavoriteEntry]
    @AppStorage("didAcknowledgeSoundSafety") private var didAcknowledgeSafety = false
    @AppStorage("successfulPlayCount") private var successfulPlayCount = 0
    @State private var isShowingSafetyAlert = false
    @State private var isShowingPlaylistPicker = false
    @State private var isShowingPaywall = false
    @State private var canRecordReaction = false
    @State private var localError: String?

    private var isFavorite: Bool {
        favorites.contains { $0.soundID == card.id }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                ScrollView {
                    VStack(spacing: 22) {
                        ZStack {
                            Circle()
                                .fill(MeowTheme.categoryColor(card.category).opacity(0.16))
                                .frame(width: 112, height: 112)
                            Circle()
                                .stroke(MeowTheme.categoryColor(card.category).opacity(0.35), lineWidth: 1.5)
                                .frame(width: 112, height: 112)
                            Image(systemName: card.category.systemImage)
                                .font(.system(size: 46, weight: .semibold))
                                .foregroundStyle(MeowTheme.categoryColor(card.category))
                        }
                        .accessibilityHidden(true)

                        VStack(spacing: 6) {
                            Text(card.title)
                                .font(MeowTheme.font(30, .heavy))
                                .foregroundStyle(MeowTheme.textPrimary)
                                .multilineTextAlignment(.center)
                            Text("A playful \(card.category.rawValue.lowercased()) intent")
                                .font(MeowTheme.bodyFont)
                                .foregroundStyle(MeowTheme.textSecondary)
                        }

                        Button {
                            requestPlay()
                        } label: {
                            Label(playButtonTitle, systemImage: audioPlayer.playingSoundID == card.id ? "stop.fill" : "play.fill")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(MeowPrimaryButtonStyle())
                        .disabled(audioPlayer.cooldownSoundID == card.id && audioPlayer.playingSoundID != card.id)
                        .accessibilityHint("Plays once and never loops")

                        HStack(spacing: 12) {
                            Button {
                                toggleFavorite()
                            } label: {
                                Label(isFavorite ? "Remove Favorite" : "Add to Favorites", systemImage: isFavorite ? "heart.fill" : "heart")
                                    .frame(maxWidth: .infinity)
                            }
                            .buttonStyle(MeowSoftButtonStyle())

                            Button {
                                if entitlements.unlocksAllSounds {
                                    isShowingPlaylistPicker = true
                                } else {
                                    isShowingPaywall = true
                                }
                            } label: {
                                Label("Add to Playlist", systemImage: "text.badge.plus")
                                    .frame(maxWidth: .infinity)
                            }
                            .buttonStyle(MeowSoftButtonStyle())
                        }

                        if canRecordReaction {
                            reactionPicker
                        }

                        Text(AppConfiguration.disclaimer)
                            .font(.caption)
                            .foregroundStyle(MeowTheme.textSecondary)
                            .multilineTextAlignment(.center)
                    }
                    .padding(24)
                }
            }
            .navigationTitle("Sound")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") { dismiss() }
                }
            }
            .alert("Start at low volume", isPresented: $isShowingSafetyAlert) {
                Button("Cancel", role: .cancel) {}
                Button("Play") {
                    didAcknowledgeSafety = true
                    performPlay()
                }
            } message: {
                Text("Your cat may react differently. Stop playback if they move away, flatten their ears, or seem uncomfortable.")
            }
            .alert("Couldn’t complete that action", isPresented: errorBinding) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(localError ?? "Please try again.")
            }
            .sheet(isPresented: $isShowingPlaylistPicker) {
                PlaylistPickerView(soundID: card.id)
            }
            .sheet(isPresented: $isShowingPaywall) {
                PaywallView()
            }
        }
    }

    private var playButtonTitle: String {
        if audioPlayer.playingSoundID == card.id { return "Stop" }
        if audioPlayer.cooldownSoundID == card.id { return "Wait a moment" }
        return "Play"
    }

    private var reactionPicker: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("How did your cat respond?")
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
            ForEach(CatReaction.allCases) { reaction in
                Button {
                    record(reaction)
                } label: {
                    Label(reaction.rawValue, systemImage: reaction.systemImage)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(.bordered)
                .tint(MeowTheme.roseInk)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .meowCard(cornerRadius: 18)
    }

    private var errorBinding: Binding<Bool> {
        Binding(
            get: { localError != nil },
            set: { if !$0 { localError = nil } }
        )
    }

    private func requestPlay() {
        if audioPlayer.playingSoundID == card.id {
            audioPlayer.stop()
            return
        }
        if didAcknowledgeSafety {
            performPlay()
        } else {
            isShowingSafetyAlert = true
        }
    }

    private func performPlay() {
        var message: String?
        guard PlaybackRecorder.play(card, audioPlayer: audioPlayer, modelContext: modelContext, error: &message) else {
            localError = message ?? "The audio could not be played."
            return
        }
        successfulPlayCount += 1
        canRecordReaction = true
    }

    private func toggleFavorite() {
        if let existing = favorites.first(where: { $0.soundID == card.id }) {
            modelContext.delete(existing)
            saveContext()
            return
        }
        if !entitlements.unlocksAllSounds && favorites.count >= 3 {
            isShowingPaywall = true
            return
        }
        modelContext.insert(FavoriteEntry(soundID: card.id))
        saveContext()
    }

    private func record(_ reaction: CatReaction) {
        modelContext.insert(ReactionEntry(soundID: card.id, reaction: reaction))
        saveContext()
        canRecordReaction = false
    }

    private func saveContext() {
        do {
            try modelContext.save()
        } catch {
            localError = "Your local journal could not be saved."
        }
    }
}
