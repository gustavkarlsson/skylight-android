package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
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

        assertThat(changes.isTrueAtStart).isEqualTo(true)
        assertThat(changes.times).containsExactly(times[1], times[3])
    }

    @Test
    fun hasNoTimesWhenNothingChanges() {
        val changes = findChanges(times) { false }

        assertThat(changes.isTrueAtStart).isEqualTo(false)
        assertThat(changes.times).isEmpty()
    }

    @Test
    fun stopsAtTheFirstUnknown() {
        val changes = findChanges(times) { if (it == times[2]) null else it >= times[1] }

        assertThat(changes.times).containsExactly(times[1])
    }

    @Test
    fun startIsUnknown() {
        assertThat(findChanges(times) { null }.isTrueAtStart).isNull()
    }

    @Test
    fun timesAreTheStartAndWholeSteps() {
        assertThat(timesFrom(start, length = 1.hours, step = 30.minutes)).containsExactly(
            start,
            Instant.parse("2026-12-12T22:30:00Z"),
            Instant.parse("2026-12-12T23:00:00Z"),
        )
    }
}
