package se.gustavkarlsson.skylight.android.feature.main.impl.state

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository
import se.gustavkarlsson.skylight.android.service.places.savedLocation

internal class StreamSelectedPlaceAction @Inject constructor(
    private val selectedPlaceRepository: SelectedPlaceRepository,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        selectedPlaceRepository.stream()
            .distinctUntilChanged()
            .collectLatest { selectedPlace ->
                stateFlow.update {
                    val sameLocation = selectedPlace.savedLocation == this.selectedPlace?.savedLocation
                    val newReport = if (sameLocation) {
                        selectedAuroraReport
                    } else {
                        LoadableAuroraReport.LOADING // TODO Get from cache?
                    }
                    val newForecastReport = if (sameLocation) selectedForecastReport else null
                    val newTime = if (sameLocation) selectedTime else null
                    when (this) {
                        is State.Loading -> copy(
                            selectedPlace = selectedPlace,
                            selectedAuroraReport = newReport,
                            selectedForecastReport = newForecastReport,
                            selectedTime = newTime,
                        )
                        is State.Ready -> copy(
                            selectedPlace = selectedPlace,
                            selectedAuroraReport = newReport,
                            selectedForecastReport = newForecastReport,
                            selectedTime = newTime,
                        )
                    }
                }
            }
    }
}
