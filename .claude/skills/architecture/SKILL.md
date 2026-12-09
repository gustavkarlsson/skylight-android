---
name: architecture
description: Module architecture of the Skylight Android app — app/core/lib/feature layers, dependency rules, DI wiring, visibility convention, and how to add a module. Use when adding or moving a module, deciding where code belongs, wiring a dependency between modules, or adding a screen.
---

# Skylight architecture

A multi-module Gradle build. Every module is declared in `settings.gradle.kts` and has one of four roles:

| Module | Role | May depend on |
|---|---|---|
| `:app` | Composition root: `Application`, `MainActivity`, DI bootstrapping, wiring features together | everything |
| `:core` | Shared foundation: `CoreComponent`, DI scopes and qualifiers (`@Io`, `@Main`, `@Global`…), common entities and service interfaces | external libraries only |
| `:lib:*` | Reusable capabilities with no UI flow of their own: data sources (`kpindex`, `weather`, `location`), infrastructure (`okhttp`, `navigation`, `scopedservice`), UI toolkit (`ui`, `ui-compose`) | `:core`, other `:lib:*` |
| `:feature:*` | A user-facing slice: one or more screens, or a background behaviour (`background`) | `:core`, `:lib:*` |

Dependency rules, all currently held:

- A `lib` never depends on a `feature`.
- A `feature` never depends on another `feature`. Cross-feature navigation goes through `lib:navigation`: features reference destinations via the `Screens` interface, and `:app` supplies the implementation (`app/.../navigation/DefaultScreens.kt`).
- Only `:app` sees every module; it is where features meet.
- `:core` exposes common libraries (compose BOM, coroutines, arrow, kotlin-inject runtime, datetime) with `api`, so other modules get them by depending on `:core`.

Choosing a home for new code: something a feature needs that another feature could also reuse → `lib`. A screen or end-user behaviour → `feature`. Glue that needs to know about several features → `app`.

## Package and namespace

Package and Android `namespace` mirror the module path: `:lib:kpindex` → `se.gustavkarlsson.skylight.android.lib.kpindex`, `:feature:about` → `se.gustavkarlsson.skylight.android.feature.about`. Sources live under `src/main/java/`.

## Visibility convention

Every module except `:app` uses Kotlin explicit API mode (`explicitApi()`, set in the root `build.gradle.kts`), so each declaration states its visibility, and that visibility says whether it is part of the module's API:

- `public` = the module's API, consumed by other modules: the component, its exposed interfaces and models (e.g. `KpIndexProvider`, `KpIndex`).
- `internal` = implementation detail: implementations (`internal class StoreKpIndexProvider`), `@Provides` functions, component constructors (`public abstract class KpIndexComponent internal constructor(...)`), and the component's dependency properties.

Give a new declaration the narrowest visibility that compiles: `private` if only its file or class uses it, `internal` if only its module does, `public` only when another module needs it. The compiler forces you to write a modifier, but choosing a narrow one still relies on review. `:app` has no consumers, so its visibility carries no API meaning (its classes are `internal` anyway).

## Dependency injection (kotlin-inject)

DI uses [kotlin-inject](https://github.com/evant/kotlin-inject) with KSP; each module that declares components applies `alias(libs.plugins.ksp)` and `ksp(libs.kotlin.inject.compiler)`.

- Each module has one `@Component` named `<Name>Component` with its own `@Scope` annotation (`KpIndexComponent` + `@KpIndexScope`). Dependencies on other modules are constructor parameters annotated `@Component` (`@Component internal val coreComponent: CoreComponent`).
- The singleton lives in a `companion object { val instance = <Name>Component::class.create(...) }`, built from the other components' `instance`s. Exceptions whose inputs come from `:app` (`CoreComponent`, `NavigationComponent`) use `lateinit var instance`, assigned in `app/.../initializers/InitDependencies.kt`.
- Expose bindings for other modules as abstract properties (`abstract val kpIndexProvider: KpIndexProvider`) or `@get:Provides` properties.
- Screens get a short-lived `<Name>ViewModelComponent` scoped with `@ViewModelScope` and built per use (`AboutViewModelComponent.build().viewModel`), registered through `getOrRegisterService` from `lib:ui`.
- A module that must run code at app start exposes a `ModuleStarter` (from `:core`) and is added to the list in `app/.../initializers/StartModules.kt`.

## Screens and navigation

A screen is a `@Parcelize` object or class implementing `lib.navigation.Screen` with a `Screen.Type` and a composable `Content`. To make a screen reachable from other features: add a `Screen.Type` entry, a property on the `Screens` interface in `lib:navigation`, and its implementation in `DefaultScreens` in `:app`. Flows that intercept navigation (e.g. intro, Google Play services check) contribute a `NavigationOverride` registered in `InitDependencies.kt`.

## Adding a module

1. Add it to the `include(...)` list in `settings.gradle.kts`, in its `lib` or `feature` group.
2. Create `<group>/<name>/build.gradle.kts` modelled on a sibling (`lib/kpindex/build.gradle.kts` for a lib, `feature/about/build.gradle.kts` for a feature):
   - plugin `com.android.library` (plus `ksp`, and `compose.compiler` / `kotlin("plugin.parcelize")` if needed);
   - `android { commonConfig(); namespace = "se.gustavkarlsson.skylight.android.<group>.<name>" }`, adding `composeConfig()` for Compose. Both helpers live in `buildSrc/src/main/java/` and hold the shared SDK, test and packaging config — put cross-module Android config there rather than in each module;
   - `implementation(project(":core"))` plus the libs it needs. Libraries come from the version catalog `gradle/libs.versions.toml`.
3. Add `src/main/AndroidManifest.xml` and code under the namespace package.
4. Add `implementation(project(":<group>:<name>"))` to `app/build.gradle.kts` (and to any other module that uses it), then wire its component/screens/starters in `:app` as above.

Done when `./gradlew check` passes (also what CI runs; it includes ktlint).
