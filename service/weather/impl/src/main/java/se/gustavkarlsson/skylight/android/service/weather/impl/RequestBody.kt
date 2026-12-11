package se.gustavkarlsson.skylight.android.service.weather.impl

import retrofit2.Response
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.logging.logWarn
import java.io.IOException

/**
 * Makes [request] and returns its body, or throws [ServerResponseException] for an unsuccessful response.
 */
internal suspend fun <T : Any> requestBody(name: String, request: suspend () -> Response<T>): T =
    try {
        val response = request()
        if (response.isSuccessful) {
            val body = response.body()!!
            logInfo { "Got $name from OpenWeatherMap API: $body" }
            body
        } else {
            val code = response.code()
            val body = response.errorBody()?.string() ?: "<empty>"
            logError { "Failed to get $name from OpenWeatherMap API. HTTP $code: $body" }
            throw ServerResponseException(code, body)
        }
    } catch (e: IOException) {
        logWarn(e) { "Failed to get $name from OpenWeatherMap API" }
        throw e
    }
