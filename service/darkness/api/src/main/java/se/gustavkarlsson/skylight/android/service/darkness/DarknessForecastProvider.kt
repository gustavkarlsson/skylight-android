package se.gustavkarlsson.skylight.android.service.darkness

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.location.Location

public interface DarknessForecastProvider {
    public fun get(location: Location): DarknessForecast
    public fun stream(location: Location): Flow<Loadable<DarknessForecast>>
}
