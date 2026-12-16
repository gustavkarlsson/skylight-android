package se.gustavkarlsson.skylight.android.core.common

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import org.junit.Test
import kotlin.time.Instant

class ForecastTest {

    private data class Value(override val timestamp: Instant) : Timestamped

    private val t0 = Instant.parse("2026-12-21T21:00:00Z")
    private val t1 = Instant.parse("2026-12-21T22:00:00Z")

    @Test
    fun rejectsUnsortedValues() {
        val result = runCatching { Forecast(listOf(Value(t1), Value(t0))) }

        assertThat(result.isFailure).isEqualTo(true)
    }

    @Test
    fun sortedOrdersValues() {
        val forecast = Forecast.sorted(listOf(Value(t1), Value(t0)))

        assertThat(forecast.values).containsExactly(Value(t0), Value(t1))
    }

    @Test
    fun plusAddsAndKeepsSorted() {
        val forecast = Forecast(listOf(Value(t1))) + Value(t0)

        assertThat(forecast.values).containsExactly(Value(t0), Value(t1))
    }
}
