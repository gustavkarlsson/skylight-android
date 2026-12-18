package se.gustavkarlsson.skylight.android.service.weather

import ch.tutteli.atrium.api.fluent.en_GB.notToEqualNull
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toHaveSize
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class WeatherOutlookTest {

    private val start = Instant.parse("2026-12-21T21:00:00Z")
    private val forecast = WeatherForecast(
        listOf(
            Weather(100, start),
            Weather(100, start + 6.hours),
            Weather(0, start + 12.hours),
        ),
    )

    @Test
    fun hasOneBarPerHour() {
        val outlook = forecast.outlook(start)

        expect(outlook?.hours).notToEqualNull().toHaveSize(12)
    }

    @Test
    fun returnsNullWithoutForecastDataAhead() {
        val empty = WeatherForecast(emptyList())

        expect(empty.outlook(start)).toEqual(null)
    }
}
