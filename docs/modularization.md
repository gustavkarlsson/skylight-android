# Modularization

How Skylight's code is cut into Gradle modules, and why. The layers these modules sit in, and the rules for what may depend on what, are in [architecture.md](architecture.md).

The structure follows the one Square and Cash App use (Ralf Wondratschek's [*Android at Scale @Square*](https://speakerdeck.com/vrallev/android-at-scale-at-square), Cash App's [*Android Architecture for the Rocketship*](https://code.cash.app/android-architecture-for-the-rocketship-part1-modularisation)): a component's public interface and its implementation live in separate modules, and only the app module sees the implementations.

## Goals

1. **Fast builds.** Many small modules build in parallel and come from the build cache.
2. **Faster rebuilds after an isolated change.** A change inside an `impl` recompiles that module and `:app`, nothing else.
3. **Cohesive, loosely coupled modules.** Modules know each other only through `api` modules.
4. **A clear home for every piece of code**, per this document.

## Module types

A module's type is given by the last segment of its path, and each type has a convention plugin in `build-logic/` that configures it.

| Type | Path | Plugin | Contains | Who may depend on it |
|---|---|---|---|---|
| api | `…:<name>:api` | `skylight.api` | The component's public interfaces and models. No DI and no implementation. | Anyone the [layer rules](architecture.md#dependency-rules) allow |
| impl | `…:<name>:impl` | `skylight.impl` | The implementation, all `internal`, and its Hilt module. | Only `:app` |
| fake | `…:<name>:fake` | `skylight.fake` | Test doubles implementing the api. Created when a test first needs one. | Only test source sets |
| library | `…:<name>` | `skylight.library` | Code that is all public API: toolkits, base classes, shared models. | Anyone the layer rules allow |
| app | `:app` | `skylight.app` | The composition root. | Nobody |

Add-on plugins: `skylight.compose` enables Jetpack Compose. `skylight.hilt` adds Hilt to a library module that declares bindings (`skylight.impl` includes it).

### Choosing a type: the split rule

**A component is split into `api` and `impl` when it has an `internal` implementation of a `public` interface.** That seam is what makes the split pay off: consumers compile against the interface, and the implementation can change without them noticing.

- Split: `service:weather` (`WeatherProvider` implemented by `StoreWeatherProvider`), `core:time` (`Time` implemented by `SystemTime`), every feature with a screen others navigate to.
- **Library**: no implementation hides behind an interface. `core:common` (scopes, qualifiers, logging; its Hilt module only provides framework values), `core:ui` (shared resources such as the app logo), `core:ui-compose` (theme and shared composables), `service:chance` (`Chance`, `TriggerLevel`, the evaluator and formatter interfaces shared by every factor service).
- **impl only**: the component has nothing public, only bindings. `core:okhttp` provides the app's `OkHttpClient` (consumers use the type from the OkHttp library); `feature:background` contributes a worker and a `ModuleStarter`; `feature:intro` and `feature:googleplayservices` have screens only they navigate to. An `api` module exists only when something is public.

Shared models that several `api` modules need go into a small library module rather than into one of those `api` modules (`service:chance`). A chain of `api` modules depending on each other forces them to build one after another, and makes a change at the bottom of the chain recompile everything above it.

## Why this makes builds fast

Kotlin and Gradle skip recompiling a module when the ABI (the public signatures) of its dependencies did not change. Kotlin `internal` declarations are part of a module's ABI, though, because they are public in bytecode. Before the split, changing an implementation detail of `lib:weather` recompiled `lib:aurora`, `feature:main`, `feature:background` and `:app`.

Now:

| Change | Recompiles |
|---|---|
| Inside an `impl` (any change) | That `impl`, then `:app` (Hilt aggregation, dexing) |
| A public signature in an `api` | That `api`, its `impl`, and the modules that use the api |
| A library used everywhere (`core:common`) | Most of the build. Keep these small and stable. |

So most day-to-day work, which happens inside `impl` modules, rebuilds two modules. The `impl` modules do not depend on each other, so a clean build compiles them all in parallel.

Other build settings serving the same goals:

- The configuration cache is on (`gradle.properties`), so a repeated build skips configuration.
- Build logic lives in the included build `build-logic/` instead of `buildSrc`, so changing it does not invalidate every module's build cache entries.
- All Gradle plugins are loaded by the settings script, so adding or removing a version catalog entry does not invalidate every task's build cache entry (a Gradle issue, see [gradle-plugins.md](gradle-plugins.md)). The cost is that changing convention plugin code now does.
- Each build file declares exactly the dependencies its module uses (enforced by `buildHealth`, see [architecture.md](architecture.md#dependency-rules)), so a module is not recompiled for a dependency it never touches.

## Adding a module

1. Pick the layer ([architecture.md](architecture.md#layers)) and the type (the split rule above).
2. Add the module path to `include(...)` in `settings.gradle.kts`, in its layer's group.
3. Create `<path>/build.gradle.kts` with the type's convention plugin, any add-ons, and the dependencies:

   ```kotlin
   plugins {
       id("skylight.impl")
       id("skylight.compose") // if it has Compose UI
   }

   dependencies {
       implementation(project(":service:weather:api"))
       implementation(libs.kotlinx.coroutines.core)
   }
   ```

   Libraries come from the version catalog `gradle/libs.versions.toml`. Shared Android configuration belongs in `build-logic/`, not in the module's build file. Apply other Gradle plugins by id without a version, such as `id("org.jetbrains.kotlin.plugin.parcelize")`, never with `alias(libs.plugins.…)` ([gradle-plugins.md](gradle-plugins.md)).
4. Put code under `src/main/java/` in the package matching the path ([architecture.md](architecture.md#package-and-namespace)). An `impl` module gets a Hilt module named `<Name>Module`.
5. For an `impl` module, add `implementation(project("<path>"))` to `app/build.gradle.kts`; that is how its bindings reach the app.
6. Run `./gradlew check`. If `buildHealth` fails, `./gradlew fixDependencies` corrects the dependency declarations.

## Measuring build speed

[gradle-profiler](https://github.com/gradle/gradle-profiler) scenarios are in `gradle/profiler/build-speed.scenarios`: a clean build, a change inside an `impl` with and without an ABI change, an `api` change, a `core:common` change, and a feature UI change. Each has a `baseline_` twin with the source paths from before the api/impl split (commit `827224d6`).

Run them on an otherwise idle machine:

```sh
gradle-profiler --benchmark --project-dir . --scenario-file gradle/profiler/build-speed.scenarios
```

To compare with the old layout, check out `827224d6` in a separate worktree and run the `baseline_*` scenarios there, pointing `--scenario-file` at this branch's file:

```sh
gradle-profiler --benchmark --project-dir ../skylight-baseline \
  --scenario-file gradle/profiler/build-speed.scenarios \
  baseline_clean_build baseline_impl_change baseline_impl_abi_change \
  baseline_api_change baseline_core_change baseline_feature_ui_change
```
