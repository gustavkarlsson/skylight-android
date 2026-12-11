package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexError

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

internal suspend fun <T : Any> Store<Unit, T>.getResult(fresh: Boolean): Either<KpIndexError, T> =
    try {
        val value = if (fresh) fresh(Unit) else get(Unit)
        value.right()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.toKpIndexError().left()
    }

internal fun <T : Any> Store<Unit, T>.streamResults(): Flow<Loadable<Either<KpIndexError, T>>> =
    stream(StoreReadRequest.cached(Unit, refresh = false))
        .map { response ->
            when (response) {
                is StoreReadResponse.Loading -> Loading
                is StoreReadResponse.Data -> Loaded(response.value.right())
                is StoreReadResponse.Error.Exception -> Loaded(response.error.toKpIndexError().left())
                is StoreReadResponse.Error.Message, is StoreReadResponse.NoNewData ->
                    error("Unsupported response type: $response")
            }
        }
        .distinctUntilChanged()

private fun Throwable.toKpIndexError(): KpIndexError =
    when (this) {
        is IOException -> KpIndexError.Connectivity
        is ServerResponseException -> KpIndexError.ServerResponse
        else -> KpIndexError.Unknown
    }
