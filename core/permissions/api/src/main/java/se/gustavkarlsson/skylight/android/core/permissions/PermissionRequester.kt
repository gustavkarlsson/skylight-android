package se.gustavkarlsson.skylight.android.core.permissions

import androidx.fragment.app.FragmentActivity

public interface PermissionRequester {
    public suspend fun request(activity: FragmentActivity, permission: Permission)
}
