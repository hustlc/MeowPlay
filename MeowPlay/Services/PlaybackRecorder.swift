import Foundation
import SwiftData

/// Centralises the side effects of a successful playback so every entry point
/// (sound library, favorites, detail sheet, translator) behaves the same way.
@MainActor
enum PlaybackRecorder {
    /// Plays the card, records a local playback entry, and reports any error.
    /// The caller remains responsible for updating UI counters such as
    /// `successfulPlayCount`.
    @discardableResult
    static func play(
        _ card: SoundCard,
        audioPlayer: AudioPlayer,
        modelContext: ModelContext,
        error: inout String?
    ) -> Bool {
        guard audioPlayer.play(card) else {
            error = audioPlayer.errorMessage ?? "The audio could not be played."
            return false
        }

        modelContext.insert(PlaybackEntry(soundID: card.id))
        do {
            try modelContext.save()
        } catch let saveError {
            _ = saveError
            error = "Your local journal could not be saved."
        }
        return true
    }
}
