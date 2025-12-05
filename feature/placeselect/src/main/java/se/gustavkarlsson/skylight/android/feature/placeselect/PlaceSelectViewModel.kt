package se.gustavkarlsson.skylight.android.feature.placeselect

import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.graphics.vector.ImageVector
import arrow.core.NonEmptyList
import arrow.core.getOrElse
import arrow.core.none
import arrow.core.some
import com.ioki.textref.TextRef
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.R
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.core.entities.Loadable
import se.gustavkarlsson.skylight.android.core.entities.Loading
import se.gustavkarlsson.skylight.android.core.utils.mapState
import se.gustavkarlsson.skylight.android.lib.location.LocationProvider
import se.gustavkarlsson.skylight.android.lib.navigation.Navigator
import se.gustavkarlsson.skylight.android.lib.navigation.Screens
import se.gustavkarlsson.skylight.android.lib.places.Place
import se.gustavkarlsson.skylight.android.lib.places.PlaceId
import se.gustavkarlsson.skylight.android.lib.places.PlacesRepository
import se.gustavkarlsson.skylight.android.lib.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocoder
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocodingResult
import se.gustavkarlsson.skylight.android.lib.settings.Settings
import se.gustavkarlsson.skylight.android.lib.settings.SettingsRepository
import se.gustavkarlsson.skylight.android.lib.ui.CoroutineScopedService
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons

@Inject
@ViewModelScope
internal class PlaceSelectViewModel(
    private val locationProvider: LocationProvider,
    private val reverseGeocoder: ReverseGeocoder,
    private val settingsRepository: SettingsRepository,
    private val placesRepository: PlacesRepository,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val navigator: Navigator,
    private val screens: Screens,
) : CoroutineScopedService() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val store = Store(
        State(
            settings = none(),
            currentLocationGeocodingResult = none(),
            places = none(),
        ),
        startActions = listOf(
            Action { stateFlow ->
                settingsRepository.stream().collect { settings ->
                    stateFlow.update {
                        copy(settings = settings.some())
                    }
                }
            },
            Action { stateFlow ->
                placesRepository.stream().collect { places ->
                    stateFlow.update {
                        copy(places = places.some())
                    }
                }
            },
            Action { stateFlow ->
                locationProvider.stream().flatMapLatest { loadableLocationResult ->
                    loadableLocationResult.fold(
                        ifEmpty = { flowOf(Loading) },
                        ifSome = { locationResult ->
                            locationResult.fold(
                                ifLeft = { flowOf(Loading) },
                                ifRight = { location -> reverseGeocoder.stream(location) },
                            )
                        },
                    )
                }.collectLatest { result ->
                    stateFlow.update {
                        copy(currentLocationGeocodingResult = result)
                    }
                }
            },
        ),
    )

    val state: StateFlow<ViewState> = store.state.mapState { state ->
        ViewState(
            currentPlaceItem = createCurrentPlaceItem(state),
            savedItems = state.places
                .map { it.filterIsInstance<Place.Saved>() }
                .getOrElse { emptyList() }
                .sortedByDescending { it.lastChanged }
                .map { savedPlace ->
                    savedPlace.toPlaceItem(state)
                },
            deleteDialogData = state.pendingDeletion?.let { place ->
                DeleteDialogData(
                    onDismiss = {
                        cancelPendingDeletion()
                    },
                    onClickConfirm = {
                        deletePlace(place)
                    },
                    onClickCancel = {
                        cancelPendingDeletion()
                    },
                    title = TextRef.string("Do you want to delete ${place.name}?"),
                )
            },
            onClickSearchFab = {
                navigator.goTo(screens.placeSearch)
            },
        )
    }

    init {
        store.start(scope)
    }

    private fun createCurrentPlaceItem(state: State): PlaceItem {
        val currentLocationName = state.currentLocationGeocodingResult.flatMap { it.getOrNone() }
        val notificationsEnabled =
            state.settings.map { Place.Current.id in it.placeIdsWithNotification }.getOrElse { false }
        return PlaceItem(
            key = Place.Current.id.value,
            title = currentLocationName.map { TextRef.string(it) }
                .getOrElse { TextRef.stringRes(R.string.your_location) },
            subtitle = if (currentLocationName.isSome()) {
                TextRef.stringRes(R.string.your_location)
            } else {
                null
            },
            icon = Icons.MyLocation,
            trailingIcon = if (notificationsEnabled) {
                Icons.Notifications
            } else {
                null
            },
            onClick = {
                selectAndNavigateToPlace(Place.Current.id)
            },
            onLongClick = null,
        )
    }

    private fun Place.Saved.toPlaceItem(state: State): PlaceItem {
        val notificationsEnabled = state.settings.map { id in it.placeIdsWithNotification }.getOrElse { false }
        return PlaceItem(
            key = id.value,
            title = TextRef.string(name),
            subtitle = null,
            icon = Icons.History, // FIXME find better icon
            trailingIcon = if (notificationsEnabled) {
                Icons.Notifications
            } else {
                null
            },
            onClick = {
                selectAndNavigateToPlace(id)
            },
            onLongClick = {
                store.issue { stateFlow -> stateFlow.update { copy(pendingDeletion = this@toPlaceItem) } }
            },
        )
    }

    private val selectMutex = Mutex()
    private fun selectAndNavigateToPlace(placeId: PlaceId) {
        if (selectMutex.tryLock()) {
            scope.launch {
                try {
                    selectedPlaceRepository.set(placeId)
                    navigator.goTo(screens.main)
                } finally {
                    selectMutex.unlock()
                }
            }
        }
    }

    private fun deletePlace(place: Place.Saved) {
        scope.launch {
            placesRepository.delete(place.id)
            store.issue { stateFlow -> stateFlow.update { copy(pendingDeletion = null) } }
        }
    }

    private fun cancelPendingDeletion() {
        store.issue { stateFlow -> stateFlow.update { copy(pendingDeletion = null) } }
    }
}

private data class State(
    val settings: Loadable<Settings>,
    val places: Loadable<NonEmptyList<Place>>,
    val currentLocationGeocodingResult: Loadable<ReverseGeocodingResult>,
    val pendingDeletion: Place.Saved? = null,
)

internal data class ViewState(
    val currentPlaceItem: PlaceItem,
    val savedItems: List<PlaceItem>,
    val deleteDialogData: DeleteDialogData?,
    val onClickSearchFab: () -> Unit,
)

internal data class PlaceItem(
    val key: Any,
    val title: TextRef,
    val subtitle: TextRef?,
    val icon: ImageVector,
    val trailingIcon: ImageVector?,
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)?,
)

internal data class DeleteDialogData(
    val onDismiss: () -> Unit,
    val onClickConfirm: () -> Unit,
    val onClickCancel: () -> Unit,
    val title: TextRef,
)
