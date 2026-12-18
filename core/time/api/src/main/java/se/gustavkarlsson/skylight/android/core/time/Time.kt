package se.gustavkarlsson.skylight.android.core.time

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * The app's clock. Read the current time through this, never from the system clock, so a debug override reaches every
 * consumer.
 *
 * Use [now] to stamp or decide something once, and [nowFlow] for anything that shows the time or keeps recomputing from
 * it.
 */
public interface Time {
    /**
     * The current time.
     */
    public fun now(): Instant

    /**
     * The current time, emitted immediately on collection and then every [interval] after the previous emission. When the
     * clock changes (such as a debug override being set, changed or cleared), it emits the new time immediately and
     * restarts the interval. Consecutive emissions may be equal.
     */
    public fun nowFlow(interval: Duration): Flow<Instant>

    public fun timeZone(): TimeZone
}
