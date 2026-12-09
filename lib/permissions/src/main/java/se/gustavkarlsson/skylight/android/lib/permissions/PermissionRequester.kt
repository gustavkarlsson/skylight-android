package se.gustavkarlsson.skylight.android.lib.permissions

import androidx.fragment.app.FragmentActivity

public interface PermissionRequester {
    public suspend fun request(activity: FragmentActivity, permission: Permission)
}
