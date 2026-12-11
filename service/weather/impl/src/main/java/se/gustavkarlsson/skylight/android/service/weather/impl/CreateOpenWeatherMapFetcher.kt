package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.logging.logWarn
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.time.Time
import java.io.IOException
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
        Weather(api.requestClouds(location, appId), time.now())
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}

private suspend fun OpenWeatherMapApi.requestClouds(location: ApproximatedLocation, appId: String): Int =
    try {
        val response = get(location.latitude, location.longitude, "json", appId)
        if (response.isSuccessful) {
            logInfo { "Got weather from OpenWeatherMap API: ${response.body()!!}" }
            response.body()!!.clouds.all
        } else {
            val code = response.code()

            val body = response.errorBody()?.string() ?: "<empty>"
            logError { "Failed to get Weather from OpenWeatherMap API. HTTP $code: $body" }
            throw ServerResponseException(code, body)
        }
    } catch (e: IOException) {
        logWarn(e) { "Failed to get Weather from OpenWeatherMap API" }
        throw e
    }
