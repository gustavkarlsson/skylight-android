# Skylight Android

Android app that notifies users when aurora (northern lights) spotting conditions are good. Published on the [Google Play Store](https://play.google.com/store/apps/details?id=se.gustavkarlsson.skylight.android).

Kotlin, Jetpack Compose, Hilt (KSP), coroutines. Multi-module Gradle build in `core/*`, `service/*` and `feature/*` layers, split into `api`/`impl` modules (`docs/architecture.md`, `docs/modularization.md`); see the `architecture` skill before adding or moving modules or code between them.

- Verify with `./gradlew check` (tests, ktlint, module dependency rules and dependency analysis; same as CI).
- Non-trivial logic gets a JVM unit test; conventions are in `docs/testing.md` (`testing` skill).
- Flavors: `production` and `develop`. Flavored modules (`app`, `feature:about:impl`) need an `@<variant>` suffix for `android preview` (e.g. `android preview list :feature:about:impl@developDebug`); flavor-less modules take none.
- Work is tracked in [GitHub issues](https://github.com/gustavkarlsson/skylight-android/issues); issue, label, and pull request conventions are in `CONTRIBUTING.md`.
- A pull request that resolves an issue must put a closing keyword (`Closes #nnn`) in its **description** — a bare `(#nnn)` in the title only links and leaves the issue open.

## Setup

Credentials are kept out of git. Without them:
- a missing `app/google-services.json` (Firebase/Crashlytics) breaks the build;
- a missing API key only logs a Gradle warning, and that API fails at runtime.

| What | How to provide |
|---|---|
| `app/google-services.json` | Download the file from the Firebase console and put it there |
| `openweathermap_api_key` (`service:weather:impl`) | Set it as a Gradle property |
| `mapbox_api_key` (`service:geocoder:impl`) | Set it as a Gradle property |
| `google_maps_api_key` (`feature:placesearch:impl`) | Set it as a Gradle property. Without it, the place search map stays blank |

A Gradle property can be set in any of these places:
- `~/.gradle/gradle.properties`;
- the module's own `gradle.properties` (gitignored in each of these modules);
- an `ORG_GRADLE_PROJECT_<name>` env var.

Prefer `~/.gradle/gradle.properties`: every checkout and worktree then gets the same keys, so they share build cache entries.

Release-only:
- `app/play-service-account.json` for publishing;
- the signing properties `android_store_file`, `android_store_password`, `android_key_alias` and `android_key_password`. Without them, `app/dummy-keystore.jks` is used.

`.github/workflows/release.yml` shows how CI provides all of them.
