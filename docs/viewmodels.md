# View models

How a screen's view model is written. What a *screen* is — its key, renderer, and Hilt binding — is in [screens.md](screens.md). Domain terms are defined in [GLOSSARY.md](GLOSSARY.md).

## The contract

The view model **prepares presentable state**, and the renderer is a **dumb wiring layer**:

- The view model owns **formatting** and **navigation**. Everything the renderer shows is already a display value (a `TextRef`, a `Boolean`, a list), never a raw value that needs formatting.
- The view state holds what the renderer needs and nothing redundant. A domain value may reach the renderer when the renderer uses it as it is, such as a value it hands back to a callback (`onTriggerLevelChanged: (TriggerLevel) -> Unit`, with each option carrying its `TriggerLevel`). It may not reach the renderer when the renderer would derive something from it, such as a label, a colour or a visibility.
- The renderer owns nothing but **wiring**: it obtains the view model, collects its state, and forwards every user action — navigation included — to the view model. It holds no state, builds no user-facing strings, and contains no business logic.

A renderer that decides *what* to show or *where* to navigate is doing the view model's job.

## Two shapes

Pick the shape by the screen's complexity. Both expose presentable state as a `StateFlow<ViewState>`, and both put every user action on the view state as a callback (see [Callbacks](#callbacks)). The shapes differ only in how the state is produced, never in how the renderer calls back.

### Thin view model

For a screen whose state is a straightforward mapping of one or two injected sources. No `Store`; the view model maps a repository stream to `ViewState`:

- `SettingsViewModel` maps `settingsRepository.stream()` to `ViewState`, then `stateIn(viewModelScope, SharingStarted.WhileSubscribed(), ViewState.INITIAL)`.
- `AboutViewModel` exposes a plain `ViewState` (version, build flag, callbacks) — no `StateFlow`, because nothing changes.

### Store-backed view model

For a screen with substantial state and side effects (`main`). The state machine lives in a `Store<State>` (the `conveyor` library):

- `MainViewModel` takes `Store<State>` and `Navigator`. `init` starts the store and may trigger navigation once a ready state arrives; `state` is `store.state.mapState { buildViewState(it) }`, where a private `buildViewState` turns `State` into presentable `ViewState`, attaching the view model's callbacks.

`State` is the domain state machine, unit-tested under `viewmodel/`. The `State → ViewState` mapping is the view model's job, and its formatting is factored into small, unit-tested formatters (see [Presentable state](#presentable-state)).

When the mapping is large, factor it into a separate, injected mapper the view model delegates to. The mapper is a pure function of `State` and the view model's callbacks, unit-tested in isolation — no `Store`, no coroutines — while the view model stays a thin wrapper that starts the store and supplies the callbacks. `MainViewStateMapper` in `main` is the example.

## Presentable state

- `ViewState` is an `internal` data class or sealed interface in the `impl` module. A view state type that carries a callback is `@Immutable` (see [Callbacks](#callbacks)).
- Every user-facing string is a `TextRef` (`com.ioki.textref`), built with `TextRef.stringRes(...)`, `TextRef.string(...)`, or `TextRef.pluralsRes(...)` — never a `String` the renderer would assemble or format. The renderer resolves it with `textRef(...)` (see [screens.md](screens.md)).
- Where formatting is non-trivial, put it in a small, unit-tested formatter the view model uses: `TriggerLevel.shortText`, `TimeLabelFormatter`, `FactorOutlookFormatter`.

## Callbacks

Every user action is a callback on the view state, not a method the renderer calls. The renderer reads callbacks off the state and passes them down; it never reaches into the view model.

- Name a callback `onX` and type it as a function on `ViewState` (or a nested view-state type): `SettingsViewState.onTriggerLevelChanged: (TriggerLevel) -> Unit`, `TimeSliderState.onSelectEarlier: (() -> Unit)?`.
- Implement a callback as a `private fun` and assign it as a function reference (`::onX`) when the view state is built — never write its body inline in the state mapping:

  ```kotlin
  private fun onTriggerLevelChanged(triggerLevel: TriggerLevel) {
      viewModelScope.launch { settingsRepository.setNotificationTriggerLevel(triggerLevel) }
  }
  ```

- If a callback needs the current state, it reads it when invoked (the store's state, or a current value), not from a captured snapshot.
- `null` means the action is **not applicable** (for example the time slider's "earlier" button at the first time), not "disabled". There is no inert/no-op callback; a preview that needs one passes `{}`.
- What a callback does is the view model's business: repository writes, store mutations, and navigation all happen here.

### Stability

A view state that carries a callback (a function-typed property) is inferred **unstable** by the Compose compiler, so it is compared by reference (`===`) and recomposes on every freshly built instance — even when the callback's identity is stable. Mark every view state type that carries a callback `@Immutable` so Compose compares it by value (`==`) and skips unchanged instances:

```kotlin
@Immutable
internal data class ViewState(
    val versionName: String,
    val onBackClicked: () -> Unit,
)
```

- Annotate the sealed interfaces (`ViewState`, `ContentState`) **and** every nested data class that carries a callback (`Ready`, `UseDialog`, `UseAppSettings`, `PlaceSelected`, `BannerData`, `TimeSliderState`).
- An inline lambda (`onBackClicked = { … }`) must not be used even with `@Immutable`: it is a fresh, unequal instance on every mapping, so it still recomposes.
- Function references allocate a new object per mapping, but two references to the same `private fun` compare `==`, so they skip — there is no need to cache a callback in a `private val`.
- A view state that holds a freshly built `List` is unstable too, and `@Immutable` makes Compose compare the list element by element. Our lists are small (a handful of factors, a short timeline), so annotating them is fine.

## Navigation

The view model owns navigation, so navigation decisions are testable and the renderer stays dumb:

- Inject `Navigator` (`:core:navigation:api`) into the view model and trigger `goTo`/`closeScreen`/`setBackstack` from `init` or from a callback.
- A navigation rule that is more than a one-liner is a pure function in the `viewmodel/` package, unit-tested: `shouldOpenPlaceSelectOnStart(...)` and `Navigator.openPlaceSelect()` in `main`.

`Navigator` is `@ActivityRetainedScoped`; `ViewModelComponent` is a child of `ActivityRetainedComponent`, so view models may inject it, but singletons and background work may not (see [architecture.md](architecture.md)).

## Lifecycle and Hilt

- `@HiltViewModel internal class <Name>ViewModel @Inject constructor(..., @VM scope: CoroutineScope) : ViewModel(scope)`. Every view model takes the `@VM` scope (`:core:common`) as a plain constructor parameter named `scope` (not a `val`) and passes it to the `ViewModel` constructor, which makes it the view model's `viewModelScope` and cancels it when the view model is cleared. Use `viewModelScope` for coroutines, and `stateIn(..., SharingStarted.WhileSubscribed(), initial)` so the flow runs only while the screen is shown.
- In production the `@VM` binding is `@ViewModelScoped` with `SupervisorJob() + Dispatchers.Main.immediate`, like the default `viewModelScope`. A test passes `runTest`'s `backgroundScope` instead, so it needs no `Dispatchers.setMain` (`SettingsViewModelTest`).
- Bindings shared within one view model go in a module installed in `ViewModelComponent` and scoped `@ViewModelScoped` (`MainViewModelModule`).
- To pass screen arguments to a view model, use assisted injection — the mechanism is documented in [architecture.md](architecture.md). `GooglePlayServicesViewModel` and `IntroViewModel` use it to receive their screen's `target`.
