package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexError
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexResult

import arrow.core.left
import arrow.core.right
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreReadRequest
import org.mobilenativefoundation.store.store5.StoreReadResponse
import org.mobilenativefoundation.store.store5.impl.extensions.fresh
import org.mobilenativefoundation.store.store5.impl.extensions.get
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import java.io.IOException

internal class StoreKpIndexProvider(private val store: Store<Unit, KpIndex>) : KpIndexProvider {

    override suspend fun get(fresh: Boolean): KpIndexResult {
        val result = getResult(fresh)
        logInfo { "Provided Kp index: $result" }
        return result
    }

    private suspend fun getResult(fresh: Boolean): KpIndexResult {
        return try {
            val kpIndex = if (fresh) {
                store.fresh(Unit)
            } else {
                store.get(Unit)
            }
            kpIndex.right()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.toKpIndexError().left()
        }
    }

    override fun stream(): Flow<Loadable<KpIndexResult>> =
        streamResults()
            .distinctUntilChanged()
            .onEach { logInfo { "Streamed Kp index: $it" } }

    private fun streamResults(): Flow<Loadable<KpIndexResult>> =
        store.stream(StoreReadRequest.cached(Unit, refresh = false))
            .map { response ->
                when (response) {
                    is StoreReadResponse.Loading -> Loading
                    is StoreReadResponse.Data -> Loaded(response.value.right())
                    is StoreReadResponse.Error.Exception ->
                        Loaded(response.error.toKpIndexError().left())
                    is StoreReadResponse.Error.Message, is StoreReadResponse.NoNewData ->
                        error("Unsupported response type: $response")
                }
            }
}

private fun Throwable.toKpIndexError(): KpIndexError =
    when (this) {
        is IOException -> KpIndexError.Connectivity
        is ServerResponseException -> KpIndexError.ServerResponse
        else -> KpIndexError.Unknown
    }
