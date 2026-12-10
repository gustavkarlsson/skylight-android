package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.common.utils.mapState
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State

@HiltViewModel
internal class MainViewModel @Inject constructor(
    store: Store<State>,
    private val stateToViewStateMapper: StateToViewStateMapper,
    private val eventHandler: EventHandler,
) : ViewModel() {

    init {
        store.start(viewModelScope)
    }

    val state: StateFlow<ViewState> = store.state.mapState { state -> stateToViewStateMapper.map(state) }

    fun onEvent(event: Event) {
        viewModelScope.launch { eventHandler.onEvent(event) }
    }
}
