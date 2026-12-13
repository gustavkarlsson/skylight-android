package se.gustavkarlsson.skylight.android.service.weather

import se.gustavkarlsson.skylight.android.core.common.interpolateAt
import kotlin.math.roundToInt
import kotlin.time.Instant

/**
 * Interpolates the weather at [time], or returns null if it's outside the range of the forecast.
 */
public fun WeatherForecast.atTime(time: Instant): Weather? =
    values.interpolateAt(time, Weather::timestamp) { it.cloudPercentage.toDouble() }
        ?.let { Weather(it.roundToInt(), time) }
