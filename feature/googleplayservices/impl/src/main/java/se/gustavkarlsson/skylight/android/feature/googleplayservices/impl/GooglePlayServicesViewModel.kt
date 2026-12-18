package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import android.app.Activity
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import se.gustavkarlsson.skylight.android.core.common.VM
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.GoogleApiAvailability
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.conveyor.issue
import se.gustavkarlsson.skylight.android.core.common.Main
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.utils.mapState
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack

@HiltViewModel(assistedFactory = GooglePlayServicesViewModel.Factory::class)
internal class GooglePlayServicesViewModel @AssistedInject constructor(
    @Assisted screen: GooglePlayServicesScreen,
    @Main private val dispatcher: CoroutineDispatcher,
    private val navigator: Navigator,
    @VM scope: CoroutineScope,
) : ViewModel(scope) {

    @AssistedFactory
    internal interface Factory {
        fun create(screen: GooglePlayServicesScreen): GooglePlayServicesViewModel
    }

    private val store = Store(Install.Idle).apply {
        start(viewModelScope)
    }

    val state: StateFlow<ViewState> = store.state.mapState { state ->
        ViewState(
            errorVisible = state == Install.Error,
            onInstallClicked = ::onInstallClicked,
            onErrorSnackbarDismissed = ::onErrorSnackbarDismissed,
        )
    }

    private fun onInstallClicked(activity: Activity) {
        store.issue(MakeGooglePlayServicesAvailableAction(activity, dispatcher))
    }

    private fun onErrorSnackbarDismissed() {
        store.issue { state -> state.update { Install.Idle } }
    }

    init {
        viewModelScope.launch {
            store.state
                .mapNotNull { state -> if (state == Install.Success) Unit else null }
                .collect { navigator.setBackstack(screen.target) }
        }
    }
}

@Immutable
internal data class ViewState(
    val errorVisible: Boolean,
    val onInstallClicked: (Activity) -> Unit,
    val onErrorSnackbarDismissed: () -> Unit,
)

private enum class Install {
    Idle, Success, Error
}

private class MakeGooglePlayServicesAvailableAction(
    private val activity: Activity,
    private val mainDispatcher: CoroutineDispatcher,
) : Action<Install> {
    override suspend fun execute(stateFlow: AtomicStateFlow<Install>) {
        val newState = withContext(mainDispatcher + CoroutineName("makeGooglePlayServicesAvailable")) {
            try {
                GoogleApiAvailability.getInstance()
                    .makeGooglePlayServicesAvailable(activity)
                    .await()
                Install.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logError(e) { "Failed to install Google Play Services" }
                Install.Error
            }
        }
        stateFlow.update { newState }
    }
}
