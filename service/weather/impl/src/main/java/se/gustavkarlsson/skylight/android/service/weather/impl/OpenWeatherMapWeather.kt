package se.gustavkarlsson.skylight.android.service.weather.impl

import kotlinx.serialization.Serializable

@Serializable
internal data class OpenWeatherMapWeather(val clouds: Clouds) {
    @Serializable
    data class Clouds(
        /**
         * Cloud percentage
         */
        val all: Int,
    )
}
