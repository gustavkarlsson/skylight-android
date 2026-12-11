package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexResult
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.weather.WeatherResult

public data class LoadableAuroraReport(
    val location: Location?,
    val kpIndex: Loadable<KpIndexResult>,
    val geomagLocation: Loadable<GeomagLocation>,
    val darkness: Loadable<Darkness>,
    val weather: Loadable<WeatherResult>,
) {

    /**
     * Returns a report if every factor is loaded without errors, otherwise null.
     */
    public fun toCompleteAuroraReport(): CompleteAuroraReport? {
        return CompleteAuroraReport(
            location = location ?: return null,
            kpIndex = (kpIndex as? Loaded)?.value?.getOrNull() ?: return null,
            geomagLocation = (geomagLocation as? Loaded)?.value ?: return null,
            darkness = (darkness as? Loaded)?.value ?: return null,
            weather = (weather as? Loaded)?.value?.getOrNull() ?: return null,
        )
    }

    public companion object {
        public val LOADING: LoadableAuroraReport = LoadableAuroraReport(
            null,
            Loading,
            Loading,
            Loading,
            Loading,
        )
    }
}
