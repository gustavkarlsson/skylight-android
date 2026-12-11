package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import kotlin.time.Duration
import kotlin.time.Instant

internal fun createOpenWeatherMapForecastFetcher(
    api: OpenWeatherMapApi,
    appId: String,
    ioErrorRetryDelay: Duration,
    otherErrorRetryDelay: Duration,
    pollingInterval: Duration,
    dispatcher: CoroutineDispatcher,
): Fetcher<ApproximatedLocation, WeatherForecast> = Fetcher.ofResultFlow { location ->
    pollingFlow(pollingInterval, ioErrorRetryDelay, otherErrorRetryDelay) {
        requestBody("weather forecast") {
            api.getForecast(location.latitude, location.longitude, appId)
        }.toWeatherForecast()
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}

internal fun OpenWeatherMapForecast.toWeatherForecast(): WeatherForecast =
    WeatherForecast.sorted(
        list.map { Weather(it.clouds.all, Instant.fromEpochSeconds(it.dt)) },
    )
