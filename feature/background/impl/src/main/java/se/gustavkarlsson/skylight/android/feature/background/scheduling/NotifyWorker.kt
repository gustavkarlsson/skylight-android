package se.gustavkarlsson.skylight.android.feature.background.scheduling

import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.BackgroundWork

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import kotlin.time.TimeSource

internal class NotifyWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val work = EntryPointAccessors.fromApplication<NotifyWorkerEntryPoint>(applicationContext).backgroundWork
        logInfo { "Starting work" }
        val startTime = TimeSource.Monotonic.markNow()
        return try {
            work()
            val elapsed = startTime.elapsedNow()
            logInfo { "Finished work in $elapsed" }
            Result.success()
        } catch (e: CancellationException) {
            val elapsed = startTime.elapsedNow()
            logInfo(e) { "Worker cancelled after $elapsed" }
            throw e
        } catch (e: Exception) {
            val elapsed = startTime.elapsedNow()
            logError(e) { "Failed to complete work after $elapsed" }
            Result.failure()
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface NotifyWorkerEntryPoint {
    val backgroundWork: BackgroundWork
}
