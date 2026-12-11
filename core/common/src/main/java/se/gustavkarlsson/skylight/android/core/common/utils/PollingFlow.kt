package se.gustavkarlsson.skylight.android.core.common.utils

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import kotlin.time.Duration

/**
 * Calls [fetch] repeatedly and emits each outcome, forever.
 *
 * Waits [pollingInterval] after a success, [ioErrorRetryDelay] after an [IOException] and
 * [otherErrorRetryDelay] after any other error, so a failing server is neither hammered nor given up on.
 */
public fun <T> pollingFlow(
    pollingInterval: Duration,
    ioErrorRetryDelay: Duration,
    otherErrorRetryDelay: Duration,
    fetch: suspend () -> T,
): Flow<Result<T>> = flow {
    while (true) {
        val result = try {
            Result.success(fetch())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
        val delay = when (result.exceptionOrNull()) {
            null -> pollingInterval
            is IOException -> ioErrorRetryDelay
            else -> otherErrorRetryDelay
        }
        delay(delay)
    }
}
