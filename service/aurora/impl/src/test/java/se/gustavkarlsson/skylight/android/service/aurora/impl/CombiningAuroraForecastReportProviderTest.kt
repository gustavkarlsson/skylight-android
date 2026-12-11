package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport

import arrow.core.left
import arrow.core.right
import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecastProvider
import se.gustavkarlsson.skylight.android.service.darkness.DarknessProvider
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexError
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastResult
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexResult
import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherError
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastResult
import se.gustavkarlsson.skylight.android.service.weather.WeatherProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherResult
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class CombiningAuroraForecastReportProviderTest {

    @Test
    fun mergesCurrentValuesIntoForecasts() = runTest {
        val report = provider().stream(LOCATION).first()

        assertThat(report).isEqualTo(
            LoadableAuroraForecastReport(
                location = LOCATION,
                kpIndex = Loaded(KpIndexForecast(listOf(CURRENT_KP_INDEX, FORECAST_KP_INDEX)).right()),
                geomagLocation = GEOMAG_LOCATION,
                darkness = Loaded(DarknessForecast(listOf(CURRENT_DARKNESS, FORECAST_DARKNESS))),
                weather = Loaded(WeatherForecast(listOf(CURRENT_WEATHER, FORECAST_WEATHER)).right()),
            ),
        )
    }

    @Test
    fun usesForecastAloneWhenCurrentValueIsMissing() = runTest {
        val report = provider(
            kpIndex = Loaded(KpIndexError.Connectivity.left()),
            darkness = Loading,
            weather = Loaded(WeatherError.ServerResponse.left()),
        ).stream(LOCATION).first()

        assertThat(report.kpIndex).isEqualTo(Loaded(KpIndexForecast(listOf(FORECAST_KP_INDEX)).right()))
        assertThat(report.darkness).isEqualTo(Loaded(DarknessForecast(listOf(FORECAST_DARKNESS))))
        assertThat(report.weather).isEqualTo(Loaded(WeatherForecast(listOf(FORECAST_WEATHER)).right()))
    }

    @Test
    fun keepsForecastErrors() = runTest {
        val report = provider(
            kpIndexForecast = Loaded(KpIndexError.ServerResponse.left()),
            weatherForecast = Loading,
        ).stream(LOCATION).first()

        assertThat(report.kpIndex).isEqualTo(Loaded(KpIndexError.ServerResponse.left()))
        assertThat(report.weather).isEqualTo(Loading)
    }

    private fun provider(
        kpIndex: Loadable<KpIndexResult> = Loaded(CURRENT_KP_INDEX.right()),
        kpIndexForecast: Loadable<KpIndexForecastResult> = Loaded(KpIndexForecast(listOf(FORECAST_KP_INDEX)).right()),
        darkness: Loadable<Darkness> = Loaded(CURRENT_DARKNESS),
        darknessForecast: Loadable<DarknessForecast> = Loaded(DarknessForecast(listOf(FORECAST_DARKNESS))),
        weather: Loadable<WeatherResult> = Loaded(CURRENT_WEATHER.right()),
        weatherForecast: Loadable<WeatherForecastResult> = Loaded(WeatherForecast(listOf(FORECAST_WEATHER)).right()),
    ) = CombiningAuroraForecastReportProvider(
        darknessProvider = object : DarknessProvider {
            override fun get(location: Location) = error("Not used")
            override fun stream(location: Location): Flow<Loadable<Darkness>> = flowOf(darkness)
        },
        darknessForecastProvider = object : DarknessForecastProvider {
            override fun get(location: Location) = error("Not used")
            override fun stream(location: Location): Flow<Loadable<DarknessForecast>> = flowOf(darknessForecast)
        },
        geomagLocationProvider = object : GeomagLocationProvider {
            override fun get(location: Location) = GEOMAG_LOCATION
        },
        kpIndexProvider = object : KpIndexProvider {
            override suspend fun get(fresh: Boolean) = error("Not used")
            override fun stream(): Flow<Loadable<KpIndexResult>> = flowOf(kpIndex)
        },
        kpIndexForecastProvider = object : KpIndexForecastProvider {
            override suspend fun get(fresh: Boolean) = error("Not used")
            override fun stream(): Flow<Loadable<KpIndexForecastResult>> = flowOf(kpIndexForecast)
        },
        weatherProvider = object : WeatherProvider {
            override suspend fun get(location: Location, fresh: Boolean) = error("Not used")
            override fun stream(location: Location): Flow<Loadable<WeatherResult>> = flowOf(weather)
        },
        weatherForecastProvider = object : WeatherForecastProvider {
            override suspend fun get(location: Location, fresh: Boolean) = error("Not used")
            override fun stream(location: Location): Flow<Loadable<WeatherForecastResult>> = flowOf(weatherForecast)
        },
    )

    private companion object {
        val NOW = Instant.parse("2026-12-21T21:00:00Z")
        val LATER = NOW + 3.hours
        val LOCATION = Location(latitude = 67.8558, longitude = 20.2253)
        val GEOMAG_LOCATION = GeomagLocation(latitude = 65.0)
        val CURRENT_KP_INDEX = KpIndex(2.0, NOW)
        val FORECAST_KP_INDEX = KpIndex(4.0, LATER)
        val CURRENT_DARKNESS = Darkness(100.0, NOW)
        val FORECAST_DARKNESS = Darkness(120.0, LATER)
        val CURRENT_WEATHER = Weather(10, NOW)
        val FORECAST_WEATHER = Weather(50, LATER)
    }
}
