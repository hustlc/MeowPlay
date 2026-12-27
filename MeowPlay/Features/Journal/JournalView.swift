import SwiftData
import SwiftUI

struct JournalView: View {
    @EnvironmentObject private var catalog: CatalogStore
    @EnvironmentObject private var entitlements: EntitlementStore
    @Query(sort: \PlaybackEntry.playedAt, order: .reverse) private var playbacks: [PlaybackEntry]
    @Query(sort: \ReactionEntry.createdAt, order: .reverse) private var reactions: [ReactionEntry]
    @State private var isShowingPaywall = false

    private var visiblePlaybacks: [PlaybackEntry] {
        entitlements.unlocksAllSounds ? playbacks : Array(playbacks.prefix(7))
    }

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                ScrollView {
                    VStack(spacing: 16) {
                        if entitlements.unlocksAllSounds && !reactions.isEmpty {
                            card {
                                sectionHeader("Top responses", systemImage: "chart.bar.fill")
                                ForEach(topReactionCounts, id: \.reaction.id) { item in
                                    responseRow(item)
                                }
                            }
                        }

                        card {
                            sectionHeader("Recent plays", systemImage: "clock.fill")
                            if visiblePlaybacks.isEmpty {
                                MeowEmptyState(
                                    mood: .sleepy,
                                    title: "All quiet for now",
                                    message: "Play a sound to begin your private, on-device journal."
                                )
                            } else {
                                ForEach(visiblePlaybacks) { entry in
                                    playbackRow(entry)
                                }
                            }
                        }

                        if !entitlements.unlocksAllSounds {
                            card {
                                Button("Unlock full history and response insights") {
                                    isShowingPaywall = true
                                }
                                .buttonStyle(MeowSoftButtonStyle())
                                Text("Free users can see their seven most recent plays. Your older entries remain on this device.")
                                    .font(MeowTheme.captionFont)
                                    .foregroundStyle(MeowTheme.textSecondary)
                                    .multilineTextAlignment(.center)
                                    .fixedSize(horizontal: false, vertical: true)
                            }
                        }
                    }
                    .padding(.horizontal, 18)
                    .padding(.vertical, 14)
                }
            }
            .navigationTitle("Journal")
            .sheet(isPresented: $isShowingPaywall) { PaywallView() }
        }
    }

    private func card<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            content()
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .meowCard()
    }

    private func sectionHeader(_ title: String, systemImage: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: systemImage)
                .font(MeowTheme.font(13, .bold))
                .foregroundStyle(MeowTheme.roseInk)
            Text(title)
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.textPrimary)
        }
    }

    private func responseRow(_ item: (reaction: CatReaction, count: Int)) -> some View {
        HStack(spacing: 10) {
            Image(systemName: item.reaction.systemImage)
                .font(MeowTheme.font(13, .bold))
                .foregroundStyle(MeowTheme.roseInk)
                .frame(width: 30, height: 30)
                .background(MeowTheme.strawberry.opacity(0.12), in: Circle())
            Text(item.reaction.rawValue)
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textPrimary)
            Spacer()
            Text("\(item.count)")
                .font(MeowTheme.captionFont)
                .foregroundStyle(MeowTheme.textSecondary)
        }
    }

    private func playbackRow(_ entry: PlaybackEntry) -> some View {
        let card = catalog.card(withID: entry.soundID)
        return HStack(spacing: 10) {
            Image(systemName: card?.category.systemImage ?? "waveform")
                .font(MeowTheme.font(13, .bold))
                .foregroundStyle(card.map { MeowTheme.categoryColor($0.category) } ?? MeowTheme.lavenderInk)
                .frame(width: 30, height: 30)
                .background(
                    (card.map { MeowTheme.categoryColor($0.category) } ?? MeowTheme.lavender).opacity(0.14),
                    in: Circle()
                )
            VStack(alignment: .leading, spacing: 3) {
                Text(card?.title ?? "Removed sound")
                    .font(MeowTheme.bodyFont)
                    .foregroundStyle(MeowTheme.textPrimary)
                Text(entry.playedAt, format: .dateTime.month().day().hour().minute())
                    .font(MeowTheme.captionFont)
                    .foregroundStyle(MeowTheme.textSecondary)
            }
            Spacer(minLength: 0)
        }
    }

    private var topReactionCounts: [(reaction: CatReaction, count: Int)] {
        let grouped = Dictionary(grouping: reactions.compactMap(\.reaction), by: { $0 })
        return grouped
            .map { (reaction: $0.key, count: $0.value.count) }
            .sorted { $0.count > $1.count }
            .prefix(3)
            .map { $0 }
    }
}
