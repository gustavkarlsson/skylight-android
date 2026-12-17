# Data flow

How a raw factor value becomes what the user sees or hears: the path data takes from the four factor providers to the two consumers — the main screen and the notification worker. The terms are defined in [GLOSSARY.md](../GLOSSARY.md); where the code lives is [architecture.md](architecture.md)'s job.

## Sources

Each factor has a `service` module with a provider interface in its `api`. Three stream or fetch the factor over time; one is a point value.

| Factor | Module | Providers | Source |
|---|---|---|---|
| Kp index | `service:kpindex` | `KpIndexProvider` (current), `KpIndexForecastProvider` | `skylight-api.com` |
| geomagnetic location | `service:geomaglocation` | `GeomagLocationProvider` — a point value: no forecast, no stream | computed from latitude and longitude |
| darkness | `service:darkness` | `DarknessProvider` (current), `DarknessForecastProvider` | computed from the sun's position |
| weather | `service:weather` | `WeatherProvider` (current), `WeatherForecastProvider` | OpenWeatherMap |

## Combining

`service:aurora` sits between the providers and the consumers. It does two things:

- **Combines the streams.** `AuroraReportProvider` combines the four current providers into a **report** (`CompleteAuroraReport`); `AuroraForecastReportProvider` combines the forecast providers into a **forecast report** (`AuroraForecastReport`), merging each factor's current value into its forecast. Both offer a `get(location)` one-shot and a `stream(location)` flow, so a consumer can pull once or subscribe.
- **Scores them.** `AuroraEvaluator` is pure: `combine(report)` turns a report into a **combined score** and **limiting factor** (activity score = Kp index × geomagnetic location; combined score = the lowest of activity, darkness and weather); `outlook(current, forecast, selectedTime, now)` turns a report plus forecast into the **chance**, the per-factor scores and outlooks, and the score timeline.

## To the screen

The screen streams live data. `feature:main` drives it through a `Store<State>` (the `conveyor` library) whose `Action`s stream into the state:

1. `StreamCurrentLocationAction` streams `LocationProvider` into the state, and `StreamSelectedPlaceAction` streams the selected place. Changing place resets the report, forecast and selected time to loading.
2. `StreamReportsLiveAction` is the heart. While the screen is subscribed (with a short grace period), it combines `AuroraReportProvider.stream(location)` and `AuroraForecastReportProvider.stream(location)` — throttled to at most every 500 ms and keeping only the latest — into the state's report and forecast. Before a location exists it streams only the Kp index, the one factor that does not depend on location.
3. `MainViewModel` maps `State` to `ViewState` through `StateToViewStateMapper`, which calls `AuroraEvaluator.outlook(...)` to turn the report and forecast into the values the screen shows: the chance headline, the score, the per-factor items and charts, and the time slider's score timeline.
4. `MainScreenRenderer` collects `ViewState` and renders it; it never touches the providers or the evaluator.

## To the notification

The worker pulls, it does not stream — it needs each place's current chance, not a timeline. `feature:background`'s `NotifyWorker` runs periodically and:

1. For each enabled place, resolves its location and calls `AuroraReportProvider.get(location)` — a one-shot report.
2. `AuroraEvaluator.combine(report).chance` gives the place's **chance**; places whose chance meets or exceeds the **trigger level** are kept, sorted highest first.
3. `NotificationEvaluator` suppresses a repeat (no notification when the last one is recent and no place's chance has risen), and `Notifier` posts the rest.
