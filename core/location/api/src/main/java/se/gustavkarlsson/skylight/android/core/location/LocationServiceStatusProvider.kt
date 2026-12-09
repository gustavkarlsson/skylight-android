package se.gustavkarlsson.skylight.android.core.location

import kotlinx.coroutines.flow.Flow

public interface LocationServiceStatusProvider {
    public val locationServiceStatus: Flow<LocationServiceStatus>
}

public enum class LocationServiceStatus {
    Enabled, Disabled
}
