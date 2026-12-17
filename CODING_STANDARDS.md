# Coding standards

The rules Skylight code follows, and the aspects a review checks before a change is considered finished. Each heading names an aspect and points at the document that owns its rules; a review checks all of them, not only the one a change obviously touches.

- [Architecture](docs/architecture.md) — layers, dependency rules, package and namespace, visibility, Hilt, time, screens and navigation. Module structure specifically: [docs/modularization.md](docs/modularization.md).
- [Screens](docs/screens.md) and [view models](docs/viewmodels.md) — the renderer and view model pattern, presentable state, formatting, and navigation.
- [Domain vocabulary](GLOSSARY.md) — the canonical terms code and docs use. Prefer the defined term over its `_Avoid_` alternatives, and add a new term there instead of inventing a synonym.
- [Security](docs/security.md) — credentials, permissions, and the data that leaves the device.

A change is also finished only when `./gradlew check` is green: it runs the tests, ktlint, `checkModuleDependencies` and `buildHealth` (the last two are explained in [docs/architecture.md](docs/architecture.md#dependency-rules)).
