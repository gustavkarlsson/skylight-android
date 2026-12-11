package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.time.Time
import kotlin.time.Duration

internal fun createOpenWeatherMapFetcher(
    api: OpenWeatherMapApi,
    appId: String,
    ioErrorRetryDelay: Duration,
    otherErrorRetryDelay: Duration,
    pollingInterval: Duration,
    dispatcher: CoroutineDispatcher,
    time: Time,
): Fetcher<ApproximatedLocation, Weather> = Fetcher.ofResultFlow { location ->
    pollingFlow(pollingInterval, ioErrorRetryDelay, otherErrorRetryDelay) {
        val body = requestBody("weather") { api.get(location.latitude, location.longitude, "json", appId) }
        Weather(body.clouds.all, time.now())
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}
