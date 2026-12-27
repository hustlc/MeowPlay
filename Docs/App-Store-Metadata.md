# US App Store metadata draft

## Name

MeowPlay: Cat Sounds

## Subtitle

Play, watch, and connect

## Promotional text

Explore gentle cat sounds, save your favorites, keep a private journal of how your cat responds, and record your cat's meow for a playful Cat → Human reading—all free, with no account, subscriptions, or ads.

## Description

MeowPlay is a playful soundboard made for curious cats and the people who love them.

Choose a friendly intent such as “Come Here,” “I’m Mom,” or “Play With Me,” play a gentle cat sound once, and observe your cat’s response. Save favorite sounds, build your own playlists, and record simple reactions in a private journal stored on your device.

Use Cat Translator (for fun only) in two playful directions. Human → Cat turns a short human phrase into a playful cat-sound choice. Cat → Human is a playful recording unit: tap the microphone, record your cat's meows for up to 10 seconds, and MeowPlay reads the rhythm and loudness of the sound on your device to offer a humorous human “translation,” a chatterbox meter, a replay of your clip, and an optional suggested reply. No microphone handy? You can still type or tap the sounds your cat made. Both directions are entertainment features, not a literal animal-language translation product, and recordings are never uploaded.

WHAT’S INCLUDED — EVERYTHING IS FREE

- 29 sounds across eight playful intents
- Unlimited favorites and custom playlists
- Full play history and response insights
- Simple cat-response notes
- Playful two-way Cat Translator: phrase-to-sound plus a record-and-translate Cat → Human unit (for fun only)
- No account, no subscriptions, no ads, no tracking

MeowPlay is free to use: every sound and feature is included. If the app makes you smile, optional tips are available on the official website. Tips are voluntary, are not a purchase, and do not unlock any content or features—MeowPlay is fully functional without them.

MeowPlay is designed for entertainment and enrichment. It does not translate animal language or provide veterinary or behavioral advice. The Cat → Human recording is read for rhythm and loudness only, on device, and is never uploaded. Cats may respond differently. Begin at low volume and stop if your cat seems uncomfortable.

MeowPlay is built for iPhone (iOS 17 or later). The official website hosts release information, legal pages, and support; the optional Ko-fi tip link opens there in Safari.

## Keywords

cat sounds,meow,soundboard,kitten,cat play,pet journal,cat reaction,purr

## Review notes

MeowPlay is an entertainment soundboard, not an animal-language translator. The English card titles describe playful human intents; they do not claim literal semantic meaning. "Cat Translator (for fun only)" is labelled as entertainment in the tab title, the intro, the direction switcher, and the result footnotes ("Entertainment, not real translation.").

Cat Translator has two directions. Human → Cat maps a typed phrase to one existing sound card using simple on-device keyword matching. Cat → Human is a playful recording unit: the user taps a record button, records their cat for up to 10 seconds, and the app reduces a 50 ms loudness-metering stream into rhythm and loudness features (number of bursts, longest burst, active ratio, peak/quiet level, level variation). A deterministic on-device rule set maps those features to a humorous human phrase, a chatter-level indicator from 1 to 5, and an optional suggested reply sound already in the library. The clip is saved to a temporary file on the device, can be replayed once, and is deleted when the user records again, leaves the translator, or closes the app. There is no speech recognition, no audio classification or ML model, no AI service, and no network request; recordings are never uploaded or stored remotely. A typed/tap fallback ("No microphone? Type or tap instead") remains available if the user declines microphone access, and unknown typed input returns a generic joke ("Certified cat monologue") rather than pretending to understand.

All 29 cards and every feature are free. The submitted build contains no StoreKit products, subscription paywall, or in-app purchases: `AppConfiguration.allAccessFree` is `true`, so the dormant subscription path is never started. App Store Connect needs no in-app purchase or subscription items for v1. Optional Ko-fi tips are linked from the support card at the top of the Cat Sounds home screen, the Settings support row, and the support page; the link opens the official website in Safari and is not an in-app purchase. The home card shows no price and states that tips are optional and unlock nothing. Tips are voluntary, are not a purchase, and do not unlock any content or features.

No login is required, and there are no user accounts, user-generated content, social features, or ads. The app itself makes no network requests; only user-initiated links open Safari. The only permission requested is the microphone: it is requested only when the user taps record in Cat → Human, and the purpose string (`NSMicrophoneUsageDescription`) states that recordings stay on the device and are never uploaded. The app does not request camera, location, contacts, or tracking permission. Favorites, playlists, playback history, and reaction entries remain on device. Third-party cat recordings are used under CC0, public-domain, and CC BY 4.0 licenses; the CC BY 4.0 attribution (PantheraLeo1359531, via Wikimedia Commons) is shown under Settings › Sound credits and on the support page.

v1 is submitted for the U.S. App Store storefront only. No test account is required, and there is no purchase or restore flow to review.

## Screenshot sequence

1. Cat Sounds catalog with Sugar and the optional tip card — “A playful sound for every little moment”
2. Sound detail and low-volume protection — “Tap once. Start quietly.”
3. Reaction picker — “Notice how your cat responds”
4. Favorites — “Keep their favorite sounds close”
5. Private journal — “See patterns over time, on your device”
6. Cat Translator — Cat → Human recording unit with the “Just for fun” label and the on-device note — “Record your cat. Get a playful reading.”
7. Settings plan screen — “Every sound is free. No subscriptions.”

All screenshots must be captured from the submitted build (Strawberry Milk theme with Sugar) and must not show the dormant paywall or any tip price inside the app. All screenshot claims must match the submitted build. Do not depict guaranteed understanding or a specific behavioral result. If the microphone permission alert is shown, describe it accurately: access is requested only when the user taps record.


