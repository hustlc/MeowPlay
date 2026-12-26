# Archived: MeowPlay browser soundboard v1

Archived on **2026-12-26** (Asia/Shanghai) from `LegalSite/` immediately before the public web soundboard was retired.

## Why it was taken offline

- Publicly downloadable audio files (`audio/*.m4a`) risk being scraped and redistributed.
- A completely free 19-sound web player conflicts with the iOS app's planned premium unlock and may raise App Store review issues under guidelines 3.1.1 (in-app purchase for digital content) and 3.1.2 (subscription value).

## What is in this folder

A complete copy of the old `LegalSite` deployment, including:

- `play.html` — browser soundboard page
- `play.js` — soundboard logic (loads `sound-catalog.json` and `audio/`)
- `sound-catalog.json` — the 19-sound catalog used by the web player
- `audio/` — 19 `.m4a` files that were publicly served
- `styles.css`, `app-icon.png`, `_headers` — shared site assets
- `index.html`, `support.html`, `privacy.html`, `terms.html`, `README.md` — site pages as they were at archive time

## How to restore (only if the web preview is deliberately relaunched)

1. Confirm the decision and review audio rights plus App Store compliance (see `Docs/上架方案-美国区-v1.md` and `Docs/产品反馈与北美市场建议.md`).
2. Copy `play.html`, `play.js`, `sound-catalog.json`, `audio/`, and any CSS rules used only by `play.html` back into `LegalSite/`.
3. Restore the `play.html` links in `LegalSite/index.html` and `LegalSite/support.html` (see the copies in this folder) and update `LegalSite/styles.css` if needed.
4. Re-upload the contents of `LegalSite/` to Cloudflare Pages and verify `/play.html`, `/audio/*.m4a`, and the homepage links.

Do not deploy this `Archive/` directory itself.

---

# Original README (kept below for reference)

# Publish the MeowPlay official site

`LegalSite` is the static website for MeowPlay, including the official homepage, Privacy Policy, Terms of Use, and Support page. It is prepared for Cloudflare Pages and does not require a server or database.

`play.html` is the browser soundboard. It loads the 19 launch sounds from
`audio/` and keeps favorites in the visitor's browser with local storage.

The public support page is `https://ko-fi.com/hustlicong`. Keep this link
public; never add PayPal credentials or Ko-fi account tokens to the repository.

## Important

`https://gogo-9eq.pages.dev/` is an existing Go-learning site and must not be replaced or reused for MeowPlay. Create a separate Cloudflare Pages project, preferably named `meowplay-official`.

The intended URLs are:

- `https://meowplay-official.pages.dev/`
- `https://meowplay-official.pages.dev/privacy.html`
- `https://meowplay-official.pages.dev/terms.html`
- `https://meowplay-official.pages.dev/support.html`

Cloudflare may assign a different `pages.dev` address if that project name is unavailable. After deployment, update the three URLs in `MeowPlay/App/AppConfiguration.swift` and the App Store Connect legal links to the actual address.

## Cloudflare Pages deployment

1. Sign in to the Cloudflare dashboard under the publisher account.
2. Open **Workers & Pages** and create a new **Pages** project.
3. Name it `meowplay-official` or another available MeowPlay-specific name.
4. Choose **Direct Upload**.
5. Upload the contents of this `LegalSite` directory, not the parent project directory.
6. Deploy and open the homepage, Privacy, Terms, and Support URLs.
7. Confirm the page footer says `vista intelligence` and Support shows `licong28@hotmail.com`.
8. Replace the three URLs in `AppConfiguration.swift` if Cloudflare used a different project name.

The website is static. The deployment output is this directory itself; there is no build command and no environment variable required.
