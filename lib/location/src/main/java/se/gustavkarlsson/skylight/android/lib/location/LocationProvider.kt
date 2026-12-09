package se.gustavkarlsson.skylight.android.lib.location

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.entities.Loadable

public interface LocationProvider {
    public suspend fun get(fresh: Boolean = false): LocationResult
    public fun stream(): Flow<Loadable<LocationResult>>
}
