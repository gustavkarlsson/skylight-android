package se.gustavkarlsson.skylight.android.service.kpindex.impl

import org.mobilenativefoundation.store.store5.FetcherResult

internal fun <T : Any> Result<T>.toFetcherResult(): FetcherResult<T> =
    fold(
        onSuccess = { FetcherResult.Data(it) },
        onFailure = { FetcherResult.Error.Exception(it) },
    )
