package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.logging.logWarn
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import se.gustavkarlsson.skylight.android.core.time.Time
import java.io.IOException
import kotlin.time.Duration

internal fun createKpIndexFetcher(
    api: KpIndexApi,
    ioErrorRetryDelay: Duration,
    otherErrorRetryDelay: Duration,
    pollingInterval: Duration,
    dispatcher: CoroutineDispatcher,
    time: Time,
): Fetcher<Unit, KpIndex> = Fetcher.ofResultFlow {
    pollingFlow(pollingInterval, ioErrorRetryDelay, otherErrorRetryDelay) {
        KpIndex(api.requestKpIndex(), time.now())
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}

private suspend fun KpIndexApi.requestKpIndex(): Double =
    try {
        val response = get()
        if (response.isSuccessful) {
            logInfo { "Got KpIndex from KpIndex API: ${response.body()!!}" }
            response.body()!!.value
        } else {
            val code = response.code()

            val body = response.errorBody()?.string() ?: "<empty>"
            logError { "Failed to get KpIndex from KpIndex API. HTTP $code: $body" }
            throw ServerResponseException(code, body)
        }
    } catch (e: IOException) {
        logWarn(e) { "Failed to get KpIndex from KpIndex API" }
        throw e
    }
