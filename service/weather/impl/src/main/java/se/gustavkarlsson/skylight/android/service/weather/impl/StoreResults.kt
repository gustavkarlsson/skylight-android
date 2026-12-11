package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.WeatherError

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreReadRequest
import org.mobilenativefoundation.store.store5.StoreReadResponse
import org.mobilenativefoundation.store.store5.impl.extensions.fresh
import org.mobilenativefoundation.store.store5.impl.extensions.get
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import java.io.IOException

internal suspend fun <K : Any, T : Any> Store<K, T>.getResult(key: K, fresh: Boolean): Either<WeatherError, T> =
    try {
        val value = if (fresh) fresh(key) else get(key)
        value.right()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.toWeatherError().left()
    }

internal fun <K : Any, T : Any> Store<K, T>.streamResults(key: K): Flow<Loadable<Either<WeatherError, T>>> =
    stream(StoreReadRequest.cached(key, refresh = false))
        .map { response ->
            when (response) {
                is StoreReadResponse.Loading -> Loading
                is StoreReadResponse.Data -> Loaded(response.value.right())
                is StoreReadResponse.Error.Exception -> Loaded(response.error.toWeatherError().left())
                is StoreReadResponse.Error.Message, is StoreReadResponse.NoNewData ->
                    error("Unsupported response type: $response")
            }
        }
        .distinctUntilChanged()

private fun Throwable.toWeatherError(): WeatherError =
    when (this) {
        is IOException -> WeatherError.Connectivity
        is ServerResponseException -> WeatherError.ServerResponse
        else -> WeatherError.Unknown
    }
