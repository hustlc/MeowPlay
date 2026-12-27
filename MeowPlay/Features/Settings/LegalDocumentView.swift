import SwiftUI

enum LegalDocument: String, Identifiable {
    case privacy = "Privacy"
    case terms = "Terms"

    var id: String { rawValue }
}

struct LegalDocumentView: View {
    let document: LegalDocument
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                Text(document.rawValue)
                    .font(.largeTitle.bold())
                Text("Draft — last updated December 27, 2026")
                    .font(.caption)
                    .foregroundStyle(.secondary)

                if document == .privacy {
                    privacyContent
                } else {
                    termsContent
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding()
        }
        .navigationTitle(document.rawValue)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .confirmationAction) {
                Button("Done") { dismiss() }
            }
        }
    }

    private var privacyContent: some View {
        Group {
            section("Summary", "MeowPlay does not require an account and does not collect, transmit, sell, or use your activity for tracking. Favorites, playback history, and cat reactions stay in the app's local storage on your device.")
            section("Permissions", "The app does not request microphone, camera, location, contacts, or advertising-tracking permission.")
            section("Purchases", "All sounds and features are free. MeowPlay does not offer subscriptions or in-app purchases and does not process payment information. Voluntary tips on the official website are handled by the payment provider and are not required to use the app.")
            section("Support", "If you contact support, the publisher will receive the information you voluntarily include in that message. The final public policy must describe its retention and deletion process before release.")
            section("Children", "The app is intended for a general audience and is not directed to children under 13.")
            section("Changes", "Material changes will be reflected in the public Privacy Policy and its effective date.")
        }
    }

    private var termsContent: some View {
        Group {
            section("Entertainment only", AppConfiguration.disclaimer)
            section("Animal comfort", "Use a low volume, play each sound only briefly, supervise every session, and stop immediately if an animal appears uncomfortable. Do not use the app as a substitute for veterinary or professional behavioral care.")
            section("Free access", "Every sound and feature is free. No subscription, trial, or in-app purchase is required. Voluntary tips on the official website are optional, are not a purchase of features, and do not unlock any content.")
            section("Content license", "The app and its audio are licensed for personal, non-commercial use inside the app. Copying, redistributing, extracting, or reselling the audio is not permitted.")
            section("Availability", "Features and sound packs may change as the library evolves.")
            section("Final review required", "These in-app terms are a product draft. The publisher must obtain appropriate legal review and publish final Terms and Privacy pages before App Store submission.")
        }
    }

    private func section(_ title: String, _ body: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.headline)
            Text(body).foregroundStyle(.secondary)
        }
    }
}

