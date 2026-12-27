import StoreKit
import SwiftUI

struct SettingsView: View {
    @EnvironmentObject private var entitlements: EntitlementStore
    @State private var isShowingPaywall = false

    var body: some View {
        NavigationStack {
            ZStack {
                MeowPageBackground()
                List {
                    Section {
                        HStack(spacing: 14) {
                            CatMascotView(mood: .happy, size: 60, animated: true)
                            VStack(alignment: .leading, spacing: 3) {
                                Text("MeowPlay")
                                    .font(MeowTheme.font(22, .heavy))
                                    .foregroundStyle(MeowTheme.textPrimary)
                                Text("Made for curious cats and their humans.")
                                    .font(MeowTheme.captionFont)
                                    .foregroundStyle(MeowTheme.textSecondary)
                            }
                            Spacer(minLength: 0)
                        }
                        .padding(.vertical, 4)
                    }
                    .listRowBackground(Color.clear)
                    .listRowInsets(EdgeInsets(top: 6, leading: 4, bottom: 6, trailing: 4))
                    .listRowSeparator(.hidden)

                    Section("Plan") {
                        HStack {
                            Label(planTitle, systemImage: planIcon)
                                .font(MeowTheme.bodyFont.weight(.semibold))
                                .foregroundStyle(MeowTheme.textPrimary)
                                .tint(MeowTheme.roseInk)
                            Spacer()
                            if entitlements.isLoading && !entitlements.allAccessFree { ProgressView() }
                        }

                        if entitlements.allAccessFree {
                            Text("Every sound and feature is free. No subscriptions, no ads, no account. If MeowPlay makes you smile, voluntary tips are welcome on the support page.")
                                .font(MeowTheme.captionFont)
                                .foregroundStyle(MeowTheme.textSecondary)
                            Link("Support MeowPlay", destination: AppConfiguration.supportURL)
                                .font(MeowTheme.bodyFont.weight(.semibold))
                                .tint(MeowTheme.roseInk)
                        } else {
                            if !entitlements.hasPremium {
                                Button("See Premium options") { isShowingPaywall = true }
                            }
                            Button("Restore Purchases") {
                                Task { await entitlements.restorePurchases() }
                            }
                            .disabled(entitlements.isLoading)
                            Link("Manage Subscription", destination: URL(string: "https://apps.apple.com/account/subscriptions")!)
                        }
                    }

                    Section("About your data") {
                        Label("No account", systemImage: "person.crop.circle.badge.xmark")
                        Label("Activity and recordings stay on this device", systemImage: "iphone")
                        Label("Recordings are never uploaded", systemImage: "mic.slash.fill")
                        Label("No tracking or ads", systemImage: "hand.raised.fill")
                    }

                    Section("Sound credits") {
                        Text("Several sounds come from Creative Commons and public-domain recordings on Wikimedia Commons and Freesound. Sounds that require attribution are credited here:")
                            .font(MeowTheme.captionFont)
                            .foregroundStyle(MeowTheme.textSecondary)
                        VStack(alignment: .leading, spacing: 4) {
                            Text("“Weibliche Britisch Kurzhaar will Futter C1277 MIAUEN” by PantheraLeo1359531")
                                .font(MeowTheme.bodyFont.weight(.semibold))
                                .foregroundStyle(MeowTheme.textPrimary)
                            Text("Wikimedia Commons · CC BY 4.0 · trimmed, filtered, and loudness-normalized for MeowPlay")
                                .font(MeowTheme.captionFont)
                                .foregroundStyle(MeowTheme.textSecondary)
                        }
                        Link("View source and license", destination: URL(string: "https://commons.wikimedia.org/wiki/File:Weibliche_Britisch_Kurzhaar_will_Futter_C1277_MIAUEN.wav")!)
                            .font(MeowTheme.bodyFont.weight(.semibold))
                            .tint(MeowTheme.roseInk)
                        Link("Full credits on the support page", destination: AppConfiguration.supportURL)
                            .font(MeowTheme.bodyFont.weight(.semibold))
                            .tint(MeowTheme.roseInk)
                    }

                    Section("Legal & support") {
                        NavigationLink("Privacy") { LegalDocumentView(document: .privacy) }
                        NavigationLink("Terms") { LegalDocumentView(document: .terms) }
                        Link("Support", destination: AppConfiguration.supportURL)
                    }

                    Section("Important") {
                        Text(AppConfiguration.disclaimer)
                            .font(.footnote)
                        Text(AppConfiguration.recordingNote)
                            .font(.footnote)
                        Text("Begin at low volume and stop if your cat seems uncomfortable.")
                            .font(.footnote)
                    }

                    Section {
                        Text("Version \(appVersion)")
                            .foregroundStyle(.secondary)
                    }
                }
                .scrollContentBackground(.hidden)
            }
            .navigationTitle("Settings")
            .tint(MeowTheme.roseInk)
            .sheet(isPresented: $isShowingPaywall) { PaywallView() }
            .alert("App Store", isPresented: messageBinding) {
                Button("OK", role: .cancel) {}
            } message: {
                Text(entitlements.message ?? "")
            }
        }
    }

    private var planTitle: String {
        if entitlements.allAccessFree { return "Every sound is free" }
        return entitlements.hasPremium ? "Premium active" : "Free plan"
    }

    private var planIcon: String {
        if entitlements.allAccessFree { return "heart.fill" }
        return entitlements.hasPremium ? "checkmark.seal.fill" : "pawprint.fill"
    }

    private var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.0.0"
    }

    private var messageBinding: Binding<Bool> {
        Binding(
            get: { entitlements.message != nil },
            set: { if !$0 { entitlements.message = nil } }
        )
    }
}

