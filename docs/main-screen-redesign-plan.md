# Main screen redesign plan

The main screen's factor cards are replaced by a star diagram of the four factors, a time bar coloured by the overall chance, and a bottom sheet that explains each factor. This replaces the "Later: Main screen redesign" section of `m3-port-plan.md`.

The design was settled with HTML mockups. The scripts that make them are in `docs/main-screen-redesign-mockups/` for reference while this is built. Each round builds on the one before it, so all the files are needed:
- `python3 docs/main-screen-redesign-mockups/gen5.py <out-dir>` renders the four factor sheets (`f_*.html`). Their close (X) buttons became a collapse button with a downward chevron.
- `gen7.py` renders the final main screen while peeking (`p1.html`) and half open (`p2.html`).
- `gen6.py` has the stepper header and the no-limiting-factor screen (`s5.html`); ignore its scrim and "Limiting" tag.

To get PNGs, open the HTML in Chromium at 412×915. The scripts and this file are deleted in the last PR.

## The design

From top to bottom: the top app bar (unchanged), the chance headline with the notifications button, the star diagram, the time bar, and the bottom sheet peeking with the limiting factor.

**Colours.** Three roles, all from the theme or new colours added to `SkylightColors`:

- **Chance scale**, red → amber → green (`#FF8A80` at 0, `#FFD54F` at 0.5, `#69F0AE` at 1). Used for anything that shows a chance: factor badges, the time bar, values in the sheets, and bars and scales in the sheet charts.
- **Teal (primary)** for the structure: the star polygon and grid, section headings, the notifications button, the auroral oval.
- **Pink (tertiary)** for small things that should stand out: the best-time star and its chip icon, key times and values in sheet text ("clears around **00:30**", "Rising to **Kp 6**"), the "now" dot on the sun curve, the "You" dot on the location map.

**Star diagram.** Four axes, clockwise from the top: Kp index, darkness, weather, location. Each axis's length is that factor's chance (0..1). The polygon is teal, with an 18% fill and a 2dp stroke over a dashed four-ring diamond grid. At each axis end (a fixed radius, not the value) sits a 40dp badge: a ring and the factor's icon in its chance colour, with a soft glow that grows with the chance. A pill with the value sits outside each badge: above the top one, below the bottom one, and under the side ones. The pills use the existing formatters, except that Kp gets a prefix:

| Factor | Pill | Example |
| --- | --- | --- |
| Kp index | "Kp " + the formatted value | Kp 4+ |
| Weather | The formatter's words | Overcast |
| Darkness | The formatter's percentage, since "night" doesn't fit far north (dark in the afternoon in winter, never dark in summer) | 100% |
| Location | The formatter's latitude, without "geomag." | 65° |

The limiting factor is shown by its colour only, with no extra tag. Tapping a badge opens the sheet on that factor.

The badge of the factor shown in the sheet is marked:
- While the sheet peeks, the badge's ring is thicker (about 4.5dp instead of 2dp).
- While the sheet is expanded, the badge fills with its chance colour, gets a dark icon, and the other badges dim to 50%.

**Time bar.** Replaces the plain M3 slider and keeps its steps, which are half-hourly up to three days.

- The track is 8dp, coloured by the overall chance at each step, with a blurred glow underneath whose alpha is chance³, so good hours glow. The thumb is a 4×30dp bar.
- A pink star with a glow sits above the track at the best time.
- Day labels sit at each midnight.
- A header row shows the selected time between two arrow buttons on the left (`‹ Today 23:00 ›`), and an outlined "★ Best: Sun 18:00" chip on the right.
  - The arrows step 30 minutes back or forward, for fine adjustment, since three days of half-hour steps are only about 2.5dp apart on the track. Each arrow is disabled at its end of the range.
  - Tapping the chip selects the best time.

**Bottom sheet.** The standard, non-modal sheet (`BottomSheetScaffold`), with no scrim. It never blocks taps outside itself. It has three states:

| State | When | Content |
| --- | --- | --- |
| Hidden | No factor is limiting and the sheet isn't expanded | Nothing. The time bar moves down to the bottom |
| Peeking | A factor is limiting and the sheet isn't expanded | The limiting factor: icon, name, an amber "Limiting factor" chip and a one-line takeaway |
| Open | Dragged up from the peek, the peek was tapped, or a badge was tapped | That factor's details. As tall as the content, up to about half the screen in portrait, where it scrolls |

- Tapping another badge while the sheet is open switches it to that factor.
- Dragging it down collapses it to the peek (back to the limiting factor), or hides it if nothing is limiting.
- A collapse button (a downward chevron) in the header does the same, as does tapping the badge of the factor that's open.

**Factor details.** All four share a layout:

1. A header with the icon, title, the "Limiting factor" chip if it applies, and the collapse button on the right. The button only shows while the sheet is open, not while it peeks.
2. The big value in the factor's chance colour, with context next to it.
3. A takeaway sentence.
4. A chart that suits the factor.
5. "What it means", using the existing descriptions.

The chart differs per factor:

| Factor | Chart | Takeaway |
| --- | --- | --- |
| Weather | Clear sky for the next 12 hours, one bar per hour, with a pink "clears" marker | "Skies should clear around 00:30" |
| Kp index | A 0–9 scale with the current value and an "enough here" line, then the Kp forecast as 3-hour bars with the same line | "Rising to Kp 6 (Sun 18:00)" |
| Darkness | The sun's height over the next 24 hours, with horizon and "dark enough" lines and a pink "now" dot | "Dark enough until 07:50, and again from 16:10", plus a line for polar night or midnight sun |
| Location | A schematic map seen from above the pole, with the auroral oval at 67° and a pink "You" dot, and a 50°–80° latitude scale with 67° marked as best. A chip says it only changes if you move. For a saved place the dot says "Here" and there's no chip | "You're near the auroral oval" |

## What the data already supports

The forecast layer from #117 covers most of this.

- **Overall chance** is `min(weather, darkness, kp × location)` (`CompleteAuroraReportEvaluator`). `AuroraForecastReport.atTime` gives a report at any slider step, so the time bar and best time are computed from it.
- **Limiting factor:** the lowest of the three terms. If it's `kp × location`, it's whichever of the two is lower. No factor is limiting when the overall chance is high (above 0.66, `ChanceLevel.HIGH`). This needs a small addition, since the evaluator only returns the final chance.
- **Weather forecast** is OpenWeatherMap's 3-hourly forecast. The hourly bars interpolate it with `atTime`.
- **Kp forecast** comes from `kp-index-forecast`. "Enough here" is the lowest Kp at which `kp × location` reaches the medium level (0.33), found through the injected evaluators.
- **Darkness forecast** is the sun's zenith angle every 30 minutes for four days, so that there are always 24 hours ahead of the selected time. The sun's height is 90° minus that angle. "Dark enough" is a darkness chance of at least 0.5, which is a zenith angle of 102°, or the sun 12° below the horizon.
- **Geomagnetic latitude** is a single value, so the location sheet has no forecast.

## Order of work

Each PR builds on the one before it and leaves the app working.

1. **Chance breakdown and timeline:** per-factor chances, the limiting factor, the chance colours, the time bar's data and the best time. No visible change except colours.
2. **Star diagram:** replaces the factor cards.
3. **Time bar:** replaces the slider.
4. **Bottom sheet:** the limiting-factor peek and factor details with the shared layout, without the charts.
5. **Factor charts:** the four charts and their takeaways.
6. **Cleanup:** remove what's unused, then delete the mockups and this plan.

## PR 1: Chance breakdown and timeline

- [x] Add a `Factor` enum (Kp index, darkness, weather, location) and a breakdown of a report to `service:aurora`'s api: each factor's chance, the overall chance and the limiting factor. `CombiningAuroraChanceEvaluator` computes it as `AuroraChanceEvaluator`, replacing `ChanceEvaluator<CompleteAuroraReport>`, so the formula stays in one place
- [x] Tests for the limiting factor, including when `kp × location` is the lowest term, when two factors tie, and that there is none at a high chance
- [x] Add the chance colour scale to `SkylightColors` in `core:ui-compose` (a function from chance to colour), and use it in the factor cards' progress bars for now
- [x] Map the forecast to a chance per slider step in `feature:main:impl` (one `atTime` per step, the current report for now), and pick the best time: highest chance, earliest on ties, none if no step has a chance above none. Both go in `TimeSliderState`, unused until PR 3
- [x] Tests for the timeline and best time with a fake forecast

## PR 2: Star diagram

- [x] `FactorStar` composable in `feature:main:impl`: grid, polygon, badges, glow and pills, drawn on a `Canvas` with the badges and pills as composables so they can be tapped
- [x] Animate the polygon and the colours when the selected time changes
- [x] Badges are buttons labelled with the factor and its value, so the diagram works with TalkBack. Colour is never the only signal, since the pills carry the value as text
- [x] Pill text: "Kp " + the Kp formatter's value; the weather, darkness and location formatters as they are
- [x] Selected-factor state in the view model. The badges take a "shown in sheet" style (thicker ring when peeking, filled when expanded) so PR 4 only has to wire it up
- [x] Replace the factor cards with it; the headline and notifications button stay
- [x] Landscape: the star on the left, the time bar and sheet on the right (fixes the squeezed chance text noted in the m3 plan)
- [x] Previews for typical, all-high, all-low and loading/error states. A factor that failed to load shows "?" in its pill and a neutral badge

## PR 3: Time bar

- [x] Draw the gradient track, glow and thumb in a custom track and thumb on the M3 `Slider`, so its drag, keyboard and accessibility handling are kept, and keep `systemGestureExclusion`
- [x] Best-time star above the track and day labels at midnights
- [x] Header row: arrow buttons around the selected time that step 30 minutes and are disabled at the ends, and the "Best" chip, which selects the best time. The chip and the star are hidden when there's no best time
- [x] Tests for stepping, including at both ends of the range
- [x] The slider's state description includes the chance level at the selected time, such as "Today 23:00, medium chance"
- [x] Hidden while the forecast is missing, as the slider is today

## PR 4: Bottom sheet

- [x] M3 `BottomSheetScaffold` (non-modal, no scrim) with a peek height that fits the limiting-factor card, an open state as tall as its content. Material's sheet has no separate half-open stop, and without the charts the details take up less than half the screen anyway. If the content doesn't fit, it scrolls
- [x] Hide the sheet when no factor is limiting and it isn't expanded, and move the time bar down to the bottom
- [x] Tapping a badge opens the sheet on that factor, or switches it if it's already open. The collapse button (downward chevron), tapping the open factor's badge, or dragging down collapses it back to the limiting factor (or hides it)
- [x] Mark the badge of the factor in the sheet: thicker ring when peeking, filled when expanded
- [x] Tests for the sheet's state changes in the view model
- [x] Shared detail layout: header, big value, takeaway, "What it means" (existing strings)
- [x] Takeaway for the peek card per factor, from the current values
- [x] The errors that the factor cards showed when expanded move into the sheet; the error banner stays as it is
- [x] Strings in English and Swedish

## PR 5: Factor charts

- [x] Check that the open sheet leaves enough of the star visible with the charts in it. In portrait it takes up at most 53% of the height and scrolls, so every badge but the bottom one stays visible
- [x] Weather: hourly clear-sky bars for 12 hours from the selected time, the "clears" marker and sentence when the sky clears within that window
- [x] Kp index: the 0–9 scale with the "enough here" line, forecast bars in 3-hour blocks, and a sentence about the peak if it's at least half a step higher than at the selected time. The bars always start now, and those before the selected time are dimmed
- [x] Darkness: the sun curve for 24 hours from the selected time with horizon and "dark enough" lines; the "dark enough until/from" sentence, with special cases for polar night and midnight sun
- [x] Location: the polar schematic and latitude scale, using the absolute latitude so it works in the southern hemisphere
- [x] Tests for the sentence logic: when skies clear, the Kp threshold, and the dark windows including polar night and midnight sun
- [x] Previews for each chart

## PR 6: Cleanup

- [ ] Remove the factor cards, `FactorItem`'s progress, and `MultiColorLinearProgressIndicator` if nothing uses them any more
- [ ] Decide what happens to the parked `StackedNeonProgressIndicator`, which this design doesn't use
- [ ] Update `docs/architecture.md` or the `architecture` skill if anything moved between modules
- [ ] Delete `docs/main-screen-redesign-mockups/` and this file
