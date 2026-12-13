package se.gustavkarlsson.skylight.android.service.kpindex

import se.gustavkarlsson.skylight.android.core.common.interpolateAt
import kotlin.time.Instant

/**
 * Interpolates the Kp index at [time], or returns null if it's outside the range of the forecast.
 */
public fun KpIndexForecast.atTime(time: Instant): KpIndex? =
    values.interpolateAt(time, KpIndex::timestamp, KpIndex::value)
        ?.let { KpIndex(it, time) }
