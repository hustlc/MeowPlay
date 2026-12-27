import SwiftUI

struct RootView: View {
    @AppStorage("hasCompletedOnboarding") private var hasCompletedOnboarding = false

    var body: some View {
        Group {
            if hasCompletedOnboarding {
                MainTabView()
            } else {
                OnboardingView {
                    hasCompletedOnboarding = true
                }
            }
        }
        .tint(MeowTheme.roseInk)
    }
}

private struct MainTabView: View {
    var body: some View {
        TabView {
            CatalogView()
                .tabItem { Label("Sounds", systemImage: "waveform") }

            PhraseTranslatorView()
                .tabItem { Label("Translate", systemImage: "character.bubble") }

            FavoritesView()
                .tabItem { Label("Favorites", systemImage: "heart.fill") }

            JournalView()
                .tabItem { Label("Journal", systemImage: "book.closed.fill") }

            SettingsView()
                .tabItem { Label("Settings", systemImage: "gearshape.fill") }
        }
        .tint(MeowTheme.roseInk)
    }
}
