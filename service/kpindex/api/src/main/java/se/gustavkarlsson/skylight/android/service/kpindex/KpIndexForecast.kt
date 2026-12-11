package se.gustavkarlsson.skylight.android.service.kpindex

/**
 * Forecast Kp indexes, sorted by timestamp.
 */
public data class KpIndexForecast(val values: List<KpIndex>) {
    init {
        require(values.zipWithNext().all { (a, b) -> a.timestamp <= b.timestamp }) {
            "Values must be sorted by timestamp: $values"
        }
    }

    public operator fun plus(value: KpIndex): KpIndexForecast = sorted(values + value)

    public companion object {
        public fun sorted(values: List<KpIndex>): KpIndexForecast = KpIndexForecast(values.sortedBy { it.timestamp })
    }
}
