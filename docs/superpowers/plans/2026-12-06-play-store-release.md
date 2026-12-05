# Doodle Keyboard Google Play v1.0 Release Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prepare **Doodle Keyboard** (`com.cocghe.doodlekeyboard`, `v1.0.0`) for Google Play (CH Play) as a clean, offline, ad-free release with a dedicated `GuideActivity`, 12-locale localization, adaptive launcher icon, bilingual Privacy Policy HTML, and complete Play Store ASO/submission assets.

**Architecture:** Keep the existing `namespace = "com.banphim"` Kotlin package intact while setting `applicationId = "com.cocghe.doodlekeyboard"`, removing the unused ad slot, gating release logs, enabling R8 shrinking, and adding `GuideActivity` matching `SettingsActivity`'s Day/Night `GridPaperView` + `card_surface` UI. Layer 12 `strings.xml` translations (English fallback + Vietnamese + SEA + global markets), generated `mipmap` + store graphics via Python Pillow, `docs/privacy-policy.html` for GitHub Pages, and `store-assets/` Play Console copy/checklists on top.

**Tech Stack:** Kotlin, AndroidX Core KTX 1.15.0, AppCompat 1.7.0, AGP/Gradle 9.1, JUnit 4, Robolectric 4.16, Python 3 + Pillow 12.3.

**Spec:** [docs/superpowers/specs/2026-12-06-play-store-release-design.md](file:///d:/Github/Ban_phim/docs/superpowers/specs/2026-12-06-play-store-release-design.md)

---

## Global Constraints

- `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, JVM 17, zero new runtime dependencies.
- `applicationId = "com.cocghe.doodlekeyboard"`, `namespace = "com.banphim"`, `versionCode = 1`, `versionName = "1.0.0"`.
- `FileProvider` authority resolves to `"com.cocghe.doodlekeyboard.fileprovider"`.
- Zero `INTERNET` permission, zero ad/analytics SDKs, zero ad placeholder UI/resources, no release `Log.d` of foreground app package names.
- Never commit `keystore.properties`, `*.jks`, or `*.keystore` to git.
- Preserve Day/Night `GridPaperView` theme and existing drawing/IME behavior.

## Review Focus

- **`applicationId` != `namespace` wiring:** `FileProvider` authority (`${applicationId}.fileprovider`) and `res/xml/method.xml` (`android:settingsActivity="com.banphim.MainActivity"`) must resolve without crash or mismatch — pinned in Task 1 (`ProjectConfigTest` + `bundleRelease`).
- **R8 minification + resource shrinking:** Custom Views inflated from XML (`com.banphim.ui.*`, `com.banphim.drawing.*`), `DrawingKeyboardService`, and `PenStyle.valueOf(...)` must not be stripped in release builds — pinned in Task 1 (`app/proguard-rules.pro` + `bundleRelease`).
- **Missing `keystore.properties` resilience:** Local/CI builds without a signing file must still configure, test, and build `bundleRelease` cleanly without failing Gradle sync — pinned in Task 1 (`app/build.gradle.kts`).
- **`GuideActivity` IME edge cases & live status:** `InputMethodManager` returning `null` or empty `enabledInputMethodList` must not crash, and Step 1 status badge must update on `onResume` / `onWindowFocusChanged` — pinned in Task 2 (`GuideActivityTest`).
- **12-locale XML resource parity:** Missing keys, unescaped apostrophes, or empty strings in any `values-*/strings.xml` break AAPT2 or show blanks — pinned in Task 3 (`LocalizationCompletenessTest` + `assembleDebug`).

---

### Task 1: Offline Cleanup, Release Config, R8 & Signing (`com.cocghe.doodlekeyboard`)

**Files:**
- Modify: `app/build.gradle.kts`
- Modify: `.gitignore`
- Modify: `app/src/main/res/layout/activity_main.xml:65-70`
- Modify: `app/src/main/res/values/strings.xml:29`
- Modify: `app/src/main/res/values/colors.xml:11-12`
- Modify: `app/src/main/res/values-night/colors.xml:11-12`
- Delete: `app/src/main/res/drawable/ad_slot_bg.xml`
- Modify: `app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt:70-71`
- Create: `app/proguard-rules.pro`
- Modify: `app/src/test/java/com/banphim/ProjectConfigTest.kt`
- Modify: `app/src/test/java/com/banphim/MainActivityTest.kt:19-25`

**Interfaces:**
- Consumes: existing `app/build.gradle.kts`, `AndroidManifest.xml` (`${applicationId}.fileprovider`), `res/xml/method.xml` (`com.banphim.MainActivity`).
- Produces: `BuildConfig.APPLICATION_ID == "com.cocghe.doodlekeyboard"`, release R8/shrink build via `.\gradlew.bat bundleRelease`, and clean `activity_main.xml` ready for `btnOpenGuide`.

- [ ] **Step 1: Update failing config & main activity tests first**

In `app/src/test/java/com/banphim/ProjectConfigTest.kt`:
```kotlin
package com.banphim

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectConfigTest {
    @Test
    fun `package and provider constants match spec`() {
        assertEquals("com.cocghe.doodlekeyboard", BuildConfig.APPLICATION_ID)
        assertEquals("com.cocghe.doodlekeyboard.fileprovider", BuildConfig.APPLICATION_ID + ".fileprovider")
        assertEquals(1, BuildConfig.VERSION_CODE)
        assertEquals("1.0.0", BuildConfig.VERSION_NAME)
    }
}
```
In `app/src/test/java/com/banphim/MainActivityTest.kt`, replace the first test with:
```kotlin
    @Test
    fun `main activity displays toggle, settings button, grid paper, and no ad slot`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertNotNull(activity.findViewById<com.banphim.ui.PillToggleView>(R.id.btnToggleKeyboard))
        assertNotNull(activity.findViewById<Button>(R.id.btnOpenSettings))
        assertNotNull(activity.findViewById<GridPaperView>(R.id.gridPaperBg))
        val adId = activity.resources.getIdentifier("adBannerSlot", "id", activity.packageName)
        assertEquals(0, adId)
    }
```

- [ ] **Step 2: Run targeted tests to verify they fail**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.banphim.ProjectConfigTest" --tests "com.banphim.MainActivityTest" --no-daemon`
Expected: FAIL (`BuildConfig.APPLICATION_ID` is still `com.banphim` and `adBannerSlot` still exists).

- [ ] **Step 3: Remove ad placeholder UI, strings, drawable, and colors**

- Remove the `<FrameLayout android:id="@+id/adBannerSlot" ... />` block from `app/src/main/res/layout/activity_main.xml`.
- Remove `<string name="ad_placeholder_label">...</string>` from `app/src/main/res/values/strings.xml`.
- Remove `ad_slot_bg` and `ad_slot_text` lines from `app/src/main/res/values/colors.xml` and `app/src/main/res/values-night/colors.xml`.
- Delete `app/src/main/res/drawable/ad_slot_bg.xml`.

- [ ] **Step 4: Guard debug logging in `DrawingKeyboardService.kt`**

In `app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt`, guard the `Log.d` call (and `accepted` string computation) inside `if (BuildConfig.DEBUG)`:
```kotlin
        if (BuildConfig.DEBUG) {
            val accepted = currentInputEditorInfo?.let { EditorInfoCompat.getContentMimeTypes(it).joinToString(",") } ?: "none"
            Log.d("BanPhimIME", "sendSticker pkg=${currentInputEditorInfo?.packageName} accepted=[$accepted] chosen=$mimeType committed=$committed")
        }
```

- [ ] **Step 5: Configure `applicationId`, `versionName`, R8, and conditional release signing**

- Add `keystore.properties`, `*.jks`, `*.keystore` to `.gitignore`.
- Create `app/proguard-rules.pro` keeping XML-inflated custom views (`com.banphim.ui.*`, `com.banphim.drawing.*`), `PenStyle` enum values (`valueOf`), `MainActivity`, `SettingsActivity`, `GuideActivity`, and `DrawingKeyboardService`.
- Update `app/build.gradle.kts`:
  - `applicationId = "com.cocghe.doodlekeyboard"`, `versionCode = 1`, `versionName = "1.0.0"`.
  - Load `rootProject.file("keystore.properties")` via `java.util.Properties` if it exists (`hasReleaseKeystore`), configure `signingConfigs.create("release")` only when `hasReleaseKeystore` is true, and in `buildTypes.release` set `isMinifyEnabled = true`, `isShrinkResources = true`, `proguardFiles(...)`, and `if (hasReleaseKeystore) signingConfig = signingConfigs.getByName("release")`.

- [ ] **Step 6: Verify unit tests and release AAB build pass**

Run:
`.\gradlew.bat testDebugUnitTest --tests "com.banphim.ProjectConfigTest" --tests "com.banphim.MainActivityTest" --no-daemon`
Expected: PASS.
Run:
`.\gradlew.bat bundleRelease --no-daemon`
Expected: PASS, producing `app\build\outputs\bundle\release\app-release.aab` (unsigned locally if no `keystore.properties`).

- [ ] **Step 7: Commit**

```powershell
git add .gitignore app/build.gradle.kts app/proguard-rules.pro app/src/main/res/layout/activity_main.xml app/src/main/res/values/strings.xml app/src/main/res/values/colors.xml app/src/main/res/values-night/colors.xml app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt app/src/test/java/com/banphim/ProjectConfigTest.kt app/src/test/java/com/banphim/MainActivityTest.kt
git rm app/src/main/res/drawable/ad_slot_bg.xml
git commit -m "chore: configure com.cocghe.doodlekeyboard release build and remove ad slot"
```

---

### Task 2: Dedicated Usage Guide (`GuideActivity`) & `MainActivity` Entry Point

**Files:**
- Create: `app/src/main/res/drawable/ic_help.xml`
- Create: `app/src/main/res/drawable/toggle_guide_bg.xml`
- Create: `app/src/main/res/layout/activity_guide.xml`
- Create: `app/src/main/java/com/banphim/GuideActivity.kt`
- Create: `app/src/test/java/com/banphim/GuideActivityTest.kt`
- Modify: `app/src/main/res/layout/activity_main.xml`
- Modify: `app/src/main/java/com/banphim/MainActivity.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/test/java/com/banphim/MainActivityTest.kt`

**Interfaces:**
- Consumes: `GridPaperView`, `card_surface`, `divider_color`, `badge_done`/`badge_pending`, `btn_primary`/`btn_secondary`, `ic_chevron_left`, `SettingsActivity`.
- Produces: `GuideActivity` (`exported=false`), `btnOpenGuide` on `MainActivity`, and guide strings in `values/strings.xml` (localized in Task 3).

- [ ] **Step 1: Write failing `GuideActivityTest` and `MainActivityTest` assertions**

In `app/src/test/java/com/banphim/MainActivityTest.kt`, assert `R.id.btnOpenGuide` exists and clicking it starts `GuideActivity` (via `Shadows.shadowOf(activity).nextStartedActivity`).
Create `app/src/test/java/com/banphim/GuideActivityTest.kt` testing:
1. `GuideActivity` renders `guideGridPaperBg`, `btnBackGuide`, `guideStep1Status`, `btnGuideEnableKeyboard`, `btnGuideSwitchKeyboard`, and `btnGuideOpenSettings`.
2. Clicking `btnBackGuide` sets `activity.isFinishing == true`.
3. Clicking `btnGuideEnableKeyboard` starts intent with action `Settings.ACTION_INPUT_METHOD_SETTINGS`.
4. Clicking `btnGuideOpenSettings` starts `SettingsActivity`.
5. `notnight` / `night` qualifiers apply `GridPaperView` light/dark colors (`#FBF6E9` / `#141518`).
6. Calling `onResume` when `InputMethodManager` returns no matching IME displays `@string/guide_status_disabled` without crashing.

- [ ] **Step 2: Run targeted tests to verify they fail**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.banphim.MainActivityTest" --tests "com.banphim.GuideActivityTest" --no-daemon`
Expected: FAIL (missing `GuideActivity` and `btnOpenGuide`).

- [ ] **Step 3: Add guide resources, `activity_guide.xml`, `GuideActivity.kt`, and update `MainActivity`**

- Add `ic_help.xml` (22dp vector question-circle icon) and `toggle_guide_bg.xml` (pill shape matching `toggle_settings_bg.xml` with complementary warm teal/indigo gradient + `#BFFFFFFF` stroke and `32dp` corners).
- Add guide strings to `app/src/main/res/values/strings.xml` (`btn_open_guide`, `guide_title`, `guide_step1_title`, `guide_step1_desc`, `guide_step1_action`, `guide_status_enabled`, `guide_status_disabled`, `guide_step2_title`, `guide_step2_desc`, `guide_step2_action`, `guide_step3_title`, `guide_step3_desc`, `guide_step3_action`, `guide_privacy_title`, `guide_privacy_desc`). (Write temporarily in Vietnamese or English — Task 3 standardizes `values/` to English and `values-vi/` to Vietnamese, so writing English keys directly in `values/` here saves rework; keep existing Vietnamese keys untouched until Task 3 or write new guide keys in English cleanly).
- Update `app/src/main/res/layout/activity_main.xml`:
  - Set `btnOpenSettings` width to `wrap_content`, `android:minWidth="168dp"`, `android:paddingHorizontal="20dp"`.
  - Add `btnOpenGuide` directly below `btnOpenSettings` (`marginTop="14dp"`, `minWidth="168dp"`, `height="58dp"`, `background="@drawable/toggle_guide_bg"`, `drawableStart="@drawable/ic_help"`, `text="@string/btn_open_guide"`).
- Wire `findViewById<Button>(R.id.btnOpenGuide).setOnClickListener { startActivity(Intent(this, GuideActivity::class.java)) }` in `MainActivity.kt`.
- Create `app/src/main/res/layout/activity_guide.xml` matching `activity_settings.xml` (`GridPaperView` id `guideGridPaperBg`, `ScrollView` with `fitsSystemWindows="true"`, top bar `btnBackGuide` + `guide_title`, one `card_surface` holding Steps 1–3 separated by `divider_color` + action buttons, plus a compact `card_surface` offline privacy note).
- Create `app/src/main/java/com/banphim/GuideActivity.kt`:
  - Back button finishes activity.
  - `btnGuideEnableKeyboard` opens `Settings.ACTION_INPUT_METHOD_SETTINGS`.
  - `btnGuideSwitchKeyboard` calls `(getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager)?.showInputMethodPicker()`.
  - `btnGuideOpenSettings` opens `SettingsActivity`.
  - `refreshEnableStatus()` updates `guideStep1Status` (`badge_done` + `status_done_text` vs `badge_pending` + `status_pending_text`) safely in `onResume()` and `onWindowFocusChanged()`.
- Register `<activity android:name=".GuideActivity" android:exported="false" />` in `app/src/main/AndroidManifest.xml`.

- [ ] **Step 4: Run targeted tests to verify they pass**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.banphim.MainActivityTest" --tests "com.banphim.GuideActivityTest" --no-daemon`
Expected: PASS.

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/AndroidManifest.xml app/src/main/java/com/banphim/MainActivity.kt app/src/main/java/com/banphim/GuideActivity.kt app/src/main/res/layout/activity_main.xml app/src/main/res/layout/activity_guide.xml app/src/main/res/drawable/ic_help.xml app/src/main/res/drawable/toggle_guide_bg.xml app/src/main/res/values/strings.xml app/src/test/java/com/banphim/MainActivityTest.kt app/src/test/java/com/banphim/GuideActivityTest.kt
git commit -m "feat: add dedicated GuideActivity and main screen entry button"
```

---

### Task 3: 12-Locale Localization (EN Default + VI + SEA + Global) & Completeness Test

**Files:**
- Modify: `app/src/main/res/values/strings.xml` (English default)
- Create: `app/src/main/res/values-vi/strings.xml` (Vietnamese)
- Create: `app/src/main/res/values-in/strings.xml` (Indonesian)
- Create: `app/src/main/res/values-th/strings.xml` (Thai)
- Create: `app/src/main/res/values-ms/strings.xml` (Malay)
- Create: `app/src/main/res/values-tl/strings.xml` (Filipino / Tagalog)
- Create: `app/src/main/res/values-ja/strings.xml` (Japanese)
- Create: `app/src/main/res/values-ko/strings.xml` (Korean)
- Create: `app/src/main/res/values-zh-rCN/strings.xml` (Simplified Chinese)
- Create: `app/src/main/res/values-es/strings.xml` (Spanish)
- Create: `app/src/main/res/values-pt-rBR/strings.xml` (Portuguese - Brazil)
- Create: `app/src/main/res/values-hi/strings.xml` (Hindi)
- Create: `app/src/test/java/com/banphim/LocalizationCompletenessTest.kt`

**Interfaces:**
- Consumes: all `<string>` keys defined in Task 2 (`values/strings.xml`).
- Produces: 12 valid `strings.xml` files with identical key sets + `LocalizationCompletenessTest`.

- [ ] **Step 1: Write `LocalizationCompletenessTest.kt` (failing initially)**

Create `app/src/test/java/com/banphim/LocalizationCompletenessTest.kt` that parses `src/main/res/values/strings.xml` and all 11 `values-*/strings.xml` files using `DocumentBuilderFactory`, asserting:
- All 12 `strings.xml` files exist.
- Every locale defines the exact same `<string name="...">` key set as `values/strings.xml` (no missing keys, no extra stale keys).
- No translation value is blank.
- `values/strings.xml` does not contain Vietnamese diacritics (confirming English default fallback).

- [ ] **Step 2: Run `LocalizationCompletenessTest` to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests "com.banphim.LocalizationCompletenessTest" --no-daemon`
Expected: FAIL (missing `values-vi`..`values-hi` and `values/` still has Vietnamese).

- [ ] **Step 3: Author English `values/strings.xml` and all 11 locale `strings.xml` files**

- Move original Vietnamese strings into `app/src/main/res/values-vi/strings.xml` and add natural Vietnamese guide strings.
- Replace `app/src/main/res/values/strings.xml` with concise, natural English strings (keeping `app_name`, `ime_name`, `setup_title` as `Doodle Keyboard`, short button labels like `SEND`, `Settings`, `Guide`, `Enable`, `Enabled`).
- Create natural, concise translations for `values-in`, `values-th`, `values-ms`, `values-tl`, `values-ja`, `values-ko`, `values-zh-rCN`, `values-es`, `values-pt-rBR`, and `values-hi` (escaping any apostrophes `\'` for Android XML).

- [ ] **Step 4: Verify `LocalizationCompletenessTest` and AAPT2 resource build pass**

Run:
`.\gradlew.bat testDebugUnitTest --tests "com.banphim.LocalizationCompletenessTest" --tests "com.banphim.MainActivityTest" --tests "com.banphim.GuideActivityTest" --tests "com.banphim.SettingsActivityTest" --no-daemon`
`.\gradlew.bat assembleDebug --no-daemon`
Expected: PASS (all XMLs compile cleanly via AAPT2 and all listed tests pass).

- [ ] **Step 5: Commit**

```powershell
git add app/src/main/res/values* app/src/test/java/com/banphim/LocalizationCompletenessTest.kt
git commit -m "feat: localize app across 12 languages with English default fallback"
```

---

### Task 4: Adaptive Launcher Icon (`mipmap-*`) & Play Store Graphic Assets

**Files:**
- Create: `app/src/main/res/values/ic_launcher_background.xml`
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`
- Create: `app/src/main/res/mipmap-mdpi/{ic_launcher,ic_launcher_round,ic_launcher_foreground}.png`
- Create: `app/src/main/res/mipmap-hdpi/{ic_launcher,ic_launcher_round,ic_launcher_foreground}.png`
- Create: `app/src/main/res/mipmap-xhdpi/{ic_launcher,ic_launcher_round,ic_launcher_foreground}.png`
- Create: `app/src/main/res/mipmap-xxhdpi/{ic_launcher,ic_launcher_round,ic_launcher_foreground}.png`
- Create: `app/src/main/res/mipmap-xxxhdpi/{ic_launcher,ic_launcher_round,ic_launcher_foreground}.png`
- Create: `store-assets/icon-512.png`
- Create: `store-assets/feature-graphic-1024x500.png`
- Modify: `app/src/main/AndroidManifest.xml:6-8`

**Interfaces:**
- Consumes: `app/src/main/res/drawable-nodpi/doodle_keyboard_icon.png` (900×900).
- Produces: `@mipmap/ic_launcher`, `@mipmap/ic_launcher_round`, `store-assets/icon-512.png` (512×512), `store-assets/feature-graphic-1024x500.png` (1024×500).

- [ ] **Step 1: Generate mipmap icons and store graphics using Python Pillow**

Run a one-off Python script (saved under the conversation `scratch/` directory, not committed to repo) using `app/src/main/res/drawable-nodpi/doodle_keyboard_icon.png`:
- Sample the icon background color cleanly for `ic_launcher_background.xml` (or `#FBF6E9` warm cream if transparent/bordered — inspect corners first in script).
- Export adaptive foreground layers (`108dp` canvas with artwork scaled into the inner `66dp` safe zone across `mdpi` 108px, `hdpi` 162px, `xhdpi` 216px, `xxhdpi` 324px, `xxxhdpi` 432px) + legacy `ic_launcher.png` & circular-masked `ic_launcher_round.png` (`48, 72, 96, 144, 192`).
- Export `store-assets/icon-512.png` (`512×512` RGB/RGBA PNG).
- Render `store-assets/feature-graphic-1024x500.png` (`1024×500` PNG) with the brand's warm cream grid paper background (`#FBF6E9` + subtle grid lines), centered/left app icon badge, bold `"Doodle Keyboard"` title, concise subtitle (`"Draw & Send Custom Stickers Anywhere"`), and subtle colorful doodle strokes.

- [ ] **Step 2: Create adaptive icon XMLs and update `AndroidManifest.xml`**

- Create `app/src/main/res/values/ic_launcher_background.xml`, `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`, and `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`.
- Update `app/src/main/AndroidManifest.xml`:
  - `android:icon="@mipmap/ic_launcher"`
  - `android:roundIcon="@mipmap/ic_launcher_round"`

- [ ] **Step 3: Verify image dimensions and `bundleRelease` packaging**

Run Python dimension check on `store-assets/icon-512.png`, `store-assets/feature-graphic-1024x500.png`, and `mipmap-*/*.png`, then run:
`.\gradlew.bat bundleRelease --no-daemon`
Expected: `icon-512.png` is `512x512`, `feature-graphic-1024x500.png` is `1024x500`, and `bundleRelease` succeeds.

- [ ] **Step 4: Commit**

```powershell
git add app/src/main/AndroidManifest.xml app/src/main/res/values/ic_launcher_background.xml app/src/main/res/mipmap-* store-assets/icon-512.png store-assets/feature-graphic-1024x500.png
git commit -m "feat: add adaptive mipmap launcher icons and Play Store graphics"
```

---

### Task 5: Standalone Bilingual Privacy Policy (`docs/privacy-policy.html`)

**Files:**
- Create: `docs/privacy-policy.html`

**Interfaces:**
- Consumes: `com.cocghe.doodlekeyboard`, `banphim_prefs`, `FileProvider` sticker cache flow.
- Produces: standalone GitHub Pages-ready HTML file at `docs/privacy-policy.html`.

- [ ] **Step 1: Write `docs/privacy-policy.html`**

Create a self-contained, mobile-friendly HTML5 + CSS page (zero external CDN scripts/fonts/trackers) with English & Vietnamese sections clearly presented, covering:
- App name & ID: **Doodle Keyboard** (`com.cocghe.doodlekeyboard`)
- Effective date (`2026-12-06`)
- Offline-only guarantee (zero `INTERNET` permission, no servers)
- Keyboard / Input Method privacy guarantee (does not read, log, or transmit typed text, passwords, or drawings)
- Local storage (`SharedPreferences` `"banphim_prefs"` for brush/grid/outline settings)
- Temporary sticker files (`cache/stickers/` shared on demand via `FileProvider` or clipboard only when the user clicks Send)
- Zero ads & zero analytics SDKs
- Children's privacy & Contact section with `[YOUR_SUPPORT_EMAIL]` placeholder clearly highlighted for the developer to replace before enabling GitHub Pages.

- [ ] **Step 2: Validate HTML syntax and required disclosures**

Run a quick Python check verifying valid UTF-8, `com.cocghe.doodlekeyboard`, `[YOUR_SUPPORT_EMAIL]`, and absence of `<script` or external `http` tracker URLs.

- [ ] **Step 3: Commit**

```powershell
git add docs/privacy-policy.html
git commit -m "docs: add bilingual offline privacy policy for GitHub Pages"
```

---

### Task 6: Play Store ASO Listing (12 Locales) & Play Console Submission Checklist

**Files:**
- Create: `store-assets/play-store-listing.md`
- Create: `store-assets/play-console-checklist.md`

**Interfaces:**
- Consumes: all 12 locales, `store-assets/icon-512.png`, `store-assets/feature-graphic-1024x500.png`, `docs/privacy-policy.html`, `app/build.gradle.kts` signing config.
- Produces: copy-paste ready Play Console listing & end-to-end submission/Closed Testing guide.

- [ ] **Step 1: Write `store-assets/play-store-listing.md`**

Include ready-to-paste Play Store fields for all **12 locales** (`en-US`, `vi`, `id`, `th`, `ms`, `fil`, `ja-JP`, `ko-KR`, `zh-CN`, `es-ES`, `pt-BR`, `hi-IN`):
- **App Name** (≤ 30 characters, ASO-tuned around `Doodle Keyboard`)
- **Short Description** (≤ 80 characters, clear value prop: hand-draw & send stickers/GIFs offline, no ads)
- **Full Description** (≤ 4000 characters, highlighting key features: freehand drawing, pen/pencil/fountain brush styles, customizable outline/grid, instant sticker & GIF sending, 100% offline/private/ad-free, and 3-step setup)

- [ ] **Step 2: Write `store-assets/play-console-checklist.md`**

Include exact, actionable steps for the developer once Play Console verification finishes:
1. Generating upload keystore (`keytool -genkeypair ...`), creating `keystore.properties` (never committed), and running `.\gradlew.bat bundleRelease`.
2. Enabling GitHub Pages on `Coc0110/Ban_phim` (`/docs` folder) and updating `[YOUR_SUPPORT_EMAIL]` in `docs/privacy-policy.html` to get `https://coc0110.github.io/Ban_phim/privacy-policy.html`.
3. Capturing 4–6 clean phone screenshots (Main screen, Guide screen, Settings + Live Test Preview, Keyboard drawing & sending sticker in a chat app — Day & Night variants).
4. Exact Play Console declarations:
   - Privacy Policy URL
   - App Access: All functionality available without login
   - Ads: No, my app does not contain ads
   - Content Rating (IARC): All Ages / Everyone
   - Target Audience: Avoid "Designed for Children" unless specifically intended (recommend 13+ / General audience to prevent Families Policy friction)
   - Data Safety: Does your app collect or share any required user data types? → **No**
5. Personal account **Closed Testing (12 testers opted in for 14 continuous days)** workflow & tips for reaching 1,000+ organic downloads after Production launch.

- [ ] **Step 3: Validate ASO character limits and run final verification**

Run a Python verification check parsing `store-assets/play-store-listing.md` to assert every locale's App Name ≤ 30 chars, Short Description ≤ 80 chars, and Full Description ≤ 4000 chars.
Then run final Gradle verification:
`.\gradlew.bat testDebugUnitTest --tests "com.banphim.ProjectConfigTest" --tests "com.banphim.MainActivityTest" --tests "com.banphim.GuideActivityTest" --tests "com.banphim.SettingsActivityTest" --tests "com.banphim.LocalizationCompletenessTest" --no-daemon`
and `.\gradlew.bat testDebugUnitTest --no-daemon` (note any pre-existing `DrawingKeyboardServiceTest` failure if untouched) and `.\gradlew.bat bundleRelease --no-daemon`.

- [ ] **Step 4: Commit**

```powershell
git add store-assets/play-store-listing.md store-assets/play-console-checklist.md
git commit -m "docs: add 12-locale Play Store ASO listing and submission checklist"
```

---

## Self-Review Summary

- **Spec coverage:** Offline cleanup & `BuildConfig.DEBUG` log guard (Task 1), `com.cocghe.doodlekeyboard` + R8 + `keystore.properties` signing (Task 1), `GuideActivity` + `MainActivity` button with `wrap_content`/`minWidth` (Task 2), 12-locale localization with English fallback (Task 3), adaptive `mipmap-*` + `icon-512.png` + `feature-graphic-1024x500.png` (Task 4), `docs/privacy-policy.html` (Task 5), `play-store-listing.md` + `play-console-checklist.md` (Task 6) — all spec items covered.
- **Type & ID consistency:** `com.cocghe.doodlekeyboard`, `btnOpenGuide`, `btnBackGuide`, `guideStep1Status`, `btnGuideEnableKeyboard`, `btnGuideSwitchKeyboard`, `btnGuideOpenSettings`, `guideGridPaperBg`, and the 12 locale folders match across Tasks 1–6.
- **Note on baseline:** Before Task 1, `.\gradlew.bat testDebugUnitTest` had 35/36 passing with 1 pre-existing failure at `DrawingKeyboardServiceTest.kt:106` (`clear button is only visible when strokes exist`).
