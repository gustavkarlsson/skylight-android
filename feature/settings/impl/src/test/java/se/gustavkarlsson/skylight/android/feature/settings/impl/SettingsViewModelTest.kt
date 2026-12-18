package se.gustavkarlsson.skylight.android.feature.settings.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.navigation.fake.FakeNavigator
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.settings.fake.FakeSettingsRepository

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Test
    fun `changing the trigger level saves it and updates the state`() = runTest {
        val settingsRepository = FakeSettingsRepository(Settings(TriggerLevel.LOW, emptySet()))
        val navigator = FakeNavigator(listOf(SettingsScreen()))
        val viewModel = SettingsViewModel(settingsRepository, navigator, backgroundScope)
        backgroundScope.launch { viewModel.state.collect {} }
        runCurrent()

        viewModel.state.value.onTriggerLevelChanged(TriggerLevel.HIGH)
        runCurrent()

        assertThat(settingsRepository.current.notificationTriggerLevel).isEqualTo(TriggerLevel.HIGH)
        val selected = viewModel.state.value.triggerLevelItems.single { it.selected }.triggerLevel
        assertThat(selected).isEqualTo(TriggerLevel.HIGH)
    }
}
