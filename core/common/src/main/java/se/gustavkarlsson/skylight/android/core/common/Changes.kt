package se.gustavkarlsson.skylight.android.core.common

import kotlin.time.Duration
import kotlin.time.Instant

/**
 * When something starts or stops being true.
 */
public data class Changes(
    /**
     * Null if it's unknown.
     */
    public val isTrueAtStart: Boolean?,
    /**
     * Each time it changes, to the opposite of what it was before.
     */
    public val times: List<Instant>,
)

/**
 * Finds when [isTrue] changes between two of [times]. Stops at the first time that it's unknown (null) for.
 */
public fun findChanges(times: List<Instant>, isTrue: (Instant) -> Boolean?): Changes {
    val known = times.asSequence()
        .map { it to isTrue(it) }
        .takeWhile { (_, value) -> value != null }
        .toList()
    val changes = known.zipWithNext()
        .filter { (before, after) -> before.second != after.second }
        .map { (_, after) -> after.first }
    return Changes(isTrueAtStart = known.firstOrNull()?.second, times = changes)
}

/**
 * Returns [start] and every whole [step] after it, up to [length] ahead.
 */
public fun timesFrom(start: Instant, length: Duration, step: Duration): List<Instant> {
    val stepMillis = step.inWholeMilliseconds
    val firstStep = Instant.fromEpochMilliseconds((start.toEpochMilliseconds() / stepMillis + 1) * stepMillis)
    val end = start + length
    return listOf(start) + generateSequence(firstStep) { it + step }.takeWhile { it <= end }
}
