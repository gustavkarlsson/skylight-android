package se.gustavkarlsson.skylight.android.lib.darkness

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.entities.Loadable
import se.gustavkarlsson.skylight.android.lib.location.Location

public interface DarknessProvider {
    public fun get(location: Location): Darkness
    public fun stream(location: Location): Flow<Loadable<Darkness>>
}
