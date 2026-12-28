# App Store submission checklist (v1 — all free, US storefront only)

Updated: 2026-12-28. This supersedes the earlier subscription-era checklist. Full copy-paste text lives in `Docs/App-Store-Metadata.md`; step-by-step App Store Connect clicks live in `Docs/ASC-提审操作手册.md`.

## Positioning

- Name and subtitle describe a cat soundboard / playful interaction app, not a literal translator: `MeowPlay: Cat Sounds` / `Play, watch, and connect`.
- Cat Translator is always labelled `(for fun only)` and described as a playful recording unit plus a keyword-based phrase matcher, never as accurate animal-language translation.
- Description, screenshots, and review notes state that results vary by cat and that Cat → Human reads rhythm and loudness only (no speech recognition, no audio classification, no AI, no network).
- Do not use “your cat understands,” “scientifically proven,” “guaranteed,” diagnostic, treatment, or training-effect claims.
- 29 cards across 8 playful intents, all licensed (CC0 / public domain / CC BY 4.0); CC BY 4.0 attribution (PantheraLeo1359531, Wikimedia Commons) is shown in Settings › Sound credits and on the support page.

## No in-app purchases in v1

- `AppConfiguration.allAccessFree = true`: every sound and feature is unlocked; the dormant StoreKit subscription path is never started and the paywall is unreachable.
- App Store Connect needs **no** in-app purchase or subscription items. Do **not** create the former `com.meowplay.premium.*` products.
- The only money-related surface is the optional Ko-fi tip link: home “Buy Sugar a salmon treat” card, Settings support row, and the website `/support` page. It opens the official website in Safari, shows no price in the app, states that tips are optional and unlock nothing, and is not a purchase.

## Permissions and privacy

- Only permission: microphone, requested only when the user taps record in Cat → Human. `INFOPLIST_KEY_NSMicrophoneUsageDescription` in `project.yml` states recordings stay on the device and are never uploaded.
- The clip is written to a temporary on-device file (`meowplay-cat-note.m4a`) and removed on re-record, leaving the translator, or app exit. No camera, location, contacts, photos, tracking (ATT), IDFA, or background audio mode.
- `MeowPlay/Resources/PrivacyInfo.xcprivacy`: `NSPrivacyTracking=false`, empty tracking domains, empty collected data types, `NSPrivacyAccessedAPICategoryUserDefaults` with reason `CA92.1`.
- App Privacy answers in App Store Connect: **Data Not Collected**.
- No `URLSession`, no third-party SDKs, no analytics; the app makes no network requests (only user-initiated links open Safari).
- `ITSAppUsesNonExemptEncryption = NO` is set in `project.yml`, so uploads are exempt from the export-compliance question.
- Hosted legal pages: `https://meowplay-official.pages.dev/privacy`, `/terms`, `/support`.

## Age rating and storefront

- Age-rating questionnaire: answer “None/No” to every category, including the newer Location Sharing and Social Media / Dating declarations → expected **4+**.
- Category: Entertainment (primary); iPhone only (`TARGETED_DEVICE_FAMILY=1`), no iPad/Mac/Vision Pro availability.
- Price: Free. Availability: United States only.

## Screenshots

- Required: 6.9-inch iPhone set (1320×2868 PNG/JPG), 3–7 images, captured from the submitted build.
- Sequence (from `Docs/App-Store-Metadata.md`): catalog + tip card → sound detail / low-volume protection → reaction picker → favorites → private journal → Cat Translator Cat → Human recording unit → Settings plan screen (“Every sound is free. No subscriptions.”).
- Must not show the dormant paywall, any subscription wording, or any tip price inside the app. If the microphone permission alert appears, do not imply it is requested at launch.
- Status: not yet captured — pending a signed/TestFlight build.

## Release engineering

- `.github/workflows/ios-build.yml`: XcodeGen + simulator build + 72 unit tests + unsigned sideload IPA, `macos-15` by default.
- `.github/workflows/ios-release.yml` + `ci/ExportOptions.plist`: `macos-26`, Xcode 26, App Store Connect API key (Admin) automatic signing, `archive` → `exportArchive` → `altool --validate-app` → `altool --upload-app`, build number from CI run number, `dry_run` option. Reads `APPLE_TEAM_ID` (Variable) and `ASC_KEY_ID` / `ASC_ISSUER_ID` / `ASC_KEY_P8_B64` (Secrets).
- `project.yml` keeps `DEVELOPMENT_TEAM` empty on purpose: the release workflow injects the team ID and build number in CI.
- Release workflow has not been executed yet: blocked on the paid Apple Developer Program membership and repository secrets.

## Known blockers

- Paid Apple Developer Program enrollment (¥688/yr, individual, iPhone Apple Developer app) — user action.
- App ID / ASC app record / Free Apps agreement / Admin API key — user action.
- 6.9-inch screenshots from the submitted build.
