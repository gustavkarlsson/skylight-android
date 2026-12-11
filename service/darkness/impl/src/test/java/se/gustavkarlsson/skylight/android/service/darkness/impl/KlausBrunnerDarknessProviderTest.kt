package se.gustavkarlsson.skylight.android.service.darkness.impl

import assertk.assertThat
import assertk.assertions.isCloseTo
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Instant

class KlausBrunnerDarknessProviderTest {

    private fun provider(timeZone: TimeZone) = KlausBrunnerDarknessProvider(
        time = object : Time {
            override fun now(): Instant = NOW
            override fun timeZone(): TimeZone = timeZone
        },
    )

    @Test
    fun sunZenithAngleIsPinnedInUtc() {
        val darkness = provider(TimeZone.UTC).get(KIRUNA)

        assertThat(darkness.sunZenithAngle).isCloseTo(EXPECTED_ZENITH_ANGLE, TOLERANCE)
    }

    @Test
    fun sunZenithAngleDoesNotDependOnTimeZone() {
        val darkness = provider(TimeZone.of("Pacific/Kiritimati")).get(KIRUNA)

        assertThat(darkness.sunZenithAngle).isCloseTo(EXPECTED_ZENITH_ANGLE, TOLERANCE)
    }

    private companion object {
        val KIRUNA = Location(latitude = 67.8558, longitude = 20.2253)
        val NOW = Instant.parse("2026-12-21T22:00:00Z")
        const val EXPECTED_ZENITH_ANGLE = 135.2076
        const val TOLERANCE = 0.001
    }
}
