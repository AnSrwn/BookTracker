# ADR-003: One screen pattern: State, Events, Effects

- **Context:** Every screen should look the same, so that agents copy one pattern instead of inventing one per screen.
- **Decision:** Unidirectional data flow, built on Jetpack ViewModel, Navigation 3 and Koin, without an extra framework:
  - `ScreenViewModel<State, Event, Effect>`: one immutable `State`, events in through `onEvent`, one-off `Effect`s out through a channel.
  - `ScreenHost`: collects the state with the lifecycle and the effects only while the screen is STARTED, then calls the stateless screen with `state` and `onEvent`.
  - `ScreenDestination`: one per screen, the orchestrator around a Navigation 3 entry. It gets the ViewModel with `koinViewModel()`, passes every event to the ViewModel and turns effects into navigation or messages.
  - Rule: every event goes to the ViewModel; navigation, also without logic, comes back as an effect. Earlier the destination handled plain navigation itself; a new navigation event then went silently to the ViewModel. Now the ViewModel's exhaustive `when` covers every event.
  - Every screen has a ViewModel, also a placeholder without state (`ScreenViewModel<Unit, …>`).
  - Messages: the ViewModel sends an effect, the destination resolves the text and calls `SnackbarController.show`. The controller keeps the messages in a queue; `GlobalSnackbarHost` in the app shell (Android root `Scaffold`, each iOS tab root) shows the first one with the design system's `MessageBarHost` (a wrapper around Material's `SnackbarHost`, [ADR-008](008-own-design-system.md)), so screen readers announce it and can dismiss it. The visible host removes a message only after it was shown, so a message stays visible across screen and tab changes; on iOS the new tab shows it again from the start. On Android the host sits above the keyboard.
  - ⚠ Known limit: an effect that arrives while its screen is not STARTED waits until the screen returns, and its message comes late. Accepted.
  - One package per screen with four files: `XContract.kt` (`XState`, `XEvent`, `XEffect`), `XScreen.kt` (only the stateless composable `XScreen(state, onEvent)`), `XViewModel.kt` (only the ViewModel), `XDestination.kt` (the orchestrator: `koinViewModel()`, `ScreenHost`, event routing, effects). Screen and ViewModel depend on the contract, not on each other, so the screen works in a preview.
  - Destinations are `@Singleton` classes; Koin collects them for `shared/app`.
  - Reference: `ui/feature/addbook/search/`. `AddBookViewModel` sends `ShowAdded` after a book was added; `AddBookDestination` shows it in a snackbar. `ShowAddFailed` carries a retry lambda for the snackbar's "Try again". `AddByHandClicked` comes back as `OpenManualBook` and the destination navigates.

| | Now in Android style | This pattern ✅ | Orbit MVI | Circuit |
|---|---|---|---|---|
| One-off events | as state, confirmed by an event | effects (channel) | side effects | events in the presenter |
| Extra library | – | – | Orbit | Circuit, own navigation |
| Base class | – | small `ScreenViewModel` | `ContainerHost` | – |

- **Consequences:**
  - ➕ Unit tests are simple: send an event, check the state or the effect.
  - ➕ The stateless content works in previews.
  - ➖ An effect is delivered only while the screen is STARTED; until then it waits in the channel. A ViewModel that is cleared before that drops it.
  - ⚠ `ScreenViewModel` stays small. Loading, errors or retries go into use cases or helpers, not into the base class.
