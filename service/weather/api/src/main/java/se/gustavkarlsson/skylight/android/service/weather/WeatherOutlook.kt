package se.gustavkarlsson.skylight.android.service.weather

import se.gustavkarlsson.skylight.android.core.common.findChanges
import se.gustavkarlsson.skylight.android.core.common.timesFrom
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * How clear the sky is ahead, with one bar per hour.
 */
public data class WeatherOutlook(
    /**
     * One bar per hour, or empty if there is no forecast ahead.
     */
    public val hours: List<Hour>,
    /**
     * When the sky clears, or null if it doesn't.
     */
    public val clearsAt: Instant?,
) {
    /**
     * @property clearFraction How much of the sky is free from clouds, from 0 to 1.
     */
    public data class Hour(
        public val time: Instant,
        public val clearFraction: Float,
        public val score: Score,
    )
}

/**
 * Returns null if there is no forecast data ahead of [start].
 */
public fun WeatherForecast.outlook(start: Instant): WeatherOutlook? {
    val hours = List(WEATHER_HOURS) { index -> start + index.hours }.mapNotNull { hour ->
        val weather = atTime(hour) ?: return@mapNotNull null
        WeatherOutlook.Hour(
            time = hour,
            clearFraction = 1 - weather.cloudPercentage / 100f,
            score = weather.score(),
        )
    }
    if (hours.isEmpty()) return null
    val clearsAt = findChanges(timesFrom(start, length = WEATHER_HOURS.hours, step = 30.minutes)) { time ->
        atTime(time)?.let { Chance.fromScore(it.score()) == Chance.HIGH }
    }
        .takeIf { it.isTrueAtStart == false }
        ?.times?.firstOrNull()
    return WeatherOutlook(hours, clearsAt)
}

private const val WEATHER_HOURS = 12
