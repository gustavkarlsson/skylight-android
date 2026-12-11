package se.gustavkarlsson.skylight.android.service.darkness.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isCloseTo
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class KlausBrunnerDarknessForecastProviderTest {

    private val provider = KlausBrunnerDarknessForecastProvider(
        time = object : Time {
            override fun now(): Instant = NOW
            override fun timeZone(): TimeZone = TimeZone.UTC
        },
        step = 30.minutes,
        length = 2.hours,
        pollingInterval = 10.minutes,
    )

    @Test
    fun coversLengthFromNowInSteps() {
        val forecast = provider.get(KIRUNA)

        assertThat(forecast.values.map { it.timestamp }).containsExactly(
            NOW,
            NOW + 30.minutes,
            NOW + 60.minutes,
            NOW + 90.minutes,
            NOW + 120.minutes,
        )
    }

    @Test
    fun firstValueMatchesCurrentDarkness() {
        val forecast = provider.get(KIRUNA)

        assertThat(forecast.values.first().sunZenithAngle).isCloseTo(EXPECTED_ZENITH_ANGLE_NOW, TOLERANCE)
    }

    private companion object {
        val KIRUNA = Location(latitude = 67.8558, longitude = 20.2253)
        val NOW = Instant.parse("2026-12-21T22:00:00Z")
        const val EXPECTED_ZENITH_ANGLE_NOW = 135.2076
        const val TOLERANCE = 0.001
    }
}
