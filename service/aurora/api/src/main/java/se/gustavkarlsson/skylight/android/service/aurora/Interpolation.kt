package se.gustavkarlsson.skylight.android.service.aurora

import kotlin.time.Instant

/**
 * Linearly interpolates a value at [time] in this list, which must be sorted by [timestamp].
 *
 * Returns null if [time] is before the first or after the last entry.
 */
internal fun <T> List<T>.interpolateAt(
    time: Instant,
    timestamp: (T) -> Instant,
    value: (T) -> Double,
): Double? {
    val afterIndex = indexOfFirst { timestamp(it) >= time }
    if (afterIndex == -1) return null
    val after = this[afterIndex]
    if (timestamp(after) == time) return value(after)
    if (afterIndex == 0) return null
    val before = this[afterIndex - 1]
    val fraction = (time - timestamp(before)) / (timestamp(after) - timestamp(before))
    return value(before) + (value(after) - value(before)) * fraction
}
