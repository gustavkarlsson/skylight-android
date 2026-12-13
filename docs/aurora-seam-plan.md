# Aurora score seam — stacked PR plan

Status: design agreed, not yet started. Delete this file once the stack lands (or keep the naming decision as an ADR, see the end).

## Goal

Give each aurora factor one home. Today the per-factor reasoning — the normalization and the "what's ahead" outlook — lives in `feature:main` (`FactorOutlookMapper`, `StateToViewStateMapper`), and the combination lives in `service:aurora` behind a shallow `ChanceEvaluator<T>` seam whose tests re-implement the formulas. After this stack:

- each factor service owns `score()` and `outlook()` as public functions in its `api`;
- `service:aurora` exposes one deep seam, `AuroraEvaluator`, that composes the four factors into a combined score + timeline + outlooks;
- `feature:main` shrinks to a formatter (data → Compose).

The domain terms are in `GLOSSARY.md`.

## Vocabulary (lands in PR 1)

| Old | New |
|---|---|
| `Chance` (0..1 class) | `Score` |
| `ChanceLevel` (enum) | `Chance` |
| `TriggerLevel` | unchanged |
| `ChanceEvaluator<T>` | deleted (PR 2) |
| `AuroraChance` | `AuroraScore` (replaced by the seam in PR 4) |
| `FactorChances` | `FactorScores` |
| `ChanceLevelFormatter` | `ChanceFormatter` |
| `activityChance(…)` | `activityScore(…)` |
| `AuroraChanceEvaluator` | `AuroraScoreEvaluator` (replaced by `AuroraEvaluator` in PR 4) |

Deferred, separate work: collapsing the twin report models (candidate 1) and keying per-factor data by `Map<Factor, T>` (candidate 4). `CompleteAuroraReport` / `AuroraForecastReport` keep their names for now.

## Target shape

- `service:chance` — `Score`, `Chance`, `TriggerLevel`, `Formatter<T>`.
- factor apis — value/forecast types, plus `score()` and `outlook()`.
- `service:aurora:api` — `AuroraEvaluator` (the seam) and `AuroraOutlook` / `CombinedScore` / `FactorScores` / `FactorChart` / `Takeaway` / `ScoreTimeline`.
- `service:aurora:impl` — `CombiningAuroraEvaluator`: combination rule, timeline, outlook composition.
- `feature:main:impl` — `StateToViewStateMapper` formats `AuroraOutlook` → `ViewState`.
- `feature:background:impl` — `BackgroundWorkImpl` calls `combine(report).chance`.

Dependency rule after the stack: the two features depend only on `AuroraEvaluator` (aurora:api); aurora:impl depends on the factor apis + `service:chance`.

## The stack

Each PR passes `./gradlew check` on its own and builds on the previous.

### PR 1 — Rename the chance vocabulary

Pure rename, no behaviour change. Mechanical (IDE rename, two steps: `Chance` class → `Score`, then `ChanceLevel` → `Chance` once the name is free):

- `Chance` → `Score` (`Score.value`, `Score.isPossible`, `Score.times`, `Score.IMPOSSIBLE`, `Score.MAX`).
- `ChanceLevel` → `Chance` (`Chance.NONE/LOW/MEDIUM/HIGH`, `Chance.fromScore(Score)`, `Chance.isGreaterOrEqual(TriggerLevel)`).
- `AuroraChance` → `AuroraScore`, `FactorChances` → `FactorScores`, `activityChance` → `activityScore`, `ChanceLevelFormatter` → `ChanceFormatter`, `AuroraChanceEvaluator` → `AuroraScoreEvaluator`, `ChanceEvaluator` → `ScoreEvaluator` (deleted next PR).
- Update every call site, string-resource id, and test name. Logic untouched.

### PR 2 — Delete the evaluator seam; each factor owns `score()`

Candidate 3's evaluator half, and the linchpin:

- Delete `ScoreEvaluator<T>` from `service:chance`.
- Move each `*Evaluator` (`internal object` in the factor `impl`) into a public top-level `fun X.score(): Score` in that factor's `api` — formulas verbatim.
- Delete the `*Evaluator` objects and their Hilt `@Provides` bindings in the factor `*Module` files.
- `CombiningAuroraScoreEvaluator` now calls `report.kpIndex.score()` etc. directly; its constructor becomes empty.
- `FactorOutlookMapper` and `StateToViewStateMapper` drop their four evaluator injections and call `score()` directly (they keep their `Formatter<T>` injections).
- Tests: `CombiningAuroraScoreEvaluatorTest` and the mapper tests stop faking evaluators and use the real `score()`. This removes the "same formulas as the app" copies.

After this PR each formula lives in exactly one place and is reachable from any test.

### PR 3 — Per-factor `outlook()` in the factor apis (additive)

Move the domain half of `FactorOutlookMapper` into the factor services as pure-data functions. No `TextRef`, no timezone, no `Time`:

- New data types in `service:aurora:api`: `FactorChart` (times as `Instant`, values as `Double`/`Score` — no `TextRef` labels) and `Takeaway` (sealed: `KpIndexRising`, `WeatherClearing`, `DarknessChange`).
- `KpIndexForecast.outlook(geomagScore: Score, now: Instant, selectedTime: Instant)` — 3-hour blocks, scale, sufficient value, peak.
- `GeomagLocation.outlook()` — latitude scale + best latitude (no `isCurrentLocation`; the feature re-adds it).
- `DarknessForecast.outlook(selectedTime: Instant)` — sun path, polar/midnight note, darkness transitions.
- `WeatherForecast.outlook(selectedTime: Instant)` — hourly clear-sky bars, clears-at.
- Move `findChanges` / `timesFrom` / `Changes` to a shared home (see open questions).
- Additive: new functions + tests. `FactorOutlookMapper` still exists and works.

### PR 4 — The `AuroraEvaluator` seam

- `service:aurora:api`: `AuroraEvaluator` — `combine(report): CombinedScore` and `outlook(current, forecast, selectedTime, now): AuroraOutlook?`. Plus `AuroraOutlook`, `CombinedScore`, `ScoreTimeline`.
- `service:aurora:impl`: `CombiningAuroraEvaluator` — the combination rule (product + min + tie order; the argmin is over the three *terms*, not a flat four-way argmin), the timeline (grid + `atTime` + combine per step + best-time + selected snap), and the outlook composition (calls the four factor `outlook()`s, passing the geomag score into the Kp outlook).
- Delete `AuroraScoreEvaluator` / `CombiningAuroraScoreEvaluator`; Hilt `@Binds AuroraEvaluator → CombiningAuroraEvaluator`.
- Rewire the two features' combined-score call only: `feature:background` and `feature:main` swap `auroraScoreEvaluator.evaluate(report)` for `auroraEvaluator.combine(report)`.

`outlook()` is added and tested but not yet used by the feature — that happens next.

### PR 5 — Slim `feature:main` to a formatter

- `StateToViewStateMapper` injects `AuroraEvaluator` + the four `Formatter<T>` + `Time`/`TimeLabelFormatter`, calls `outlook(...)` once, and maps `AuroraOutlook` → `ViewState` (all `TextRef`/day/hour labels here).
- Delete `FactorOutlookMapper`, `ChanceTimeline`, `TimeSlider`, and the domain half of `FactorTakeaway`.
- `createFactorItems` / `formatTakeaway` / `createTimeSliderState` become pure presentation mapping.
- `StateToViewStateMapperTest` is rewritten to stub `AuroraEvaluator` (a fixed `AuroraOutlook`) and assert the mapping — the mapper is now tested as a formatter, not as domain logic.

## Tests that survive

| Old | Becomes |
|---|---|
| `*EvaluatorTest` (4) | `*ScoreTest` (4), in the factor api test set — PR 2 |
| `CombiningAuroraChanceEvaluatorTest` | `combine`/`CombiningAuroraEvaluator` tests with real `score()` — PR 2 / PR 4 |
| `FactorOutlookMapperTest` | domain assertions → factor `outlook()` tests (PR 3); presentation assertions → feature formatter tests (PR 5) |
| `ChanceTimelineTest` / `TimeSliderTest` | grid/best/snap → seam timeline tests (PR 4); day-label part → feature (PR 5) |
| `ChangesTest` | moves with `Changes` — PR 3 |
| `StateToViewStateMapperTest` | rewritten around a stubbed seam — PR 5 |

## Open questions to settle during implementation

1. **Where do `findChanges` / `timesFrom` / `Changes` move?** They're generic `Instant` helpers. Recommendation: `core:common` (it already hosts shared utils), keeping `Changes` out of `service:aurora`'s domain types.
2. **Does `GeomagLocation.outlook()` feel right**, given the geomag location has no forecast? Its "outlook" is a static latitude chart. Acceptable, but confirm the naming.
3. **The "now" step of the timeline** is computed from `forecast.atTime(now)`, relying on the forecast having current values merged in (as `CombiningAuroraForecastReportProvider` does). `feature:main` today prefers the fresher live single report for the "now" card. Confirm whether the seam's `outlook()` "now" report should be `current` (the live report) rather than `forecast.atTime(now)` — the design sketches pass `current` in explicitly for this reason.

## ADR worth recording

The `Score`/`Chance` naming (0..1 value is `Score`, the banded enum is `Chance`, and "a score of 1 is not a guarantee") is surprising without context and mildly hard to reverse. Worth a short ADR so future reviews don't re-litigate "why isn't it called Chance?".
