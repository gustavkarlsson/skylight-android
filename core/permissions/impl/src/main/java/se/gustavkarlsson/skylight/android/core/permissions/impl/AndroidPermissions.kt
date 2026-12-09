package se.gustavkarlsson.skylight.android.core.permissions.impl

import android.Manifest
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import arrow.core.NonEmptyList
import arrow.core.nonEmptyListOf
import se.gustavkarlsson.skylight.android.core.permissions.Permission

/** The Android permission that tells whether [Permission] is granted. */
internal val Permission.checkKey: String
    get() = when (this) {
        Permission.Location -> Manifest.permission.ACCESS_COARSE_LOCATION
        Permission.BackgroundLocation -> if (supportsBackgroundLocation) {
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
        } else {
            Manifest.permission.ACCESS_COARSE_LOCATION
        }
    }

/** The Android permissions to request to get [Permission]. */
internal val Permission.requestKeys: NonEmptyList<String>
    get() = when (this) {
        Permission.Location -> nonEmptyListOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )
        Permission.BackgroundLocation -> if (supportsBackgroundLocation) {
            nonEmptyListOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            nonEmptyListOf(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.Q)
private val supportsBackgroundLocation = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
