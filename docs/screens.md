# Screens

How a screen is written: its destination key, its renderer, and the Hilt binding. What its view model does is in [viewmodels.md](viewmodels.md), which also states the contract this document assumes (the view model owns formatting and navigation; the renderer is dumb).

## Destination key

In the feature's `api` module, a `@Parcelize` data class implementing `core.navigation.Screen`:

```kotlin
@Parcelize
public data class SettingsScreen(
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen
```

- `screenId` is always the **last** constructor parameter, defaulting to `ScreenId.generate()`. The random id is the navigation entry's content key, so each instance gets its own state and view model even when its arguments equal another instance's.
- Other features navigate by depending on the `api`: `navigator.goTo(SettingsScreen())`.
- A screen nobody else navigates to (`IntroScreen`, `GooglePlayServicesScreen`) keeps its key `internal` in the `impl`, and the feature needs no `api` module.

## Renderer

In the feature's `impl` module, an `internal` class:

```kotlin
internal class SettingsScreenRenderer @Inject constructor() : ScreenRenderer<SettingsScreen> {

    @Composable
    override fun Content(screen: SettingsScreen) {
        val viewModel = hiltViewModel<SettingsViewModel>()
        val viewState by viewModel.state.collectAsLifecycleAwareState()
        Content(
            notificationLevelText = textRef(viewState.triggerLevelText),
            onTriggerLevelChanged = viewState.onTriggerLevelChanged,
            onBackClicked = viewState.onBackClicked,
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            notificationLevelText = "At medium chance",
            onTriggerLevelChanged = {},
            onBackClicked = {},
        )
    }
}

@Composable
private fun Content(
    notificationLevelText: String,
    onTriggerLevelChanged: (TriggerLevel) -> Unit,
    onBackClicked: () -> Unit,
) { /* ... */ }
```

Follow this shape:

- `Content(screen)` obtains the view model with `hiltViewModel<<Name>ViewModel>()` and collects its state with `collectAsLifecycleAwareState()` (from `:core:ui:compose`). It then calls a **private, stateless `Content(...)`** composable, passing it display values and callbacks.
- The stateless `Content(...)` is what a `@Preview` wraps, so it is previewable with sample values and no view model or DI.
- Resolve a `TextRef` to display with `textRef(...)` (`Text(textRef(viewState.someText))`); this is the renderer's only formatting-adjacent act.
- The renderer holds no state and does no formatting; it forwards every action — navigation included — to the view model (see the contract in [viewmodels.md](viewmodels.md)).
- Get the activity/context from `LocalActivity`/`LocalContext` when a non-navigation API needs one. Override `metadata` to customise the navigation entry (for example its transitions).

## Previews

Every screen and every reusable composable in `core/ui-compose` is covered by previews of each of its distinct presentable states:

- A **screen** renders a `@PreviewScreenSizes` preview for each of its major presentable states — each distinct `ViewState` (or `ContentState`) variant that renders something: loading, ready, empty, error, and so on. Device sizes are not states; `@PreviewScreenSizes` already covers those. A state that renders nothing (for example a loading state with no placeholder) needs no preview.
- A **reusable composable in `core/ui-compose`** renders one plain `@Preview` per state (for example a scaffold with and without a back button, a snackbar shown and hidden). `@PreviewScreenSizes` is for screens, not reusable composables.

Each preview wraps the stateless `Content(...)` (or the composable) in `SkylightPreview`, as in the example above. Previews have no `LocalActivity`, so a composable that only needs one to hand to a callback captures it nullably (`LocalActivity.current as? FragmentActivity`) and dereferences it inside the callback; the preview then renders with a no-op callback. When a screen draws something that cannot render in a preview (such as a map), accept it as a composable slot the preview replaces with a placeholder.

## Hilt binding

In the feature's `impl` module, bind the renderer into a map keyed by the key's class, in a module installed in `ActivityRetainedComponent`:

```kotlin
@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface SettingsModule {
    @Binds
    @IntoMap
    @ClassKey(SettingsScreen::class)
    fun screenRenderer(impl: SettingsScreenRenderer): ScreenRenderer<*>
}
```

Renderers are installed in `ActivityRetainedComponent` (not `SingletonComponent`) because `Navigator` and the backstack are activity-retained (see [architecture.md](architecture.md)).
