package se.gustavkarlsson.skylight.android.service.aurora

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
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
        assertThat(interpolateAt(T0 + 2.hours)).isEqualTo(3.0)
    }

    @Test
    fun interpolatesBetweenTimestamps() {
        assertThat(interpolateAt(T0 + 1.hours)).isEqualTo(2.0)
    }

    @Test
    fun returnsFirstValueAtStart() {
        assertThat(interpolateAt(T0)).isEqualTo(1.0)
    }

    @Test
    fun returnsLastValueAtEnd() {
        assertThat(interpolateAt(T0 + 3.hours)).isEqualTo(0.0)
    }

    @Test
    fun returnsNullBeforeFirst() {
        assertThat(interpolateAt(T0 - 1.hours)).isNull()
    }

    @Test
    fun returnsNullAfterLast() {
        assertThat(interpolateAt(T0 + 4.hours)).isNull()
    }

    @Test
    fun returnsNullForEmptyList() {
        val empty = emptyList<Pair<Instant, Double>>()

        assertThat(empty.interpolateAt(T0, { it.first }, { it.second })).isNull()
    }

    private companion object {
        val T0 = Instant.parse("2026-12-21T21:00:00Z")
    }
}
