---
name: architecture
description: Module architecture of the Skylight Android app — app/core/lib/feature layers, dependency rules, DI wiring, visibility convention, and how to add a module. Use when adding or moving a module, deciding where code belongs, wiring a dependency between modules, or adding a screen.
---

# Skylight architecture

A multi-module Gradle build. Every module is declared in `settings.gradle.kts` and has one of four roles:

| Module | Role | May depend on |
|---|---|---|
| `:app` | Composition root: `Application`, `MainActivity`, DI bootstrapping, wiring features together | everything |
| `:core` | Shared foundation: `ScreenViewModelComponent`, DI scopes and qualifiers (`@Io`, `@Main`, `@Global`…), common entities and service interfaces | external libraries only |
| `:lib:*` | Reusable capabilities with no UI flow of their own: data sources (`kpindex`, `weather`, `location`), infrastructure (`okhttp`, `navigation`, `scopedservice`), UI toolkit (`ui`, `ui-compose`) | `:core`, other `:lib:*` |
| `:feature:*` | A user-facing slice: one or more screens, or a background behaviour (`background`) | `:core`, `:lib:*` |

Dependency rules, all currently held:

- A `lib` never depends on a `feature`.
- A `feature` never depends on another `feature`. Cross-feature navigation goes through `lib:navigation`: features reference destinations via the `Screens` interface, and `:app` supplies the implementation (`app/.../navigation/DefaultScreens.kt`).
- Only `:app` sees every module; it is where features meet.
- `:core` exposes common libraries (compose BOM, coroutines, arrow, Hilt runtime, datetime) with `api`, so other modules get them by depending on `:core`.

Choosing a home for new code: something a feature needs that another feature could also reuse → `lib`. A screen or end-user behaviour → `feature`. Glue that needs to know about several features → `app`.

## Package and namespace

Package and Android `namespace` mirror the module path: `:lib:kpindex` → `se.gustavkarlsson.skylight.android.lib.kpindex`, `:feature:about` → `se.gustavkarlsson.skylight.android.feature.about`. Sources live under `src/main/java/`.

## Visibility convention

Every module except `:app` uses Kotlin explicit API mode (`explicitApi()`, set in the root `build.gradle.kts`), so each declaration states its visibility, and that visibility says whether it is part of the module's API:

- `public` = the module's API, consumed by other modules: its exposed interfaces and models (e.g. `KpIndexProvider`, `KpIndex`).
- `internal` = implementation detail: implementations (`internal class StoreKpIndexProvider`), Hilt modules (`internal object KpIndexModule`) and entry points.

Give a new declaration the narrowest visibility that compiles: `private` if only its file or class uses it, `internal` if only its module does, `public` only when another module needs it. The compiler forces you to write a modifier, but choosing a narrow one still relies on review. `:app` has no consumers, so its visibility carries no API meaning (its classes are `internal` anyway).

## Dependency injection (Hilt)

DI uses [Hilt](https://dagger.dev/hilt/) with KSP. Every module that declares bindings applies `alias(libs.plugins.ksp)` and `ksp(libs.hilt.compiler)`; `:core` exposes `hilt-android` with `api`. Only `:app` applies the Hilt Gradle plugin (`@HiltAndroidApp` on `Skylight`, `@AndroidEntryPoint` on `MainActivity`).

- Each module has one `internal` `@Module @InstallIn(SingletonComponent::class)` named `<Name>Module` (`KpIndexModule`). Bind implementations with `@Binds`; use `@Provides` (in an `object` or a `companion object`) for anything that needs construction code. Classes use `@Inject constructor(...)`.
- Bindings that must be shared (clients, stores, repositories with state) use `@Singleton`; the rest stay unscoped. Inject the application context as `@ApplicationContext context: Context`.
- Kotlin function types and `Set`s in injected parameters need `@JvmSuppressWildcards` (`getLocale: @JvmSuppressWildcards () -> Locale`, `Set<@JvmSuppressWildcards NavigationOverride>`), or Dagger sees a wildcard type and reports a missing binding.
- Code Hilt does not create (Compose screens, the WorkManager worker, top-level helpers) reaches the graph through an `internal` `@EntryPoint` and `EntryPointAccessors.fromApplication(context)`. `lib:navigation` offers `Context.navigator` and `Context.screens`; `lib:scopedservice` offers `Context.serviceCatalog`. Entry point getter names must be unique across the app, because one generated component implements them all.
- Screen view models live in `ScreenViewModelComponent` (`:core`), a child of `SingletonComponent` scoped with `@ViewModelScope` and built once per view model. A feature declares `@EntryPoint @InstallIn(ScreenViewModelComponent::class) internal interface <Name>ViewModelEntryPoint { val <name>ViewModel: <Name>ViewModel }` and creates it with `activity.getOrRegisterService(id, tag) { activity.createViewModelEntryPoint<<Name>ViewModelEntryPoint>().<name>ViewModel }`. View-model-scoped bindings go in a module installed in `ScreenViewModelComponent` (`MainViewModelModule`).
- A module that must run code at app start contributes a `ModuleStarter` (from `:core`) with `@IntoSet`; `Skylight` starts them all.
- `:app`'s `AppModule` provides what only the app knows: `@VersionCode`, `@VersionName`, the activity class and `Screens`.

## Screens and navigation

A screen is a `@Parcelize` object or class implementing `lib.navigation.Screen` with a `Screen.Type` and a composable `Content`. To make a screen reachable from other features: add a `Screen.Type` entry, a property on the `Screens` interface in `lib:navigation`, and its implementation in `DefaultScreens` in `:app`. Flows that intercept navigation (e.g. intro, Google Play services check) contribute a `NavigationOverride` with `@Binds @IntoSet` in their own module.

## Adding a module

1. Add it to the `include(...)` list in `settings.gradle.kts`, in its `lib` or `feature` group.
2. Create `<group>/<name>/build.gradle.kts` modelled on a sibling (`lib/kpindex/build.gradle.kts` for a lib, `feature/about/build.gradle.kts` for a feature):
   - plugin `com.android.library` (plus `ksp` with `ksp(libs.hilt.compiler)` if it declares bindings, and `compose.compiler` / `kotlin("plugin.parcelize")` if needed);
   - `android { commonConfig(); namespace = "se.gustavkarlsson.skylight.android.<group>.<name>" }`, adding `composeConfig()` for Compose. Both helpers live in `buildSrc/src/main/java/` and hold the shared SDK, test and packaging config — put cross-module Android config there rather than in each module;
   - `implementation(project(":core"))` plus the libs it needs. Libraries come from the version catalog `gradle/libs.versions.toml`.
3. Add `src/main/AndroidManifest.xml` and code under the namespace package.
4. Add `implementation(project(":<group>:<name>"))` to `app/build.gradle.kts` (and to any other module that uses it), then add any screens to `DefaultScreens`. Its Hilt module is picked up automatically once `:app` depends on it.

Done when `./gradlew check` passes (also what CI runs; it includes ktlint).
