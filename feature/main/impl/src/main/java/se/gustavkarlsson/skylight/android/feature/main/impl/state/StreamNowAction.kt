package se.gustavkarlsson.skylight.android.feature.main.impl.state

import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.core.time.Time
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

/**
 * Keeps [State.now] current, so the view state follows the clock (and its debug override) without reading it itself.
 */
internal class StreamNowAction @Inject constructor(
    private val time: Time,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        time.nowFlow(1.minutes).collect { now ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(now = now)
                    is State.Ready -> copy(now = now)
                }
            }
        }
    }
}
