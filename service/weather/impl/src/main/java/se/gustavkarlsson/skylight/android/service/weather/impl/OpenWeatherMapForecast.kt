package se.gustavkarlsson.skylight.android.service.weather.impl

import kotlinx.serialization.Serializable

@Serializable
internal data class OpenWeatherMapForecast(val list: List<Entry>) {
    @Serializable
    data class Entry(
        /**
         * Epoch seconds
         */
        val dt: Long,
        val clouds: OpenWeatherMapWeather.Clouds,
    )
}
