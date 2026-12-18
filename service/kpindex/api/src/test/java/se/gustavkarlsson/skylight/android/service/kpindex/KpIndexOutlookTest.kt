package se.gustavkarlsson.skylight.android.service.kpindex

import ch.tutteli.atrium.api.fluent.en_GB.notToEqualNull
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toHaveSize
import ch.tutteli.atrium.api.verbs.expect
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

        expect(outlook.scale).toHaveSize(10)
        expect(outlook.scale.first().first).toEqual(0.0)
        expect(outlook.scale.last().first).toEqual(9.0)
    }

    @Test
    fun hasOneBlockPerThreeHourStep() {
        val outlook = forecast.outlook(KpIndex(2.0, t0), now = t0, selectedTime = t0)

        expect(outlook.blocks).toHaveSize(3)
        expect(outlook.blocks.first().isPast).toEqual(false)
    }

    @Test
    fun findsARisingPeakAfterTheSelectedTime() {
        val outlook = forecast.outlook(KpIndex(1.0, t0), now = t0, selectedTime = t0)

        expect(outlook.risingPeak).notToEqualNull()
        expect(outlook.risingPeak?.value).notToEqualNull().toEqual(3.0)
    }
}
