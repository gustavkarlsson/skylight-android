package se.gustavkarlsson.skylight.android.service.kpindex

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import org.junit.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class KpIndexOutlookTest {

    private val t0 = Instant.parse("2026-12-21T00:00:00Z")
    private val forecast = KpIndexForecast(
        listOf(
            KpIndex(1.0, t0),
            KpIndex(2.0, t0 + 3.hours),
            KpIndex(3.0, t0 + 6.hours),
        ),
    )

    @Test
    fun hasOneScoreForEachWholeKpIndex() {
        val outlook = forecast.outlook(KpIndex(2.0, t0), now = t0, selectedTime = t0)

        assertThat(outlook.scale).hasSize(10)
        assertThat(outlook.scale.first().first).isEqualTo(0.0)
        assertThat(outlook.scale.last().first).isEqualTo(9.0)
    }

    @Test
    fun hasOneBlockPerThreeHourStep() {
        val outlook = forecast.outlook(KpIndex(2.0, t0), now = t0, selectedTime = t0)

        assertThat(outlook.blocks).hasSize(3)
        assertThat(outlook.blocks.first().isPast).isEqualTo(false)
    }

    @Test
    fun findsARisingPeakAfterTheSelectedTime() {
        val outlook = forecast.outlook(KpIndex(1.0, t0), now = t0, selectedTime = t0)

        assertThat(outlook.risingPeak).isNotNull()
        assertThat(outlook.risingPeak?.value).isNotNull().isEqualTo(3.0)
    }
}
