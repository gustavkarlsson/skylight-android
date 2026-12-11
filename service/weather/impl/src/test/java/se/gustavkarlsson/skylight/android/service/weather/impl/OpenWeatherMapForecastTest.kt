package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import assertk.assertThat
import assertk.assertions.containsExactly
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.time.Instant

class OpenWeatherMapForecastTest {

    @Test
    fun mapsResponseToForecastSortedByTimestamp() {
        val json = """
            {"cod":"200","list":[
                {"dt":1796963400,"main":{"temp":260.1},"clouds":{"all":75}},
                {"dt":1796952600,"main":{"temp":261.3},"clouds":{"all":20}}
            ]}
        """.trimIndent()

        val forecast = Json { ignoreUnknownKeys = true }
            .decodeFromString<OpenWeatherMapForecast>(json)
            .toWeatherForecast()

        assertThat(forecast.values).containsExactly(
            Weather(20, Instant.fromEpochSeconds(1796952600)),
            Weather(75, Instant.fromEpochSeconds(1796963400)),
        )
    }
}
