package se.gustavkarlsson.skylight.android.service.weather.impl

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.serialization.json.Json
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.weather.Weather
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

        expect(forecast.values).toContainExactly(
            Weather(20, Instant.fromEpochSeconds(1796952600)),
            Weather(75, Instant.fromEpochSeconds(1796963400)),
        )
    }
}
