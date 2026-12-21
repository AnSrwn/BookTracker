# BookTracker App – Architecture

> The mobile app for Android and iOS, built with Compose Multiplatform. It talks to the [backend](../../backend/docs/architecture.md) and to Keycloak only. Decisions and their reasons are in the [ADRs](adr/README.md).

## Overview

- **One UI for both platforms.** Screens and navigation are Compose Multiplatform code in `shared/`. Only the shells differ: a native `UITabBarController` on iOS (Liquid Glass on iOS 26+), a Material 3 navigation bar on Android ([ADR-001](adr/001-native-ios-tab-bar.md)).
- **Three tabs**, each with its own back stack: Bookshelf (your books), Add book (search, scan, add manually), Account. Before that, a welcome screen to sign in or create an account.
- **Local-first.** The UI reads only from the local database; the backend syncs into it ([ADR-004](adr/004-local-first.md)).
- **Minimum versions:** iOS 17 and Android 14 (API 34), the versions from 2023.

| Area | Choice |
|---|---|
| Language, UI | Kotlin 2.4, Compose Multiplatform 1.13, Material 3 Expressive |
| Look | Own design system on top of Material 3: theme tokens, fonts Literata and Figtree, one component per UI part ([ADR-008](adr/008-own-design-system.md)) |
| Navigation | Navigation 3 (JetBrains multiplatform build) |
| State | Jetpack ViewModel, own `ScreenViewModel` ([ADR-003](adr/003-screen-pattern.md)) |
| Dependency injection | Koin Annotations, compiled and checked at build time by the Koin Compiler Plugin ([ADR-007](adr/007-koin-annotations.md)) |
| Network | Ktor (OkHttp engine on Android, Darwin on iOS), DTOs written by hand |
| Local database | Room 3 with the bundled SQLite driver, the same SQLite on both platforms ([ADR-004](adr/004-local-first.md)) |
| Images | Coil 3 over Ktor |
| Login | own Authorization Code + PKCE code, Auth Tab and `ASWebAuthenticationSession` ([ADR-005](adr/005-own-oidc-code.md), [ADR-009](adr/009-sessions.md)) |
| Tests | unit tests only |
| Build | Gradle with convention plugins, XcodeGen for the iOS project |

New libraries are added only after the user agreed to each one.

## Modules

```mermaid
flowchart TD
    android["android<br/>(Android app)"] --> app
    ios["ios<br/>(Xcode, native tab bar)"] -. "framework Shared" .-> app
    app["shared/app<br/>DI, tab roots, iOS framework"] --> features
    app --> data
    subgraph ui["shared/ui"]
        subgraph features["feature"]
            welcome
            bookshelf
            addbook
            account
            developer
        end
        common["common<br/>ScreenViewModel, ScreenHost, ScreenDestination"]
        designsystem["designsystem<br/>theme, components, icons"]
        navigation["navigation<br/>keys, tabs"]
    end
    features --> common
    features --> designsystem
    features --> navigation
    common --> navigation
    common --> designsystem
    features --> core
    data["shared/data<br/>API, auth, database, repositories"] --> core["shared/core<br/>models, use cases, repository interfaces"]
```

Three layers, `core`, `data` and `ui`, plus the umbrella `app` ([ADR-002](adr/002-module-layout.md)):

- `ui` → `core`, `data` → `core`. `ui` never sees `data`; only `app` knows every module.
- `core` is pure Kotlin with coroutines and Koin annotations (its use cases are `@Factory`). Use cases and repository interfaces live here; `data` implements the interfaces. Each area has its repository interface in `core.<area>`, its models in `core.<area>.models` and its use cases in `core.<area>.usecases`. Gradle enforces this: `core` gets no Compose, Ktor or Room.
- Features never depend on each other. They navigate through the keys in `ui/navigation`.
- Konsist tests (`ArchitectureTest` in `shared/app`) check the imports: no feature imports another feature, nothing under `ui` imports `data`, `core` imports no other layer.
- ViewModels call use cases, never `data` directly.
- Screens and the app shell draw only design system components and use only its tokens. Konsist checks that nothing outside `designsystem` imports Material or writes `.dp`, `.sp`, colors, fonts or shapes ([ADR-008](adr/008-own-design-system.md)).
- `app` is the only module that knows everything. iOS links only its framework `Shared`.

Package names follow the module path: `shared/ui/feature/bookshelf` is `com.sauerwein.booktracker.ui.feature.bookshelf`.

## Screen pattern

```mermaid
flowchart LR
    screen["XScreen(state, onEvent)<br/>stateless, previewable"] -- Event --> dest["XDestination<br/>orchestrator"]
    dest -- "every event" --> vm["XViewModel"]
    vm -- State --> dest
    dest -- State --> screen
    vm -- Effect --> dest
    dest -- "navigate / message" --> nav["Navigator"]
```

- Each screen has its own package with `XContract.kt` (state, events, effects), `XScreen.kt`, `XViewModel.kt` and `XDestination.kt`. Screen and ViewModel depend on the contract, not on each other. The screen gets only `state` and `onEvent` and works in a preview.
- The `ScreenDestination` is the orchestrator: it registers the Navigation 3 key, gets the ViewModel with `koinViewModel()` (scoped to the back stack entry), passes every event to the ViewModel and turns its effects into navigation or messages. Koin collects all destinations.
- `ScreenHost` collects the state with the lifecycle and the effects only while the screen is STARTED.
- Every event goes to the ViewModel. Navigation and messages come back as an `Effect`, which the destination carries out.
- Every screen has a ViewModel, also a placeholder without state.
- Messages: effect → destination → `SnackbarController` (a queue) → `GlobalSnackbarHost` in the app shell, which shows it in the design system's `MessageBarHost`. The visible host removes a message after showing it, so it stays visible across screen and tab changes. On Android the host sits above the keyboard.
- A message may carry an action ("Try again", "Add by hand"). Its callback can run after the screen is gone. For a retry, the ViewModel puts a lambda into the effect, so the destination never names an event.

## Dependency injection

- Classes carry their lifetime (`@Singleton`, `@Factory`, `@KoinViewModel`) and get their dependencies through the constructor.
- Each Gradle module with definitions has one root module in its `.di` package, e.g. `…ui.feature.addbook.di.AddBookModule`, tagged `@Module @Configuration @ComponentScan`.
- `shared/app/.../app/di/AppKoin.kt` holds `@KoinApplication` and `initKoin`, which Android and iOS call once. The Compiler Plugin finds all root modules and checks the whole graph when `shared/app` compiles.
- Values known only at start are declared in `initKoin` (`koin.declare`) and received with `@Provided`: the build flavor, the app version, and the platform services (`SecureStore`, `SettingsStore`, and `LocalFiles` with the paths of the database and the cover cache). Each platform builds the services first, since they need its own objects (Android's context): `AndroidApp.start` and `IosApp.start`.

## Login

```mermaid
sequenceDiagram
    participant V as Any ViewModel
    participant C as SignInController (ui/common)
    participant H as SignInBrowserHost (app shell)
    participant R as KeycloakAuthRepository
    participant K as Keycloak
    V->>C: signIn(SIGN_IN or CREATE_ACCOUNT)
    C->>R: startSignIn(kind)
    R-->>C: authorize URL (PKCE S256, state, prompt=login or create)
    C->>H: request to show
    H->>K: Auth Tab / ASWebAuthenticationSession
    K-->>H: redirect booktracker(-dev)://auth/callback?code&state&iss
    H-->>C: redirect URI (or cancelled / failed)
    C->>R: finishSignIn(redirect)
    R->>R: check state and iss
    R->>K: POST token (code + verifier)
    K-->>R: access, offline refresh and ID token
    R->>R: store in Keychain / Keystore, session = SignedIn
```

- Data only builds the login URL and checks the redirect; showing the page is UI. `SignInController` is app-wide like `SnackbarController`, so any screen can start a login (later also a guest's login sheet), and the login survives an Android rotation. It runs in the caller's coroutine, so it ends when the calling screen goes away. One login runs at a time. iOS has several Compose roots, each with a host; the first one to claim the request opens the sheet.
- Android: Auth Tab through `rememberLauncherForActivityResult`, so the result arrives after the activity is recreated. Browsers without Auth Tab show a Custom Tab; its redirect goes to `AuthRedirectActivity`, which hands it to `MainActivity` as a new intent for the host. The host takes such intents only in the Custom Tab case.
- `AuthRepository` (in `core`) publishes the session: `Loading` until the stored session is read, then `SignedOut` or `SignedIn(account)`. Name and email come from the ID token.
- The app shell watches the session. Signed out, it shows the welcome flow (`WelcomeKey` stack with its own message host); signed in, the tabs. Each sign-in builds new tabs, so nothing of the last user stays. Android switches in `AndroidAppRoot`, iOS in `SceneDelegate` (`IosApp.observeSignedIn`), which swaps the window's root between the welcome view controller and a new `MainTabBarController`.
- API calls (`ApiHttpClient`) get the access token through the Ktor plugin `installBearerAuth`, which refreshes once after a 401 and retries once.
- `ApiHttpClient.get`/`post` return an `ApiResult`: the body, an HTTP error with the status and the ProblemDetail's field names, no connection (an `IOException`), or failed (a timeout or an unreadable answer). Each repository decides what a status means for its caller. The bookshelf refresh still uses `getOrNull`.
- A book added from the catalog or saved by hand is written on top of the local shelf at once (`BookDao.addOnTop`), through `BookLocalDataSource.write`, so an answer after a sign-out is dropped. Search results are never stored.
- Session lifetime, refresh and sign out: [ADR-009](adr/009-sessions.md).

## Books

```mermaid
sequenceDiagram
    participant T as Start, sign-in, foreground, pull
    participant R as RoomBookRepository
    participant A as BooksApi
    participant L as BookLocalDataSource
    participant D as Database
    participant V as BookshelfViewModel
    T->>R: refresh()
    R->>L: current generation
    R->>A: GET /books
    A-->>R: all books, newest first
    R->>L: replace all books (generation)
    L->>D: one transaction
    D-->>L: flow of the shelf
    L-->>R: flow of the shelf
    R-->>V: flow of the shelf
```

- `RoomBookRepository` serves the shelf and single books as database flows. The network only writes into the database.
- A refresh replaces the whole list. Callers at the same time share one request, and it runs in `ApplicationScope`, so it goes on when the screen is gone. If it fails, the stored books stay.
- `BookRefreshTrigger` (`shared/app`) refreshes when someone is signed in at start, after a sign-in, and when the app returns to the foreground (`AndroidApp.onStart`, `SceneDelegate.sceneWillEnterForeground`). These refreshes fail silently; only a pull shows a message.
- If the database cannot be read, the shelf counts as not loaded and the refresh as failed, so the screen offers to try again. `BookLocalDataSource` keeps reading every few seconds.
- The detail screen shows the stored book, then asks for `GET /books/{id}` and updates it. This request never adds a book to the shelf.
- Search and sort run on the device (`ArrangeBooksUseCase`). Both ignore case and treat accented Latin letters like their base letter. The search also finds umlauts written out, so "Baer" finds "Bär" and the other way round. The sort order is stored with the shelf.
- `BookLocalDataSource` is the only access to the book tables. Clearing starts a new generation, and it drops writes that were started for an older one. So a late answer never brings back the books of the last user.
- A database that cannot be cleared, for example a damaged one, is deleted and created again (`AppDatabaseFile`). Otherwise nobody could sign in anymore.
- `LocalUserData.clear()` empties the database and the cover cache. `KeycloakAuthRepository` calls it when a session ends and before a new one starts ([ADR-009](adr/009-sessions.md)).
- Covers come straight from the book sites. Coil loads them through a Ktor client without the access token (`CoverImageLoader`). If a site has no cover, the app asks again after a day (`CoverCacheStrategy`).

## Navigation

- One back stack per tab (`NavBackStack`, saved through `appNavSavedStateConfiguration`; iOS needs the explicit serializers).
- `rememberStackState(rootKey)` (`shared/app/.../NavStack.kt`) holds a back stack and its decorated entries (`rememberDecoratedNavEntries`), for a tab or for the welcome flow. It must stay in composition as long as the stack lives: Navigation 3 clears the entries' ViewModels and saved state when they leave composition. `StackContent` shows the top of the stack with `NavDisplay`. On Android it fades back in 200 ms instead of the 700 ms default, because the closing screen blocks taps until the fade ends.
- Android: `AndroidAppRoot` keeps the state of all three tabs and the selected tab; only the selected tab is shown. Back on the root of another tab returns to the bookshelf.
- iOS: `MainTabBarController` (Swift) holds three `ComposeUIViewController`s from `IosApp`. Each is its own Compose root with its own tab state. The swipe from the left edge goes back.
- A screen opens another tab with `Navigator.openTab(tab)`. It works like a tap on the tab. `TabRequests` carries the request to the shell: Android sets the selected tab, on iOS `MainTabBarController` gets it through `IosApp.observeTabRequests`.
- `Navigator.openTab(tab, root)` also replaces that tab's back stack with `[root]`, e.g. "Search all books" opens Add book with the typed text. `TabRequests` keeps the root until the tab's stack takes it, because on iOS a tab that was never shown has no Compose root yet. The root key must differ from every key on the stack, or Navigation 3 keeps the old screen: `AddBookKey.fresh(query)` adds a random `session`.
- iOS needs `CADisableMinimumFrameDurationOnPhone` in the Info.plist (set in `ios/project.yml`); without it Compose aborts the app after launch.
- Known limit: Compose dialogs and sheets sit under the native iOS tab bar.

## Environments and variants

Four variants on both platforms, the dev app installs next to the prod app ([ADR-006](adr/006-build-variants.md)). The dev app has a Developer screen (on the welcome screen and in Account) to switch between the dev and prod server; the choice is stored, and switching signs out first. `AppFlavor` (which app) and `AppEnvironment` (which backend) in `shared/data` hold the URLs, the client id and the redirect schemes. Android passes `BuildConfig.FLAVOR`, iOS the `BookTrackerFlavor` value from its build configuration.

## Strings

English and German from the start, as Compose resources (`composeResources/values` and `values-de`) in the module that uses them. The iOS tab titles are in `ios/BookTracker/Localizable.xcstrings`, the Android app name in `android/src/*/res`.

## Tests and checks

- Unit tests only, in `commonTest`; they run on the JVM as Android host tests. No UI or screenshot tests.
- Agents check UI changes with emulator and simulator screenshots, and only when asked (skill `run-app`).
- Hooks for Claude and Codex format Kotlin after each edit and build and test the changed modules at the end of a turn. See [`AGENTS.md`](../AGENTS.md).
