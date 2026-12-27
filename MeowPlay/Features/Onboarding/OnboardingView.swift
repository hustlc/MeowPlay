import SwiftUI

struct OnboardingView: View {
    let onComplete: () -> Void
    @State private var page = 0

    private struct OnboardingItem {
        let mood: MascotMood
        let title: String
        let message: String
    }

    private let items: [OnboardingItem] = [
        OnboardingItem(
            mood: .happy,
            title: "Play. Watch. Connect.",
            message: "Explore gentle cat sounds and see how your cat chooses to respond."
        ),
        OnboardingItem(
            mood: .curious,
            title: "Start Quietly",
            message: "Lower your media volume before every session. Stop if your cat seems uncomfortable."
        ),
        OnboardingItem(
            mood: .wink,
            title: "Playful, Not Literal",
            message: "Turn a phrase into a playful cat-sound choice, or record your cat and get a playful reading. It is entertainment, not a real animal-language translation."
        )
    ]

    var body: some View {
        ZStack {
            MeowPageBackground()

            VStack(spacing: 20) {
                TabView(selection: $page) {
                    ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                        OnboardingPage(mood: item.mood, title: item.title, message: item.message)
                            .tag(index)
                    }
                }
                .tabViewStyle(.page(indexDisplayMode: .always))

                Button(page == items.count - 1 ? "Start Playing" : "Continue") {
                    if page == items.count - 1 {
                        onComplete()
                    } else {
                        withAnimation { page += 1 }
                    }
                }
                .buttonStyle(MeowPrimaryButtonStyle())
                .padding(.horizontal, 28)
                .accessibilityHint(page == items.count - 1 ? "Opens the sound library" : "Shows the next introduction page")
            }
            .padding(.vertical, 24)
        }
    }
}

private struct OnboardingPage: View {
    let mood: MascotMood
    let title: String
    let message: String

    var body: some View {
        VStack(spacing: 20) {
            Spacer()
            CatMascotView(mood: mood, size: 172, animated: true)
                .padding(20)
                .background(MeowTheme.card.opacity(0.75), in: Circle())
                .overlay(Circle().stroke(MeowTheme.cardBorder, lineWidth: 1))
                .shadow(color: MeowTheme.strawberry.opacity(0.16), radius: 18, x: 0, y: 8)
            Text(title)
                .font(MeowTheme.font(30, .heavy))
                .foregroundStyle(MeowTheme.textPrimary)
                .multilineTextAlignment(.center)
            Text(message)
                .font(MeowTheme.font(17, .medium))
                .foregroundStyle(MeowTheme.textSecondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 34)
            Spacer()
        }
    }
}
