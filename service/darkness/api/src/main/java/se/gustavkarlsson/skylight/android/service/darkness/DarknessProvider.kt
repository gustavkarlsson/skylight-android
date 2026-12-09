package se.gustavkarlsson.skylight.android.service.darkness

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.location.Location

public interface DarknessProvider {
    public fun get(location: Location): Darkness
    public fun stream(location: Location): Flow<Loadable<Darkness>>
}
