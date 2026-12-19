# Hexa-Ball Escape — Complete Google Play Store Release Kit

## 1. App Identity & Store Listing
- **App Title (16/30 chars):** `Hexa-Ball Escape`
- **Package Name:** `com.minutetoplay.hexaballescape`
- **Category:** Games → Puzzle (Sub-style: Arcade / Physics)
- **Content Rating:** Everyone (IARC: no violence, no gambling, contains ads)
- **Orientation:** Portrait (9:16)
- **Contains Ads:** Yes (Google AdMob)
- **In-App Purchases:** No
- **Offline Playable:** Yes (core gameplay, 50 levels, shop, daily rewards, and saves work offline)

## 2. Short Description (78/80 chars)
`Rotate the neon hex maze, dodge traps, and guide the ball to escape 50 levels!`

## 3. Full Description
Rotate. Navigate. Escape!

Step into **Hexa-Ball Escape**, a fast-paced neon physics arcade puzzle game built around one addictive challenge: spin the glowing hexagonal maze and guide the ball safely to the escape portal.

**REAL 2D PHYSICS**
Every tilt, spin, bounce, and roll reacts naturally inside a rotating hexagonal chamber. Hold the responsive Left/Right rotation controls—or swipe directly on the maze—to thread narrow corridors without hitting dangerous obstacles.

**3 FULL GAME MODES**
- **Classic Mode:** Conquer 50 handcrafted hexagonal mazes with progressive mechanics, collectible coins, and 3-star mastery ratings.
- **Time Attack:** Beat the countdown clock and grab emerald time crystals for bonus seconds.
- **Endless Mode:** Survive infinitely generated procedural hex waves that scale in speed and obstacle complexity.

**8 NEON OBSTACLE TYPES**
Dodge static spikes, sliding moving gates, spinning rotating barriers, pulsing laser beams (with warning telegraphs), disappearing platforms, speed boost zones, linked teleport portals, and one-way passages.

**CUSTOMIZE YOUR RUN**
Earn coins by escaping mazes, grabbing collectibles, completing achievements, and claiming 7-day daily login rewards. Spend them in the cosmetic shop to unlock:
- **8 Ball Skins** (Classic Chrome, Neon Blue, Purple Energy, Inferno Core, Cryo Crystal, Prism Nova, Royal Gold, Volt Surge)
- **6 Glowing Trails**
- **5 Neon Maze Themes**

**FEATURES**
- Responsive multi-touch button & swipe rotation controls
- Procedural arcade sound effects, ambient synth music & haptic feedback
- Adjustable rotation sensitivity & graphics quality (Low / Medium / High)
- 7-day login streak rewards & achievement medals
- Works completely offline — no account required

## 4. Release Notes — v1.0.0 (`What's new`)
- Initial launch of Hexa-Ball Escape!
- 50 handcrafted Classic Mode levels + Time Attack + Endless Mode
- 8 ball skins, 6 trails, and 5 neon maze themes
- 7-day Daily Rewards, Achievements, and local Best Score tracking

## 5. Generated Store Graphic Assets (`playstore_assets/`)
Ready to upload directly to Google Play Console:
| Asset | File | Dimensions |
|---|---|---|
| High-Res App Icon | `playstore_assets/app_icon_512x512.png` | `512 × 512 px` PNG |
| Feature Graphic | `playstore_assets/feature_graphic_1024x500.png` | `1024 × 500 px` PNG |
| Phone Promo Art #1 | `playstore_assets/screenshot_01_gameplay_1080x1920.png` | `1080 × 1920 px` PNG |
| Phone Promo Art #2 | `playstore_assets/screenshot_02_skins_1080x1920.png` | `1080 × 1920 px` PNG |
| AdMob Verification | `playstore_assets/app-ads.txt` | Host at domain root |
| Privacy Policy Page | `playstore_assets/privacy_policy.html` | Host & link in Console |
| Terms & Conditions | `playstore_assets/terms.html` | Host & link in Console |

### Suggested Screenshot Captions (if adding text overlays)
1. **ROTATE THE HEX. ESCAPE THE MAZE.** (Gameplay screenshot)
2. **50 HANDCRAFTED NEON LEVELS** (Level Selection screenshot)
3. **CLASSIC · TIME ATTACK · ENDLESS** (Mode Selection screenshot)
4. **UNLOCK 8 GLOWING BALL SKINS** (Skins promo art / Shop screenshot)
5. **DODGE LASERS, SPIKES & GATES** (Mid-action obstacle gameplay)
6. **DAILY REWARDS & ACHIEVEMENTS** (Daily Rewards / Achievements screenshot)

## 6. Play Console Tags & ASO Keywords
- **Tags:** `Puzzle`, `Arcade`, `Physics`, `Casual`, `Neon`
- **Keywords:** hexagon maze, rotating maze, ball escape, physics puzzle, neon arcade game, offline puzzle, labyrinth ball, tilt maze

## 7. Google Play Data Safety Form Guide
- **Does your app collect or share user data?** Yes (via Google Mobile Ads / AdMob SDK)
- **Data types:** Device or other IDs (Advertising ID / `AD_ID`), App interactions (ad impressions/clicks), Diagnostics (crash/performance logs)
- **Purposes:** Advertising or marketing, Analytics, Fraud prevention / security
- **Encrypted in transit:** Yes (HTTPS)
- **Account creation:** Not offered / not required

## 8. AdMob Integration Summary
Configured in `app/src/main/java/com/example/ads/AdManager.kt`, `app/src/main/java/com/example/ui/components/AdWidgets.kt`, and `app/src/main/AndroidManifest.xml`:
- **App ID:** `ca-app-pub-6160291948538914~6011564792`
- **App Open:** `ca-app-pub-6160291948538914/4966076436` (splash exit + warm resume, 4h expiry check)
- **Banner:** `ca-app-pub-6160291948538914/3653508111` (anchored adaptive banner on Main Menu & Shop)
- **Interstitial:** `ca-app-pub-6160291948538914/8362909313` (frequency-capped after completed runs / Game Over retries)
- **Native Advanced:** `ca-app-pub-6160291948538914/1949544206` (policy-compliant card on Mode Selection)
- **Rewarded:** `ca-app-pub-6160291948538914/8905321445` (Revive, 2× Coins, Shop +150 Coins)
- **Rewarded Interstitial:** `ca-app-pub-6160291948538914/6223317788` (rewarded fallback)

> `DEBUG` builds automatically use Google's official test ad unit IDs. `RELEASE` builds use your live production IDs above.

## 9. Final Publishing Checklist
1. Host `playstore_assets/privacy_policy.html`, `terms.html`, and `app-ads.txt` on your website/GitHub Pages.
2. Paste the hosted Privacy Policy URL into **Google Play Console → App content → Privacy policy**.
3. Capture 2–4 real in-app screenshots on device to pair with the promo artwork in `playstore_assets/`.
4. Upload the signed release bundle (`./gradlew bundleRelease`) to Internal Testing before promoting to Production.
