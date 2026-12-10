---
name: architecture
description: Module architecture of the Skylight Android app — core/service/feature layers, api/impl/library module types, dependency rules, Hilt wiring, screens and navigation. Use when adding or moving a module, deciding where code belongs, wiring a dependency between modules, or adding a screen.
---

# Skylight architecture

Read the docs first; they are the source of truth:

- [`docs/architecture.md`](../../../docs/architecture.md): layers, dependency rules, packages, visibility, Hilt, screens and navigation.
- [`docs/modularization.md`](../../../docs/modularization.md): module types, the split rule, adding a module, build speed.
- [`docs/gradle-plugins.md`](../../../docs/gradle-plugins.md): why all Gradle plugins load from the settings script (a build cache workaround), the rules it imposes, and how to remove it.

## Checklist

Before you finish a change that touches module structure:

1. Every new declaration sits in the module the split rule and the layer table assign it, with the narrowest visibility that compiles.
2. New code consumes other components through their `api` modules; only `:app` depends on an `impl`.
3. A new `impl` module is in `settings.gradle.kts` and in `app/build.gradle.kts`, and has a `<Name>Module`.
4. A new screen has its key (a data class ending with `override val screenId: ScreenId = ScreenId.generate()`) in the feature's `api` (or `internal` in the `impl` if only that feature navigates to it) and a `ScreenRenderer<KeyType>` bound as `ScreenRenderer<*>` with `@IntoMap @ClassKey`. Its view model is a `@HiltViewModel`, obtained in the renderer with `hiltViewModel()`.
5. Gradle plugins are applied with `id("…")` and no version, never `alias(libs.plugins.…)`. A new plugin is in `[plugins]` in `libs.versions.toml` and in the plugin list in `build-logic/convention/build.gradle.kts`.
6. `./gradlew check` passes. It covers tests, ktlint, `checkModuleDependencies` and `buildHealth`. When `buildHealth` fails, run `./gradlew fixDependencies` and review the edited build files.

If a build fails with KSP's `Number of loaded files in snapshots differs`, it hit a KSP incremental-processing bug after a module's classpath changed: run `./gradlew :<module>:clean` for the module it names and build again.
