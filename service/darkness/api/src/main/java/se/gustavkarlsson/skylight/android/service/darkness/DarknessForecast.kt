package se.gustavkarlsson.skylight.android.service.darkness

/**
 * Forecast darkness, sorted by timestamp.
 */
public data class DarknessForecast(val values: List<Darkness>) {
    init {
        require(values.zipWithNext().all { (a, b) -> a.timestamp <= b.timestamp }) {
            "Values must be sorted by timestamp: $values"
        }
    }

    public operator fun plus(value: Darkness): DarknessForecast = sorted(values + value)

    public companion object {
        public fun sorted(values: List<Darkness>): DarknessForecast = DarknessForecast(values.sortedBy { it.timestamp })
    }
}
