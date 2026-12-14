# ADR-008: Own design system on top of Material 3

- **Context:** The mockups (palette "Butter and burnt orange", Literata and Figtree, Material 3 Expressive) define one look for both platforms. If screens use Material 3 directly, every screen sets its own colors, sizes and paddings, and a change such as another loading indicator touches many files.
- **Decision:** `shared/ui/designsystem` holds the theme tokens and one component per UI part. Screens and the app shell draw only these components and use only these tokens.

| | Material 3 in screens | Own design system ✅ |
|---|---|---|
| Change a part (button color, loading indicator) | every screen | one file |
| Colors, fonts, sizes | `MaterialTheme` plus local values | `BookTrackerTheme` and token objects |
| Code | less | a wrapper per part |
| Check | none | Konsist |

- **Rules:**
  - Theme in `ui.designsystem.theme`: `BookTrackerTheme` (light, dark or system) with `BookTrackerTheme.colors`, `.typography` and `.shapes`. Constants in `FontSizes`, `LineHeights`, `LetterSpacings`, `Spacing`, `Sizes` and `CornerRadii`. Text styles take their sizes from `FontSizes`. The sizes follow one scale with even steps (12, 14, 16, 24, 32, 40) instead of copying each size from the mockups.
  - Components in `ui.designsystem.component`, one main component per file with the parts that only work with it. Names say the role (`PrimaryButton`, `InputField`, `MessageBar`), never an app prefix, and never clash with Material names.
  - A component wraps the Material 3 part where Material has one, otherwise it draws the part. The wrapper maps our tokens to Material, so `MaterialExpressiveTheme` gets our colors, fonts and shapes as well.
  - Screens pick a role, not a style: `TitleText` instead of a `TextStyle`, `IconSet.Search` instead of a drawable, `ButtonSize.SMALL` instead of a height.
  - A part that is missing goes into the design system first, then into the screen.
  - Only the design system reads the tokens: `object BookTrackerTheme` (colors, typography, shapes) and the generated `Res` are internal. Screens get `Spacing` and `Sizes`, and the theme function for the app shell.
  - Experimental APIs stay inside their wrapper. Today: `ProgressIndicator` (`LoadingIndicator`), `ScreenTopBar` (`TopAppBar`) and, on iOS, `BarButton` (`placedAsOverlay` of `UIKitView`).
  - Previews: every component and screen has a preview per state, in light and dark (`@ThemePreviews`). `ui-tooling` renders them in Android Studio and sits only on the library's own runtime classpath, not in the app.
  - Top bar: `ScreenTopBar` takes its actions as `TopBarAction`s, not as composables. `BarButton` draws back and actions: on iOS 26+ a native Liquid Glass `UIButton` in a `UIKitView`, elsewhere an `IconActionButton`. Each `IconToken` names the SF Symbol iOS uses there. The native button lies above the Compose canvas, so no screen can cover it. It fades out and in with the screen change instead, which the app shell provides as `LocalScreenTransition`.
  - Icons: each platform keeps its own style. `IconImage` draws the Material drawable on Android and the icon's SF Symbol on iOS (rendered to a bitmap, tinted by Compose). Previews show the Android drawables.
  - Keyboard: a tap outside an input field closes the keyboard. `Modifier.hideKeyboardOnTapOutside()` does it, and `ScreenScaffold` puts it on every screen.
  - Messages: `MessageBarHost` and `MessageBarHostState` wrap Material's snackbar host, so `ui/common` needs no Material either.
- **Consequences:**
  - ➕ A change to the look happens in one place, and both platforms get it.
  - ➕ Konsist checks that every component and screen has a preview, that every screen with an input field closes the keyboard on a tap outside, and that outside the design system there are no Material imports, no `.dp`, `.sp` or `.em`, and no own text styles, fonts, colors or shapes. Each rule was verified with a deliberate violation.
  - ➕ Unit tests check the WCAG AA contrast of the color pairs in light and dark, and the token values of the mockups.
  - ➖ More code: each Material part needs a wrapper, and a new Material parameter only reaches screens through it.
  - ↪ The user's theme choice (light, dark, system) is stored with the Account step; `BookTrackerTheme(mode)` already takes it.
  - ⚠ The native iOS tab bar is outside Compose. Its tint is the `AccentColor` in `ios/BookTracker/Assets.xcassets`, a copy of `primary` (light `AA531B`, dark `F2A66A`). Change both together.
  - ⚠ Compose Multiplatform 1.13 needs Android compileSdk 37.1 (`android-compileSdkMinor` in the version catalog).
