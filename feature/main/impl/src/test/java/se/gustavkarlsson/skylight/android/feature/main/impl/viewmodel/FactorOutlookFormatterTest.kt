package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.Changes
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.aurora.ScoreTimeline
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.darkness.DarknessOutlook
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationOutlook
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexOutlook
import se.gustavkarlsson.skylight.android.service.weather.WeatherOutlook
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class FactorOutlookFormatterTest {

    private val formatter = FactorOutlookFormatter(
        kpIndexFormatter = Formatter<KpIndex> { TextRef.string("3+") },
        time = time,
        timeLabelFormatter = TimeLabelFormatter(time),
    )

    @Test
    fun formatsTheKpChart() {
        val chart = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).kpIndex!!.chart as FactorChart.KpIndex

        assertThat(chart.value).isEqualTo(3.3)
        assertThat(chart.scale).containsExactly(0.0 to 0.1, 1.0 to 0.2)
        assertThat(chart.sufficientValue).isEqualTo(4.0)
        assertThat(chart.blocks).containsExactly(FactorChart.KpIndex.Block(value = 3.0, score = 0.5, isPast = false))
    }

    @Test
    fun saysWhenKpRises() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).kpIndex!!

        assertThat(outlook.takeaway).isNotNull()
    }

    @Test
    fun formatsTheGeomagChart() {
        val chart = formatter.format(OUTLOOK, NOW, isCurrentLocation = true)
            .geomagLocation!!.chart as FactorChart.Latitude

        assertThat(chart.latitude).isEqualTo(65.0)
        assertThat(chart.bestLatitude).isEqualTo(67)
        assertThat(chart.isCurrentLocation).isEqualTo(true)
    }

    @Test
    fun formatsTheDarknessChart() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).darkness!!
        val chart = outlook.chart as FactorChart.SunPath

        assertThat(chart.elevations).containsExactly(10.0)
        assertThat(chart.darkEnoughElevation).isEqualTo(-8.0)
        assertThat(chart.note).isEqualTo(TextRef.stringRes(R.string.factor_darkness_midnight_sun))
    }

    @Test
    fun saysWhenSkiesClear() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).weather!!

        assertThat((outlook.chart as FactorChart.ClearSky).clearsAt).isEqualTo(1f)
        assertThat(outlook.takeaway).isNotNull()
    }

    private companion object {
        val NOW = Instant.parse("2026-12-21T21:00:00Z")
        val time = object : Time {
            override fun now(): Instant = NOW
            override fun timeZone(): TimeZone = TimeZone.UTC
        }

        val OUTLOOK = AuroraOutlook(
            combined = CombinedScore(Score(0.5), limitingFactor = null),
            factorScores = FactorScores(Score(0.1), Score(0.2), Score(0.3), Score(0.4)),
            selectedTime = null,
            kpIndex = KpIndexOutlook(
                value = 3.3,
                scale = listOf(0.0 to Score(0.1), 1.0 to Score(0.2)),
                blocks = listOf(KpIndexOutlook.Block(NOW, 3.0, Score(0.5), isPast = false)),
                risingPeak = KpIndexOutlook.RisingPeak(NOW + 1.hours, 5.0),
            ),
            geomagLocation = GeomagLocationOutlook(latitude = 65.0, scale = emptyList(), bestLatitude = 67),
            darkness = DarknessOutlook(
                elevations = listOf(DarknessOutlook.Elevation(NOW, 10.0)),
                darkEnoughElevation = -8.0,
                note = DarknessOutlook.Note.MIDNIGHT_SUN,
                changes = Changes(isTrueAtStart = true, times = emptyList()),
            ),
            weather = WeatherOutlook(
                hours = listOf(WeatherOutlook.Hour(NOW, 0.5f, Score(0.6))),
                clearsAt = NOW + 1.hours,
            ),
            sufficientKp = 4.0,
            timeline = ScoreTimeline(listOf(ScoreTimeline.Entry(null, Score(0.5))), selectedIndex = 0, bestIndex = 0),
        )
    }
}
