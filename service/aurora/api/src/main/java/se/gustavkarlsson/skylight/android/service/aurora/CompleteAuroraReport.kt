package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexResult
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.weather.WeatherResult

public data class CompleteAuroraReport(
    val location: Location,
    val kpIndex: KpIndexResult,
    val geomagLocation: GeomagLocation,
    val darkness: Darkness,
    val weather: WeatherResult,
)
