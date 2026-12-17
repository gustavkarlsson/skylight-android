package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.common.utils.mapState
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.feature.main.impl.state.State
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen

@HiltViewModel
internal class MainViewModel @Inject constructor(
    store: Store<State>,
    private val stateToViewStateMapper: StateToViewStateMapper,
    private val eventHandler: EventHandler,
    private val navigator: Navigator,
) : ViewModel() {

    init {
        store.start(viewModelScope)
        viewModelScope.launch {
            val state = store.state.filterIsInstance<State.Ready>().first()
            if (shouldOpenPlaceSelectOnStart(state.selectedPlace, state.places, state.permissions[Permission.Location])) {
                navigator.openPlaceSelect()
            }
        }
    }

    val state: StateFlow<ViewState> = store.state.mapState { state -> stateToViewStateMapper.map(state) }

    fun onEvent(event: Event) {
        viewModelScope.launch { eventHandler.onEvent(event) }
    }

    fun onPlacesClick() = navigator.goTo(PlaceSelectScreen())
}
