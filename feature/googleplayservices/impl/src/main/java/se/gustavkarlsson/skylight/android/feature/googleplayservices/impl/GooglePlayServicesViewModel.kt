package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.GoogleApiAvailability
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.flow.Flow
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
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack

@HiltViewModel(assistedFactory = GooglePlayServicesViewModel.Factory::class)
internal class GooglePlayServicesViewModel @AssistedInject constructor(
    @Assisted private val target: List<Screen>,
    @Main private val dispatcher: CoroutineDispatcher,
    private val navigator: Navigator,
) : ViewModel() {

    @AssistedFactory
    internal interface Factory {
        fun create(target: List<Screen>): GooglePlayServicesViewModel
    }

    private val store = Store(Install.Idle).apply {
        start(viewModelScope)
    }

    val error: StateFlow<Boolean> = store.state.mapState { state -> state == Install.Error }

    private val success: Flow<Unit> = store.state.mapNotNull { state ->
        if (state == Install.Success) {
            Unit
        } else {
            null
        }
    }

    init {
        viewModelScope.launch {
            success.collect {
                navigator.setBackstack(target)
            }
        }
    }

    fun installGooglePlayServices(activity: Activity) {
        val action = MakeGooglePlayServicesAvailableAction(activity, dispatcher)
        store.issue(action)
    }

    fun clearError() {
        store.issue { state ->
            state.update { Install.Idle }
        }
    }
}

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
