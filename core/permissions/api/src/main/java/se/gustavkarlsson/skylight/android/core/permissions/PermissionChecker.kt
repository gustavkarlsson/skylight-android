package se.gustavkarlsson.skylight.android.core.permissions

import kotlinx.coroutines.flow.StateFlow

public interface PermissionChecker {
    public val permissions: StateFlow<Permissions>
    public fun refresh()
}
