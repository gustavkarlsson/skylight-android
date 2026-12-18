package se.gustavkarlsson.skylight.android.core.common

import ch.tutteli.atrium.api.fluent.en_GB.toBeEmpty
import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ChangesTest {

    private val start = Instant.parse("2026-12-12T22:10:00Z")
    private val times = List(5) { start + it.hours }

    @Test
    fun findsEachChange() {
        val changes = findChanges(times) { it == times[0] || it >= times[3] }

        expect(changes.isTrueAtStart).toEqual(true)
        expect(changes.times).toContainExactly(times[1], times[3])
    }

    @Test
    fun hasNoTimesWhenNothingChanges() {
        val changes = findChanges(times) { false }

        expect(changes.isTrueAtStart).toEqual(false)
        expect(changes.times).toBeEmpty()
    }

    @Test
    fun stopsAtTheFirstUnknown() {
        val changes = findChanges(times) { if (it == times[2]) null else it >= times[1] }

        expect(changes.times).toContainExactly(times[1])
    }

    @Test
    fun startIsUnknown() {
        expect(findChanges(times) { null }.isTrueAtStart).toEqual(null)
    }

    @Test
    fun timesAreTheStartAndWholeSteps() {
        expect(timesFrom(start, length = 1.hours, step = 30.minutes)).toContainExactly(
            start,
            Instant.parse("2026-12-12T22:30:00Z"),
            Instant.parse("2026-12-12T23:00:00Z"),
        )
    }
}
