package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import kotlinx.coroutines.channels.SendChannel
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.feature.main.impl.state.Search
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.core.location.LocationSettingsResolver
import se.gustavkarlsson.skylight.android.core.location.Resolution
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository
import se.gustavkarlsson.skylight.android.core.ui.compose.SearchFieldState
import kotlin.time.Instant

internal class EventHandler @Inject constructor(
    private val store: Store<State>,
    private val placesRepository: PlacesRepository,
    private val settingsRepository: SettingsRepository,
    private val permissionChecker: PermissionChecker,
    private val locationSettingsResolver: LocationSettingsResolver,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val searchChannel: SendChannel<@JvmSuppressWildcards SearchFieldState>,
) {

    suspend fun onEvent(event: Event) {
        when (event) {
            is Event.SetNotifications -> {
                settingsRepository.setPlaceNotification(event.place.id, event.enabled)
            }
            is Event.SearchChanged -> {
                searchChannel.send(event.state)
            }
            is Event.ClickSearchResult -> {
                onSearchResultClicked(event.result)
            }
            is Event.LongClickSearchResult -> {
                onSearchResultLongClicked(event.result)
            }
            is Event.DeletePlace -> {
                onDeletePlace(event.place)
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
            Event.RefreshLocationPermission -> {
                permissionChecker.refresh()
            }
            Event.TurnOffCurrentLocationNotifications -> {
                settingsRepository.setPlaceNotification(PlaceId.Current, false)
            }
            Event.CancelPlaceDeletion -> {
                onCancelPlaceDeletion()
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

    private suspend fun onDeletePlace(place: Place.Saved) {
        placesRepository.delete(place.id)
        onCancelPlaceDeletion()
    }

    private suspend fun onCancelPlaceDeletion() {
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> this
                    is State.Ready -> copy(placeToDelete = null)
                }
            }
        }
    }

    private suspend fun onSearchResultClicked(result: SearchResult) {
        val place = when (result) {
            is SearchResult.Known.Current -> {
                Place.Current
            }
            is SearchResult.Known.Saved -> {
                placesRepository.updateLastChanged(result.place.id)
            }
            is SearchResult.New -> {
                placesRepository.insert(result.name, result.location)
            }
        }
        selectedPlaceRepository.set(place.id)
        store.issue { stateFlow ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(search = Search.Inactive)
                    is State.Ready -> copy(search = Search.Inactive)
                }
            }
        }
    }

    private suspend fun onSearchResultLongClicked(result: SearchResult) {
        when (result) {
            is SearchResult.Known.Current, is SearchResult.New -> return
            is SearchResult.Known.Saved -> {
                store.issue { stateFlow ->
                    stateFlow.update {
                        when (this) {
                            is State.Loading -> this
                            is State.Ready -> copy(placeToDelete = result.place)
                        }
                    }
                }
            }
        }
    }
}
