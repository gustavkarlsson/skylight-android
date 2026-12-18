# Debug tools

The debug menu (`:feature:debugmenu:impl`) lets a developer see how the UI behaves in states that are hard to reach with real data, by overriding services owned by other modules. `:app` depends on it with `debugImplementation`, so none of its code ships in release builds.

The debug menu can't replace another module's bindings: Dagger rejects a second binding for the same type, and the real implementations are `internal` to their modules. Instead, each module it reaches into leaves a seam: an optional Hilt binding that is empty in release and that the debug menu fills in debug builds. New debug tools use one of the two seams below.

## `RootOverlay`: drawing above the app

`RootOverlay` (`:core:ui-compose`) is a composable drawn above the app content at the composition root.

- `:app`'s `OverlayModule` declares `@BindsOptionalOf RootOverlay`, installed in `ActivityRetainedComponent`.
- `MainActivity` injects `Optional<RootOverlay>` and calls `Content()` when one is present.
- The debug menu binds `DebugMenuOverlay` to it with `@Binds` in its `ActivityRetainedComponent` module.

## `Decorator<T>`: wrapping a service

`Decorator<T>` (`:core:common`) wraps a service owned by another module:

```kotlin
fun interface Decorator<T> { fun decorate(real: T): T }
```

The module that owns the service declares an optional binding next to its provider, and applies the decorator if one is bound:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
internal abstract class KpIndexModule {
    @BindsOptionalOf
    abstract fun kpIndexProviderDecorator(): Decorator<KpIndexProvider>

    companion object {
        @Provides
        @Singleton
        fun kpIndexProvider(
            // ...
            decorator: Optional<Decorator<KpIndexProvider>>,
        ): KpIndexProvider {
            val real = StoreKpIndexProvider(store = store)
            return decorator.map { it.decorate(real) }.orElse(real)
        }
    }
}
```

- The real service is built exactly as without the seam, and the provider keeps its scope (`Time` stays unscoped: decorators are cheap).
- The seam sits at the service level, above any cache, polling or retry. The overrides exist to test the UI; the services have their own unit tests.
- A debug-only module binds the decorator in `SingletonComponent`: `@Binds fun kpIndexProviderDecorator(impl: FakeKpIndexDecorator): Decorator<KpIndexProvider>`. That module can then wrap the service app-wide, including from background work.
- A decorator must observe its override state and re-emit when it changes, so a change shows immediately with no cache clearing or reboot.

Services with a seam:

| Module | Service |
|---|---|
| `core:time:impl` | `Time` |
| `core:location:impl` | `LocationProvider` |
| `service:kpindex:impl` | `KpIndexProvider`, `KpIndexForecastProvider` |
| `service:weather:impl` | `WeatherProvider`, `WeatherForecastProvider` |
| `service:places:impl` | `PlacesRepository` |
| `service:geocoder:impl` | `Geocoder` |
| `service:reversegeocoder:impl` | `ReverseGeocoder` |

To add one, follow the same pattern in the owning module's `<Name>Module`, and add a row here.

## Overrides

Each override has a row in the debug menu. Its state is a `@Singleton` held in memory only, so it resets on process death; the decorator and the menu's view model both inject it.

| Override | Service | State | Behavior |
|---|---|---|---|
| Time | `Time` | `TimeOverride` | Freezes the clock at a picked date and time in the device zone. `nowFlow` emits the frozen instant immediately on every change, then keeps ticking it. |
| My location | `LocationProvider` | `LocationOverride` | **Real**, **Slow** or **Failing**. Slow: `get()` returns the real result after 7 s; `stream()` emits `Loading` for 7 s, then the real stream's latest value and every update after it; it stays subscribed to the real stream throughout, so location updates don't stop and restart. Failing: both give `LocationError.Unknown`. `stream()` re-emits on every change. Permission and location-services-disabled states aren't covered: system settings already trigger them. |

To add one, put its state, decorator and `SingletonComponent` module in a package of `:feature:debugmenu:impl`, add its row to the menu, and add a row here.

## Rejected alternatives

- **`src/debug` source sets in each `impl` module**: this spreads debug code across many modules, instead of keeping it in the debug menu.
- **Hilt module replacement**: `@TestInstallIn` and `@UninstallModules` only work in tests. And because the real implementations are `internal`, a replacement module couldn't wrap them anyway.
- **Transport-level fakes**, such as OkHttp interceptors: they sit below the caches and polling, so a change doesn't show until the next fetch. Each service also has its own transport: Mapbox brings its own HTTP client, and reverse geocoding uses the platform `Geocoder`.
