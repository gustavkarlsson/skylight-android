# Architecture

Skylight is a multi-module Gradle build. This document covers the layers modules live in, how they are wired together at runtime (Hilt, navigation), and the conventions code follows. How a module is split into `api`/`impl`, and how to add one, is in [modularization.md](modularization.md).

## Layers

Every module except `:app` belongs to one of three layers, given by the first segment of its path.

| Layer | Holds | Examples |
|---|---|---|
| `core/*` | Domain-neutral building blocks: things any Android app could use. | `common` (qualifiers, logging, `Loadable`), `navigation`, `ui`, `ui-compose`, `location`, `permissions`, `time`, `okhttp`, `runversion` |
| `service/*` | Skylight's domain data: the aurora factors, places and settings. | `chance`, `aurora`, `darkness`, `geomaglocation`, `kpindex`, `weather`, `geocoder`, `reversegeocoder`, `places`, `settings` |
| `feature/*` | User-facing slices: screens, or a background behaviour. | `main`, `settings`, `about`, `intro`, `privacypolicy`, `googleplayservices`, `background` |
| `:app` | The composition root: `Application`, `MainActivity`, the start screen, and the dependency on every `impl` module. | |

Choosing a layer for new code: if another Android app could use it unchanged, it is `core`. If it is Skylight data or logic with no UI flow of its own, it is `service`. If it is a screen or something the user experiences, it is `feature`. Glue that must know about several features belongs in `:app`.

## Dependency rules

Dependencies point down the layers (`feature` → `service` → `core`) or sideways within a layer, through `api` modules:

| From | May depend on |
|---|---|
| `core/*` | other `core/*` modules |
| `service/*` | `core/*`, other `service/*` modules |
| `feature/*:impl` | `core/*`, `service/*`, other features' `api` modules |
| `feature/*:api` | `:core:navigation:api` only (a feature api holds only destination keys) |
| `:app` | everything |

On top of that, whatever the layer:

- Only `:app` depends on an `impl` module. Everyone else depends on the `api`.
- `fake` modules are used only by test source sets.

These rules are enforced: every module has a `checkModuleDependencies` task (part of `./gradlew check`) that fails on a violation. The rules live in `build-logic/convention/src/main/kotlin/ModuleRules.kt`; change the table above and that file together.

`./gradlew check` also runs the [Dependency Analysis Gradle Plugin](https://github.com/autonomousapps/dependency-analysis-gradle-plugin) (`buildHealth`), which fails when a module declares a dependency it does not use, uses one it does not declare, or uses `api` where `implementation` would do. `./gradlew fixDependencies` applies its advice to the build files. Its configuration (bundles, exclusions) is in the root `build.gradle.kts`.

## Package and namespace

A module's Kotlin package and Android `namespace` mirror its path: `:service:weather:impl` → `se.gustavkarlsson.skylight.android.service.weather.impl`, `:core:ui-compose` → `…core.ui.compose`. An `api` module drops the `api` segment: `:service:weather:api` → `…service.weather`. The convention plugins set the namespace from the path, so build files do not declare it. Sources live under `src/main/java/`.

One exception: `NotifyWorker` in `:feature:background:impl` keeps its old package (`…feature.background.scheduling`), because WorkManager stores the worker's class name in its database for already-scheduled work.

## Visibility

Every module except `:app` uses Kotlin explicit API mode, so each declaration states its visibility:

- In an `api` or library module, `public` declarations are the module's API. Keep a declaration `internal` or `private` only when nothing outside the module needs it.
- In an `impl` module, everything is `internal` or `private`. Nothing outside the module may compile against it.

An `internal` member of an `api` type is invisible to its own `impl` module. When the implementation needs it, either make it `public` (if it is genuinely part of the API) or move the logic into the `impl` (as `core:permissions` does with the Android permission strings).

## Time

Current time and the user's time zone come from `core:time`'s `Time` (`now()` and `timeZone()`), injected as a dependency. Do not use `TimeZone.getDefault()` or `TimeZone.setDefault()`: `Time` is the single source of "now" and the seam that makes time-dependent code testable.

## Dependency injection (Hilt)

DI uses [Hilt](https://dagger.dev/hilt/) with KSP. The `skylight.impl` convention plugin (and `skylight.hilt`, for a library module that declares bindings) adds KSP, `hilt-android` and `hilt-compiler`. Only `:app` applies the Hilt Gradle plugin (`@HiltAndroidApp` on `Skylight`, `@AndroidEntryPoint` on `MainActivity`).

- Each `impl` module has one `internal` `@Module @InstallIn(SingletonComponent::class)` named `<Name>Module` (`KpIndexModule`). It binds the `api`'s interfaces to the implementations with `@Binds`; use `@Provides` (in an `object` or a `companion object`) for anything that needs construction code. Classes use `@Inject constructor(...)`. Because `:app` depends on every `impl`, Hilt picks the module up with no further wiring. A feature module that binds screen renderers or `NavigationOverride`s installs in `ActivityRetainedComponent` instead (see [Screens and navigation](#screens-and-navigation)).
- Bindings that must be shared (clients, stores, repositories with state) use `@Singleton`; the rest stay unscoped. Inject the application context as `@ApplicationContext context: Context`.
- Kotlin function types, `Set`s and `Map`s in injected parameters need `@JvmSuppressWildcards` (`getLocale: @JvmSuppressWildcards () -> Locale`, `Set<@JvmSuppressWildcards NavigationOverride>`), or Dagger sees a wildcard type and reports a missing binding.
- Code Hilt does not create (the WorkManager worker, top-level helpers) reaches the graph through an `internal` `@EntryPoint` and `EntryPointAccessors.fromApplication(context)`. Entry points live in `impl` modules (an `api` module has no KSP). Entry point getter names must be unique across the app, because one generated component implements them all.
- Screen view models are Jetpack `ViewModel`s with `@HiltViewModel`; how to write one is in [viewmodels.md](viewmodels.md). Each Navigation 3 entry has its own `ViewModelStore`, so the view model survives configuration changes and is cleared when its entry is popped. Bindings shared within one view model go in a module installed in Hilt's `ViewModelComponent` and scoped `@ViewModelScoped` (`MainViewModelModule`).
- To pass screen arguments (fields of the screen key) to a view model, use assisted injection: `@HiltViewModel(assistedFactory = <Name>ViewModel.Factory::class)` on a class with an `@AssistedInject constructor(@Assisted screen: <Name>Screen, ...)` and a nested `@AssistedFactory interface Factory { fun create(screen: <Name>Screen): <Name>ViewModel }`, created in the renderer with `hiltViewModel<<Name>ViewModel, <Name>ViewModel.Factory> { it.create(screen) }`. No view model needs it yet. Assisted values are only available to the view model's constructor, not to other `ViewModelComponent` bindings.
- A module that must run code at app start contributes a `ModuleStarter` (from `:core:common`) with `@IntoSet`; `Skylight` starts them all.
- `:app`'s `AppModule` provides what only the app knows: `@VersionCode`, `@VersionName`, the activity class and the start `Screen`.

## Screens and navigation

Navigation runs on [Navigation 3](https://developer.android.com/guide/navigation/navigation-3). A screen is a destination key plus a renderer; how to write them is in [screens.md](screens.md), and how to write their view model is in [viewmodels.md](viewmodels.md).

`Navigator` (`:core:navigation:api`) owns the backstack: `backstack: StateFlow<List<Screen>>`, and `update { screens -> newScreens }` to change it. `goTo`, `closeScreen`, `closeScreenAndGoTo` and `setBackstack` are extensions built on `update`. Every update applies the `NavigationOverride`s, keeps only the last of consecutive screens of the same type (so a double-tapped `goTo` pushes once, with the latest arguments), and is ignored if it would empty the backstack. `DefaultNavigator` is `@ActivityRetainedScoped`: it survives configuration changes, but a relaunched activity starts from the default screen. So the `Navigator` binding, the screen renderers and the `NavigationOverride`s are installed in `ActivityRetainedComponent`, not `SingletonComponent`. Navigation lives in the view model (or, where a screen has no view model, whatever owns its presentable state), which injects `Navigator` (`ViewModelComponent` is a child of `ActivityRetainedComponent`); renderers do not inject `Navigator` — they forward navigation to the view model like any other user action. Singletons and background work cannot inject `Navigator`.

`:app`'s `NavigationHost` collects the backstack into a `NavDisplay`, which handles back and predictive back gestures (`onBack` calls `closeScreen()`) and builds each entry from its renderer. Its `rememberViewModelStoreNavEntryDecorator()` gives each entry its own `ViewModelStore`, keyed by the content key, and clears it once the entry has been popped, after its exit animation or back gesture has finished.

Flows that intercept navigation (the intro, the Google Play services check) contribute a `NavigationOverride` with `@Binds @IntoSet` in their own module, and recognise screens by type (`it is MainScreen`).

## Debug tools

The debug menu (`:feature:debugmenu:impl`) is a `debugImplementation` dependency of `:app`. Beyond registering its own screen, it reaches into other modules through the optional-binding seams in [debug-tools.md](debug-tools.md): `RootOverlay` for drawing above the app, and `Decorator<T>` for wrapping a service.
