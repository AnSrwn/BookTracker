# ADR-005: Own code for the Keycloak login

- **Context:** The app signs in with Keycloak through Authorization Code + PKCE in the system browser; the backend never sees a password ([backend ADR-003](../../../backend/docs/adr/003-keycloak.md)).
- **Decision:** Our own implementation in `shared/data` (`data.auth`): PKCE S256, `state` and `iss` checks, token exchange, refresh and revoke with Ktor. No OIDC library. Data builds the login URL and checks the redirect; the browser is UI code in `shared/ui/common` (`SignInController`, `SignInBrowserHost`).
  - Browser: `ASWebAuthenticationSession` on iOS, an Auth Tab (`androidx.browser`) on Android. iOS is always ephemeral, so no Keycloak cookie stays in Safari. Android is ephemeral where the browser supports it (Chrome 137+; the manifest's `<queries>` entry lets the app see the browser). Other browsers may keep the cookie; `prompt=login` still makes every sign-in ask for the password. Browsers without Auth Tab get a Custom Tab, and the redirect comes back through `AuthRedirectActivity`, which passes it on to `MainActivity`. That activity is exported, so the app takes redirects from it only in the Custom Tab case; with an Auth Tab the redirect comes straight back to the app.
  - "Sign in" sends `prompt=login`, "Create account" sends `prompt=create` (Keycloak 26.1+). `ui_locales` is `de` on a German device, else `en`.
  - Endpoints are built from the issuer URL in `AppEnvironment`; there is no discovery call.
  - The ID token comes straight from the token endpoint over TLS, so its signature is not checked (OIDC Core §3.1.3.7). `iss` and `aud` are checked.
  - Token storage is our own code too, no library: the iOS Keychain (`AfterFirstUnlockThisDeviceOnly`) and an AES-GCM key in the Android Keystore with the ciphertext in SharedPreferences.

| | kotlin-multiplatform-oidc | AppAuth per platform | Own code ✅ |
|---|---|---|---|
| Control | limited | limited, two APIs | full |
| Maintenance | library, pre-1.0 | two libraries | ours |
| Security-critical code | in the library | in the library | ours |

- **Consequences:**
  - ➕ Full control over the flow, the token storage and the refresh, no library pre-1.0.
  - ➖ Security-critical code we maintain ourselves. Unit tests cover PKCE (RFC 7636 test vector), the callback checks, the token client and the refresh; Keychain and Keystore code is checked by review only.
  - ⚠ The started login lives in memory only. If Android ends the app process, or destroys the activity (and with it the screen that started the login), while the login browser is open, the redirect is dropped and the user taps "Sign in" again. Saving the started login would add stored state to the login flow for a rare case.
  - ⚠ Session lifetimes and sign out: [ADR-009](009-sessions.md).
