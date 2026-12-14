# ADR-009: Sessions last 30 days and end only on purpose

- **Context:** Users should not have to sign in often on their own phone, and the app should work offline (local-first, [ADR-004](004-local-first.md)). A lost or shared phone, and a removed Keycloak account, must still end a session.
- **Decision:**
  - The app asks for `offline_access` and keeps the offline refresh token. It lasts 30 days and each refresh starts the 30 days again (sliding, no maximum). The access token lasts 30 minutes.
  - The app refreshes the access token when less than 60 seconds are left. Concurrent calls share one refresh.
  - The app signs the user out on its own only when Keycloak rejects the refresh token (`invalid_grant`). Offline or a server error keeps the session; the call fails and the user can try again.
  - At start the app reads the stored session without a network call. A fresh install starts signed out, also on iOS, where the Keychain survives a reinstall.
  - Sign out ends the session on the device at once, then revokes the refresh token at Keycloak (best effort). The next sign-in asks for the password again: `prompt=login` forces it, and the login browser keeps no Keycloak cookie (always on iOS, on Android where the browser supports ephemeral mode).
  - When a session ends, the app deletes the stored session, then clears the books and covers on the device, and only then shows "signed out". If clearing fails, the sign out still goes through.
  - Every sign-in clears the local data again before it starts the new session, because data of an earlier user can still be there. A damaged database is deleted and created again. If clearing still fails, the sign-in fails.
  - Switching the server in the dev app signs out first.
  - The settings are in the realm files and in [`deployment.md`](../../../backend/docs/deployment.md#keycloak); live realms are changed by hand.

| | Offline token, 30 days sliding ✅ | Normal refresh token (SSO session) |
|---|---|---|
| Survives a Keycloak restart | yes, stored in the database | no |
| Lifetime | own setting, independent from the web | tied to the SSO session idle and max |
| Sign out | revoke the token | end the SSO session |

- **Consequences:**
  - ➕ Signed in for months with regular use, and the app starts offline.
  - ➖ A stolen refresh token works for up to 30 days unless revoked; it is stored encrypted and never leaves the device.
  - ⚠ If revoking fails (offline), the offline session at Keycloak ends after 30 days without use.
  - ⚠ If the stored session cannot be read at start because of a temporary error, the app shows signed out for this run and keeps it. A new sign-in in that run replaces it without revoking it; the old offline session at Keycloak ends after 30 days without use, and no device holds its token any more.
  - ⚠ The realm must list `offline_access` as an optional client scope of `booktracker-app`, or the token request fails with `invalid_scope`.
