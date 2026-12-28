# BookTracker app – rules for coding agents

The repo-wide rules are in the [root `AGENTS.md`](../AGENTS.md). Architecture: [`docs/architecture.md`](docs/architecture.md). Decisions: [`docs/adr/`](docs/adr/README.md).

## Commands

Run Gradle in `app/`.

| What | Command |
|---|---|
| Unit tests, all modules (incl. the Konsist rules) | `./gradlew testAndroidHostTest` |
| Unit tests, one module | `./gradlew :shared:ui:feature:addbook:testAndroidHostTest` |
| iOS compile check | `./gradlew compileKotlinIosSimulatorArm64` |
| Android build | `./gradlew :android:assembleDevDebug` |
| Format / lint | `../tools/ktlint/ktlint.sh -F .` / `../tools/ktlint/ktlint.sh .` (from the repo root: `tools/ktlint/ktlint.sh app`) |
| Xcode project | `cd ios && xcodegen` (the `.xcodeproj` is generated, never edit or commit it) |
| Run and screenshot | skill `run-app`, **only when the user asks** |

The Gradle daemon runs on JDK 25 (`gradle/gradle-daemon-jvm.properties`); Gradle downloads it if it is missing. Do not change that file without asking.

The turn-end hook already runs the tests and compile checks of the modules you changed. Do not run the whole build again by hand unless you need the output.

## Modules

| Module | Put here | Never here |
|---|---|---|
| `shared/core` | Models, use cases (`@Factory`), repository interfaces. Pure Kotlin with coroutines and Koin annotations | Compose, Ktor, Room, platform code |
| `shared/data` | Backend API (Ktor), auth (`data.auth`: login URL, redirect check, tokens), platform services (`data.platform`: secure store, settings, file paths), the Room database (`data.database`), tables, DAO and API of one area together (`data.book`), repository implementations, `AppFlavor`/`AppEnvironment` | UI, showing pages (browser, activities, windows; Konsist checks it) |
| `shared/ui/navigation` | One `@Serializable` key per screen in `AppNavKey.kt`, tabs | UI, logic |
| `shared/ui/common` | `ScreenViewModel`, `ScreenHost`, `ScreenDestination`, `SnackbarController`, `GlobalSnackbarHost`, `languageName`, `languageCodes`, login (`ui.common.signin`: `SignInController`, `SignInBrowserHost`). May use `designsystem` | Look, feature code |
| `shared/ui/designsystem` | Theme tokens, fonts, components, icons ([ADR-008](docs/adr/008-own-design-system.md)) | Feature logic |
| `shared/ui/feature/<feature>` | Screens, ViewModels, destinations, strings of one feature: a tab (`bookshelf`, `addbook`, `account`) or a flow (`welcome`, `developer`) | Code of another feature, `data` |
| `shared/app` | App start (`AppStart.kt`, Koin in `app/di/AppKoin.kt`), welcome and tab roots, entry points `AndroidApp` and `IosApp`, `BookRefreshTrigger` | Feature code |
| `android/` | Activities (main, auth redirect), Application, manifest, app resources | Screens |
| `ios/` | `project.yml`, Swift shell: native tab bar, welcome/tabs switch in `SceneDelegate` | Screens |

- Layers: `ui` → `core`, `data` → `core`. Nothing under `shared/ui/` depends on `data`; only `shared/app` knows every module.
- Features never depend on each other. To open a screen of another tab's feature, navigate to its key. To switch to another tab, call `navigator.openTab(AppTab.X)`; to start that tab anew with a given screen, `navigator.openTab(AppTab.X, root)`.
- Konsist tests in `shared/app/src/androidHostTest/.../ArchitectureTest.kt` enforce these import rules. Add a rule there when you add one here.
- ViewModels call use cases from `core`, never `data` directly.
- Models lie in `core.<area>.models` (e.g. `core.book.models.Book`), like in the backend. Directly in `core.<area>` is only the repository interface, plus helper functions. Konsist checks it.
- One class per use case, like the backend: `@Factory class XUseCase` with an `operator fun invoke`, in its own file `XUseCase.kt` in `core.<area>.usecases` (e.g. `core.auth.usecases.SignOutUseCase`). Konsist checks it.
- A new feature module: add it to `settings.gradle.kts`, as a dependency of `shared/app`, and give it `di/<Feature>Module.kt`. Koin finds its module, destinations and ViewModels on its own. Without the `shared/app` dependency iOS never sees it.
- Package = module path: `shared/ui/feature/bookshelf` is `com.sauerwein.booktracker.ui.feature.bookshelf`.

## Screens

Follow [ADR-003](docs/adr/003-screen-pattern.md). `shared/ui/feature/addbook/.../search/` is the reference.

Each screen has its own package `ui.feature.<feature>.<screen>` with one file per part:

| File | Contains | Knows |
|---|---|---|
| `XContract.kt` | `XState` (data class), `XEvent` and `XEffect` (sealed interfaces), nothing else | nothing; screen and ViewModel both depend on it, not on each other |
| `XScreen.kt` | only the `XScreen(state, onEvent)` composable | its contract, never a ViewModel or Koin, so it works in a preview |
| `XViewModel.kt` | only `@KoinViewModel class XViewModel : ScreenViewModel<XState, XEvent, XEffect>` | its contract and use cases from `core` |
| `XDestination.kt` | `@Singleton internal class XDestination : ScreenDestination<XKey>` (direct parent, a class, not an `object`) | the orchestrator: gets the ViewModel with `koinViewModel()`, runs `ScreenHost`, passes every event on, turns effects into navigation or messages |

Rules:

- `XScreen` takes only `state` and `onEvent` (and `modifier`). Callbacks, snackbar hosts or ViewModels are not parameters.
- Every event goes to the ViewModel; the destination never handles an event itself and never names its `XEvent` type (Konsist checks it). The ViewModel answers with effects, also for plain navigation (`XEvent.YClicked -> sendEffect(XEffect.OpenY)`), and the destination turns effects into `navigator` calls or messages. The ViewModel's `when` over the events is exhaustive, so a new event cannot get lost.
- Messages for the user are effects too. The destination resolves the text and calls `SnackbarController.show(text)`, optionally with an action label and callback; `GlobalSnackbarHost` in the app shell shows it, also after a screen or tab change. Only destinations call the controller, never a ViewModel or a screen (Konsist checks it).
- Every screen has all four files, also a placeholder without state: then the ViewModel is `ScreenViewModel<Unit, XEvent, XEffect>(Unit)` and the screen is `XScreen(onEvent)`.
- Every ViewModel has a unit test: event in, state or effect out.
- Koin collects every `@Singleton` destination; there are no lists to maintain.
- Keep `ScreenViewModel` small. No loading, error or retry handling in it; that belongs in use cases or helpers.
- Local-first ([ADR-004](docs/adr/004-local-first.md)): ViewModels read data from database flows (`collectIntoState`), never straight from the API.
- The user's data on the device must go when the session ends. A new store joins `StoredUserData.clear()` (`data.local`), and it drops writes that were started before the clear, like `BookLocalDataSource` does. The cover cache is the exception: a download that ends during a sign-out can stay until the next start or sign-in clears it.
- After a change to a Room `@Entity`, raise the `version` in `AppDatabase`. There are no migrations: the database starts empty and reloads.

## Design system

Follow [ADR-008](docs/adr/008-own-design-system.md). Everything a screen draws comes from `shared/ui/designsystem`:

- Components from `ui.designsystem.component`: text roles (`TitleText`, `BodyText`, `CaptionText` …), `PrimaryButton`, `SecondaryButton`, `TertiaryButton`, `InlineButton`, `IconActionButton`, `InputField`, `SearchField`, `ScreenScaffold`, `ScreenTopBar`, `ContentCard`, `ListGroup`/`ListRow`/`DetailRow`, `BookRow`, `BookResultRow`, `BookCover`, `PromptCard`, `PickerField`, `PickerSheet`, `PullToRefresh`, `SegmentedChoice`, `StatusBadge`, `MessageState`, `LoadingState`, `ProgressIndicator`, `ConfirmDialog`, `SpotIllustration`, icons from `IconSet`.
- Tokens from `ui.designsystem.theme`: `Spacing` and `Sizes` for paddings and sizes. Colors, text styles and shapes (`BookTrackerTheme.colors` / `.typography` / `.shapes`) are internal to the design system.
- Outside `designsystem`: no Material imports, no `.dp`, `.sp` or `.em`, no `TextStyle`, `FontFamily`, `FontWeight`, `Color` or shapes. Konsist checks it.
- A part or size that is missing goes into the design system first: a new component file, a new token or a new `IconSet` entry. Wrap the Material 3 part if there is one.
- Component names say the role, without an app prefix, and never repeat a Material name. One main component per file, plus the parts that only work with it (for example `ListRow` and `ListDivider` with `ListGroup`, `LoadingState` with `MessageState`).
- Every button has `loading` (text buttons also `loadingLabel`): indicator in place of the icon, taps ignored. A text button that can load passes its `loadingLabel` all the time, not only while loading; then it keeps its width when loading starts. A button without `loadingLabel` reserves no room for the indicator.
- Top bar actions are `TopBarAction`s in `ScreenTopBar(actions = …)`; a menu with one selected option is a `TopBarMenu` in `ScreenTopBar(menu = …)`. On iOS 26+ back and actions are native glass buttons; a new `IconSet` entry needs its SF Symbol name.
- A tap outside an input field closes the keyboard. Put every `InputField` and `SearchField` in a `ScreenScaffold`, which does it already, or under a root with `Modifier.hideKeyboardOnTapOutside()`. Konsist checks it.
- A dialog that deletes something uses `ConfirmDialog(destructive = true)`: Cancel becomes the filled button.

## Previews

Every design system component and every screen has at least one preview, ideally one per state (default, disabled, loading, error, empty, …). Konsist checks that each one has a preview.

- Previews are `private` functions at the end of the same file, annotated `@ThemePreviews` (light and dark) from `ui.designsystem.preview`.
- Wrap a component in `PreviewSurface { … }` and a screen in `ScreenPreview { … }`. One function per state, named `<Part><State>Preview`, e.g. `AddBookScreenWithQueryPreview`.
- The preview calls the component or `XScreen` itself, not through a helper; otherwise Konsist does not see it.
- Screens are previewed with a hand-built `XState` per state; they take only `state` and `onEvent`, so they need no ViewModel or Koin.
- Sample texts in previews may be English only; they are never shown in the app.

## Dependency injection

Koin Annotations with the Koin Compiler Plugin ([ADR-007](docs/adr/007-koin-annotations.md)):

- Put the lifetime on the class: `@Singleton`, `@Factory`, `@KoinViewModel` (from `org.koin.core.annotation`). Inject through the constructor. No `KoinComponent`, no DSL `module { }` blocks.
- Each Gradle module with definitions has exactly one root module, in its own file in the `di` package: `@Module @Configuration @ComponentScan("<module package>") class XModule`. Create it with the module's first definition. All three annotations are required; without them the module is skipped at runtime.
- Types that need a builder (Ktor client, Room database) get a `@Singleton fun` inside the root module.
- Values known only at start come from `koin.declare(…)` in `initKoin` and are received with `@Provided` on the parameter. `AppFlavor`, `AppVersion`, `SecureStore`, `SettingsStore` and `LocalFiles` are such values: never add a definition for them; a consumer marks its parameter `@Provided` (`@Provided` on the class is not seen across Gradle modules).
- Platform objects that need Android's context or iOS APIs are built by the platform before Koin starts (`AndroidApp.start`, `IosApp.start`) and passed to `initKoin` as `PlatformServices`. A new one goes there too.
- KSP runs only for Room, in modules with the convention plugin `booktracker.room`. Never Koin KSP (`koin-ksp-compiler`, `org.koin.ksp.generated`).
- The build checks the graph: `[KOIN-D001]` / `[KOIN-D003]` means a definition or dependency is missing. Fix the definition, do not work around the check.
- Konsist (`ArchitectureTest`) checks that modules live in `di` packages and carry all three annotations.

## Strings and resources

- Every user-visible text exists in English (`composeResources/values/strings.xml`) and German (`values-de/strings.xml`) in the module that uses it.
- Icons are vector drawables in `shared/ui/designsystem/src/commonMain/composeResources/drawable`, offered to screens through `IconSet`. Each `IconSet` entry also names an SF Symbol; iOS shows that instead of the drawable.
- Fonts (Literata, Figtree) are in `shared/ui/designsystem/src/commonMain/composeResources/font`, their licenses in `files/licenses`.
- iOS tab titles: `ios/BookTracker/Localizable.xcstrings`. iOS tab tint: `AccentColor` in `ios/BookTracker/Assets.xcassets`, a copy of the design system's `primary`; change both together. Android app name: `android/src/{main,dev}/res/values/app.xml`.

## Platforms

- Minimum iOS 17 and Android 14 (API 34). Liquid Glass shows only on iOS 26+.
- iOS: the native `UITabBarController` in `ios/BookTracker/MainTabBarController.swift` holds one Compose root per tab. Compose dialogs and sheets sit under that tab bar.
- Variants: `devDebug`, `devRelease`, `prodDebug`, `prodRelease`; iOS schemes `BookTracker-Dev` and `BookTracker-Prod` ([ADR-006](docs/adr/006-build-variants.md)).
- Set libraries: Koin (Annotations + Compiler Plugin), Ktor (OkHttp engine on Android, Darwin on iOS, content negotiation, kotlinx-json, MockEngine for tests), androidx.browser (Auth Tab, only in `shared/ui/common`), Room 3 (`androidx.room3`, with KSP and the bundled SQLite driver), Coil 3 (3.6.x; 3.7 needs Kotlin 2.5), Navigation 3, Lifecycle, kotlinx.serialization, kotlinx-coroutines-test, Konsist, Compose UI tooling (previews). Ask before adding any other.
- Login: Keycloak through our own OIDC code ([ADR-005](docs/adr/005-own-oidc-code.md), [ADR-009](docs/adr/009-sessions.md)). A ViewModel starts it with `SignInController.signIn(kind)` from any screen; never open the browser yourself. `SignInBrowserHost()` sits once in each app shell root: the Android root and each iOS root (welcome and every tab). Android needs the redirect scheme in two places: `AppFlavor.redirectScheme` and the flavor's `manifestPlaceholders["authRedirectScheme"]`. The secure prefs file and the database are excluded from backups in `android/src/main/res/xml/data_extraction_rules.xml`; on iOS `iosLocalFiles()` excludes the database folder.
