# Switch-Back Keyboard Button Design (Small Change)

## Intent & Why
Add an in-keyboard button to switch back to the user's default/previous text keyboard so users on devices without a system bottom-corner keyboard switcher (e.g., gesture navigation with IME button hidden) never get stuck in Doodle Keyboard.

## Goals, Non-Goals, Anti-Goals
- **Goals:** One-tap return to previous keyboard (`switchToPreviousInputMethod()` on API 28+, fallback to `InputMethodManager.showInputMethodPicker()` when unavailable or returning `false`), long-press to open the system keyboard picker anytime, symmetric placement at bottom-left of `canvasCard`, and hidden inside `SettingsActivity`'s test keyboard.
- **Non-Goals:** Adding a custom keyboard-list UI inside the IME or modifying the top drawing toolbar.
- **Anti-Goals:** Breaking `SettingsActivity` test preview or crowding the top toolbar sliders (`sliderBrushSize`, `stripPenColor`).

## Constraints
- `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, zero new permissions or dependencies.
- Reuse existing `ic_back_keyboard.xml` and `btn_back_keyboard` string (already localized across all 12 languages).

## Approaches Considered & Selected
1. **Bottom-left corner of `canvasCard` opposite `btnSend`** *(Selected)*: Symmetric with `btnSend`, matches Android's familiar bottom-left IME switcher muscle memory, keeps top toolbar uncluttered.
2. **Top toolbar button**: Leaves bottom-left open for drawing, but crowds the toolbar when `sliderBrushSize`/`stripPenColor` expand.

## Design Details
- **Layout (`app/src/main/res/layout/keyboard_drawing.xml`):** Add `<ImageButton android:id="@+id/btnSwitchKeyboard">` (`44dp × 36dp`, `layout_gravity="bottom|start"`, `layout_margin="10dp"`, `background="@drawable/send_pill_bg"`, `elevation="3dp"`, `src="@drawable/ic_back_keyboard"`, `tint="#141518"`, `contentDescription="@string/btn_back_keyboard"`, default `visibility="gone"`).
- **Controller (`app/src/main/java/com/banphim/ime/KeyboardPanelController.kt`):** Add trailing optional callbacks `onSwitchKeyboard: (() -> Unit)? = null` and `onSwitchKeyboardLongPress: (() -> Unit)? = null` (so `SettingsActivity` keeps its existing call and hides `btnSwitchKeyboard` automatically). When `onSwitchKeyboard != null`, show `btnSwitchKeyboard`, invoke `closeAllPopups()` + callback on click, and invoke `onSwitchKeyboardLongPress` on long click.
- **IME Service (`app/src/main/java/com/banphim/ime/DrawingKeyboardService.kt`):**
  - Tap: call `switchToPreviousInputMethod()` on API 28+; if `false` or API < 28, call `showKeyboardPicker()`.
  - Long press: call `showKeyboardPicker()` (`(getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager)?.showInputMethodPicker()`).
- **Tests (`app/src/test/java/com/banphim/ime/DrawingKeyboardServiceTest.kt`, `SettingsActivityTest.kt`):** Verify `btnSwitchKeyboard` is `VISIBLE` in `DrawingKeyboardService` and triggers switcher/picker safely on tap & long-click, and is `GONE` in `SettingsActivity`'s test keyboard.

## What's Left to the Builder
- Exact padding/tint polish of `btnSwitchKeyboard` and Robolectric verification details.
