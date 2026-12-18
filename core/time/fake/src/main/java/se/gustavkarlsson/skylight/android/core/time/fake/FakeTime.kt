package se.gustavkarlsson.skylight.android.core.time.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.TimeZone
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A [Time] that only changes when [set]. [nowFlow] ignores its interval: it emits the current time on collection and
 * then each time it is [set] to a new value.
 */
public class FakeTime(
    initial: Instant,
    private val timeZone: TimeZone = TimeZone.UTC,
) : Time {
    private val instant = MutableStateFlow(initial)

    public fun set(instant: Instant) {
        this.instant.value = instant
    }

    override fun now(): Instant = instant.value

    override fun nowFlow(interval: Duration): Flow<Instant> = instant

    override fun timeZone(): TimeZone = timeZone
}
