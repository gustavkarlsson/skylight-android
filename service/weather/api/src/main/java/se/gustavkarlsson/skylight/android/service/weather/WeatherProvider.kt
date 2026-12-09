package se.gustavkarlsson.skylight.android.service.weather

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.location.Location

public interface WeatherProvider {
    public suspend fun get(location: Location, fresh: Boolean = false): WeatherResult
    public fun stream(location: Location): Flow<Loadable<WeatherResult>>
}
