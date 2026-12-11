package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastResult

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import org.mobilenativefoundation.store.store5.Store
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.approximate

internal class StoreWeatherForecastProvider(
    private val store: Store<ApproximatedLocation, WeatherForecast>,
    private val approximationMeters: Double,
) : WeatherForecastProvider {

    override suspend fun get(location: Location, fresh: Boolean): WeatherForecastResult {
        val result = store.getResult(location.approximate(approximationMeters), fresh)
        logInfo { "Provided weather forecast: $result" }
        return result
    }

    override fun stream(location: Location): Flow<Loadable<WeatherForecastResult>> =
        store.streamResults(location.approximate(approximationMeters))
            .onEach { logInfo { "Streamed weather forecast: $it" } }
}
