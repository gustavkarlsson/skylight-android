package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastResult
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastResult

public data class LoadableAuroraForecastReport(
    val location: Location,
    val kpIndex: Loadable<KpIndexForecastResult>,
    val geomagLocation: GeomagLocation,
    val darkness: Loadable<DarknessForecast>,
    val weather: Loadable<WeatherForecastResult>,
) {
    /**
     * Returns a report if every forecast is loaded without errors, otherwise null.
     */
    public fun toAuroraForecastReport(): AuroraForecastReport? {
        return AuroraForecastReport(
            location = location,
            kpIndex = (kpIndex as? Loaded)?.value?.getOrNull() ?: return null,
            geomagLocation = geomagLocation,
            darkness = (darkness as? Loaded)?.value ?: return null,
            weather = (weather as? Loaded)?.value?.getOrNull() ?: return null,
        )
    }
}
