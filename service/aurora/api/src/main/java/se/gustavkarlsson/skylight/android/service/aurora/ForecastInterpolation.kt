package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import kotlin.math.roundToInt
import kotlin.time.Instant

/**
 * Interpolates the Kp index at [time], or returns null if it's outside the range of the forecast.
 */
public fun KpIndexForecast.atTime(time: Instant): KpIndex? =
    values.interpolateAt(time, KpIndex::timestamp, KpIndex::value)
        ?.let { KpIndex(it, time) }

/**
 * Interpolates the darkness at [time], or returns null if it's outside the range of the forecast.
 */
public fun DarknessForecast.atTime(time: Instant): Darkness? =
    values.interpolateAt(time, Darkness::timestamp, Darkness::sunZenithAngle)
        ?.let { Darkness(it, time) }

/**
 * Interpolates the weather at [time], or returns null if it's outside the range of the forecast.
 */
public fun WeatherForecast.atTime(time: Instant): Weather? =
    values.interpolateAt(time, Weather::timestamp) { it.cloudPercentage.toDouble() }
        ?.let { Weather(it.roundToInt(), time) }
