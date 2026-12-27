# MeowPlay

An iOS 17 SwiftUI app for playful, clearly non-literal cat-sound interactions. The iPhone app is the primary product; the Cloudflare Pages site now carries only release information, legal pages, and support. The browser soundboard was retired on 2026-12-26 and archived under `Archive/LegalSite-Play-v1/`. The app is offline-first, has no account system, requests no sensitive permissions, and ships in **all-free mode**: every sound and feature is unlocked with no subscription paywall (`AppConfiguration.allAccessFree = true`). The StoreKit 2 subscription code is kept dormant behind that flag for a possible future paid tier.

## Requirements

- macOS with Xcode 15.3 or newer
- [XcodeGen](https://github.com/yonaskolb/XcodeGen)
- An Apple Developer account for device distribution and App Store submission
- A GitHub or other supported Git repository for Xcode Cloud

## Open the project

1. Install XcodeGen on the Mac: `brew install xcodegen`.
2. Run `xcodegen generate` in this directory.
3. Open `MeowPlay.xcodeproj`.
4. Select the `MeowPlay` scheme and an iOS 17+ simulator.

## Build and test without a Mac

`.github/workflows/ios-build.yml` runs on a GitHub-hosted macOS runner. It
installs XcodeGen, generates `MeowPlay.xcodeproj` from `project.yml`, then builds
and runs the unit tests on an iOS Simulator with code signing disabled. It needs
no Apple Developer membership, no certificates, and no local Mac. Push to `main`
or use the Actions tab > Run workflow, then read the build log.

The repository also includes `ci_scripts/ci_post_clone.sh` for Xcode Cloud, but
Apple requires the **first** Xcode Cloud workflow to be configured in Xcode on a
Mac. On a Windows-only setup, use GitHub Actions for verification and TestFlight
delivery. See `Docs/Mac-Xcode-Release-Runbook.md`.

The `.xcodeproj` is generated and intentionally ignored. `project.yml` is the source of truth.

## Design system

- `MeowPlay/Design/MeowTheme.swift` — Strawberry Milk palette (strawberry `#FF6F91` primary), SF Rounded type, gradients, card / button styles, and `MeowEmptyState`.
- `MeowPlay/Design/CatMascotView.swift` — Sugar, the silver-shaded mascot, vector-drawn with `Canvas` in eight moods (`MascotMood`: happy, wink, love, sleepy, curious, shocked, smug, eating).
- Spec: `Docs/视觉方案-v1.md`. Screens use `MeowPageBackground`, `.meowCard()`, `MeowPrimaryButtonStyle` / `MeowSoftButtonStyle`, and `MeowTheme` colors instead of system accent colors.

## Voluntary tips (external, not IAP)

All sounds are free and the submitted build has no StoreKit products. Optional tips live on the official website (`https://meowplay-official.pages.dev/support`, handled by Ko-fi) and are linked from the tip card at the top of the home screen, Settings, support, and legal pages; the links open Safari. Tips are voluntary, are not a purchase, and do not unlock any content or features. Keep that wording and never show a price inside the app. See `Docs/北美变现与打赏方案.md` for revenue options and red lines.

## Home catalog

The category filter chips are derived from the sounds that actually ship (`availableCategories` in `CatalogView`), so every chip opens a non-empty grid. All eight `SoundCategory` intents now ship with cards (Greeting and Calm & Cozy were filled with licensed recordings), so every chip is visible.

## Audio handoff

You do not need to prepare 40 finished files or rename anything. Put approximately 12–16 natural source recordings in `IncomingAudio/`, or attach them to the Codex conversation. WAV, M4A, and MP3 are accepted. Codex will review, normalize, map, and export approved production `.m4a` files into `MeowPlay/Resources/Audio/`. The launch catalog can ship with a smaller, curated set of sounds.

Until approved production files exist, cards show a clear “Audio coming soon” error instead of playing a fake cat sound. See `Docs/音频准备说明.md` for the exact recording checklist.

Before release, run:

```powershell
./Scripts/Validate-ReleaseAssets.ps1
```

For staged web-audio capture on Windows, see [`Docs/录音工作流.md`](Docs/录音工作流.md) and [`Scripts/Capture-WebAudio.ps1`](Scripts/Capture-WebAudio.ps1). Raw captures stay under `codex-cat-audio-stage/CapturedWebAudio/` until source rights and cat-safety review are complete.

`Docs/Audio-Rights-Register.csv` tracks the catalog outputs and their source status. The current launch catalog contains 29 playable sounds across all eight intents (8 free cards), all free to play in the all-free launch build; the remaining template rows are reserved for future sound packs and are not part of this release. Greeting and Calm & Cozy were filled with Creative Commons / public-domain recordings from Wikimedia Commons and Freesound; the one CC BY 4.0 recording (PantheraLeo1359531) is credited in Settings › Sound credits and on the support page. The staging script and raw downloads live under `codex-cat-audio-stage/ThirdPartyAudio/`.

## StoreKit setup (dormant in all-free mode)

The launch build does not load StoreKit products, show a paywall, or require any in-app purchase. App Store Connect needs no subscription products for v1. If a paid tier is introduced later, set `AppConfiguration.allAccessFree` to `false` and create one auto-renewable subscription group in App Store Connect with these product identifiers:

- `com.meowplay.premium.monthly` — US$4.99/month, no trial
- `com.meowplay.premium.annual` — US$29.99/year, 7-day introductory trial

The in-app price is always read from StoreKit; it is never hard-coded. Complete the subscription localization, review screenshot, Privacy Policy URL, Terms URL, and review notes before submission.

## Cat Translator

The native app includes a local `Cat Translator (for fun only)` tab with two directions, neither of which claims to translate animal language. Everything runs on device: no network, no cloud service, no speech recognition, and no AI model.

- **Human → Cat** (`PhraseTranslator`): maps common words and phrases to a playful sound-card choice.
- **Cat → Human** — recording unit (`CatVoiceRecorder` + `CatVoiceFeatureExtractor` + `CatVoiceAnalyzer`): tap the microphone and record up to 10 seconds of your cat. `AVAudioRecorder` metering produces one sample every 50 ms; `CatVoiceFeatureExtractor` turns that stream into rhythm and loudness features (burst count, longest burst, active ratio, peak/quiet level, level variation), and `CatVoiceAnalyzer` maps them to a humorous human phrase, a 1–5 chatterbox level, and an optional suggested reply card already in the library. The clip is written to a temporary file on device, can be replayed once, and is deleted when you record again, leave the translator, or close the app. Recordings are never uploaded. The first recording asks for microphone permission (`INFOPLIST_KEY_NSMicrophoneUsageDescription` in `project.yml`); if access is denied the view explains how to enable it in Settings and the typed fallback stays available.
- **Typed fallback** (`CatSpeechTranslator`): "No microphone? Type or tap instead" lets the user type their cat's sounds or tap sound chips (`Meow`, `Mrrp`, `Purr`, `Ekekek`, `Hiss`, `Yowl`, also in Chinese such as `喵`, `呼噜`, `嗷`). Keyword matching only; unknown input is labelled "Certified cat monologue" instead of pretending to understand.

The result cards and onboarding state that this is entertainment, not a translation product ("Rhythm and loudness only — not speech recognition. Recordings stay on this device and are never uploaded. Entertainment, not real translation." for recordings; "Keyword matching only. Entertainment, not real translation." for typed input).

In all-free mode every suggested result is playable; the earlier free-first matching and lock behavior is only used if the subscription gate is turned back on later. Translator playback uses the same low-volume acknowledgement, five-second cooldown, and local journal recording as the sound library.

## Release blockers

- The current launch audio rights and safety approvals are complete. Re-run the validation script after changing audio or catalog files.
- Support and legal URLs point to the live MeowPlay Pages site with extensionless paths (`/privacy`, `/terms`, `/support`); verify the deployment again before submission if the site changes.
- Set the bundle identifier and Apple development team.
- Generate the Xcode project, run unit/UI checks on macOS, and complete StoreKit sandbox plus TestFlight testing.

