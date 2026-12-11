package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * The times the slider can select, starting with null for now, and which one is selected.
 */
internal data class TimeSlider(
    val times: List<Instant?>,
    val selectedIndex: Int,
) {
    val selectedTime: Instant? get() = times[selectedIndex]
}

/**
 * Returns a slider over the whole [step]s after [now] that are in [range], at most [maxLength] ahead.
 *
 * [selectedTime] snaps to the next step, or to the last one if it's beyond the end. A time that has passed selects
 * now. Returns null if there is no step to select.
 */
internal fun createTimeSlider(
    now: Instant,
    selectedTime: Instant?,
    range: ClosedRange<Instant>,
    step: Duration = 30.minutes,
    maxLength: Duration = 3.days,
): TimeSlider? {
    val end = minOf(range.endInclusive, now + maxLength)
    val stepMillis = step.inWholeMilliseconds
    val firstStep = Instant.fromEpochMilliseconds((now.toEpochMilliseconds() / stepMillis + 1) * stepMillis)
    val times = generateSequence(firstStep) { it + step }
        .takeWhile { it <= end }
        .filter { it >= range.start }
        .toList()
    if (times.isEmpty()) return null
    val selectedIndex = if (selectedTime == null || selectedTime <= now) {
        0
    } else {
        val index = times.indexOfFirst { it >= selectedTime }
        1 + if (index == -1) times.lastIndex else index
    }
    return TimeSlider(listOf(null) + times, selectedIndex)
}
