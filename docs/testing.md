# Testing

Unit tests run on the JVM (`src/test`) with JUnit 4, [Atrium](https://github.com/robstoll/atrium) (`atrium-fluent`) and `kotlinx-coroutines-test`. `./gradlew check` runs them.

## What to test

Every non-trivial implementation gets a JVM unit test. Non-trivial means it has logic: branching, mapping or formatting, flow or coroutine composition, a state machine, retries or timing, a navigation rule. Pure delegation, data classes, Hilt modules and Compose UI are trivial.

Logic that sits next to Android framework classes moves into a plain Kotlin class or function, which is tested on the JVM. The thin framework glue left behind is not unit-tested; there is no Robolectric and no instrumented tests.

## Test doubles

Use fakes, never a mocking library.

- A type from another module's `api`: use that module's `fake` module (`FakeNavigator`, `FakeTime`, `FakeSettingsRepository`). If it has none, create one (see [modularization.md](modularization.md)).
- A type private to the module under test: a private fake in the test file.

## Shape of a test

- **Name**: a backtick sentence that states the behavior, e.g. `` `changing the trigger level saves it and updates the state` ``.
- **One behavior per test.** That can take several assertions, as long as together they check one outcome.
- **Assertions** use Atrium's fluent API: `expect(result).toEqual(expected)`. To check that code throws, use `expect { f(x) }.toThrow<IOException>()`; that lambda can't suspend, so for suspending code use `expect(runCatching { f(x) }).toBeAFailure<IOException>()`.
- **Arrange, Act, Assert**: three sections, separated by single blank lines, with no blank lines inside a section and no `// Arrange` comments. Long setup moves into helper functions (`createGeocoder(...)`) so Arrange stays one block. Act always has its own section: write `val result = f(x)`, then assert on `result`, rather than calling `f(x)` inside `expect(...)`. A test with nothing to arrange has just Act and Assert.

## Coroutines and view models

Run coroutine tests in `runTest`. A view model takes `runTest`'s `backgroundScope` as its `@VM` scope (see [viewmodels.md](viewmodels.md#lifecycle-and-hilt)), so the test needs no `Dispatchers.setMain`, and the scope is cancelled when the test ends. Collect the state in `backgroundScope` to start its `WhileSubscribed` flow, and call `runCurrent()` to let pending work run.

```kotlin
@Test
fun `changing the trigger level saves it and updates the state`() = runTest {
    val settingsRepository = FakeSettingsRepository(Settings(TriggerLevel.LOW, emptySet()))
    val navigator = FakeNavigator(listOf(SettingsScreen()))
    val viewModel = SettingsViewModel(settingsRepository, navigator, backgroundScope)
    backgroundScope.launch { viewModel.state.collect {} }
    runCurrent()

    viewModel.state.value.onTriggerLevelChanged(TriggerLevel.HIGH)
    runCurrent()

    expect(settingsRepository.current.notificationTriggerLevel).toEqual(TriggerLevel.HIGH)
    val selected = viewModel.state.value.triggerLevelItems.single { it.selected }.triggerLevel
    expect(selected).toEqual(TriggerLevel.HIGH)
}
```
