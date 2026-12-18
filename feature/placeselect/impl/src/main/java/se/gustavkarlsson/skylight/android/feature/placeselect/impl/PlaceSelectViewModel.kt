package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import com.ioki.textref.TextRef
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
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen
import se.gustavkarlsson.skylight.android.service.aurora.AuroraEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.AuroraReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocoder
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

@HiltViewModel
internal class PlaceSelectViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val selectedPlaceRepository: SelectedPlaceRepository,
    private val settingsRepository: SettingsRepository,
    private val auroraReportProvider: AuroraReportProvider,
    private val auroraEvaluator: AuroraEvaluator,
    private val locationProvider: LocationProvider,
    reverseGeocoder: ReverseGeocoder,
    private val navigator: Navigator,
    private val chanceFormatter: Formatter<Chance>,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    private val placeToEdit = MutableStateFlow<Place?>(null)

    private fun onClickPlace(place: Place) {
        viewModelScope.launch {
            selectedPlaceRepository.set(place.id)
            // Idempotent, so that double clicks don't close the screen below
            navigator.update { backstack -> backstack.dropLastWhile { it is PlaceSelectScreen } }
        }
    }

    private fun onBackClick() = navigator.closeScreen()

    private fun onAddPlaceClick() = navigator.goTo(PlaceSearchScreen())

    private fun onSettingsClick() = navigator.goTo(SettingsScreen())

    private fun onReorder(ids: List<PlaceId.Saved>) {
        viewModelScope.launch { placesRepository.reorder(ids) }
    }

    private fun onClickEdit(place: Place) {
        placeToEdit.value = place
    }

    private fun onSave(place: Place, name: String, notifications: Boolean) {
        placeToEdit.value = null
        viewModelScope.launch {
            if (place is Place.Saved) {
                placesRepository.rename(place.id, name)
            }
            settingsRepository.setPlaceNotification(place.id, notifications)
        }
    }

    private fun onDelete(place: Place.Saved) {
        placeToEdit.value = null
        viewModelScope.launch { placesRepository.delete(place.id) }
    }

    private fun onDismissDialog() {
        placeToEdit.value = null
    }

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

    @OptIn(ExperimentalCoroutinesApi::class)
    private val chances: Flow<Map<PlaceId, CombinedScore?>> = placesRepository.stream()
        .flatMapLatest { places ->
            combine(places.map { place -> placeChance(place) }) { pairs -> pairs.toMap() }
        }
        .distinctUntilChanged()

    private val placesWithChances = combine(
        placesRepository.stream(),
        chances,
    ) { places, chances -> places to chances }

    val state: StateFlow<ViewState> = combine(
        placesWithChances,
        selectedPlaceRepository.stream(),
        settingsRepository.stream(),
        currentLocationName,
        placeToEdit,
    ) { (places, chances), selectedPlace, settings, currentLocationName, placeToEdit ->
        ViewState(
            items = createPlaceItems(
                places = places,
                selectedPlaceId = selectedPlace.id,
                notificationPlaceIds = settings.placeIdsWithNotification,
                currentLocationName = currentLocationName,
                chances = chances.mapValues { (_, chance) -> chance.toChanceSummary() },
            ),
            placeToEdit = placeToEdit,
            onClickPlace = ::onClickPlace,
            onBackClick = ::onBackClick,
            onAddPlaceClick = ::onAddPlaceClick,
            onSettingsClick = ::onSettingsClick,
            onReorder = ::onReorder,
            onClickEdit = ::onClickEdit,
            onSave = ::onSave,
            onDelete = ::onDelete,
            onDismissDialog = ::onDismissDialog,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), ViewState.INITIAL)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun placeChance(place: Place): Flow<Pair<PlaceId, CombinedScore?>> =
        placeLocation(place).flatMapLatest { location ->
            if (location == null) {
                flowOf(place.id to null)
            } else {
                auroraReportProvider.stream(location).map { report ->
                    place.id to report.toCompleteAuroraReport()?.let(auroraEvaluator::combine)
                }
            }
        }

    private fun placeLocation(place: Place): Flow<Location?> = when (place) {
        Place.Current -> locationProvider.stream().map { loadable -> loadable.getOrNull()?.getOrNull() }
        is Place.Saved -> flowOf(place.location)
    }

    private fun CombinedScore?.toChanceSummary(): ChanceSummary? =
        this?.let {
            ChanceSummary(
                text = chanceFormatter.format(it.chance),
                score = it.score.value,
                limitingFactorText = it.limitingFactor?.toLimitingText(),
            )
        }
}

private fun Factor.toLimitingText(): TextRef = TextRef.stringRes(
    when (this) {
        Factor.WEATHER -> R.string.limiting_weather
        Factor.DARKNESS -> R.string.limiting_darkness
        Factor.GEOMAG_LOCATION -> R.string.limiting_geomag_location
        Factor.KP_INDEX -> R.string.limiting_kp_index
    },
)

@Immutable
internal data class ViewState(
    val items: List<PlaceItem>,
    val placeToEdit: Place?,
    val onClickPlace: (Place) -> Unit,
    val onBackClick: () -> Unit,
    val onAddPlaceClick: () -> Unit,
    val onSettingsClick: () -> Unit,
    val onReorder: (List<PlaceId.Saved>) -> Unit,
    val onClickEdit: (Place) -> Unit,
    val onSave: (Place, String, Boolean) -> Unit,
    val onDelete: (Place.Saved) -> Unit,
    val onDismissDialog: () -> Unit,
) {
    companion object {
        val INITIAL = ViewState(
            items = emptyList(),
            placeToEdit = null,
            onClickPlace = {},
            onBackClick = {},
            onAddPlaceClick = {},
            onSettingsClick = {},
            onReorder = {},
            onClickEdit = {},
            onSave = { _, _, _ -> },
            onDelete = {},
            onDismissDialog = {},
        )
    }
}
