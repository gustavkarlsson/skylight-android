package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.AuroraReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.service.darkness.DarknessProvider
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.weather.WeatherProvider

internal class CombiningAuroraReportProvider @Inject constructor(
    private val darknessProvider: DarknessProvider,
    private val geomagLocationProvider: GeomagLocationProvider,
    private val kpIndexProvider: KpIndexProvider,
    private val weatherProvider: WeatherProvider,
) : AuroraReportProvider {
    override suspend fun get(location: Location): CompleteAuroraReport? =
        coroutineScope {
            val kpIndex = async { kpIndexProvider.get() }
            val geomagLocation = geomagLocationProvider.get(location)
            val darkness = darknessProvider.get(location)
            val weather = async { weatherProvider.get(location) }
            val report = LoadableAuroraReport(
                location,
                Loaded(kpIndex.await()),
                Loaded(geomagLocation),
                Loaded(darkness),
                Loaded(weather.await()),
            )
            logInfo { "Provided aurora report: $report" }
            report.toCompleteAuroraReport()
        }

    override fun stream(location: Location?): Flow<LoadableAuroraReport> {
        val stream = if (location != null) {
            streamWithLocation(location)
        } else {
            streamWithoutLocation()
        }
        return stream
            .distinctUntilChanged()
            .onEach { logInfo { "Streamed aurora report: $it" } }
    }

    private fun streamWithLocation(location: Location): Flow<LoadableAuroraReport> {
        val geomagLocation = Loaded(geomagLocationProvider.get(location))
        return combine(
            kpIndexProvider.stream(),
            darknessProvider.stream(location),
            weatherProvider.stream(location),
        ) { kpIndex, darkness, weather ->
            LoadableAuroraReport(location, kpIndex, geomagLocation, darkness, weather)
        }
    }

    private fun streamWithoutLocation(): Flow<LoadableAuroraReport> {
        return kpIndexProvider.stream().map { kpIndex ->
            LoadableAuroraReport(null, kpIndex, Loading, Loading, Loading)
        }
    }
}
