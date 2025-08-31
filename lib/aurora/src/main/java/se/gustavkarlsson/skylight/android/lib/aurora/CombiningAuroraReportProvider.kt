package se.gustavkarlsson.skylight.android.lib.aurora

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.core.entities.Loadable
import se.gustavkarlsson.skylight.android.core.entities.Loading
import se.gustavkarlsson.skylight.android.core.logging.logInfo
import se.gustavkarlsson.skylight.android.lib.darkness.DarknessProvider
import se.gustavkarlsson.skylight.android.lib.geomaglocation.GeomagLocationProvider
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndexProvider
import se.gustavkarlsson.skylight.android.lib.location.Location
import se.gustavkarlsson.skylight.android.lib.weather.WeatherProvider

@Inject
internal class CombiningAuroraReportProvider(
    private val darknessProvider: DarknessProvider,
    private val geomagLocationProvider: GeomagLocationProvider,
    private val kpIndexProvider: KpIndexProvider,
    private val weatherProvider: WeatherProvider,
) : AuroraReportProvider {
    override suspend fun get(location: Location): AuroraReport =
        coroutineScope {
            val kpIndex = async { kpIndexProvider.get() }
            val geomagLocation = geomagLocationProvider.get(location)
            val darkness = darknessProvider.get(location)
            val weather = async { weatherProvider.get(location) }
            val report = AuroraReport(
                location,
                kpIndex.await(),
                geomagLocation,
                darkness,
                weather.await(),
            )
            logInfo { "Provided aurora report: $report" }
            report
        }

    override fun stream(location: Location): Flow<Loadable<AuroraReport>> {
        val stream = streamWithLocation(location)
        return stream
            .distinctUntilChanged()
            .onEach { logInfo { "Streamed aurora report: $it" } }
    }

    private fun streamWithLocation(location: Location): Flow<Loadable<AuroraReport>> {
        val geomagLocation = geomagLocationProvider.get(location)
        return combine(
            kpIndexProvider.stream().map { it.getOrNull() },
            darknessProvider.stream(location),
            weatherProvider.stream(location).map { it.getOrNull() },
        ) { kpIndex, darkness, weather ->
            if (kpIndex != null && weather != null) {
                Loadable(AuroraReport(location, kpIndex, geomagLocation, darkness, weather))
            } else {
                Loading
            }
        }
    }
}
