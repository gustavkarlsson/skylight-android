package se.gustavkarlsson.skylight.android.service.darkness

import se.gustavkarlsson.skylight.android.core.common.Changes
import se.gustavkarlsson.skylight.android.core.common.findChanges
import se.gustavkarlsson.skylight.android.core.common.timesFrom
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * The sun's path over 24 hours, and when it becomes or stops being dark enough.
 */
public data class DarknessOutlook(
    /**
     * The sun's elevation, evenly spaced from the selected time.
     */
    public val elevations: List<Elevation>,
    public val darkEnoughElevation: Double,
    /**
     * About the polar night or midnight sun, or null if the sun both rises and sets.
     */
    public val note: Note?,
    /**
     * When it becomes or stops being dark enough.
     */
    public val changes: Changes,
) {
    /**
     * @property elevation Degrees above the horizon.
     */
    public data class Elevation(public val time: Instant, public val elevation: Double)

    public enum class Note {
        POLAR_NIGHT,
        MIDNIGHT_SUN,
    }
}

/**
 * Returns null if the forecast doesn't span a full 24 hours from [start], since without the whole path there's no
 * telling whether it gets dark.
 */
public fun DarknessForecast.outlook(start: Instant): DarknessOutlook? {
    val elevations = List((SUN_PATH_LENGTH / SUN_PATH_STEP).toInt() + 1) { index ->
        val time = start + SUN_PATH_STEP * index
        atTime(time)?.let { DarknessOutlook.Elevation(time, it.sunElevation) }
    }
    if (elevations.any { it == null }) return null
    val sunElevations = elevations.mapNotNull { it }
    val darkness = findChanges(timesFrom(start, length = SUN_PATH_LENGTH, step = 10.minutes)) { time ->
        atTime(time)?.let { isDarkEnough(it) }
    }
    return DarknessOutlook(
        elevations = sunElevations,
        darkEnoughElevation = darkEnoughElevation,
        note = when {
            sunElevations.all { it.elevation < SUNRISE_ELEVATION } -> DarknessOutlook.Note.POLAR_NIGHT
            sunElevations.all { it.elevation > SUNRISE_ELEVATION } -> DarknessOutlook.Note.MIDNIGHT_SUN
            else -> null
        },
        changes = darkness,
    )
}

private val darkEnoughElevation: Double by lazy {
    generateSequence(0) { it + 1 }
        .map { tenths -> Darkness(sunZenithAngle = 90 + tenths / 10.0, timestamp = Instant.DISTANT_PAST) }
        .takeWhile { it.sunZenithAngle <= 180 }
        .firstOrNull { isDarkEnough(it) }
        ?.sunElevation ?: -90.0
}

private fun isDarkEnough(darkness: Darkness): Boolean =
    darkness.score().value >= DARK_ENOUGH_CHANCE

private val Darkness.sunElevation: Double get() = 90 - sunZenithAngle

private val SUN_PATH_LENGTH = 24.hours
private val SUN_PATH_STEP = 30.minutes
private const val DARK_ENOUGH_CHANCE = 0.5

/** Below the horizon, since the sun is a disc and the atmosphere bends its light. */
private const val SUNRISE_ELEVATION = -0.8
