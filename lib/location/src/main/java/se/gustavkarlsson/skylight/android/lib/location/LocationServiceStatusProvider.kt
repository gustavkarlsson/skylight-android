package se.gustavkarlsson.skylight.android.lib.location

import kotlinx.coroutines.flow.Flow

public interface LocationServiceStatusProvider {
    public val locationServiceStatus: Flow<LocationServiceStatus>
}

public enum class LocationServiceStatus {
    Enabled, Disabled
}
