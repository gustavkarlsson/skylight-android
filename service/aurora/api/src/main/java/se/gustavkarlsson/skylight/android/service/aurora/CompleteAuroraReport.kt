package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.Weather

public data class CompleteAuroraReport(
    val location: Location,
    val kpIndex: KpIndex,
    val geomagLocation: GeomagLocation,
    val darkness: Darkness,
    val weather: Weather,
)
