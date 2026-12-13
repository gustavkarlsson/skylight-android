package se.gustavkarlsson.skylight.android.service.darkness

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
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

        assertThat(outlook?.elevations).isNotNull().hasSize(49)
    }

    @Test
    fun returnsNullWithoutAWholeDay() {
        val short = DarknessForecast(listOf(Darkness(90.0, start)))

        assertThat(short.outlook(start)).isNull()
    }

    @Test
    fun detectsTheMidnightSun() {
        val outlook = forecast.outlook(start)

        assertThat(outlook?.note).isNotNull().isEqualTo(DarknessOutlook.Note.MIDNIGHT_SUN)
    }
}
