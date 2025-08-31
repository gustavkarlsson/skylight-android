package se.gustavkarlsson.skylight.android.feature.main.state

import kotlinx.coroutines.delay
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.lib.time.Time
import kotlin.time.Duration.Companion.seconds

@Inject
internal class SetCurrentTime(
    private val time: Time,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        while (true) {
            delay(1.seconds)
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(currentTime = time.now())
                    is State.Ready -> copy(currentTime = time.now())
                }
            }
        }
    }
}
