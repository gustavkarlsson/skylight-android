package se.gustavkarlsson.skylight.android.service.kpindex.impl

import retrofit2.Response
import retrofit2.http.GET

internal interface KpIndexApi {
    @GET("kp-index")
    suspend fun get(): Response<KpIndexBody>

    @GET("kp-index-forecast")
    suspend fun getForecast(): Response<KpIndexForecastBody>
}
