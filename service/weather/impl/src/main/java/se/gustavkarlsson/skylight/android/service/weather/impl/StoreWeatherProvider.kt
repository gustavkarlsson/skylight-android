package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherResult

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import org.mobilenativefoundation.store.store5.Store
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.approximate

internal class StoreWeatherProvider(
    private val store: Store<ApproximatedLocation, Weather>,
    private val approximationMeters: Double,
) : WeatherProvider {

    override suspend fun get(location: Location, fresh: Boolean): WeatherResult {
        val result = store.getResult(location.approximate(approximationMeters), fresh)
        logInfo { "Provided weather: $result" }
        return result
    }

    override fun stream(location: Location): Flow<Loadable<WeatherResult>> =
        store.streamResults(location.approximate(approximationMeters))
            .onEach { logInfo { "Streamed weather: $it" } }
}
