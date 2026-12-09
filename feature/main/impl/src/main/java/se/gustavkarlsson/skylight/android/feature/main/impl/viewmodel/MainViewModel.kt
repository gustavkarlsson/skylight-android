package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.common.ViewModelScope
import se.gustavkarlsson.skylight.android.core.common.utils.mapState
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.core.ui.CoroutineScopedService

@ViewModelScope
internal class MainViewModel @Inject constructor(
    store: Store<State>,
    private val stateToViewStateMapper: StateToViewStateMapper,
    private val eventHandler: EventHandler,
) : CoroutineScopedService() {

    init {
        store.start(scope)
    }

    val state: StateFlow<ViewState> = store.state.mapState { state -> stateToViewStateMapper.map(state) }

    fun onEvent(event: Event) {
        scope.launch { eventHandler.onEvent(event) }
    }
}
