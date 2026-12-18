package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import android.app.Activity
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.utils.mapState
import se.gustavkarlsson.skylight.android.core.location.LocationSettingsResolver
import se.gustavkarlsson.skylight.android.core.location.Resolution
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.core.permissions.PermissionRequester
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository
import kotlin.time.Instant

@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val store: Store<State>,
    private val mapper: MainViewStateMapper,
    private val settingsRepository: SettingsRepository,
    private val permissionChecker: PermissionChecker,
    private val permissionRequester: PermissionRequester,
    private val locationSettingsResolver: LocationSettingsResolver,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    init {
        store.start(viewModelScope)
        viewModelScope.launch {
            val state = store.state.filterIsInstance<State.Ready>().first()
            if (shouldOpenPlaceSelectOnStart(state.selectedPlace, state.places, state.permissions[Permission.Location])) {
                navigator.openPlaceSelect()
            }
        }
    }

    private var timeSliderTimes: List<Instant?> = emptyList()
    private var timeSliderSelectedIndex: Int = 0

    private val callbacks = ViewStateCallbacks(
        onNotificationClicked = ::onNotificationClicked,
        onSelectFactor = ::onSelectFactor,
        onCloseFactorDetails = ::onCloseFactorDetails,
        onSelectTime = ::selectTime,
        onSelectEarlier = ::onSelectEarlier,
        onSelectLater = ::onSelectLater,
        onSelectNow = ::onSelectNow,
        onOpenPlaceSelect = ::onOpenPlaceSelect,
        onRequestLocationPermission = ::onRequestLocationPermission,
        onResolveLocationSettings = ::onResolveLocationSettings,
        onSelectCurrentPlace = ::onSelectCurrentPlace,
        onTurnOffNotifications = ::onTurnOffNotifications,
    )

    val state: StateFlow<ViewState> = store.state.mapState { buildViewState(it) }

    /**
     * Re-reads permissions when the screen returns to the foreground. Lifecycle-driven, so it lives on the view model
     * rather than on a specific [ViewState].
     */
    fun onRefreshLocationPermission() = permissionChecker.refresh()

    private fun onNotificationClicked() {
        viewModelScope.launch {
            (store.state.value as? State.Ready)?.let { state ->
                val enabled = state.selectedPlace.id in state.settings.placeIdsWithNotification
                settingsRepository.setPlaceNotification(state.selectedPlace.id, !enabled)
            }
        }
    }

    private fun onSelectFactor(factor: Factor) {
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(selectedFactor = factor.takeUnless { it == selectedFactor })
                    is State.Ready -> copy(selectedFactor = factor.takeUnless { it == selectedFactor })
                }
            }
        }
    }

    private fun onCloseFactorDetails() = selectFactor(null)

    private fun onSelectEarlier() = selectTimeAt(timeSliderSelectedIndex - 1)

    private fun onSelectLater() = selectTimeAt(timeSliderSelectedIndex + 1)

    private fun onSelectNow() = selectTimeAt(0)

    private fun onOpenPlaceSelect() = navigator.openPlaceSelect()

    private fun onRequestLocationPermission(activity: FragmentActivity) {
        viewModelScope.launch {
            permissionRequester.request(activity, Permission.Location)
            if (permissionChecker.permissions.value[Permission.Location] != Access.Granted) {
                navigator.openPlaceSelect()
            }
        }
    }

    private fun onResolveLocationSettings(activity: Activity) {
        viewModelScope.launch {
            val resolution = locationSettingsResolver.resolve(activity)
            if (resolution != Resolution.Offered) {
                logError { "Could not offer location settings resolution" }
            }
        }
    }

    private fun onSelectCurrentPlace() {
        viewModelScope.launch { selectedPlaceRepository.set(PlaceId.Current) }
    }

    private fun onTurnOffNotifications() {
        viewModelScope.launch { settingsRepository.setPlaceNotification(PlaceId.Current, false) }
    }

    private fun buildViewState(state: State): ViewState {
        val viewState = mapper.map(state, callbacks)
        val placeSelected = (viewState as? ViewState.Ready)?.content as? ContentState.PlaceSelected
        timeSliderTimes = placeSelected?.timeSlider?.times.orEmpty()
        timeSliderSelectedIndex = placeSelected?.timeSlider?.selectedIndex ?: 0
        return viewState
    }

    private fun selectTimeAt(index: Int) {
        if (index !in timeSliderTimes.indices) return
        selectTime(timeSliderTimes[index])
    }

    private fun selectTime(time: Instant?) {
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(selectedTime = time)
                    is State.Ready -> copy(selectedTime = time)
                }
            }
        }
    }

    private fun selectFactor(factor: Factor?) {
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(selectedFactor = factor)
                    is State.Ready -> copy(selectedFactor = factor)
                }
            }
        }
    }
}

/**
 * The stable callbacks the view model attaches to each mapped [ViewState].
 */
internal data class ViewStateCallbacks(
    val onNotificationClicked: () -> Unit,
    val onSelectFactor: (Factor) -> Unit,
    val onCloseFactorDetails: () -> Unit,
    val onSelectTime: (Instant?) -> Unit,
    val onSelectEarlier: () -> Unit,
    val onSelectLater: () -> Unit,
    val onSelectNow: () -> Unit,
    val onOpenPlaceSelect: () -> Unit,
    val onRequestLocationPermission: (FragmentActivity) -> Unit,
    val onResolveLocationSettings: (Activity) -> Unit,
    val onSelectCurrentPlace: () -> Unit,
    val onTurnOffNotifications: () -> Unit,
)
