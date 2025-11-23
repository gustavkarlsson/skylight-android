package se.gustavkarlsson.skylight.android.feature.placesearch

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.core.utils.mapState
import se.gustavkarlsson.skylight.android.core.utils.throttleLatest
import se.gustavkarlsson.skylight.android.lib.geocoder.Geocoder
import se.gustavkarlsson.skylight.android.lib.geocoder.PlaceSuggestion
import se.gustavkarlsson.skylight.android.lib.location.Location
import se.gustavkarlsson.skylight.android.lib.location.LocationProvider
import se.gustavkarlsson.skylight.android.lib.navigation.Navigator
import se.gustavkarlsson.skylight.android.lib.permissions.Access
import se.gustavkarlsson.skylight.android.lib.permissions.Permission
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionRequester
import se.gustavkarlsson.skylight.android.lib.places.PlacesRepository
import se.gustavkarlsson.skylight.android.lib.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocoder
import se.gustavkarlsson.skylight.android.lib.ui.CoroutineScopedService
import kotlin.time.Duration.Companion.milliseconds

@Inject
@ViewModelScope
internal class PlaceSearchViewModel(
    private val locationProvider: LocationProvider,
    private val geocoder: Geocoder,
    private val reverseGeocoder: ReverseGeocoder,
    private val placesRepository: PlacesRepository,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val permissionsChecker: PermissionChecker,
    private val permissionsRequester: PermissionRequester,
    private val navigator: Navigator,
) : CoroutineScopedService() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val store = Store(
        State(
            locationPermissionGranted = permissionsChecker.permissions.value[Permission.Location] == Access.Granted,
            myLocation = null,
            allowMyLocationAutoMove = true,
            selectedLocation = null,
            selectedLocationName = null,
            searchTextFieldValue = TextFieldValue(),
            showSearch = false,
            searchResults = emptyList(),
            saved = false,
            savingState = null,
        ),
        startActions = listOf(
            // Check for location permission
            Action { stateFlow ->
                permissionsChecker.permissions
                    .map { it[Permission.Location] == Access.Granted }
                    .collectLatest { granted ->
                        stateFlow.update {
                            copy(locationPermissionGranted = granted)
                        }
                    }
            },
            // Update location
            Action { stateFlow ->
                locationProvider.stream().map { loadableLocationResult ->
                    // Skip errors
                    loadableLocationResult.flatMap { locationResult ->
                        locationResult.getOrNone()
                    }
                }.collectLatest { newLocation ->
                    stateFlow.update {
                        copy(myLocation = newLocation.getOrNull())
                    }
                    newLocation.onSome { location ->
                        if (stateFlow.value.allowMyLocationAutoMove) {
                            cameraMovesChannel.send(location)
                            stateFlow.update {
                                copy(allowMyLocationAutoMove = false)
                            }
                        }
                    }
                }
            },
            // Update selected location name
            Action { stateFlow ->
                stateFlow.filter { it.selectedLocationName == null } // Only if name has not been set already
                    .mapNotNull { it.selectedLocation } // Get the location
                    .mapLatest { reverseGeocoder.get(it).getOrNull() } // Get the name of the location
                    .collectLatest { locationName ->
                        stateFlow.update {
                            // Create a TextFieldValue for this name
                            val name = locationName.orEmpty()
                            val textFieldValue = TextFieldValue(name, TextRange(name.length))

                            // Update save dialog text if present but empty
                            val savingState = if (savingState != null && savingState.textFieldValue.text.isEmpty()) {
                                savingState.copy(textFieldValue = textFieldValue)
                            } else {
                                savingState
                            }
                            copy(
                                selectedLocationName = locationName,
                                searchTextFieldValue = textFieldValue,
                                savingState = savingState,
                            )
                        }
                    }
            },
            Action { stateFlow ->
                stateFlow.map { it.searchTextFieldValue.text }.map { it.trim() }.distinctUntilChanged()
                    .throttleLatest(500.milliseconds).collectLatest { query ->
                        // TODO Ensure no race condition
                        if (query.isBlank()) {
                            stateFlow.update { copy(searchResults = emptyList()) }
                            return@collectLatest
                        }

                        scope.launch {
                            val results =
                                geocoder.geocode(query, biasAround = stateFlow.value.myLocation).getOrNull().orEmpty()
                            stateFlow.update { copy(searchResults = results) }
                        }
                    }
            },
        ),
    )

    private val cameraMovesChannel = Channel<Location>(Channel.CONFLATED)
    val cameraMoves: Flow<Location> = cameraMovesChannel.receiveAsFlow()

    suspend fun requestLocationPermission(activity: FragmentActivity) {
        permissionsRequester.request(activity, Permission.Location)
    }

    val state: StateFlow<ViewState> = store.state.mapState { state ->
        ViewState(
            enableMyLocation = state.locationPermissionGranted,
            selectedLocation = state.selectedLocation,
            showSearch = state.showSearch,
            searchResults = state.searchResults.map { result ->
                SearchResultView(
                    title = result.simpleName,
                    subTitle = result.fullName,
                    onClick = {
                        store.issue { stateFlow ->
                            stateFlow.update {
                                copy(
                                    allowMyLocationAutoMove = false,
                                    selectedLocation = result.location,
                                    selectedLocationName = result.simpleName,
                                    searchTextFieldValue = TextFieldValue(
                                        text = result.simpleName,
                                        selection = TextRange(result.simpleName.length),
                                    ),
                                    showSearch = false,
                                    savingState = null, // Just in case
                                )
                            }
                            cameraMovesChannel.trySend(result.location)
                        }
                    },
                )
            },
            saveDialog = state.savingState?.let { savingState ->
                val name = savingState.textFieldValue.text.trim().takeIf { it.isNotBlank() }
                SaveDialog(
                    textFieldValue = savingState.textFieldValue,
                    onTextFieldValue = { value ->
                        store.issue { stateFlow ->
                            stateFlow.update {
                                copy(savingState = savingState.copy(textFieldValue = value))
                            }
                        }
                    },
                    onDismiss = {
                        store.issue { stateFlow ->
                            stateFlow.update {
                                copy(savingState = null)
                            }
                        }
                    },
                    onClickSave = name?.let { name ->
                        {
                            // TODO Prevent double click
                            scope.launch {
                                if (!state.saved) {
                                    val saved = placesRepository.insert(name, savingState.location)
                                    selectedPlaceRepository.set(saved.id)
                                }
                                store.issue { stateFlow ->
                                    stateFlow.update {
                                        copy(savingState = null, saved = true)
                                    }
                                }
                                navigator.closeScreen()
                            }
                        }
                    },
                )
            },
            searchTextFieldValue = state.searchTextFieldValue,
            onSearchTextFieldValueChange = { textFieldValue ->
                store.issue { stateFlow ->
                    stateFlow.update {
                        copy(searchTextFieldValue = textFieldValue)
                    }
                }
            },
            onFocusSearchField = {
                store.issue { stateFlow ->
                    stateFlow.update {
                        val searchTextFieldValue =
                            searchTextFieldValue.copy(selection = TextRange(0, searchTextFieldValue.text.length))
                        copy(showSearch = true, searchTextFieldValue = searchTextFieldValue)
                    }
                }
            },
            onCameraMoving = {
                store.issue { stateFlow ->
                    stateFlow.update {
                        copy(allowMyLocationAutoMove = false)
                    }
                }
            },
            onClickMapLocation = { location ->
                store.issue { stateFlow ->
                    stateFlow.update {
                        copy(
                            allowMyLocationAutoMove = false,
                            selectedLocation = location,
                            selectedLocationName = null, // Update asynchronously using action
                        )
                    }
                }
            },
            onClickMyLocationButton = state.myLocation?.let { location ->
                {
                    store.issue { stateFlow ->
                        stateFlow.update {
                            copy(allowMyLocationAutoMove = false)
                        }
                        cameraMovesChannel.trySend(location)
                    }
                }
            },
            onClickSave = state.selectedLocation?.let { location ->
                {
                    store.issue { stateFlow ->
                        val name = state.selectedLocationName.orEmpty()
                        val textFieldValue = TextFieldValue(name, TextRange(name.length))
                        stateFlow.update {
                            copy(savingState = savingState ?: SavingState(location, textFieldValue))
                        }
                    }
                }
            },
            onBack = if (state.showSearch) {
                {
                    store.issue { stateFlow ->
                        stateFlow.update {
                            copy(showSearch = false)
                        }
                    }
                }
            } else {
                navigator::closeScreen
            },
        )
    }

    init {
        store.start(scope)
    }
}

private data class State(
    val locationPermissionGranted: Boolean,
    val myLocation: Location?, // The actual location of the user
    val allowMyLocationAutoMove: Boolean, // Should the map camera move to the user's location when it's first loaded?
    val selectedLocation: Location?, // The location the user has selected
    val selectedLocationName: String?, // What reverse geocoder found as a name
    val searchTextFieldValue: TextFieldValue, // Contents of the search field
    val showSearch: Boolean, // Whether the search overlay should be displayed
    val searchResults: List<PlaceSuggestion>, // The current search results for the searchTextFieldValue
    val saved: Boolean,
    val savingState: SavingState?,
)

private data class SavingState(val location: Location, val textFieldValue: TextFieldValue)

internal data class ViewState(
    val enableMyLocation: Boolean,
    val selectedLocation: Location?,
    val searchTextFieldValue: TextFieldValue,
    val showSearch: Boolean,
    val searchResults: List<SearchResultView>,
    val saveDialog: SaveDialog?,
    val onSearchTextFieldValueChange: (TextFieldValue) -> Unit,
    val onFocusSearchField: () -> Unit,
    val onCameraMoving: () -> Unit,
    val onClickMapLocation: (Location) -> Unit,
    val onClickMyLocationButton: (() -> Unit)?,
    val onBack: () -> Unit,
    val onClickSave: (() -> Unit)?,
)

internal data class SearchResultView(val title: String, val subTitle: String, val onClick: () -> Unit)

internal data class SaveDialog(
    val textFieldValue: TextFieldValue,
    val onTextFieldValue: (TextFieldValue) -> Unit,
    val onClickSave: (() -> Unit)?,
    val onDismiss: () -> Unit,
)
