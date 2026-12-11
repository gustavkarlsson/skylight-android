package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport

import arrow.core.Either
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecastProvider
import se.gustavkarlsson.skylight.android.service.darkness.DarknessProvider
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherProvider

internal class CombiningAuroraForecastReportProvider @Inject constructor(
    private val darknessProvider: DarknessProvider,
    private val darknessForecastProvider: DarknessForecastProvider,
    private val geomagLocationProvider: GeomagLocationProvider,
    private val kpIndexProvider: KpIndexProvider,
    private val kpIndexForecastProvider: KpIndexForecastProvider,
    private val weatherProvider: WeatherProvider,
    private val weatherForecastProvider: WeatherForecastProvider,
) : AuroraForecastReportProvider {

    override fun stream(location: Location): Flow<LoadableAuroraForecastReport> {
        val geomagLocation = geomagLocationProvider.get(location)
        val kpIndex = kpIndexForecastProvider.stream()
            .withCurrent(kpIndexProvider.stream()) { forecast, current -> forecast + current }
        val darkness = combine(
            darknessForecastProvider.stream(location),
            darknessProvider.stream(location),
        ) { forecast, current ->
            val currentValue = current.getOrNull()
            if (currentValue == null) forecast else forecast.map { it + currentValue }
        }
        val weather = weatherForecastProvider.stream(location)
            .withCurrent(weatherProvider.stream(location)) { forecast, current -> forecast + current }
        return combine(kpIndex, darkness, weather) { kpIndex, darkness, weather ->
            LoadableAuroraForecastReport(location, kpIndex, geomagLocation, darkness, weather)
        }
            .distinctUntilChanged()
            .onEach { logInfo { "Streamed aurora forecast report: $it" } }
    }
}

/**
 * Merges the current value into the forecast when both are loaded without errors. Otherwise, the forecast is used as is.
 */
private fun <E, F, C> Flow<Loadable<Either<E, F>>>.withCurrent(
    current: Flow<Loadable<Either<E, C>>>,
    plus: (F, C) -> F,
): Flow<Loadable<Either<E, F>>> =
    combine(this, current) { forecast, current ->
        val currentValue = current.getOrNull()?.getOrNull()
        if (currentValue == null) {
            forecast
        } else {
            forecast.map { result -> result.map { plus(it, currentValue) } }
        }
    }
