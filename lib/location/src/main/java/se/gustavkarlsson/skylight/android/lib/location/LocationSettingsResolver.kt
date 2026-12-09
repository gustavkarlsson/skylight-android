package se.gustavkarlsson.skylight.android.lib.location

import android.app.Activity

public interface LocationSettingsResolver {
    public suspend fun resolve(activity: Activity): Resolution
}

public enum class Resolution {
    NotNeeded, Offered, Unavailable
}
