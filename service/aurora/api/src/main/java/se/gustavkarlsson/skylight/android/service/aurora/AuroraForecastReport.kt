package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import kotlin.math.roundToInt
import kotlin.time.Instant

public data class AuroraForecastReport(
    val location: Location,
    val kpIndex: KpIndexForecast,
    val geomagLocation: GeomagLocation,
    val darkness: DarknessForecast,
    val weather: WeatherForecast,
) {
    /**
     * Interpolates every factor at [time].
     *
     * Returns null if [time] is outside the range of any forecast.
     */
    public fun atTime(time: Instant): CompleteAuroraReport? {
        val kpIndex = kpIndex.values.interpolateAt(time, KpIndex::timestamp, KpIndex::value)
            ?: return null
        val sunZenithAngle = darkness.values.interpolateAt(time, Darkness::timestamp, Darkness::sunZenithAngle)
            ?: return null
        val cloudPercentage = weather.values.interpolateAt(time, Weather::timestamp) { it.cloudPercentage.toDouble() }
            ?: return null
        return CompleteAuroraReport(
            location = location,
            kpIndex = KpIndex(kpIndex, time),
            geomagLocation = geomagLocation,
            darkness = Darkness(sunZenithAngle, time),
            weather = Weather(cloudPercentage.roundToInt(), time),
        )
    }
}
