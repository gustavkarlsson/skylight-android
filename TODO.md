## ASAP
* Better colors

## Soon
* Snackbar message when toggling notification using icon. Also mention level?
* Should everything using Store also be singletons? (to utilize its cache)?
* Add kotlin bom
* Look into restricted bucket
* Readme
* Notifications on/off without dialog (or only dialog when enabling). Needs a way to select current setting
* Consider using jetpack BackHandler
* Consider using accompanist permissions
* Standard dimensions?
* Standard animations?
* Show errors for missing internet, notifications denied, etc.
* Migrate libraries using sqldelight to use store?
* Simpler configuration of required keys (move to root? fail if not present?)
* Add Hyperion
* Add prettier detail screens
* Improve feature graphics
* Main screen: Tell a story, one or a few sentences?
* Look into adding screen with open source licenses: https://developers.google.com/android/guides/opensource
* Use Anvil ContributesBinding (Problematic because anvil needs implementation to be be public. It also does not support type parameters at the time of writing this)

## Some day
* Oversee text style usage (also use TextAppearance instead of style in XML)
* Make testing use other settings
* Add more tests
* Add develop settings
* Add instrumentation testing to CI
* Consider refresh after changing debug options
* Separate debug menu instead of settings page
* Firebase performance monitoring
* Add manual clearing of "notification sent" in develop mode
* Add more testing options (individual overrides for example)
* Add performance traces
* Integrate code coverage (Coveralls or Codecov)
* Look into using Spek (problems with junit5 and android)
* Firebase remote config, or move more stuff to backend?

## Never?
* Rename chance to score?
* Slices
* Widget
* Instant app
* Wear OS App, Tablet, Chrome OS, Leanback apps
* Allow reporting of false negatives/positives

## Unverified AI suggestions
* `.githooks/pre-commit` lacked the executable bit, so git ignored it (fixed in #110: `git update-index --chmod=+x .githooks/pre-commit`)
* Incremental KSP in `:app` sometimes fails with "Number of loaded files in snapshots differs" after a dependency's ABI changes; deleting `app/build/kspCaches` fixes it. Try a newer KSP, report upstream, or disable incremental KSP for `:app` only (slower)
* Remove the `publish*` API key checks in `:service:weather:impl` and `:service:geocoder:impl`; they never run since those modules have no publish tasks
* Speed up ktlint (2.5 min on CI): the build loads Kotlin compiler 1.8.22 for it, suggesting an old ktlint. Upgrade ktlint and the ktlint Gradle plugin
* Check PR CI times once a `master` run has filled the new setup-gradle cache (cold run was ~8 min)
* Add a separate instrumented test job to CI once `src/androidTest` sources exist
* Pin the daemon JVM version (daemon JVM criteria) if Gradle starts picking the wrong JDK; skipped since it may not work well on NixOS

Factor card ideas:
Change question mark to warning icon. Add CTA for fixing location problem, with same action name as in banner
Put warning icon
Make them bigger
Add graphics

Graphics ideas for factors:
Kp: Show a scale with the values pointed out
Location: globe with latitude lines/scale
Weather: Clouds/Sun
Darkness: Sunset/Sunrise, maybe with a globe, and a line showing the movement of sun

Idea: Map in top, with bottom sheet that contains all factors
