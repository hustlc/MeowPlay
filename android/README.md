# MeowPlay for Android (native Kotlin + Jetpack Compose)

A native Android port of MeowPlay, started 2026-12-28 so friends on Android phones can try it without
sideloading an iOS IPA. Same product as iOS v1: everything is free, no accounts, no ads, no tracking,
no network requests; recordings stay on the device.

## What is ported

| Area | Status |
|---|---|
| 29-card catalog / 8 categories / 8 free (same `SoundCatalog.json`) | ported, validated at load, covered by unit tests |
| Strawberry Milk theme + Sugar mascot (vector Canvas) | ported (SF Rounded → system sans-serif) |
| Sounds tab: search, category chips, welcome card, tip card, safety banner, one-tap play with 5 s cooldown | ported |
| Sound detail: play / stop, favorite, add to playlist, reaction picker | ported |
| Cat Translator — Human → Cat keyword matching | ported 1:1 |
| Cat Translator — Cat → Human recording unit (AudioRecord 50 ms frames → `CatVoiceFeatureExtractor` → `CatVoiceAnalyzer`, chatter level, replay, suggested reply, typed fallback + 6 tokens) | ported; mic permission requested on first record |
| Favorites + Playlists (create, delete, add/remove sounds) | ported |
| Journal: top responses + recent plays | ported (all unlocked) |
| Settings: plan card, data facts, sound credits (CC BY 4.0 attribution), legal links, disclaimers | ported (Privacy/Terms open the website instead of an in-app reader) |
| Onboarding (3 pages) | ported |
| Dormant StoreKit subscription / paywall / legal reader view | intentionally NOT ported (v1 is all free) |

Platform differences to keep in mind:
- Recording is analysed from 16 kHz mono PCM (`AudioRecord`) instead of AAC metering; dBFS is mapped to the
  same -120..0 range and the feature extractor / thresholds are unchanged. Clip is saved as a cache WAV
  (`meowplay-cat-note.wav`) and deleted on reset.
- Local data lives in `SharedPreferences` JSON (`favorites`, `playbacks`, `reactions`, `playlists`).

## Build

No Android SDK or JDK is installed on the Windows dev machine, so builds run on GitHub Actions:
`.github/workflows/android-build.yml` (ubuntu-latest, JDK 17, Gradle 8.11.1) runs
`gradle :app:testDebugUnitTest :app:assembleDebug` and uploads `MeowPlay-android-debug-apk`.

Locally (with JDK 17 + Android SDK 35):

```bash
cd android
gradle :app:testDebugUnitTest :app:assembleDebug
```

## Install on a friend's phone (debug APK)

1. Download `MeowPlay-android-debug-apk` from the latest green Actions run (artifact zip → `app-debug.apk`).
2. Send the APK to the phone (WeChat file / cable). Tap it → allow "install unknown apps" for the file
   manager → Install. Debug-signed, works on any Android 8.0+ phone; no 7-day expiry, no computer needed.
3. Not compatible with HarmonyOS NEXT ("纯血鸿蒙"), which cannot install APKs.

## Notes

- Application ID `com.meowplay.app`, minSdk 26, target/compile SDK 35, debug builds only (no release
  signing configured yet).
- Debug APK is built without shrinking; size is reported by CI (`meowplay-android-debug-apk` artifact). R8 trimming can reduce it later for release.
