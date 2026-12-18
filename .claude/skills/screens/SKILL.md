---
name: screens
description: Implement or change a screen or view model — the destination key, ScreenRenderer, @HiltViewModel, presentable ViewState, formatting, and navigation. Use when implementing, adding, or changing a screen, renderer, or view model.
---

# Screens and view models

Read the docs first; they are the source of truth:

- [`docs/screens.md`](../../../docs/screens.md): the destination key, the renderer, and the Hilt binding.
- [`docs/viewmodels.md`](../../../docs/viewmodels.md): the view model — presentable state, formatting, events, navigation, and the renderer contract.

Module placement (which `feature`/`api`/`impl` the pieces go in) is the `architecture` skill's job, not this one.

## Which doc to read

- Implementing or changing a **renderer, key, or preview** → read `docs/screens.md`.
- Implementing or changing a **view model, its `ViewState`, formatting, or navigation** → read `docs/viewmodels.md`.
- Doing both → read both.

## Checklist

Before you finish a change that touches a screen or view model:

1. The key is `@Parcelize`, in the feature's `api` (or `internal` in the `impl` if only that feature navigates to it), with `screenId: ScreenId = ScreenId.generate()` as its last parameter.
2. The renderer is `internal`, gets its view model with `hiltViewModel()`, collects state with `collectAsLifecycleAwareState()`, and delegates to a stateless `Content(...)`.
3. The view model takes `@VM scope: CoroutineScope` as a plain constructor parameter (not a `val`) and extends `ViewModel(scope)`; it uses `viewModelScope` for coroutines.
4. The view model exposes presentable state (`TextRef`, not `String`); it owns formatting and navigation, so the renderer stays dumb.
5. The binding is `@Binds @IntoMap @ClassKey` in the feature's `ActivityRetainedComponent` module.
6. Previews cover every major presentable state: one `@PreviewScreenSizes` preview per distinct `ViewState`/`ContentState` variant (loading, ready, empty, error, …), each wrapping the stateless `Content(...)` in `SkylightPreview`. A state that renders nothing needs no preview.
7. `./gradlew check` passes.
