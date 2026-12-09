package se.gustavkarlsson.skylight.android.core.permissions.impl

import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.Permission.BackgroundLocation
import se.gustavkarlsson.skylight.android.core.permissions.Permission.Location
import se.gustavkarlsson.skylight.android.core.permissions.Permissions

internal fun Permissions.update(permission: Permission, newAccess: Access): Permissions {
    val newMap = Permission.entries.associateWith { this[it] }.toMutableMap()
    newMap[permission] = newAccess
    if (permission == Location && (newAccess == Access.Denied || newAccess == Access.DeniedForever)) {
        newMap[BackgroundLocation] = newAccess
    } else if (permission == BackgroundLocation && newAccess == Access.Granted) {
        newMap[Location] = newAccess
    }
    return Permissions(newMap)
}
