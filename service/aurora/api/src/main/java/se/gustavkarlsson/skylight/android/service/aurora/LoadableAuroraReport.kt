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

    public fun toCompleteAuroraReport(): CompleteAuroraReport? =
        if (location != null &&
            kpIndex is Loaded &&
            geomagLocation is Loaded &&
            darkness is Loaded &&
            weather is Loaded
        ) {
            CompleteAuroraReport(
                location = location,
                kpIndex = kpIndex.value,
                geomagLocation = geomagLocation.value,
                darkness = darkness.value,
                weather = weather.value,
            )
        } else {
            null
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
