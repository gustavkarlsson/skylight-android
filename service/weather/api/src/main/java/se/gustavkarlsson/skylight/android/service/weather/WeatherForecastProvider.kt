package se.gustavkarlsson.skylight.android.service.weather

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.location.Location

public interface WeatherForecastProvider {
    public suspend fun get(location: Location, fresh: Boolean = false): WeatherForecastResult
    public fun stream(location: Location): Flow<Loadable<WeatherForecastResult>>
}
