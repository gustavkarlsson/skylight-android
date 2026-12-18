package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import ch.tutteli.atrium.api.fluent.en_GB.notToEqualNull
import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.Changes
import se.gustavkarlsson.skylight.android.core.time.fake.FakeTime
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.AuroraOutlook
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.aurora.ScoreTimeline
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.service.chance.Score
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

        expect(chart.value).toEqual(3.3)
        expect(chart.scale).toContainExactly(0.0 to 0.1, 1.0 to 0.2)
        expect(chart.sufficientValue).toEqual(4.0)
        expect(chart.blocks).toContainExactly(FactorChart.KpIndex.Block(value = 3.0, score = 0.5, isPast = false))
    }

    @Test
    fun saysWhenKpRises() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).kpIndex!!

        expect(outlook.takeaway).notToEqualNull()
    }

    @Test
    fun formatsTheGeomagChart() {
        val chart = formatter.format(OUTLOOK, NOW, isCurrentLocation = true)
            .geomagLocation!!.chart as FactorChart.Latitude

        expect(chart.latitude).toEqual(65.0)
        expect(chart.bestLatitude).toEqual(67)
        expect(chart.isCurrentLocation).toEqual(true)
    }

    @Test
    fun formatsTheDarknessChart() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).darkness!!
        val chart = outlook.chart as FactorChart.SunPath

        expect(chart.elevations).toContainExactly(10.0)
        expect(chart.darkEnoughElevation).toEqual(-8.0)
        expect(chart.note).toEqual(TextRef.stringRes(R.string.factor_darkness_midnight_sun))
    }

    @Test
    fun saysWhenSkiesClear() {
        val outlook = formatter.format(OUTLOOK, NOW, isCurrentLocation = false).weather!!

        expect((outlook.chart as FactorChart.ClearSky).clearsAt).toEqual(1f)
        expect(outlook.takeaway).notToEqualNull()
    }

    private companion object {
        val NOW = Instant.parse("2026-12-21T21:00:00Z")
        val time = FakeTime(NOW, TimeZone.UTC)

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
