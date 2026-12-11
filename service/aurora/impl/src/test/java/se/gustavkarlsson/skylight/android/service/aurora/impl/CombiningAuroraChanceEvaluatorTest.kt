package se.gustavkarlsson.skylight.android.service.aurora.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorChances
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.Weather
import kotlin.math.roundToInt
import kotlin.time.Instant

class CombiningAuroraChanceEvaluatorTest {

    @Test
    fun chanceIsLowestOfWeatherDarknessAndActivityTimesLocation() {
        val result = evaluate(kpIndex = 0.8, geomagLocation = 0.5, darkness = 0.6, weather = 0.7)

        assertThat(result.chance).isEqualTo(Chance(0.4))
    }

    @Test
    fun keepsEachFactorsChance() {
        val result = evaluate(kpIndex = 0.8, geomagLocation = 0.5, darkness = 0.6, weather = 0.7)

        assertThat(result.factorChances).isEqualTo(
            FactorChances(
                kpIndex = Chance(0.8),
                geomagLocation = Chance(0.5),
                darkness = Chance(0.6),
                weather = Chance(0.7),
            ),
        )
    }

    @Test
    fun weatherIsLimitingWhenLowest() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 1.0, weather = 0.3)

        assertThat(result.limitingFactor).isEqualTo(Factor.WEATHER)
    }

    @Test
    fun darknessIsLimitingWhenLowest() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 0.2, weather = 0.5)

        assertThat(result.limitingFactor).isEqualTo(Factor.DARKNESS)
    }

    @Test
    fun lowerOfKpIndexAndLocationIsLimitingWhenTheirProductIsLowest() {
        // 0.9 × 0.5 = 0.45 is lower than the weather's 0.6, though both factors on their own are higher
        val result = evaluate(kpIndex = 0.9, geomagLocation = 0.5, darkness = 1.0, weather = 0.6)

        assertThat(result.limitingFactor).isEqualTo(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun kpIndexIsLimitingWhenLowerThanLocation() {
        val result = evaluate(kpIndex = 0.3, geomagLocation = 0.9, darkness = 1.0, weather = 1.0)

        assertThat(result.limitingFactor).isEqualTo(Factor.KP_INDEX)
    }

    @Test
    fun tieBetweenDarknessAndWeatherGoesToDarkness() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 0.4, weather = 0.4)

        assertThat(result.limitingFactor).isEqualTo(Factor.DARKNESS)
    }

    @Test
    fun tieBetweenKpIndexAndLocationGoesToLocation() {
        val result = evaluate(kpIndex = 0.5, geomagLocation = 0.5, darkness = 1.0, weather = 1.0)

        assertThat(result.limitingFactor).isEqualTo(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun tieBetweenLocationAndDarknessGoesToLocation() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 0.4, darkness = 0.4, weather = 1.0)

        assertThat(result.limitingFactor).isEqualTo(Factor.GEOMAG_LOCATION)
    }

    @Test
    fun tieBetweenDarknessAndKpIndexGoesToDarkness() {
        val result = evaluate(kpIndex = 0.4, geomagLocation = 1.0, darkness = 0.4, weather = 1.0)

        assertThat(result.limitingFactor).isEqualTo(Factor.DARKNESS)
    }

    @Test
    fun tieBetweenKpIndexAndWeatherGoesToKpIndex() {
        val result = evaluate(kpIndex = 0.4, geomagLocation = 1.0, darkness = 1.0, weather = 0.4)

        assertThat(result.limitingFactor).isEqualTo(Factor.KP_INDEX)
    }

    @Test
    fun nothingIsLimitingWhenChanceIsHigh() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 0.9, darkness = 0.8, weather = 0.7)

        assertThat(result.limitingFactor).isNull()
    }

    @Test
    fun somethingIsLimitingWhenChanceIsJustBelowHigh() {
        val result = evaluate(kpIndex = 1.0, geomagLocation = 1.0, darkness = 1.0, weather = 0.66)

        assertThat(result.limitingFactor).isEqualTo(Factor.WEATHER)
    }

    private fun evaluate(kpIndex: Double, geomagLocation: Double, darkness: Double, weather: Double) =
        evaluator.evaluate(
            CompleteAuroraReport(
                location = Location(latitude = 67.8558, longitude = 20.2253),
                kpIndex = KpIndex(kpIndex, TIME),
                geomagLocation = GeomagLocation(geomagLocation),
                darkness = Darkness(darkness, TIME),
                weather = Weather(cloudPercentage = (weather * 100).roundToInt(), TIME),
            ),
        )

    private companion object {
        val TIME: Instant = Instant.parse("2026-12-21T21:00:00Z")

        // Fakes that read each factor's chance straight from its value
        val evaluator = CombiningAuroraChanceEvaluator(
            kpIndexEvaluator = evaluator { it.value },
            geomagLocationEvaluator = evaluator { it.latitude },
            weatherEvaluator = evaluator { it.cloudPercentage / 100.0 },
            darknessEvaluator = evaluator { it.sunZenithAngle },
        )

        fun <T> evaluator(chance: (T) -> Double) = object : ChanceEvaluator<T> {
            override fun evaluate(value: T) = Chance(chance(value))
        }
    }
}
