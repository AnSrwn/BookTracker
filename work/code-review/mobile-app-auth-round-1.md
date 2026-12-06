# Review round 1: mobile app auth

Scope: working tree of `feature/mobile_app_auth` compared with `main` (commit 8505e89 plus the uncommitted browser move).
Requirements: the approved plan for the browser move, ADR-005, ADR-009, `AGENTS.md`, `app/AGENTS.md`.

Checks I ran (all passed):

- `./gradlew testAndroidHostTest compileKotlinIosSimulatorArm64` (unit tests, Konsist, iOS compile)
- `./gradlew :android:assembleDevDebug`

Not checked: anything on a device or simulator (Auth Tab, Custom Tab fallback, rotation, iOS sheet).

Overall: PKCE, `state`, `iss`, `aud` and expiry checks, the single-use pending login, token storage, refresh sharing and sign-out look correct. The browser move matches the plan: no UI imports left in `:data`, there is a Konsist rule for it, and only one host claims a request. The findings below are all low severity. None blocks the feature today.

---

## 1. The Android "start intent" hand-over never fires

- **Location:** `app/shared/ui/common/src/androidMain/kotlin/com/sauerwein/booktracker/ui/common/signin/SignInBrowserHost.android.kt:41-42` and `:73-91`
- **Problem:** The listener only passes on a redirect if `uri.scheme == currentRequest?.redirectScheme`. On the first composition `currentRequest` is always `null`: `controller.request` is a plain `Flow`, so `collectAsState(null)` starts with `null`, and `rememberUpdatedState` only changes on a later recomposition. So `listener.accept(activity.intent)` always drops the URI, and `startIntentRead` is then set to `true` for good.
  The case the comment describes also has no login left to finish. If Android destroys `MainActivity` without a configuration change, its `ViewModelStore` is cleared, `WelcomeViewModel.viewModelScope` is cancelled, and `SignInController.signIn` sets `open` to `null`. Any redirect after that is ignored on purpose.
- **Failure scenario:** Custom Tab fallback with "Don't keep activities" on, or the activity destroyed in the background. The user signs in in the Custom Tab, `AuthRedirectActivity` starts `MainActivity`, and the redirect is dropped with no message. The comment at line 83 says this case is handled; it is not.
- **Suggested fix:** Remove the start-intent branch, `startIntentRead` and the comment. Add one sentence to ADR-005's "started login lives in memory only" consequence: the redirect is also dropped when Android destroys the activity, not only the process. Keep only the `addOnNewIntentListener` path, which works while the activity lives.
- **Severity:** low
- **Confidence:** high

## 2. Any redirect intent uses up the open login

- **Location:** `app/shared/ui/common/src/androidMain/.../signin/SignInBrowserHost.android.kt:77-81`, `app/shared/data/src/commonMain/kotlin/com/sauerwein/booktracker/data/auth/KeycloakAuthRepository.kt:81-88`
- **Problem:** While a login is open, the new-intent listener passes on every intent whose scheme matches, also in Auth Tab mode, where the real redirect comes through the launcher. `finishSignIn` takes and clears `pendingSignIn` before `CallbackParser` checks `state`. A wrong redirect therefore ends the login, even though its `state` does not match.
- **Failure scenario:** Another app on the phone starts the exported `AuthRedirectActivity` with `booktracker://auth/callback?state=x` while the Auth Tab is open. The controller completes with that URI, `finishSignIn` returns `FAILED`, and the welcome screen shows "sign in failed". The user then finishes the real login in the Auth Tab, but `open` is `null`, so that redirect is ignored. No tokens leak; the `state` check works. It is only a way to break a login.
- **Suggested fix:** Clear `pendingSignIn` only when the redirect's `state` matches it. For example, compare `state` before taking it, or put it back on `Callback.Invalid` caused by a state mismatch. Optionally, have the host use the new-intent path only when it fell back to a Custom Tab (`CustomTabsClient.isAuthTabSupported`). Add a repository test: a redirect with another `state` followed by the real redirect still signs in.
- **Severity:** low
- **Confidence:** high

## 3. A cancelled caller leaves the Android login page open, which contradicts the docs

- **Location:** `app/shared/ui/common/src/commonMain/kotlin/com/sauerwein/booktracker/ui/common/signin/SignInController.kt:17-19` and `:48-53`; `app/docs/architecture.md` ("the login survives a screen change")
- **Problem:** `signIn` runs in the caller's coroutine. If the caller's scope is cancelled (its ViewModel is cleared), the `finally` block sets `open` to `null`. iOS then closes the sheet, because the host's `LaunchedEffect` is cancelled. On Android the Auth Tab or Custom Tab stays open, and its result is ignored later. The KDoc and `architecture.md` say a login "survives a screen change". That is only true while the calling ViewModel lives.
- **Failure scenario:** Today no path in the app triggers this, because the welcome screen blocks navigation while busy. With the planned guest login sheet: the user opens the login, the sheet's ViewModel is cleared (sheet dismissed, or the screen behind it is popped), and the user finishes the login in the still-open Auth Tab. The app stays signed out and shows nothing.
- **Suggested fix:** Fix the wording now ("survives an Android rotation; it ends when the calling screen goes away"). Before guest mode, decide whether a login should outlive its caller. If so, run it in an app-wide scope inside the controller and let callers watch the result. Either way, add a `SignInControllerTest` case: cancelling the caller clears `request` and ignores a later `onBrowserResult` (see finding 6).
- **Severity:** low
- **Confidence:** high

## 4. Signing in while signed in leaves the old offline token at Keycloak

- **Location:** `app/shared/data/src/commonMain/kotlin/com/sauerwein/booktracker/data/auth/KeycloakAuthRepository.kt:111-115`
- **Problem:** `finishSignIn` writes the new session over `stored` and does not revoke the old refresh token. ADR-009 accepts this only for the "stored session could not be read" case. The plan's goal is that "login can be started from any screen", and `SignInController` is public. So a signed-in screen can start a login and quietly replace the session.
- **Failure scenario:** A later account screen offers "sign in with another account" and calls `signIn`. The new session replaces the old one. The old offline session stays valid at Keycloak for up to 30 days, and no device holds its token any more.
- **Suggested fix:** In `finishSignIn`, if `stored` is not `null` and is a different session, revoke its refresh token in `scope.launch` after the write, as `signOut` does. Or reject `startSignIn` while signed in. Add a test for it.
- **Severity:** low
- **Confidence:** high (on the code path; the trigger is a future one)

## 5. iOS: a failed `start()` can resume the continuation twice

- **Location:** `app/shared/ui/common/src/iosMain/kotlin/com/sauerwein/booktracker/ui/common/signin/SignInBrowserHost.ios.kt:56` and `:64`
- **Problem:** The completion handler checks `continuation.isActive` before it resumes. The `start()` failure path does not. If `ASWebAuthenticationSession` calls its completion handler with an error and `start()` also returns `false` (for example a missing or invalid presentation context), the second `resume` throws "Already resumed". That exception is not a `CancellationException`, so it escapes the `LaunchedEffect` and crashes the app.
- **Failure scenario:** On a start failure where UIKit reports the error through the handler, the app crashes instead of showing "sign in failed". I could not confirm on a device whether UIKit calls the handler in that case.
- **Suggested fix:** `if (!session.start() && continuation.isActive) continuation.resume(BrowserResult.Failed)`.
- **Severity:** low
- **Confidence:** low (the missing guard is certain; whether UIKit triggers it is not)

## 6. No test for a cancelled caller in `SignInControllerTest`

- **Location:** `app/shared/ui/common/src/commonTest/kotlin/com/sauerwein/booktracker/ui/common/signin/SignInControllerTest.kt`
- **Problem:** The `finally { open.value = null }` in `signIn` is what closes the iOS sheet when the caller goes away. It also makes late redirects harmless. No test covers it. A refactor that moves the reset could leave a stale `request`. Then the next host to compose would open the browser for a login nobody waits for, and `running` would stay locked.
- **Failure scenario:** Someone changes `signIn` so `open` is reset only after a result. Cancel the caller, then compose a new host: it claims the old request and opens the browser. All tests still pass.
- **Suggested fix:** Add a test: start `signIn` in a job, cancel the job, then assert that `request.first()` is `null`, that `claim(auth.request)` is `false`, and that a new `signIn` is not answered with `CANCELLED` at once.
- **Severity:** low
- **Confidence:** high

## 7. `app/AGENTS.md` names a deleted use case as its example

- **Location:** `app/AGENTS.md:41`
- **Problem:** The use-case rule gives `core.auth.usecases.SignInUseCase` as its example. This change deletes that class. The root `AGENTS.md` says docs describe the current state.
- **Failure scenario:** An agent follows the example and looks for, or recreates, `SignInUseCase` next to `StartSignInUseCase` and `FinishSignInUseCase`.
- **Suggested fix:** Use an existing class, for example `core.auth.usecases.SignOutUseCase`.
- **Severity:** low
- **Confidence:** high

## 8. The version catalog keeps an unused `androidx-activity` entry

- **Location:** `app/gradle/libs.versions.toml:52`
- **Problem:** The branch added `androidx-activity` (`androidx.activity:activity`) for the old `AndroidAuthBrowser` in `:data`. After the move, no build file uses it; `:ui:common` uses `androidx-activity-compose`. The plan said the move takes dependencies away and adds none.
- **Failure scenario:** Not a runtime bug. The approved-library list and the catalog drift apart, and a later change may use the plain artifact without anyone asking first.
- **Suggested fix:** Delete the `androidx-activity` library line. Keep the version, because `androidx-activity-compose` uses it.
- **Severity:** low
- **Confidence:** high
