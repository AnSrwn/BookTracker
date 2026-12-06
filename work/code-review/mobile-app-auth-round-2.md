# Review round 2: mobile app auth

Scope: the fixes for the round 1 findings and the lines they changed (`SignInBrowserHost.android.kt`, `SignInBrowserHost.ios.kt`, `SignInController.kt`, `SignInControllerTest.kt`, `app/AGENTS.md`, `app/docs/adr/005-own-oidc-code.md`, `app/docs/architecture.md`, `app/gradle/libs.versions.toml`).

Checks I ran (all passed):

- `./gradlew testAndroidHostTest compileKotlinIosSimulatorArm64 :android:assembleDevDebug`
- `tools/ktlint/ktlint.sh app`

Not checked: anything on a device or simulator.

Result: **no new findings.** All fixes are in place and work as described.

## Round 1 findings

| ID | Status | What I checked |
| --- | --- | --- |
| 1 | Fixed | The start-intent branch and `startIntentRead` are gone. Only the `addOnNewIntentListener` path is left. ADR-005 now names the destroyed activity next to process death. |
| 2 | Fixed (accepted rest risk) | The listener passes on a redirect only if `authTabSupported(context)` is false. I read the `androidx.browser` 1.10.0 sources: `CustomTabsClient.getPackageName(context, null)` checks only the default VIEW handler and returns `null` if that handler has no Custom Tabs service. `AuthTabIntent.launch` sets no package, so it opens that same default handler. The check therefore asks about the browser that really opens. When there is no default browser or it has no Custom Tabs, the check returns false and the listener stays active, which is the right fallback. The Custom Tab rest risk is written down in ADR-005 and `architecture.md`. |
| 3 | Wording fixed; design deferred | The `SignInController` KDoc and `architecture.md` now say the login survives a rotation and ends when the calling screen goes away. This matches the code (`finally { open.value = null }`). |
| 4 | Deferred | Not raised again. No screen can start a login while signed in. |
| 5 | Fixed | `if (!session.start() && continuation.isActive)`. The comment says why. |
| 6 | Fixed | `aLoginEndsWhenItsCallerGoesAway` cancels the caller and then checks four things: `request` is `null`, `claim` fails, a late redirect does not call `finishSignIn`, and the next login starts and finishes. This covers what round 1 asked for. |
| 7 | Fixed | The example is now `core.auth.usecases.SignOutUseCase`, which exists. |
| 8 | Fixed | The `androidx-activity` library line is gone. The `androidx-activity` version stays and `androidx-activity-compose` uses it. No build file still refers to `libs.androidx.activity`. |

## Note, not a finding

The Android host decides "Auth Tab or Custom Tab" from the browser's manifest (`CATEGORY_AUTH_TAB`), not from what actually opened. A browser could declare Auth Tab support and still show a Custom Tab, for example while the feature is turned off on the server side. Then its redirect would come through `AuthRedirectActivity` and be ignored, and the login would end as "cancelled" with no message. I could not confirm that any current browser does this, so I am not listing it as a finding. If manual tests on Android show a login that closes without signing in, check this first.
