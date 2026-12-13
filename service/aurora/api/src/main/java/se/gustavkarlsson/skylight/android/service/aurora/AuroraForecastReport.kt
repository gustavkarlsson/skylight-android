package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.atTime
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.atTime
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.atTime
import kotlin.time.Instant

public data class AuroraForecastReport(
    val location: Location,
    val kpIndex: KpIndexForecast,
    val geomagLocation: GeomagLocation,
    val darkness: DarknessForecast,
    val weather: WeatherForecast,
) {
    /**
     * The times that [atTime] returns a report for, or null if the forecasts don't overlap.
     */
    public val timeRange: ClosedRange<Instant>?
        get() {
            val timestamps = listOf(
                kpIndex.values.map { it.timestamp },
                darkness.values.map { it.timestamp },
                weather.values.map { it.timestamp },
            )
            if (timestamps.any { it.isEmpty() }) return null
            val start = timestamps.maxOf { it.first() }
            val end = timestamps.minOf { it.last() }
            return if (start <= end) start..end else null
        }

    /**
     * Interpolates every factor at [time].
     *
     * Returns null if [time] is outside the range of any forecast.
     */
    public fun atTime(time: Instant): CompleteAuroraReport? {
        return CompleteAuroraReport(
            location = location,
            kpIndex = kpIndex.atTime(time) ?: return null,
            geomagLocation = geomagLocation,
            darkness = darkness.atTime(time) ?: return null,
            weather = weather.atTime(time) ?: return null,
        )
    }
}
