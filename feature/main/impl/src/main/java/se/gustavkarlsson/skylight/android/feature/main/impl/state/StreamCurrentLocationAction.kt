package se.gustavkarlsson.skylight.android.feature.main.impl.state

import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.core.location.LocationProvider

internal class StreamCurrentLocationAction @Inject constructor(
    private val locationProvider: LocationProvider,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        locationProvider.stream().collectLatest { location ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(currentLocation = location)
                    is State.Ready -> copy(currentLocation = location)
                }
            }
        }
    }
}
