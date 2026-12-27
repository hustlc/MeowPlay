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
        ZStack {
            MeowPageBackground()
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(document.rawValue == "Privacy" ? "Privacy Policy" : "Terms of Use")
                            .font(MeowTheme.font(30, .heavy))
                            .foregroundStyle(MeowTheme.textPrimary)
                        Text("Last updated January 2, 2027")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.textSecondary)
                    }

                    VStack(alignment: .leading, spacing: 16) {
                        if document == .privacy {
                            privacyContent
                        } else {
                            termsContent
                        }
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .meowCard()
                }
                .padding(20)
            }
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
            section("Summary", "MeowPlay does not require an account and does not collect, transmit, sell, or use your in-app activity for tracking. Favorites, playlists, playback history, and cat reactions stay in the app's local storage on your device.")
            section("Permissions", "MeowPlay asks for microphone access only when you tap the record button in the Cat → Human translator. The app does not request camera, location, contacts, or advertising-tracking permission.")
            section("Recordings (Cat → Human)", "\(AppConfiguration.recordingNote) A short clip (up to 10 seconds) is saved to a temporary file on your device while it is being analyzed and replayable immediately afterwards. The recording is deleted when you record again, leave the translator, or close the app. No recording is sent to the publisher or any third party, and no recording is used to identify you or your cat.")
            section("Purchases and tips", "MeowPlay is free and does not offer in-app purchases or subscriptions. Voluntary tips on the official website are handled by the payment provider (Ko-fi) under its own privacy terms; MeowPlay does not receive or store your payment details.")
            section("Support", "If you contact support, the publisher receives the information you voluntarily include in that message and uses it only to answer the request. Support messages are retained only as long as reasonably needed for support and legal obligations.")
            section("Children", "MeowPlay is intended for a general audience and is not directed to children under 13.")
            section("Changes and contact", "Material changes are reflected in the public Privacy Policy with an updated effective date. Contact details are on the Support page.")
        }
    }

    private var termsContent: some View {
        Group {
            section("Entertainment only", AppConfiguration.disclaimer)
            section("Recordings (Cat → Human)", AppConfiguration.recordingNote)
            section("Animal comfort", "Use a low volume, play each sound only briefly, supervise every session, and stop immediately if an animal appears uncomfortable. Do not use the app as a substitute for veterinary or professional behavioral care. Recordings are for your own cat only; do not record other people or their pets without permission.")
            section("Free access and voluntary tips", "Every sound and feature is free. No subscription, trial, or in-app purchase is required. Voluntary tips on the official website are optional, are not a purchase of features, and do not unlock or gate any content.")
            section("Content license", "The app and its audio are licensed for personal, non-commercial use inside the app. Copying, redistributing, extracting, or reselling the audio is not permitted. Third-party sounds remain the property of their creators and are used under their original licenses, including CC BY 4.0, CC0, and public-domain dedications; required attributions are listed under Settings › Sound credits and on the support page.")
            section("Availability and liability", "Features and sound packs may change as the library evolves. To the maximum extent permitted by applicable law, the publisher does not guarantee that any animal will understand or respond to a sound in a particular way, or that the playful Cat → Human reading will match what your cat actually meant.")
            section("Contact", "Questions about these terms can be sent through the Support page on the official MeowPlay website.")
        }
    }

    private func section(_ title: String, _ body: String) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(MeowTheme.headlineFont)
                .foregroundStyle(MeowTheme.roseInk)
            Text(body)
                .font(MeowTheme.bodyFont)
                .foregroundStyle(MeowTheme.textSecondary)
                .fixedSize(horizontal: false, vertical: true)
        }
    }
}
