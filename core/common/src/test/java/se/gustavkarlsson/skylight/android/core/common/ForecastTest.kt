package se.gustavkarlsson.skylight.android.core.common

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import kotlin.time.Instant

class ForecastTest {

    private data class Value(override val timestamp: Instant) : Timestamped

    private val t0 = Instant.parse("2026-12-21T21:00:00Z")
    private val t1 = Instant.parse("2026-12-21T22:00:00Z")

    @Test
    fun rejectsUnsortedValues() {
        val result = runCatching { Forecast(listOf(Value(t1), Value(t0))) }

        expect(result.isFailure).toEqual(true)
    }

    @Test
    fun sortedOrdersValues() {
        val forecast = Forecast.sorted(listOf(Value(t1), Value(t0)))

        expect(forecast.values).toContainExactly(Value(t0), Value(t1))
    }

    @Test
    fun plusAddsAndKeepsSorted() {
        val forecast = Forecast(listOf(Value(t1))) + Value(t0)

        expect(forecast.values).toContainExactly(Value(t0), Value(t1))
    }
}
