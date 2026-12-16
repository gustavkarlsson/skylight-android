# View models

How a screen's view model is written. What a *screen* is — its key, renderer, and Hilt binding — is in [screens.md](screens.md). Domain terms are defined in [GLOSSARY.md](GLOSSARY.md).

## The contract

The view model **prepares presentable state**, and the renderer is a **dumb wiring layer**:

- The view model owns **formatting** and **navigation**. Everything the renderer shows is already a display value (a `TextRef`, a `Boolean`, a list), never a domain entity or a raw value that needs formatting.
- The renderer owns nothing but **wiring**: it obtains the view model, collects its state, and forwards every user action — navigation included — to the view model. It holds no state, builds no user-facing strings, and contains no business logic.

A renderer that decides *what* to show or *where* to navigate is doing the view model's job.

> **Debt to migrate:** the simple screens (`settings`, `about`) still trigger navigation (`navigator.goTo(AboutScreen())`, `navigator.closeScreen()`) from their renderers rather than their view models. This rule is absolute — migrate them.

## Two shapes

Pick the shape by the screen's complexity. Both expose presentable state as a `StateFlow<ViewState>`.

### Thin view model

For a screen whose state is a straightforward mapping of one or two injected sources. No `Store`; the view model maps a repository stream to `ViewState`:

- `SettingsViewModel` maps `settingsRepository.stream()` to `ViewState`, then `stateIn(viewModelScope, SharingStarted.WhileSubscribed(), ViewState.INITIAL)`, and exposes one `fun onX(...)` per user action.
- `AboutViewModel` just exposes injected values (`@VersionCode`, `@VersionName`) and a `BuildConfig` flag; it has no `StateFlow` because nothing changes.

### Store-backed view model

For a screen with substantial state, events, and side effects (`main`). The state machine lives in a `Store<State>` (the `conveyor` library) and is mapped to `ViewState`:

- `MainViewModel` takes `Store<State>`, a `StateToViewStateMapper`, an `EventHandler`, and `Navigator`. `init` starts the store and may trigger navigation once a ready state arrives; `state` is `store.state.mapState { mapper.map(it) }`; a single `onEvent(event: Event)` forwards to the handler.

The store-backed split, each in its own file under `viewmodel/` and unit-tested: `State` is the domain state machine; `StateToViewStateMapper` turns it into presentable `ViewState`; `EventHandler` performs the side effects each `Event` asks for.

## Presentable state

- `ViewState` is an `internal` data class or sealed interface in the `impl` module.
- Every user-facing string is a `TextRef` (`com.ioki.textref`), built with `TextRef.stringRes(...)`, `TextRef.string(...)`, or `TextRef.pluralsRes(...)` — never a `String` the renderer would assemble or format. The renderer resolves it with `textRef(...)` (see [screens.md](screens.md)).
- Where formatting is non-trivial, put it in a small, unit-tested formatter the view model or mapper uses: `TriggerLevel.shortText`, `TimeLabelFormatter`, `FactorOutlookFormatter`.

## Events

- Thin view models expose one `fun onX(...)` per action (`SettingsViewModel.onTriggerLevelChanged`).
- Store-backed view models expose one `onEvent(event: Event)` with a sealed `Event` hierarchy. `ViewState` may embed the `Event` a control should fire, so the renderer stays dumb: `TimeSliderState.selectEarlier: Event.SelectTime?`, which the renderer turns into `onEvent(it)`. Use `Event.Noop` where a control is shown but does nothing.

## Navigation

The view model owns navigation, so navigation decisions are testable and the renderer stays dumb:

- Inject `Navigator` (`:core:navigation:api`) into the view model and trigger `goTo`/`closeScreen`/`setBackstack` from `init` or from event handling.
- A navigation rule that is more than a one-liner is a pure function in the `viewmodel/` package, unit-tested: `shouldOpenPlaceSelectOnStart(...)` and `Navigator.openPlaceSelect()` in `main`.

`Navigator` is `@ActivityRetainedScoped`; `ViewModelComponent` is a child of `ActivityRetainedComponent`, so view models may inject it, but singletons and background work may not (see [architecture.md](architecture.md)).

## Lifecycle and Hilt

- `@HiltViewModel internal class <Name>ViewModel @Inject constructor(...) : ViewModel()`. Use `viewModelScope` for coroutines, and `stateIn(..., SharingStarted.WhileSubscribed(), initial)` so the flow runs only while the screen is shown.
- Bindings shared within one view model go in a module installed in `ViewModelComponent` and scoped `@ViewModelScoped` (`MainViewModelModule`).
- To pass screen arguments to a view model, use assisted injection — the mechanism is documented in [architecture.md](architecture.md); no view model needs it yet.
