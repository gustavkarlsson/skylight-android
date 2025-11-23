package se.gustavkarlsson.skylight.android.feature.googleplayservices

import android.app.Activity
import com.google.android.gms.common.GoogleApiAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.core.Main
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.core.logging.logError
import se.gustavkarlsson.skylight.android.lib.ui.CoroutineScopedService

@Inject
@ViewModelScope
internal class GooglePlayServicesViewModel(
    @Main private val dispatcher: CoroutineDispatcher,
) : CoroutineScopedService() {

    private val errorsChannel = Channel<Unit>(Channel.CONFLATED)
    val errors: Flow<Unit> = errorsChannel.receiveAsFlow()

    private val successChannel = Channel<Unit>(Channel.CONFLATED)
    val success: Flow<Unit> = successChannel.receiveAsFlow()

    private var installJob: Job? = null
    fun installGooglePlayServices(activity: Activity) {
        installJob?.cancel("User clicked install button")
        installJob = scope.launch(dispatcher) {
            try {
                GoogleApiAvailability.getInstance()
                    .makeGooglePlayServicesAvailable(activity)
                    .await()
                successChannel.send(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError(e) { "Failed to install Google Play Services" }
                errorsChannel.send(Unit)
            }
        }
    }
}
