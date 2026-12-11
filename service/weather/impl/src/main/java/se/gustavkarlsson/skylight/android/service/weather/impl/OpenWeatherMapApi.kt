package se.gustavkarlsson.skylight.android.service.weather.impl

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

internal interface OpenWeatherMapApi {
    @GET("weather")
    suspend fun get(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("mode") mode: String,
        @Query("appid") appId: String,
    ): Response<OpenWeatherMapWeather>

    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") appId: String,
    ): Response<OpenWeatherMapForecast>
}
