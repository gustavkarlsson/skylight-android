package se.gustavkarlsson.skylight.android.feature.main.impl.state

import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository

internal class StreamPlacesAction @Inject constructor(
    private val placesRepository: PlacesRepository,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        placesRepository.stream().collectLatest { places ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(places = places)
                    is State.Ready -> copy(places = places)
                }
            }
        }
    }
}
