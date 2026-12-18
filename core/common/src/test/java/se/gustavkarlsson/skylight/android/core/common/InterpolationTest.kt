package se.gustavkarlsson.skylight.android.core.common

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class InterpolationTest {

    private val values = listOf(
        T0 to 1.0,
        T0 + 2.hours to 3.0,
        T0 + 3.hours to 0.0,
    )

    private fun interpolateAt(time: Instant) =
        values.interpolateAt(time, timestamp = { it.first }, value = { it.second })

    @Test
    fun returnsExactValueAtTimestamp() {
        expect(interpolateAt(T0 + 2.hours)).toEqual(3.0)
    }

    @Test
    fun interpolatesBetweenTimestamps() {
        expect(interpolateAt(T0 + 1.hours)).toEqual(2.0)
    }

    @Test
    fun returnsFirstValueAtStart() {
        expect(interpolateAt(T0)).toEqual(1.0)
    }

    @Test
    fun returnsLastValueAtEnd() {
        expect(interpolateAt(T0 + 3.hours)).toEqual(0.0)
    }

    @Test
    fun returnsNullBeforeFirst() {
        expect(interpolateAt(T0 - 1.hours)).toEqual(null)
    }

    @Test
    fun returnsNullAfterLast() {
        expect(interpolateAt(T0 + 4.hours)).toEqual(null)
    }

    @Test
    fun returnsNullForEmptyList() {
        val empty = emptyList<Pair<Instant, Double>>()

        expect(empty.interpolateAt(T0, { it.first }, { it.second })).toEqual(null)
    }

    private companion object {
        val T0 = Instant.parse("2026-12-21T21:00:00Z")
    }
}
