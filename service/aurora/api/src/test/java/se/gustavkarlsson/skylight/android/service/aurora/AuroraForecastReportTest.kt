package se.gustavkarlsson.skylight.android.service.aurora

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class AuroraForecastReportTest {

    private val report = AuroraForecastReport(
        location = LOCATION,
        kpIndex = KpIndexForecast(listOf(KpIndex(2.0, T0), KpIndex(4.0, T0 + 2.hours))),
        geomagLocation = GEOMAG_LOCATION,
        darkness = DarknessForecast(listOf(Darkness(100.0, T0), Darkness(120.0, T0 + 2.hours))),
        weather = WeatherForecast(listOf(Weather(10, T0), Weather(15, T0 + 2.hours))),
    )

    @Test
    fun interpolatesEveryFactorAtTime() {
        val time = T0 + 1.hours

        val result = report.atTime(time)

        assertThat(result).isEqualTo(
            CompleteAuroraReport(
                location = LOCATION,
                kpIndex = KpIndex(3.0, time),
                geomagLocation = GEOMAG_LOCATION,
                darkness = Darkness(110.0, time),
                weather = Weather(13, time),
            ),
        )
    }

    @Test
    fun returnsNullOutsideAnyForecast() {
        val shortWeather = report.copy(weather = WeatherForecast(listOf(Weather(10, T0))))

        assertThat(shortWeather.atTime(T0 + 1.hours)).isNull()
    }

    @Test
    fun timeRangeIsWhereAllForecastsOverlap() {
        val laterWeather = report.copy(
            weather = WeatherForecast(listOf(Weather(10, T0 + 1.hours), Weather(15, T0 + 3.hours))),
        )

        assertThat(laterWeather.timeRange).isEqualTo((T0 + 1.hours)..(T0 + 2.hours))
    }

    @Test
    fun timeRangeIsNullWithoutOverlap() {
        val disjointWeather = report.copy(weather = WeatherForecast(listOf(Weather(10, T0 + 3.hours))))

        assertThat(disjointWeather.timeRange).isNull()
    }

    private companion object {
        val T0 = Instant.parse("2026-12-21T21:00:00Z")
        val LOCATION = Location(latitude = 67.8558, longitude = 20.2253)
        val GEOMAG_LOCATION = GeomagLocation(latitude = 65.0)
    }
}
