package se.gustavkarlsson.skylight.android.service.darkness

import se.gustavkarlsson.skylight.android.core.common.interpolateAt
import kotlin.time.Instant

/**
 * Interpolates the darkness at [time], or returns null if it's outside the range of the forecast.
 */
public fun DarknessForecast.atTime(time: Instant): Darkness? =
    values.interpolateAt(time, Darkness::timestamp, Darkness::sunZenithAngle)
        ?.let { Darkness(it, time) }
