package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.core.permissions.Permissions
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.service.geocoder.Geocoder
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.places.savedLocation
import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocoder
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
internal class PlaceSearchViewModel @Inject constructor(
    private val permissionChecker: PermissionChecker,
    private val locationProvider: LocationProvider,
    private val geocoder: Geocoder,
    private val reverseGeocoder: ReverseGeocoder,
    private val placesRepository: PlacesRepository,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    private val cameraMovesChannel = Channel<CameraMove>(Channel.CONFLATED)

    private val mutableState: MutableStateFlow<ViewState> = MutableStateFlow(
        ViewState(
            locationPermissionGranted = permissionChecker.permissions.value.locationGranted,
            onBackClick = ::onBackClick,
            onSearchFocused = ::onSearchFocused,
            onCloseSearch = ::onCloseSearch,
            onDismissSearch = ::onDismissSearch,
            onQueryChange = ::onQueryChange,
            onCameraMovedByUser = ::onCameraMovedByUser,
            onClickMap = ::onClickMap,
            onClickSuggestion = ::onClickSuggestion,
            onClickFindMe = ::onClickFindMe,
            onNameChange = ::onNameChange,
            onClickSave = ::savePlace,
        ),
    )
    val state: StateFlow<ViewState> = mutableState.asStateFlow()

    private fun onBackClick() = navigator.closeScreen()

    private fun onSearchFocused() = mutableState.update { it.copy(showSearchResults = true) }

    private fun onCloseSearch() = mutableState.update { it.copy(showSearchResults = false) }

    private fun onDismissSearch() = mutableState.update { it.copy(showSearchResults = false, query = "") }

    private fun onQueryChange(query: String) = mutableState.update { it.copy(query = query, showSearchResults = true) }

    private fun onCameraMovedByUser() = mutableState.update { it.copy(autoMoveToMyLocation = false) }

    private fun onClickMap(location: Location) = mutableState.update { it.selectMapLocation(location) }

    private fun onClickSuggestion(suggestion: PlaceSuggestion) {
        mutableState.update { it.selectSuggestion(suggestion) }
        cameraMovesChannel.trySend(CameraMove(suggestion.location, animate = true, gentle = true))
    }

    private fun onClickFindMe() {
        mutableState.value.myLocation?.let { location ->
            mutableState.update { it.selectMyLocation() }
            cameraMovesChannel.trySend(CameraMove(location, animate = true, gentle = true))
        }
    }

    private fun onNameChange(name: String) = mutableState.update { it.copy(name = name, nameEdited = true) }

    /**
     * Where the map camera should move.
     */
    val cameraMoves: Flow<CameraMove> = cameraMovesChannel.receiveAsFlow()

    init {
        viewModelScope.launch { moveToSelectedPlace() }
        viewModelScope.launch { streamPermission() }
        viewModelScope.launch { streamMyLocation() }
        viewModelScope.launch { search() }
        viewModelScope.launch { reverseGeocodeSelectedLocation() }
    }

    private fun savePlace() {
        val state = mutableState.value
        val name = state.name.trim().takeIf { it.isNotEmpty() } ?: return
        val location = state.selectedLocation ?: return
        if (state.saving) return
        mutableState.update { it.copy(saving = true) }
        viewModelScope.launch {
            val place = placesRepository.insert(name, location)
            selectedPlaceRepository.set(place.id)
            // Back to the screen that place select was opened from
            navigator.update { backstack ->
                backstack.dropLastWhile { it is PlaceSearchScreen || it is PlaceSelectScreen }
            }
        }
    }

    private suspend fun moveToSelectedPlace() {
        val location = selectedPlaceRepository.stream().first().savedLocation ?: return
        // Don't override a move to the user's location
        if (mutableState.value.autoMoveToMyLocation && mutableState.value.myLocation == null) {
            cameraMovesChannel.send(CameraMove(location, animate = false))
        }
    }

    private suspend fun streamPermission() {
        permissionChecker.permissions.collect { permissions ->
            mutableState.update { it.copy(locationPermissionGranted = permissions.locationGranted) }
        }
    }

    private suspend fun streamMyLocation() {
        locationProvider.stream()
            .mapNotNull { loadable -> loadable.getOrNull()?.getOrNull() }
            .collect { location ->
                val old = mutableState.value
                mutableState.update { it.copy(myLocation = location) }
                if (old.myLocation == null && old.autoMoveToMyLocation) {
                    cameraMovesChannel.send(CameraMove(location, animate = false))
                }
            }
    }

    @OptIn(FlowPreview::class)
    private suspend fun search() {
        mutableState
            .map { it.query.trim() }
            .distinctUntilChanged()
            .debounce(500.milliseconds)
            .collectLatest { query ->
                if (query.isBlank()) {
                    mutableState.update { it.copy(suggestions = emptyList(), searchError = null) }
                    return@collectLatest
                }
                val result = geocoder.geocode(query, biasAround = mutableState.value.myLocation)
                mutableState.update { state ->
                    result.fold(
                        ifLeft = { error -> state.copy(suggestions = emptyList(), searchError = error) },
                        ifRight = { suggestions -> state.copy(suggestions = suggestions, searchError = null) },
                    )
                }
            }
    }

    private suspend fun reverseGeocodeSelectedLocation() {
        mutableState
            .map { state -> state.selectedLocation.takeIf { state.selectedLocationName == null } }
            .distinctUntilChanged()
            .collectLatest { location ->
                if (location == null) return@collectLatest
                val name = reverseGeocoder.get(location).getOrNull() ?: return@collectLatest
                mutableState.update { it.withReverseGeocodedName(location, name) }
            }
    }
}

internal data class CameraMove(val location: Location, val animate: Boolean, val gentle: Boolean = false)

private val Permissions.locationGranted: Boolean
    get() = this[Permission.Location] == Access.Granted
