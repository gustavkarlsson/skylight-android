package se.gustavkarlsson.skylight.android.core.common

import kotlin.time.Instant

/**
 * A value with a [timestamp].
 */
public interface Timestamped {
    public val timestamp: Instant
}

/**
 * A series of [Timestamped] values sorted by timestamp.
 */
public data class Forecast<T : Timestamped>(public val values: List<T>) {
    init {
        require(values.zipWithNext().all { (a, b) -> a.timestamp <= b.timestamp }) {
            "Values must be sorted by timestamp: $values"
        }
    }

    public operator fun plus(value: T): Forecast<T> = Forecast((values + value).sortedBy { it.timestamp })

    public companion object {
        public fun <T : Timestamped> sorted(values: List<T>): Forecast<T> = Forecast(values.sortedBy { it.timestamp })
    }
}
