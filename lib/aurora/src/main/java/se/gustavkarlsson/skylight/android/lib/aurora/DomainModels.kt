package se.gustavkarlsson.skylight.android.lib.aurora

import se.gustavkarlsson.skylight.android.lib.darkness.Darkness
import se.gustavkarlsson.skylight.android.lib.darkness.DarknessForecast
import se.gustavkarlsson.skylight.android.lib.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndexForecastResult
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndexResult
import se.gustavkarlsson.skylight.android.lib.location.Location
import se.gustavkarlsson.skylight.android.lib.weather.Weather
import se.gustavkarlsson.skylight.android.lib.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.lib.weather.WeatherForecastResult
import se.gustavkarlsson.skylight.android.lib.weather.WeatherResult

data class AuroraReport(
    val location: Location,
    val kpIndex: KpIndexResult,
    val geomagLocation: GeomagLocation,
    val darkness: Darkness,
    val weather: WeatherResult,
)

data class AuroraData(
    val location: Location,
    val kpIndex: KpIndex,
    val geomagLocation: GeomagLocation,
    val darkness: Darkness,
    val weather: Weather,
)

fun AuroraReport.toDataOrNull(): AuroraData? {
    return AuroraData(
        location = location,
        kpIndex = kpIndex.getOrNull() ?: return null,
        geomagLocation = geomagLocation,
        darkness = darkness,
        weather = weather.getOrNull() ?: return null,
    )
}

data class AuroraForecastReport(
    val location: Location,
    val kpIndex: KpIndexForecastResult,
    val geomagLocation: GeomagLocation,
    val darkness: DarknessForecast,
    val weather: WeatherForecastResult,
)

data class AuroraForecastData(
    val location: Location,
    val kpIndex: KpIndexForecast,
    val geomagLocation: GeomagLocation,
    val darkness: DarknessForecast,
    val weather: WeatherForecast,
)

fun AuroraForecastReport.toDataOrNull(): AuroraForecastData? {
    return AuroraForecastData(
        location = location,
        kpIndex = kpIndex.getOrNull() ?: return null,
        geomagLocation = geomagLocation,
        darkness = darkness.takeIf { it.isNotEmpty() } ?: return null,
        weather = weather.getOrNull() ?: return null,
    )
}
