package se.gustavkarlsson.skylight.android.service.darkness

import ch.tutteli.atrium.api.fluent.en_GB.notToEqualNull
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toHaveSize
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class DarknessOutlookTest {

    private val start = Instant.parse("2026-12-21T00:00:00Z")
    private val forecast = DarknessForecast(
        listOf(
            Darkness(90.0, start),
            Darkness(90.0, start + 12.hours),
            Darkness(90.0, start + 24.hours),
        ),
    )

    @Test
    fun hasTheSunPathEveryThirtyMinutes() {
        val outlook = forecast.outlook(start)

        expect(outlook?.elevations).notToEqualNull().toHaveSize(49)
    }

    @Test
    fun returnsNullWithoutAWholeDay() {
        val short = DarknessForecast(listOf(Darkness(90.0, start)))

        expect(short.outlook(start)).toEqual(null)
    }

    @Test
    fun detectsTheMidnightSun() {
        val outlook = forecast.outlook(start)

        expect(outlook?.note).notToEqualNull().toEqual(DarknessOutlook.Note.MIDNIGHT_SUN)
    }
}
