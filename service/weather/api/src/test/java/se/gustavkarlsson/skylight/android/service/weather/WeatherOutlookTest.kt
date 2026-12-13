package se.gustavkarlsson.skylight.android.service.weather

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isNotNull
import assertk.assertions.isNull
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

        assertThat(outlook?.hours).isNotNull().hasSize(12)
    }

    @Test
    fun returnsNullWithoutForecastDataAhead() {
        val empty = WeatherForecast(emptyList())

        assertThat(empty.outlook(start)).isNull()
    }
}
