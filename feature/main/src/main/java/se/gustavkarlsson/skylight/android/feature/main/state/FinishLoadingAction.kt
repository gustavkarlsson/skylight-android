package se.gustavkarlsson.skylight.android.feature.main.state

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow

@Inject
internal class FinishLoadingAction() : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        stateFlow
            .filterIsInstance<State.Loading>()
            .collectLatest {
                stateFlow.update {
                    when (this) {
                        is State.Loading -> updateLoading()
                        is State.Ready -> this
                    }
                }
            }
    }
}

private fun State.Loading.updateLoading(): State {
    return if (locationServiceStatus != null && selectedPlace != null && places != null && settings != null) {
        State.Ready(
            permissions = permissions,
            locationServiceStatus = locationServiceStatus,
            currentLocation = currentLocation,
            currentLocationName = currentLocationName,
            currentTime = currentTime,
            selectedTime = selectedTime,
            selectedPlace = selectedPlace,
            selectedPlaceAuroraReport = selectedPlaceAuroraReport,
            selectedPlaceAuroraForecastReport = selectedPlaceAuroraForecastReport,
            search = search,
            places = places,
            settings = settings,
            placeToDelete = null,
        )
    } else {
        this
    }
}
