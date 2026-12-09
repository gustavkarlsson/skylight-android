package se.gustavkarlsson.skylight.android.feature.main.impl.state

import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.AtomicStateFlow
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker

internal class PermissionsAction @Inject constructor(
    private val permissionChecker: PermissionChecker,
) : Action<State> {
    override suspend fun execute(stateFlow: AtomicStateFlow<State>) {
        permissionChecker.permissions.collectLatest { permissions ->
            stateFlow.update {
                when (this) {
                    is State.Loading -> copy(permissions = permissions)
                    is State.Ready -> copy(permissions = permissions)
                }
            }
        }
    }
}
