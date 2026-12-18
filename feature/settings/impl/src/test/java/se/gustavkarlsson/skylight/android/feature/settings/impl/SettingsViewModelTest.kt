package se.gustavkarlsson.skylight.android.feature.settings.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Test
    fun `changing the trigger level saves it and updates the state`() = runTest {
        val settingsRepository = FakeSettingsRepository(Settings(TriggerLevel.LOW, emptySet()))
        val viewModel = SettingsViewModel(settingsRepository, FakeNavigator(), backgroundScope)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()

        viewModel.state.value.onTriggerLevelChanged(TriggerLevel.HIGH)
        runCurrent()

        val selected = viewModel.state.value.triggerLevelItems.single { it.selected }.triggerLevel
        assertThat(selected).isEqualTo(TriggerLevel.HIGH)
    }
}

private class FakeSettingsRepository(initial: Settings) : SettingsRepository {
    private val settings = MutableStateFlow(initial)

    override suspend fun setNotificationTriggerLevel(level: TriggerLevel) {
        settings.update { Settings(level, it.placeIdsWithNotification) }
    }

    override suspend fun setPlaceNotification(placeId: PlaceId, enabled: Boolean) {
        settings.update {
            val ids = if (enabled) it.placeIdsWithNotification + placeId else it.placeIdsWithNotification - placeId
            Settings(it.notificationTriggerLevel, ids)
        }
    }

    override fun stream(): Flow<Settings> = settings
}

private class FakeNavigator : Navigator {
    override val backstack: StateFlow<List<Screen>> = MutableStateFlow(emptyList())

    override fun update(transform: (List<Screen>) -> List<Screen>) = Unit
}
