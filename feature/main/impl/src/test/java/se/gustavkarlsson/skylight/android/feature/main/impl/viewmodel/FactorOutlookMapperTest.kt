package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import arrow.core.left
import arrow.core.right
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isCloseTo
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.ioki.textref.TextRef
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.util.TimeLabelFormatter
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.atTime
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherError
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class FactorOutlookMapperTest {

    // Weather

    @Test
    fun saysWhenSkiesClear() {
        // Clear enough when less than 17% is covered, which is after 2 hours and a half
        val outlook = map(weather = weather(0.hours to 100, 3.hours to 0, 24.hours to 0)).weather

        assertThat(outlook?.takeaway)
            .isEqualTo(takeaway(R.string.factor_weather_takeaway_clearing, "01:00"))
        assertThat((outlook?.chart as FactorChart.ClearSky).clearsAt).isEqualTo(3f)
    }

    @Test
    fun saysNothingWhenAlreadyClear() {
        val outlook = map(weather = weather(0.hours to 0, 3.hours to 100, 6.hours to 0, 24.hours to 0)).weather

        assertThat(outlook?.takeaway).isNull()
        assertThat((outlook?.chart as FactorChart.ClearSky).clearsAt).isNull()
    }

    @Test
    fun saysNothingWhenSkiesClearTooFarAhead() {
        val outlook = map(weather = weather(0.hours to 100, 13.hours to 100, 14.hours to 0)).weather

        assertThat(outlook?.takeaway).isNull()
    }

    @Test
    fun hasAWeatherBarPerHourStartingWithTheSelectedTime() {
        val chart = map(weather = weather(0.hours to 0, 24.hours to 0)).weather?.chart as FactorChart.ClearSky

        assertThat(chart.hours).hasSize(12)
        assertThat(chart.hours.take(3).map { it.label })
            .containsExactly(TextRef.string("22"), TextRef.string("23"), TextRef.string("00"))
    }

    @Test
    fun weatherBarsEndWithTheForecast() {
        val chart = map(weather = weather(0.hours to 0, 3.hours to 0)).weather?.chart as FactorChart.ClearSky

        assertThat(chart.hours).hasSize(4)
    }

    @Test
    fun failedWeatherHasNoOutlook() {
        assertThat(map(weather = null).weather).isNull()
    }

    // Kp index

    @Test
    fun sufficientKpIndexIsHigherFurtherFromTheOval() {
        // Kp 1 to 8 is a chance of 0 to 1, and it takes more than 0.33
        assertThat(sufficientKpIndex(latitude = 67.0)).isNotNull().isCloseTo(3.33, 0.01)
        assertThat(sufficientKpIndex(latitude = 60.5)).isNotNull().isCloseTo(5.67, 0.01)
    }

    @Test
    fun southernHemisphereIsLikeTheNorthern() {
        assertThat(sufficientKpIndex(latitude = -60.5)).isEqualTo(sufficientKpIndex(latitude = 60.5))
    }

    @Test
    fun noKpIndexIsSufficientTooFarAway() {
        val chart = kpIndexChart(map(latitude = 55.0))

        assertThat(chart.sufficientValue).isNull()
        assertThat(chart.sufficientText).isEqualTo(TextRef.stringRes(R.string.factor_kp_index_insufficient))
    }

    @Test
    fun saysWhenTheKpIndexPeaks() {
        val outlook = map(kpIndex = kpIndex(2.0, 2.0, 5.0, 6.0, 6.0, 3.0)).kpIndex

        // The third block after the one that started at 21:00
        assertThat(outlook?.takeaway).isEqualTo(
            Takeaway(
                TextRef.stringRes(R.string.factor_kp_index_takeaway_rising, kpText(6.0), TextRef.string("Sun 06:00")),
                highlights = listOf(kpText(6.0), TextRef.string("Sun 06:00")),
            ),
        )
    }

    @Test
    fun saysNothingWhenTheKpIndexDoesNotRise() {
        assertThat(map(kpIndex = kpIndex(4.0, 4.33, 3.0)).kpIndex?.takeaway).isNull()
    }

    @Test
    fun aPeakBeforeTheSelectedTimeIsNotMentioned() {
        val outlook = map(kpIndex = kpIndex(2.0, 6.0, 2.0, 2.0, 2.0), selectedTime = NOW + 8.hours).kpIndex

        assertThat(outlook?.takeaway).isNull()
    }

    @Test
    fun kpIndexBlocksStartNowAndKnowWhatIsPast() {
        val chart = kpIndexChart(map(kpIndex = kpIndex(2.0, 3.0, 4.0), selectedTime = NOW + 3.hours))

        assertThat(chart.blocks.map { it.isPast }).containsExactly(true, false, false)
        assertThat(chart.blocks.drop(1).map { it.value }).containsExactly(3.0, 4.0)
        assertThat(chart.dayLabels).containsExactly(DayLabel(1, TextRef.string("Sun")))
    }

    @Test
    fun kpIndexScaleIsThereWithoutAForecast() {
        val chart = kpIndexChart(map(hasForecast = false))

        assertThat(chart.scaleChances).hasSize(10)
        assertThat(chart.blocks).isEmpty()
    }

    // Darkness

    @Test
    fun darkNowAndAgainLater() {
        // The sun is 12 degrees below the horizon at 05:30 and 18:30
        val outlook = darkness(noon = 10.0, midnight = -30.0)

        assertThat(outlook.takeaway)
            .isEqualTo(takeaway(R.string.factor_darkness_outlook_until_and_from, "05:40", "18:30"))
        assertThat(outlook.sunPath.note).isNull()
    }

    @Test
    fun lightNowAndDarkLater() {
        val outlook = darkness(noon = 10.0, midnight = -30.0, selectedTime = Instant.parse("2026-12-13T12:00:00Z"))

        assertThat(outlook.takeaway)
            .isEqualTo(takeaway(R.string.factor_darkness_outlook_from_until, "18:30", "05:40"))
    }

    @Test
    fun polarNightCanStillBeTooLight() {
        val outlook = darkness(noon = -5.0, midnight = -45.0)

        assertThat(outlook.takeaway?.highlights.orEmpty()).hasSize(2)
        assertThat(outlook.sunPath.note).isEqualTo(TextRef.stringRes(R.string.factor_darkness_polar_night))
    }

    @Test
    fun deepPolarNightIsAlwaysDark() {
        val outlook = darkness(noon = -15.0, midnight = -30.0)

        assertThat(outlook.takeaway).isEqualTo(takeaway(R.string.factor_darkness_outlook_always))
        assertThat(outlook.sunPath.note).isEqualTo(TextRef.stringRes(R.string.factor_darkness_polar_night))
    }

    @Test
    fun midnightSunIsNeverDark() {
        val outlook = darkness(noon = 40.0, midnight = 2.0)

        assertThat(outlook.takeaway).isEqualTo(takeaway(R.string.factor_darkness_outlook_never))
        assertThat(outlook.sunPath.note).isEqualTo(TextRef.stringRes(R.string.factor_darkness_midnight_sun))
    }

    @Test
    fun brightNightIsNeverDarkWithoutMidnightSun() {
        val outlook = darkness(noon = 40.0, midnight = -5.0)

        assertThat(outlook.takeaway).isEqualTo(takeaway(R.string.factor_darkness_outlook_never))
        assertThat(outlook.sunPath.note).isNull()
    }

    @Test
    fun sunPathKnowsWhenItIsDarkEnough() {
        assertThat(darkness(noon = 10.0, midnight = -30.0).sunPath.darkEnoughElevation).isCloseTo(-12.0, 0.11)
    }

    // Location

    @Test
    fun latitudeIsNeverNegative() {
        val chart = map(latitude = -65.0).geomagLocation?.chart as FactorChart.Latitude

        assertThat(chart.latitude).isEqualTo(65.0)
        assertThat(chart.bestLatitude).isEqualTo(67)
    }
}

private val NOW = Instant.parse("2026-12-12T22:10:00Z")
private val LOCATION = Location(latitude = 67.9, longitude = 20.2)

private fun weather(vararg clouds: Pair<Duration, Int>) =
    WeatherForecast(clouds.map { (time, percentage) -> Weather(percentage, NOW + time) })

/** One value per block of three hours, starting with the current one. */
private fun kpIndex(vararg values: Double) = KpIndexForecast(
    values.mapIndexed { index, value -> KpIndex(value, Instant.parse("2026-12-12T21:00:00Z") + 3.hours * index) },
)

private fun sunForecast(noon: Double, midnight: Double) = DarknessForecast(
    List(4 * 48 + 1) { index ->
        val time = NOW + 30.minutes * index
        val hoursFromNoon = (time - Instant.parse("2026-12-12T12:00:00Z")) / 1.hours
        val elevation = (noon + midnight) / 2 + (noon - midnight) / 2 * cos(2 * Math.PI * hoursFromNoon / 24)
        Darkness(90 - elevation, time)
    },
)

private fun darkness(noon: Double, midnight: Double, selectedTime: Instant = NOW): FactorOutlook =
    map(darkness = sunForecast(noon, midnight), selectedTime = selectedTime).darkness!!

private val FactorOutlook.sunPath: FactorChart.SunPath get() = chart as FactorChart.SunPath

private fun kpIndexChart(outlooks: FactorOutlooks) = outlooks.kpIndex?.chart as FactorChart.KpIndex

private fun sufficientKpIndex(latitude: Double): Double? = kpIndexChart(map(latitude = latitude)).sufficientValue

private fun kpText(value: Double) = TextRef.stringRes(R.string.factor_kp_index_value, TextRef.string(value.toString()))

private fun takeaway(text: Int, vararg times: String): Takeaway {
    val args = times.map { TextRef.string(it) }
    return Takeaway(TextRef.stringRes(text, *args.toTypedArray()), highlights = args)
}

private fun map(
    kpIndex: KpIndexForecast = kpIndex(2.0, 2.0),
    latitude: Double = 67.0,
    darkness: DarknessForecast = sunForecast(noon = 10.0, midnight = -30.0),
    weather: WeatherForecast? = weather(0.hours to 0, 24.hours to 0),
    selectedTime: Instant = NOW,
    hasForecast: Boolean = true,
): FactorOutlooks {
    val geomagLocation = GeomagLocation(latitude)
    return mapper.map(
        report = LoadableAuroraReport(
            location = LOCATION,
            kpIndex = Loaded((kpIndex.atTime(selectedTime) ?: kpIndex.values.first()).right()),
            geomagLocation = Loaded(geomagLocation),
            darkness = Loaded(darkness.values.first()),
            weather = Loaded(Weather(0, selectedTime).right()),
        ),
        forecastReport = LoadableAuroraForecastReport(
            location = LOCATION,
            kpIndex = Loaded(kpIndex.right()),
            geomagLocation = geomagLocation,
            darkness = Loaded(darkness),
            weather = Loaded(weather?.right() ?: WeatherError.Connectivity.left()),
        ).takeIf { hasForecast },
        selectedTime = selectedTime,
        now = NOW,
        isCurrentLocation = false,
    )
}

private fun <T> evaluator(evaluate: (T) -> Double) = object : ChanceEvaluator<T> {
    override fun evaluate(value: T): Chance = Chance(evaluate(value))
}

private val time = object : Time {
    override fun now(): Instant = NOW
    override fun timeZone(): TimeZone = TimeZone.UTC
}

// The same formulas as in the app
private val mapper = FactorOutlookMapper(
    darknessChanceEvaluator = evaluator { (it.sunZenithAngle - 96) / 12 },
    geomagLocationChanceEvaluator = evaluator { 1 - abs(abs(it.latitude) - 67) / 13 },
    kpIndexChanceEvaluator = evaluator { (it.value - 1) / 7 },
    kpIndexFormatter = { TextRef.string(it.value.toString()) },
    weatherChanceEvaluator = evaluator { 1 - it.cloudPercentage / 50.0 },
    time = time,
    timeLabelFormatter = TimeLabelFormatter(time) { Locale.UK },
)
