package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import kotlin.time.Duration
import kotlin.time.Instant

internal fun createKpIndexForecastFetcher(
    api: KpIndexApi,
    ioErrorRetryDelay: Duration,
    otherErrorRetryDelay: Duration,
    pollingInterval: Duration,
    dispatcher: CoroutineDispatcher,
): Fetcher<Unit, KpIndexForecast> = Fetcher.ofResultFlow {
    pollingFlow(pollingInterval, ioErrorRetryDelay, otherErrorRetryDelay) {
        requestBody("KpIndex forecast") { api.getForecast() }.toKpIndexForecast()
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}

internal fun KpIndexForecastBody.toKpIndexForecast(): KpIndexForecast =
    KpIndexForecast.sorted(
        kpIndexes.map { KpIndex(it.value, Instant.fromEpochMilliseconds(it.timestamp)) },
    )
