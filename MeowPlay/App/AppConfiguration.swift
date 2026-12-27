import Foundation

enum AppConfiguration {
    /// Launch policy: every sound and every feature is free, with no subscription paywall.
    /// Flip to `false` to restore the StoreKit subscription gate without removing code.
    static let allAccessFree = true

    static let monthlyProductID = "com.meowplay.premium.monthly"
    static let annualProductID = "com.meowplay.premium.annual"
    static let productIDs: Set<String> = [monthlyProductID, annualProductID]

    static let privacyPolicyURL = URL(string: "https://meowplay-official.pages.dev/privacy")!
    static let termsURL = URL(string: "https://meowplay-official.pages.dev/terms")!
    static let supportURL = URL(string: "https://meowplay-official.pages.dev/support")!

    static let disclaimer = "Designed for entertainment and enrichment. This app does not translate animal language or provide veterinary or behavioral advice. Cats may respond differently."

    /// Explains the playful Cat → Human recording unit. Kept in one place so the app,
    /// privacy policy, terms, and store metadata stay consistent.
    static let recordingNote = "The Cat → Human recorder is a playful on-device analysis of rhythm and loudness. Recordings are processed on this device, are never uploaded, and are not speech recognition or real translation."
}

