package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.common.logging.logError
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

internal class EventHandler @Inject constructor(
    private val store: Store<State>,
    private val settingsRepository: SettingsRepository,
    private val permissionChecker: PermissionChecker,
    private val permissionRequester: PermissionRequester,
    private val locationSettingsResolver: LocationSettingsResolver,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val navigator: Navigator,
) {

    suspend fun onEvent(event: Event) {
        when (event) {
            is Event.SetNotifications -> {
                settingsRepository.setPlaceNotification(event.place.id, event.enabled)
            }
            is Event.RequestLocationPermission -> {
                permissionRequester.request(event.activity, Permission.Location)
                if (permissionChecker.permissions.value[Permission.Location] != Access.Granted) {
                    navigator.openPlaceSelect()
                }
            }
            is Event.ResolveLocationSettings -> {
                val resolution = locationSettingsResolver.resolve(event.activity)
                if (resolution != Resolution.Offered) {
                    logError { "Could not offer location settings resolution" }
                }
            }
            is Event.SelectPlace -> {
                selectedPlaceRepository.set(event.placeId)
            }
            is Event.SelectTime -> {
                onSelectTime(event.time)
            }
            is Event.SelectFactor -> {
                onSelectFactor(event.factor)
            }
            Event.OpenPlaceSelect -> {
                navigator.openPlaceSelect()
            }
            Event.RefreshLocationPermission -> {
                permissionChecker.refresh()
            }
            Event.TurnOffCurrentLocationNotifications -> {
                settingsRepository.setPlaceNotification(PlaceId.Current, false)
            }
            Event.Noop -> Unit
        }
    }

    private suspend fun onSelectTime(time: Instant?) {
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(selectedTime = time)
                    is State.Ready -> copy(selectedTime = time)
                }
            }
        }
    }

    private suspend fun onSelectFactor(factor: Factor?) {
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
