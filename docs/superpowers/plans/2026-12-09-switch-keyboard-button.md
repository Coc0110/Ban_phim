# Switch-Back Keyboard Button Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a bottom-left switch-back keyboard button (`btnSwitchKeyboard`) to `keyboard_drawing.xml` that switches back to the previous keyboard on tap (or opens the system IME picker on fallback/long-press) while staying hidden inside `SettingsActivity`'s test preview.

**Architecture:** Reuse `ic_back_keyboard` and `btn_back_keyboard` inside `keyboard_drawing.xml` (`bottom|start`, `send_pill_bg` pill matching `btnSend`). Wire optional trailing callbacks in `KeyboardPanelController` so `DrawingKeyboardService` provides tap/long-press IME switching and `SettingsActivity` keeps `btnSwitchKeyboard` `GONE` without changing its call site.

**Tech Stack:** Kotlin, Android `InputMethodService` / `InputMethodManager`, JUnit 4, Robolectric 4.16.

**Spec:** [docs/superpowers/specs/2026-12-09-switch-keyboard-button-design.md](file:///d:/Github/Ban_phim/docs/superpowers/specs/2026-12-09-switch-keyboard-button-design.md)

## Global Constraints
- `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, zero new permissions or dependencies.
- Reuse existing `ic_back_keyboard.xml` and `btn_back_keyboard` string across all 12 locales.
- Keep `btnSwitchKeyboard` hidden (`View.GONE`) in `SettingsActivity` test keyboard preview.

---

### Task 1: Add Switch-Back Button Layout, Controller Wiring, and IME Switching

**Files:**
- Modify: `app/src/main/res/layout/keyboard_drawing.xml`
- Modify: `app/src/main/java/com/banphim/ime/KeyboardPanelController.kt`
- Modify: `app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt`
- Test: `app/src/test/java/com/banphim/ime/DrawingKeyboardServiceTest.kt`, `app/src/test/java/com/banphim/SettingsActivityTest.kt`

- [ ] **Step 1: Write failing tests in `DrawingKeyboardServiceTest.kt` and `SettingsActivityTest.kt`**
  - In `DrawingKeyboardServiceTest.kt`: test that `btnSwitchKeyboard` is `View.VISIBLE`, tapping it closes open popups and invokes switch/picker safely, and long-clicking it runs safely.
  - In `SettingsActivityTest.kt`: test that `btnSwitchKeyboard` has `View.GONE` in `SettingsActivity`.
- [ ] **Step 2: Run targeted tests to verify they fail (RED)**
  - Run `.\gradlew.bat testDebugUnitTest --tests "com.banphim.SettingsActivityTest" --tests "com.banphim.ime.DrawingKeyboardServiceTest.switch*" --no-daemon`
  - Expected: FAIL (`Unresolved reference 'btnSwitchKeyboard'`).
- [ ] **Step 3: Implement `btnSwitchKeyboard` in `keyboard_drawing.xml`, `KeyboardPanelController.kt`, and `DrawingKeyboardService.kt`**
  - Add `<ImageButton android:id="@+id/btnSwitchKeyboard" ... />` (`44dp × 36dp`, `bottom|start`, `margin="10dp"`, `send_pill_bg`, `ic_back_keyboard`, `#141518` tint, `visibility="gone"`).
  - Add `onSwitchKeyboard: (() -> Unit)? = null` and `onSwitchKeyboardLongPress: (() -> Unit)? = null` to `KeyboardPanelController`.
  - Add `switchBackToPreviousKeyboard()` and `showKeyboardPicker()` in `DrawingKeyboardService`.
- [ ] **Step 4: Run targeted tests and `bundleRelease` to verify GREEN**
  - Run `.\gradlew.bat testDebugUnitTest --tests "com.banphim.SettingsActivityTest" --tests "com.banphim.ime.DrawingKeyboardServiceTest.switch*" --tests "com.banphim.ProjectConfigTest" bundleRelease --no-daemon`
  - Expected: PASS.
- [ ] **Step 5: Commit**
  - Commit spec, plan, and implementation changes.
