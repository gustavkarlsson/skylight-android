package se.gustavkarlsson.skylight.android.feature.settings.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import com.ioki.textref.TextRef
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.feature.about.AboutScreen
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    val state: StateFlow<ViewState> = settingsRepository.stream()
        .map { settings ->
            ViewState(
                triggerLevelText = settings.notificationTriggerLevel.shortText,
                placesWithTriggerLevelText = createPlacesWithTriggerLevelText(settings),
                triggerLevelItems = createTriggerLevelItems(settings.notificationTriggerLevel),
                onTriggerLevelChanged = ::onTriggerLevelChanged,
                onBackClicked = ::onBackClicked,
                onAboutClicked = ::onAboutClicked,
                onPrivacyPolicyClicked = ::onPrivacyPolicyClicked,
            )
        }
        .stateIn(viewModelScope, started = SharingStarted.WhileSubscribed(), ViewState.INITIAL)

    private fun onTriggerLevelChanged(triggerLevel: TriggerLevel) {
        viewModelScope.launch { settingsRepository.setNotificationTriggerLevel(triggerLevel) }
    }

    private fun onBackClicked() = navigator.closeScreen()

    private fun onAboutClicked() = navigator.goTo(AboutScreen())

    private fun onPrivacyPolicyClicked() = navigator.goTo(PrivacyPolicyScreen())
}

private fun createPlacesWithTriggerLevelText(settings: Settings): TextRef {
    val count = settings.placeIdsWithNotification.size
    return TextRef.pluralsRes(R.plurals.places_count, count, count)
}

private fun createTriggerLevelItems(notificationTriggerLevel: TriggerLevel): List<TriggerLevelItem> {
    return TriggerLevel.entries
        .sortedBy { it.displayIndex }
        .map { triggerLevel ->
            val text = triggerLevel.shortText
            val selected = triggerLevel == notificationTriggerLevel
            TriggerLevelItem(triggerLevel, text, selected)
        }
}

private val TriggerLevel.displayIndex: Int
    get() = when (this) {
        TriggerLevel.HIGH -> 1
        TriggerLevel.MEDIUM -> 2
        TriggerLevel.LOW -> 3
    }

private val TriggerLevel.shortText: TextRef
    get() = when (this) {
        TriggerLevel.LOW -> TextRef.stringRes(R.string.notify_at_low)
        TriggerLevel.MEDIUM -> TextRef.stringRes(R.string.notify_at_medium)
        TriggerLevel.HIGH -> TextRef.stringRes(R.string.notify_at_high)
    }

@Immutable
internal data class ViewState(
    val triggerLevelText: TextRef,
    val placesWithTriggerLevelText: TextRef,
    val triggerLevelItems: List<TriggerLevelItem>,
    val onTriggerLevelChanged: (TriggerLevel) -> Unit,
    val onBackClicked: () -> Unit,
    val onAboutClicked: () -> Unit,
    val onPrivacyPolicyClicked: () -> Unit,
) {
    companion object {
        val INITIAL = ViewState(
            triggerLevelText = TextRef.EMPTY,
            placesWithTriggerLevelText = TextRef.EMPTY,
            triggerLevelItems = emptyList(),
            onTriggerLevelChanged = {},
            onBackClicked = {},
            onAboutClicked = {},
            onPrivacyPolicyClicked = {},
        )
    }
}

internal data class TriggerLevelItem(
    val triggerLevel: TriggerLevel,
    val text: TextRef,
    val selected: Boolean,
)
