# Requirements: app checks in GitHub Actions

Status: ready to implement (plan approved)

## Goal
The mobile app's tests run in GitHub Actions for open pull requests and after a merge to main.

## Sources
- S1: user request, 2026-12-14.
- S2: `.github/workflows/backend.yml`, `keycloak.yml`. No workflow covers `app/`. The backend already runs `check` on PRs and main.
- S3: `app/AGENTS.md`, `app/README.md`: unit tests are `testAndroidHostTest` (incl. Konsist rules).
- S4: `tools/agent-hooks/check-app.sh`: locally the hook also compiles for iOS and builds the Xcode project.
- S5: GitHub, read 2026-12-14: repo is public (standard runners are free, also macOS). Ruleset "Protect main" requires a PR, no status checks. PR #33 (feature/bookshelf) is merged.

## Requirements
- R1 (S1): app unit tests run on open PRs.
- R2 (S1): app unit tests run on merge (push) to main.

## Assumptions (not confirmed)
- A1: "app tests" means the mobile app in `app/`, not the backend (S2).
- A2: like the backend, the workflow only does work when `app/` or the workflow file changes.
- A3: no deployment, signing or store upload.

## Decisions (user, 2026-12-14)
- D1 (Q1): Android and iOS. Unit tests on Android host and iOS simulator, plus an Xcode build of the dev app.
- D2 (Q2): also check ktlint and build the Android dev debug app.
- D3 (Q3): a failed or unfinished app check blocks merging into main. The user adds the check to the ruleset; the agent gives the steps and changes no GitHub settings.
- D4: run only the parts a change affects, on PRs and on main. A backend-only change runs only the backend pipeline, an Android-only change only the Android checks, and so on.

## Which change runs what (D4)
Split by platform, not by single Gradle module (assumption A4).

| Changed | Runs |
|---|---|
| `backend/` only | Backend workflow (already so today), no app checks |
| Android only: `app/android/`, `src/androidMain`, `src/androidHostTest` | ktlint, Android tests and build |
| iOS Kotlin only: `src/iosMain`, `src/iosTest` | ktlint, iOS tests and Xcode build, plus the architecture tests |
| `app/ios/` only (Swift, project) | iOS tests and Xcode build |
| Shared: `commonMain`, `commonTest`, Gradle files, version catalog, `build-logic`, anything else in `app/` | Everything for the app |
| App docs only (`*.md`) | Nothing |
| The app workflow file | Everything for the app |
| `tools/ktlint/` | ktlint |

The architecture tests (Konsist) run as Android tests but read all production code, so an iOS-only Kotlin change must run them too.

## Questions
- Q1 answered: D1.
- Q2 answered: D2.
- Q3 answered: D3.

## Acceptance examples
| Requirement | Example | Check |
|---|---|---|
| R1, D1 | A PR changes `app/`: Android tests, iOS tests and the Xcode build run | Run on the PR |
| R1, D2 | A format error or a broken Android build turns the check red | Run the same commands locally; check job results |
| R2 | A merge that changes `app/` starts the workflow on main | Run list after merge |
| D3 | A required check is never left pending on a PR without app changes (A2) | A PR without app changes shows the check as passed |
| D4 | A PR with only `backend/` changes runs no app build job; one with only `app/android/` changes runs no macOS job | Check the change detection against sample file lists |
| D3 | A failing test leaves the required check failed, not skipped | Review the job conditions |

## Known limit
GitHub runs can only be checked after a push and a PR, which need the user's yes.
