package se.gustavkarlsson.skylight.android.feature.main.state

import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import kotlin.time.Instant

internal data class SetSelectedTime(
    private val time: Instant,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        stateFlow.update {
            when (this) {
                is State.Loading -> copy(selectedTime = time)
                is State.Ready -> copy(selectedTime = time)
            }
        }
    }
}
