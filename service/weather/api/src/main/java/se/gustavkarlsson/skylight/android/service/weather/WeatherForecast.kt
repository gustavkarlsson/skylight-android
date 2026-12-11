package se.gustavkarlsson.skylight.android.service.weather

/**
 * Forecast weather, sorted by timestamp.
 */
public data class WeatherForecast(val values: List<Weather>) {
    init {
        require(values.zipWithNext().all { (a, b) -> a.timestamp <= b.timestamp }) {
            "Values must be sorted by timestamp: $values"
        }
    }

    public operator fun plus(value: Weather): WeatherForecast = sorted(values + value)

    public companion object {
        public fun sorted(values: List<Weather>): WeatherForecast = WeatherForecast(values.sortedBy { it.timestamp })
    }
}
