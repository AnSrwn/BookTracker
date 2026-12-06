# Review record: mobile app auth

## Scope

- Branch `feature/mobile_app_auth`, base `main`.
- Commit 8505e89 "Add sign-in, sign-up and sign-out with Keycloak", plus the uncommitted changes:
  login browser moved from `:data` to `ui/common` (`SignInController`, `SignInBrowserHost`), `SegmentedChoice`
  on the developer screen, welcome button styles, account card email, iOS run script signing.
- Requirements reference: the approved plan
  `~/.claude/plans/we-should-move-the-serialized-stearns-of-3e0e66a9-1c59-4860-9e5a-8578c51919e5.md`
  (browser move only). No clarification record exists, so 8505e89 is checked against its intent and the ADRs
  in `app/docs/adr/`.
- Checks: `./gradlew testAndroidHostTest` (unit tests and Konsist), `./gradlew compileKotlinIosSimulatorArm64`,
  `./gradlew :android:assembleDevDebug`, ktlint. Unit tests only.

## Findings

| ID | Round | Location | Finding | Severity | Verdict and reason | Status |
| --- | --- | --- | --- | --- | --- | --- |
| F1 | 1 | `SignInBrowserHost.android.kt:73-91` | Start-intent hand-over never fires: `currentRequest` is null on first composition, and a destroyed activity clears the ViewModel, so no login is left anyway | low | Valid, checked: `collectAsState(null)` starts null, `DisposableEffect` runs with it. Remove the branch and note the limit in ADR-005 | fixed: start-intent branch removed, ADR-005 notes the limit; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |
| F2 | 1 | `SignInBrowserHost.android.kt:77-81`, `KeycloakAuthRepository.kt:81-88` | A foreign redirect with a wrong `state` uses up the open login (also in Auth Tab mode) | low | Valid: `AuthRedirectActivity` is exported; controller completes on any matching scheme. No token leak, only a broken login. Several fixes possible | answered (Auth Tab only) → fixed: new-intent redirects only when the browser has no Auth Tab; ADR-005 and architecture.md updated; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |
| F3 | 1 | `SignInController.kt:17-19`, `app/docs/architecture.md` | Docs say a login survives a screen change; it ends when the caller's scope ends (Android tab stays open) | low | Valid for the wording: fix KDoc and architecture.md. Whether a login should outlive its caller is a guest-mode design question | fixed (wording in KDoc and architecture.md); design deferred to guest mode; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |
| F4 | 1 | `KeycloakAuthRepository.kt:111-115` | Signing in while signed in does not revoke the old refresh token | low | Valid code path, but no screen can start a login while signed in today. Belongs to guest mode / account switch work | deferred |
| F5 | 1 | `SignInBrowserHost.ios.kt:64` | `start()` failure path resumes without `isActive` check | low | Valid guard gap; trigger unconfirmed. One-line fix | fixed: `isActive` guard; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |
| F6 | 1 | `SignInControllerTest.kt` | No test for a cancelled caller | low | Valid test gap | fixed: `aLoginEndsWhenItsCallerGoesAway`; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |
| F7 | 1 | `app/AGENTS.md:41` | Example names deleted `SignInUseCase` | low | Valid | fixed: example is `SignOutUseCase` |
| F8 | 1 | `app/gradle/libs.versions.toml:52` | Unused `androidx-activity` catalog entry (not on `main`) | low | Valid: no build file uses it | fixed: catalog line removed; checks pass (unit tests + Konsist, iOS compile, `:android:assembleDevDebug`, ktlint) |

## Rounds

- Round 1: 8 findings (`mobile-app-auth-round-1.md`). User approved the batch; F2 decided as "Auth Tab only". F4 deferred to guest mode / account switch work.

- Round 2: 0 new findings (`mobile-app-auth-round-2.md`). All round 1 fixes verified. Reviewer note (not a finding):
  the Android host decides Auth Tab vs Custom Tab from the browser's manifest; a browser that declares Auth Tab
  but shows a Custom Tab would drop the redirect (login ends as cancelled). Not seen in any current browser; check
  this first if an Android login closes without signing in.

## Result

Clean after 2 rounds. 7 fixed, 0 rejected, 1 deferred (F4, guest mode / account switch). No open decisions.
Not checked on a device after the round 1 fixes.
