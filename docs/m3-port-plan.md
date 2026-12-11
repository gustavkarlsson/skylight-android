# m3 branch port plan

The `m3` branch (60 commits on top of `4382ed58 Updates (#101)`) gets ported to master in five PRs, then deleted. Nothing cherry-picks: master has since moved to `core/*`/`service/*` api/impl modules, Hilt, Navigation 3 and Hilt ViewModels, so every item below is a rewrite on master with m3 as the reference.

## Order of work

Each PR builds on the one before it. PR 1 has no dependencies and can land any time.

1. **Small standalone ports:** darkness time zone check, `StackedNeonProgressIndicator` parked in `core:ui-compose`.
2. **Material 3:** dark-only M3 theme, M3 components everywhere, new full-screen scaffold and dialog components, Material Symbols, no AppCompat, insets check.
3. **Forecast data:** kp index, weather, darkness and aurora forecasts in the `service/*` modules, plus the `Chance` simplification.
4. **Time slider:** pick a time on the main screen and see the chance at that time.
5. **Place select and search:** saved-places list and map-based place search, replacing the search bar on the main screen.
6. **Later:** the main screen redesign, which is where the neon indicator gets used.

When PR 5 is merged, delete `m3` locally and on `origin`, and delete this file.

## PR 1: Small standalone ports

Small changes that need nothing else from m3.

**UTC calendar for solar positioning** (`157d8bc1`). Not needed on master: it passes Grena3 a `ZonedDateTime` built from the injected `Time.timeZone()`, and its `GregorianCalendar` helper was dead code.

- [x] Delete the dead `toGregorianCalendar()` helper
- [x] Add a test with a fake `Time` that pins the zenith angle for a known place and instant, and checks it is the same in UTC and +14:00 (no global default zone is changed)
- [x] Remove the duplicate `distinctUntilChanged()` in the current darkness stream

**StackedNeonProgressIndicator** (`0005eada`, `86a31740`). A circular canvas indicator that stacks several coloured progress parts with a glow around the stroke. It is about 160 lines, uses only Compose foundation and UI (no Material), and has a preview. It is unfinished, so it gets parked now and used in the redesign later.

- [x] Copy it into `core:ui-compose` (not `feature:main:impl`, so the redesign can use it from anywhere)
- [x] Add `public` modifiers for explicit API mode; make `ProgressPart` public too
- [x] Mark it unfinished in its KDoc; keep the preview
- [x] Check that `./gradlew check` accepts a public composable with no callers yet

## PR 2: Material 3, dark only

Master is still entirely Material 2. This PR moves it to M3 with a single dark theme, redone from scratch on master rather than ported from `902e9ba0`.

**Theme** (`902e9ba0`, `255d3262`). The theme is dark-only with one fixed colour scheme: m3's hand-made teal/pink `darkScheme`. No dynamic colour, no light palette and no `isSystemInDarkTheme()` switch. m3's `SkylightTheme` used `dynamicDarkColorScheme` on Android 12+; leave that out.

- [x] Add `androidx.compose.material3:material3` as its own catalog entry (m3 aliased `compose-material` to the material3 artifact; don't repeat that)
- [x] Rewrite `SkylightTheme` in `core:ui-compose` as dark-only M3, reusing m3's `darkScheme` colours; applied once at the root, with `SkylightColors` kept as a thin wrapper for colours of our own
- [x] Make the app's XML theme and system bars dark-only to match; AppCompat is dropped, since forcing night mode was all it did
- [x] Delete the unused `linechart/` package (and the unused `ClickableText`)

**Components.** Swap every M2 component for its M3 version across about 20 files, then remove the `compose.material` dependency.

- [x] Swap every M2 component and remove `compose.material`
- [x] Replace the unmaintained Compose Material Icons with Material Symbols (Outlined) vector drawables, exposed through `SkylightIcons`

**Full-screen scaffold and dialog** (`640d6817`–`434252d0`). m3 replaces `LargeDialog`, `ScreenBackground`, `SearchField`, `Banner` and `ClickableText` with `FullScreenScaffold` and `FullScreenDialog`. These have a title, actions, optional FAB, a built-in snackbar host and an automatic back button. `AboutScreen` and `GooglePlayServicesScreen` get simpler on top of them.

- [x] Port `FullScreenScaffold` and `FullScreenDialog` to `core:ui-compose`; they take a `SnackbarHostState` instead of m3's `SnackbarData` flow helpers
- [x] Replace the automatic back button with an `onBackClick` parameter, since screens already get their back action explicitly
- [x] Move About, Google Play Services, Settings and Privacy Policy screens onto them, plus Intro and the main screen's permission dialogs; delete `LargeDialog` and `ScreenBackground`

**Insets** (`4ac6ac65`, `21540fc0`, `0c327227`). Master already calls `enableEdgeToEdge()`. Most of m3's fixes target screens only m3 has.

- [x] Check every screen in portrait and landscape for insets instead of porting the commits. The main screen's chance text gets squeezed out in landscape by its non-scrolling layout; left for the redesign

## PR 3: Forecast data layer

Adds forecasts next to the current values in the service layer, with no UI. Source commits: `aeb9bbe0`, `54e5b03e`, `296d1f8d`, `9be09068`, `3287ce72`, `ecb55895`, and the data parts of `a49a0d98`.

| Forecast | Source | Shape | Target module |
| --- | --- | --- | --- |
| Kp index | Backend `GET kp-index-forecast`, Store5, polling | `KpIndexForecast`: sorted list of `KpIndex` | `service:kpindex` |
| Weather | OpenWeatherMap `GET forecast`, Store5 keyed by approximated location | `WeatherForecast`: sorted list of cloud cover | `service:weather` |
| Darkness | Computed on device, every 30 min for 3 days (the Kp forecast's horizon), re-polled every 10 min | `DarknessForecast` | `service:darkness` |
| Aurora | Combines the three above with the geomagnetic location and merges in current values; `atTime` interpolates linearly | `AuroraForecastReport` / `LoadableAuroraForecastReport` | `service:aurora` |

- [x] Confirm the backend serves `kp-index-forecast` and what it returns
- [x] Add the forecast types and provider interfaces to each `api` module, implementations to `impl`, bound with Hilt
- [x] Make the fetchers wait before retrying on non-IO errors; m3's `catch (e: Exception)` retries in a tight loop on a parse error. Master's fetchers gave up instead; all now share `pollingFlow` (15 s after IO errors, 1 min after others)
- [x] Remove the duplicate `distinctUntilChanged()` in the darkness forecast stream
- [x] Port the `toArray` override workaround for the `List`-delegating forecast classes (`ecb55895`), or make them wrap a list instead: they wrap a list
- [x] Tests for the fetchers' mapping and for combining the forecasts

**Chance simplification** (part of `a49a0d98`). `Chance` stops accepting null, and `Chance.UNKNOWN` and `ChanceLevel.UNKNOWN` go away. Out-of-range input clamps: Kp below 0 is impossible, above 9 is maximum; clouds below 0% are maximum, above 100% impossible. This changes what the background notifier sees on bad data.

Missing data now means no `CompleteAuroraReport` (it holds plain values, the errors stay in `LoadableAuroraReport`); the main screen shows "Unknown chance" and the notifier skips the place. The last-notification record stored `ChanceLevel` ordinals, so it now maps levels to the old numbers explicitly.

- [x] Land it as its own commit so it can be reviewed separately
- [x] Replace the deleted "unknown" evaluator tests with tests for the clamping

## PR 4: Time slider

A slider on the main screen picks a time between now and the end of the forecast; the chance and the three factors show values for that time. Source: the UI parts of `a49a0d98`, plus `c0f31e0d` and `0271775e`.

m3's state changes (`SetSelectedTime`, `SetCurrentTime`, `TimeSliderData`, the rewritten `StateToViewStateMapper`) are tied to the old Conveyor store, so this is written fresh on master's Hilt `MainViewModel`.

- [x] Add selected time to the main screen state, defaulting to now and following the clock until the user moves the slider: `selectedTime` is null for now, which shows the current report
- [x] Map the aurora forecast to chance and factor values at the selected time
- [x] Add the M3 `Slider` with time labels to the main screen: half-hour steps up to 3 days, one label ("Right now", "Tomorrow 22:30"), excluded from system gestures
- [x] Decide what the slider shows when the forecast is missing or partial: hidden while any forecast is missing; only offers times all forecasts cover

## PR 5: Place select and place search

Two new screens replace the search field and top bar on the main screen. Source: `3b6c1399`, `ec75a5e3`, `225f41e2`, `41f6f34e`, `c70b68e1`, `53838725`, `492f75e0`.

- **Place select:** your current location plus saved places, sorted, with notification state per place.
- **Place search:** a Google Map where you pick a point or search via the geocoder, then name and save it in a dialog. Asks for location permission when needed and centres on your location once.

This is the largest port. It depends on PR 2's scaffold and dialog components.

- [x] Create `feature/placeselect/{api,impl}` and `feature/placesearch/{api,impl}` (see the `architecture` skill)
- [x] Add Navigation 3 routes and wire them from the main screen. Main stays the root; place select is pushed on top of it from the top bar, and also on start when your location is selected without permission and there are saved places or the permission can't be asked for. Picking or saving a place returns to main
- [x] Rewrite both Conveyor-store ViewModels as Hilt ViewModels
- [x] Add `google_maps_api_key` as a Gradle property, and document it in CLAUDE.md's setup table and in CI
- [x] Remove the search field and search results from the main screen. A slim top bar stays, with buttons for places and settings
- [x] Keep showing the reverse-geocoded name for "Your location": it stays in main's top bar title, and place select shows it too
- Changed from m3: place search doesn't ask for location permission; it shows your location only if permission is already granted

## Later: Main screen redesign

Not planned as a PR yet. When the main screen gets redesigned, use the parked `StackedNeonProgressIndicator` for the aurora chance and take these ideas from m3 (`5d6f475a`, `e55975f4`, `f69cff5c`, `4f841cbb`, `9bccce56`):

- Icons and labels on the three factors
- A dark-styled Google Map behind the content, with a loading indicator
- A back button on the main screen when it is opened from place select

Finish the indicator's open work as part of that redesign.

The redesign should also make the main screen work in landscape, where today's layout squeezes out the chance text.

## Dropped

| What | Commits | Why |
| --- | --- | --- |
| Forecast tabs, pager and line chart | `0d746962`–`dcd7c1b2`, `ce4a63f3` | Replaced by the time slider on m3 itself |
| Individual insets commits | `6e2cc670`, `5ae73ca5` and others | Covered by PR 2's insets check |
| m3's main screen layout and state shape | `5d6f475a`, `a07dde0c`, `84df6050` | Unfinished; redesign starts fresh later |
| Catalog alias of `compose-material` to material3 | `902e9ba0` | Replaced by a proper catalog entry |
