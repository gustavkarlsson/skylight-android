package se.gustavkarlsson.skylight.android.service.aurora.impl

import ch.tutteli.atrium.api.fluent.en_GB.notToEqualNull
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toHaveSize
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.score
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.geomaglocation.score
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.score
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.score
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class CombiningAuroraEvaluatorTest {

    @Test
    fun scoreIsLowestOfWeatherDarknessAndActivityTimesLocation() {
        val result = evaluate(kpIndex = 0.8, geomagLocation = 0.5, darkness = 0.6, weather = 0.7)

        expect(result.score).toEqual(Score(0.4))
    }

    @Test
    fun weatherIsLimitingWhenLowest() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 1.0, weather = 0.3)

        expect(result.limitingFactor).toEqual(Factor.WEATHER)
    }

    @Test
    fun darknessIsLimitingWhenLowest() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 0.2, weather = 0.5)

        expect(result.limitingFactor).toEqual(Factor.DARKNESS)
    }

    @Test
    fun lowerOfKpIndexAndLocationIsLimitingWhenTheirProductIsLowest() {
        // 0.9 × 0.5 = 0.45 is lower than the weather's 0.6, though both factors on their own are higher
        val result = evaluate(kpIndex = 0.9, geomagLocation = 0.5, darkness = 1.0, weather = 0.6)

        expect(result.limitingFactor).toEqual(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun kpIndexIsLimitingWhenLowerThanLocation() {
        val result = evaluate(kpIndex = 0.3, geomagLocation = 0.9, darkness = 1.0, weather = 1.0)

        expect(result.limitingFactor).toEqual(Factor.KP_INDEX)
    }

    @Test
    fun tieBetweenDarknessAndWeatherGoesToDarkness() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 0.4, weather = 0.4)

        expect(result.limitingFactor).toEqual(Factor.DARKNESS)
    }

    @Test
    fun tieBetweenKpIndexAndLocationGoesToLocation() {
        val result = evaluate(kpIndex = 0.5, geomagLocation = 0.5, darkness = 1.0, weather = 1.0)

        expect(result.limitingFactor).toEqual(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun tieBetweenLocationAndDarknessGoesToLocation() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 0.4, darkness = 0.4, weather = 1.0)

        expect(result.limitingFactor).toEqual(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun tieBetweenDarknessAndKpIndexGoesToDarkness() {
        val result = evaluate(kpIndex = 0.4, geomagLocation = 1.0, darkness = 0.4, weather = 1.0)

        expect(result.limitingFactor).toEqual(Factor.DARKNESS)
    }

    @Test
    fun tieBetweenKpIndexAndWeatherGoesToKpIndex() {
        val result = evaluate(kpIndex = 0.4, geomagLocation = 1.0, darkness = 1.0, weather = 0.4)

        expect(result.limitingFactor).toEqual(Factor.KP_INDEX)
    }

    @Test
    fun nothingIsLimitingWhenScoreIsHigh() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 0.9, darkness = 0.8, weather = 0.7)

        expect(result.limitingFactor).toEqual(null)
    }

    @Test
    fun somethingIsLimitingWhenScoreIsJustBelowHigh() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 1.0, weather = 0.66)

        expect(result.limitingFactor).toEqual(Factor.WEATHER)
    }

    @Test
    fun combinesReportUsingEachFactorsScore() {
        val result = CombiningAuroraEvaluator.combine(report())

        expect(result.score).toEqual(report().kpIndex.score())
        expect(result.limitingFactor).toEqual(Factor.KP_INDEX)
    }

    @Test
    fun outlookHasNowAndFutureSteps() {
        val outlook = CombiningAuroraEvaluator.outlook(report(), forecast(), selectedTime = null, now = NOW)

        expect(outlook?.timeline?.entries?.first()?.time).toEqual(null)
        expect(outlook?.timeline?.entries?.first()?.score).notToEqualNull()
        expect(outlook?.timeline?.entries).notToEqualNull().toHaveSize(7)
    }

    @Test
    fun outlookReturnsNullWhenFutureSelectedWithoutForecast() {
        val outlook = CombiningAuroraEvaluator.outlook(report(), null, selectedTime = NOW + 1.hours, now = NOW)

        expect(outlook).toEqual(null)
    }

    @Test
    fun outlookFindsTheSufficientKp() {
        val outlook = CombiningAuroraEvaluator.outlook(report(), forecast(), selectedTime = null, now = NOW)

        expect(outlook?.sufficientKp).notToEqualNull()
    }

    @Test
    fun outlookHasNoSelectedTimeForNow() {
        val outlook = CombiningAuroraEvaluator.outlook(report(), forecast(), selectedTime = null, now = NOW)

        expect(outlook?.selectedTime).toEqual(null)
    }

    @Test
    fun outlookSnapsTheSelectedTimeToTheGrid() {
        val outlook = CombiningAuroraEvaluator.outlook(report(), forecast(), selectedTime = NOW + 40.minutes, now = NOW)

        expect(outlook?.selectedTime).toEqual(NOW + 1.hours)
    }

    private fun evaluate(kpIndex: Double, geomagLocation: Double, darkness: Double, weather: Double) =
        combineScores(
            FactorScores(
                kpIndex = Score(kpIndex),
                geomagLocation = Score(geomagLocation),
                darkness = Score(darkness),
                weather = Score(weather),
            ),
        )

    private fun report(): CompleteAuroraReport =
        CompleteAuroraReport(
            location = LOCATION,
            kpIndex = KpIndex(4.0, NOW),
            geomagLocation = GeomagLocation(67.0),
            darkness = Darkness(108.0, NOW),
            weather = Weather(0, NOW),
        )

    private fun forecast(): AuroraForecastReport =
        AuroraForecastReport(
            location = LOCATION,
            kpIndex = KpIndexForecast(listOf(KpIndex(4.0, NOW), KpIndex(5.0, NOW + 3.hours))),
            geomagLocation = GeomagLocation(67.0),
            darkness = DarknessForecast(listOf(Darkness(108.0, NOW), Darkness(108.0, NOW + 3.hours))),
            weather = WeatherForecast(listOf(Weather(0, NOW), Weather(0, NOW + 3.hours))),
        )

    private companion object {
        val LOCATION = Location(latitude = 67.0, longitude = 20.0)
        val NOW = Instant.parse("2026-12-21T21:00:00Z")
    }
}
