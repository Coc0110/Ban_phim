# Doodle Keyboard — Google Play (CH Play) v1.0 Release Design

## 1. Intent & Why

Prepare **Doodle Keyboard** for its initial public release (`v1.0.0`) on Google Play (CH Play) while the developer account completes identity and phone verification.

The user wants:
- A **completely clean, offline, ad-free v1.0** release (no AdMob, no network permissions, no telemetry).
- A **dedicated Usage Guide screen** (`GuideActivity`) opened from `MainActivity` with the same visual style and navigation pattern as `SettingsActivity`.
- **Broad multi-language support** (English default + Vietnamese + Southeast Asian and major global markets) across both in-app UI and Play Store metadata to help reach **1,000+ downloads**.
- Complete **release engineering, assets, Privacy Policy, and Play Console submission kit** ready to build, sign, and upload as an Android App Bundle (`.aab`).

---

## 2. Goals, Non-Goals, Anti-Goals

### Goals
1. **Unique, permanent Play Store identity**: Change `applicationId` to `com.cocghe.doodlekeyboard` while preserving Kotlin `namespace = "com.banphim"`.
2. **Release build & signing**: Produce a reproducible, R8-minified, resource-shrunk release `.aab` (`versionCode = 1`, `versionName = "1.0.0"`) signed via local `keystore.properties` (with safe fallback when absent).
3. **Offline & privacy hygiene**: Remove leftover ad placeholder UI/resources, guard debug logging (`BuildConfig.DEBUG`), and keep zero `INTERNET` / tracking permissions.
4. **Dedicated Usage Guide (`GuideActivity`)**: Give new users a clear 3-step onboarding flow (Enable Keyboard → Switch Input Method → Draw & Send Stickers) with direct system-action shortcuts and a clear offline privacy statement.
5. **12-Locale Localization**: English default fallback (`values/`) plus Vietnamese, 4 Southeast Asian locales, and 6 major global market locales.
6. **Store Readiness Kit**: Adaptive launcher icon (`mipmap-*`), 512×512 store icon, 1024×500 Feature Graphic, localized ASO Play Store listing copy, standalone HTML Privacy Policy (`docs/privacy-policy.html`) ready for GitHub Pages on `Coc0110/Ban_phim`, and a complete Play Console / Closed Testing checklist.

### Non-Goals
- No AdMob, analytics, crash-reporting, or network SDKs.
- No in-app purchases, subscriptions, or user accounts.
- No changes to core canvas drawing, pen styles, sticker rendering, GIF/WebP encoding, or IME commit behavior.
- No renaming of the internal Kotlin package (`namespace = "com.banphim"`).

### Anti-Goals
- Shipping `INTERNET` permission or placeholder ad UI/strings in v1.0.
- Committing `.jks`, `.keystore`, or `keystore.properties` credentials to git.
- Logging foreground target app package names (`currentInputEditorInfo?.packageName`) in release builds.
- Breaking Day/Night grid-paper theme or existing unit/Robolectric tests.

---

## 3. Constraints

- **Android SDK & Stack**: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, Java/Kotlin JVM 17, AppCompat + AndroidX Core KTX only — **no new runtime dependencies**.
- **Identifiers**:
  - `applicationId = "com.cocghe.doodlekeyboard"`
  - `namespace = "com.banphim"`
  - `FileProvider` authority = `"${applicationId}.fileprovider"` → `"com.cocghe.doodlekeyboard.fileprovider"`
- **Play Console Account Policy**: New personal Google Play Console accounts require **Closed Testing** (at least 12 testers opted in continuously for 14 days) before applying for Production access.

---

## 4. Approaches Considered & Selected

1. **Approach 1 — Standard Play Release + Max Localization (no UI changes)**: Localize existing ~31 strings across 12 locales, clean ad slot, configure `.aab` release signing, adaptive icon, Privacy Policy, and store kit. Lowest regression risk, but leaves first-time users without an in-app guide on how to switch keyboards after enabling.
2. **Approach 2 — Minimal EN/VI Release Only**: Only English + Vietnamese and minimum release config. Fastest to build, but misses Southeast Asian and global store reach needed for the 1,000-download target.
3. **Approach 3 — Standard Play Release + Max Localization + Dedicated Usage Guide (`GuideActivity`)** *(Selected by user)*: Combines full release hardening, 12-locale localization, Privacy Policy, and Play Store kit with a dedicated `GuideActivity` matching `SettingsActivity` so users can immediately enable, switch to, and test/use Doodle Keyboard.

---

## 5. Decided Design Details

### A. Offline Cleanup & Release Build Configuration
1. **Remove ad placeholder remnants**:
   - Remove `adBannerSlot` from `app/src/main/res/layout/activity_main.xml`.
   - Remove `ad_placeholder_label` from `app/src/main/res/values/strings.xml`.
   - Remove unreferenced `app/src/main/res/drawable/ad_slot_bg.xml` and `ad_slot_bg` / `ad_slot_text` entries from `values/colors.xml` and `values-night/colors.xml`.
   - Update `app/src/test/java/com/banphim/MainActivityTest.kt`: remove the `adBannerSlot` assertion, add assertion for `btnOpenGuide`, and fix `findViewById<Button>(R.id.btnToggleKeyboard)` to `findViewById<PillToggleView>(R.id.btnToggleKeyboard)`.
2. **Release logging guard**:
   - In `app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt`, wrap `Log.d("BanPhimIME", ...)` in `if (BuildConfig.DEBUG)` so release builds never emit editor package names to logcat.
3. **Gradle, Signing, and R8 (`app/build.gradle.kts`)**:
   - Set `applicationId = "com.cocghe.doodlekeyboard"`, `versionCode = 1`, `versionName = "1.0.0"`.
   - Enable `isMinifyEnabled = true` and `isShrinkResources = true` in `buildTypes.release`, referencing `app/proguard-rules.pro`.
   - Add `signingConfigs.create("release")` that reads `storeFile`, `storePassword`, `keyAlias`, `keyPassword` from root `keystore.properties` when that file exists; when absent, allow `bundleRelease` / `assembleRelease` to still configure cleanly (unsigned or debug-fallback only if explicitly configured, never failing Gradle sync).
   - Add `keystore.properties`, `*.jks`, and `*.keystore` to `.gitignore`.
   - Update `app/src/test/java/com/banphim/ProjectConfigTest.kt` to assert `BuildConfig.APPLICATION_ID == "com.cocghe.doodlekeyboard"` and `"com.cocghe.doodlekeyboard.fileprovider"`.
   - Verify `app/src/main/res/xml/method.xml` (`android:settingsActivity="com.banphim.MainActivity"`) resolves properly with `applicationId = "com.cocghe.doodlekeyboard"` and `namespace = "com.banphim"`.

### B. Dedicated Usage Guide (`GuideActivity`)
1. **`MainActivity` Entry Point (`activity_main.xml` + `MainActivity.kt`)**:
   - Add `btnOpenGuide` (`Button`) directly below `btnOpenSettings`, using the same pill silhouette, border, typography (`19sp` bold), and `marginTop="14dp"`.
   - Update both `btnOpenSettings` and `btnOpenGuide` widths from fixed `150dp` to `layout_width="wrap_content"` with `android:minWidth="168dp"` and comfortable horizontal padding (`20dp`) so translated labels across all 12 locales never wrap awkwardly or clip.
   - Wire `btnOpenGuide` in `MainActivity.kt` to launch `GuideActivity`.
2. **`GuideActivity` & `activity_guide.xml`**:
   - Register `GuideActivity` (`android:exported="false"`) in `app/src/main/AndroidManifest.xml`.
   - Mirror `activity_settings.xml` structure and Day/Night theming:
     - Fullscreen `com.banphim.ui.GridPaperView` background.
     - `ScrollView` (`fitsSystemWindows="true"`) with top bar: `btnBackGuide` (`ImageButton` with `@drawable/card_surface` and `@drawable/ic_chevron_left`) + bold `22sp` title (`@string/guide_title`).
     - A `card_surface` container presenting 3 concise steps separated by `@color/divider_color`:
       - **Step 1 — Enable Keyboard**: Short explanation + live status badge (`Enabled` / `Not enabled`, refreshed in `onResume` / `onWindowFocusChanged`) + action button opening `Settings.ACTION_INPUT_METHOD_SETTINGS`.
       - **Step 2 — Switch to Doodle Keyboard**: Short explanation of tapping the keyboard/globe switcher icon in any chat app + action button calling `InputMethodManager.showInputMethodPicker()` so users can test switching immediately.
       - **Step 3 — Draw & Send Stickers**: Short explanation of drawing, pen colors/sizes/eraser/undo, tapping Send (`GỬI` / `SEND`), clipboard fallback when a field doesn't accept direct image commits, and customizing pen style / grid / sticker outline in Settings (with a button or link to open `SettingsActivity` if helpful).
     - A compact secondary `card_surface` (or footer section inside the card) highlighting **100% Offline & Private** (no internet permission, no keystrokes or drawings collected).
   - Add `app/src/test/java/com/banphim/GuideActivityTest.kt` (Robolectric) verifying `MainActivity` launches `GuideActivity`, back button finishes it, Day/Night rendering works, and step actions/status refresh run safely.

### C. Multi-Language Localization (12 Locales)
Move current Vietnamese strings out of default `res/values/strings.xml` into `res/values-vi/strings.xml`, and make `res/values/strings.xml` **English** (global fallback). Localize all user-visible strings across 12 locales:
- `values/` — English (default fallback)
- `values-vi/` — Vietnamese
- `values-in/` — Indonesian *(Android uses `in` legacy code, or `b+id`; `values-in` ensures broad Android compatibility)*
- `values-th/` — Thai
- `values-ms/` — Malay
- `values-tl/` — Filipino / Tagalog
- `values-ja/` — Japanese
- `values-ko/` — Korean
- `values-zh-rCN/` — Simplified Chinese
- `values-es/` — Spanish
- `values-pt-rBR/` — Portuguese (Brazil)
- `values-hi/` — Hindi

Keep brand name `Doodle Keyboard` (`app_name`, `ime_name`, `setup_title`) consistent across locales (or transliterated only if appropriate, keeping `Doodle Keyboard` recognizable globally). Add a unit/verification check ensuring every locale file contains the exact same `<string>` keys as `values/strings.xml` with no empty translations.

### D. Adaptive Launcher Icon & Play Store Assets
1. **Adaptive App Icon**:
   - Source asset: `app/src/main/res/drawable-nodpi/doodle_keyboard_icon.png` (`900×900`).
   - Generate `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` (adaptive icon foreground + warm cream/matching background) plus legacy `mipmap-mdpi` (48px), `mipmap-hdpi` (72px), `mipmap-xhdpi` (96px), `mipmap-xxhdpi` (144px), `mipmap-xxxhdpi` (192px) PNGs.
   - Update `AndroidManifest.xml` `android:icon` and `android:roundIcon` to `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`.
2. **Store Assets (`store-assets/`)**:
   - `store-assets/icon-512.png` (512×512 PNG for Play Console App Icon).
   - `store-assets/feature-graphic-1024x500.png` (1024×500 PNG featuring the app icon, `Doodle Keyboard` branding, cream grid-paper aesthetic, and visual sticker/doodle accents).
   - `store-assets/play-store-listing.md`: ASO-optimized App Name (≤30 chars), Short Description (≤80 chars), and Full Description (≤4000 chars) for all 12 languages.
   - `store-assets/play-console-checklist.md`: Step-by-step Play Console completion guide covering keystore generation (`keytool`), `./gradlew bundleRelease`, Data Safety answers (No data collected, No data shared), Ads declaration (No), App Content / Target Audience, Content Rating guidance, Screenshot capture checklist (Main, Guide, Settings, Live Keyboard in chat), and the 12-tester / 14-day Closed Testing workflow for personal accounts.

### E. Privacy Policy (`docs/privacy-policy.html`)
- Create a clean, responsive, bilingual (English + Vietnamese toggle or dual-section) static HTML page at `docs/privacy-policy.html` suitable for GitHub Pages (`https://coc0110.github.io/Ban_phim/privacy-policy.html`).
- Explicitly document:
  - **Application**: Doodle Keyboard (`com.cocghe.doodlekeyboard`).
  - **Zero Network / Offline-Only**: Does not request `INTERNET` permission and sends nothing to any server.
  - **No Input / Keystroke Tracking**: It is a drawing sticker IME; no text, passwords, or strokes are logged, stored remotely, or shared with third parties.
  - **Local Storage**: Brush/theme preferences are saved locally on-device in `SharedPreferences` (`banphim_prefs`).
  - **Temporary Sticker Sharing**: Drawn stickers are rendered on-device into app cache and shared only to the user's chosen target app via `FileProvider` or clipboard when the user taps Send.
  - **No Ads / No Analytics**: Zero third-party SDKs.
  - **Contact Section**: Clearly marked contact email placeholder (`[YOUR_SUPPORT_EMAIL]`) for the developer to fill in before publishing.

---

## 6. What's Left to the Builder

- Exact gradient colors/drawable for `btnOpenGuide` (e.g., matching `btn_primary` / `toggle_settings_bg` palette harmoniously in Day & Night mode).
- Exact `proguard-rules.pro` rules needed so R8 passes cleanly and Robolectric/unit tests + `bundleRelease` succeed.
- Exact Pillow/Python script (kept in `scratch/` or one-off script) to export crisp `mipmap-*`, `icon-512.png`, and `feature-graphic-1024x500.png`.
- Natural phrasing and character-limit verification (≤30 title, ≤80 short description) for the 12-locale Play Store copy.
