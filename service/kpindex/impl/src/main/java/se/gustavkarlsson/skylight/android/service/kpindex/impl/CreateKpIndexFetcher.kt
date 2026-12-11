package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.mobilenativefoundation.store.store5.Fetcher
import se.gustavkarlsson.skylight.android.core.common.utils.pollingFlow
import se.gustavkarlsson.skylight.android.core.time.Time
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
        val body = requestBody("KpIndex") { api.get() }
        KpIndex(body.value, time.now())
    }
        .map { it.toFetcherResult() }
        .flowOn(dispatcher)
}
