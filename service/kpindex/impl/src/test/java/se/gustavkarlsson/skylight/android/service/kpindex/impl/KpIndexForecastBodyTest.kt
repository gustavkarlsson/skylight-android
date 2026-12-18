package se.gustavkarlsson.skylight.android.service.kpindex.impl

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.serialization.json.Json
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import kotlin.time.Instant

class KpIndexForecastBodyTest {

    @Test
    fun mapsResponseToForecastSortedByTimestamp() {
        val json = """
            {"kpIndexes":[
                {"value":3.0,"timestamp":1796963400000},
                {"value":2.33,"timestamp":1796952600000}
            ],"unknownKey":true}
        """.trimIndent()

        val forecast = Json { ignoreUnknownKeys = true }
            .decodeFromString<KpIndexForecastBody>(json)
            .toKpIndexForecast()

        expect(forecast.values).toContainExactly(
            KpIndex(2.33, Instant.fromEpochMilliseconds(1796952600000)),
            KpIndex(3.0, Instant.fromEpochMilliseconds(1796963400000)),
        )
    }
}
