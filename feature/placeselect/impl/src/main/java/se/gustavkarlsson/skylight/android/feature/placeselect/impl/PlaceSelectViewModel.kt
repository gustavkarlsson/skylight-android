package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocoder
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

@HiltViewModel
internal class PlaceSelectViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val settingsRepository: SettingsRepository,
    locationProvider: LocationProvider,
    reverseGeocoder: ReverseGeocoder,
    private val navigator: Navigator,
) : ViewModel() {

    private val placeToEdit = MutableStateFlow<Place?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val currentLocationName: Flow<String?> = locationProvider.stream()
        .map { loadable -> loadable.getOrNull()?.getOrNull() }
        .distinctUntilChanged()
        .flatMapLatest { location ->
            if (location == null) {
                flowOf(null)
            } else {
                reverseGeocoder.stream(location).map { loadable -> loadable.getOrNull()?.getOrNull() }
            }
        }
        .onStart { emit(null) }
        .distinctUntilChanged()

    val state: StateFlow<ViewState> = combine(
        placesRepository.stream(),
        selectedPlaceRepository.stream(),
        settingsRepository.stream(),
        currentLocationName,
        placeToEdit,
    ) { places, selectedPlace, settings, currentLocationName, placeToEdit ->
        ViewState(
            items = createPlaceItems(
                places = places,
                selectedPlaceId = selectedPlace.id,
                notificationPlaceIds = settings.placeIdsWithNotification,
                currentLocationName = currentLocationName,
            ),
            placeToEdit = placeToEdit,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), ViewState.INITIAL)

    fun onClickPlace(place: Place) {
        viewModelScope.launch {
            if (place is Place.Saved) {
                placesRepository.updateLastChanged(place.id)
            }
            selectedPlaceRepository.set(place.id)
            // Idempotent, so that double clicks don't close the screen below
            navigator.update { backstack -> backstack.dropLastWhile { it is PlaceSelectScreen } }
        }
    }

    fun onClickEdit(place: Place) {
        placeToEdit.value = place
    }

    fun onSave(place: Place, name: String, notifications: Boolean) {
        placeToEdit.value = null
        viewModelScope.launch {
            if (place is Place.Saved) {
                placesRepository.rename(place.id, name)
            }
            settingsRepository.setPlaceNotification(place.id, notifications)
        }
    }

    fun onDelete(place: Place.Saved) {
        placeToEdit.value = null
        viewModelScope.launch {
            placesRepository.delete(place.id)
        }
    }

    fun onDismissDialog() {
        placeToEdit.value = null
    }
}

internal data class ViewState(
    val items: List<PlaceItem>,
    val placeToEdit: Place?,
) {
    companion object {
        val INITIAL = ViewState(emptyList(), null)
    }
}
