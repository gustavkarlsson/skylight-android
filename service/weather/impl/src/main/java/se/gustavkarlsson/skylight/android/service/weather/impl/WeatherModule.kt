package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecast
import se.gustavkarlsson.skylight.android.service.weather.WeatherForecastProvider
import se.gustavkarlsson.skylight.android.service.weather.WeatherProvider

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.mobilenativefoundation.store.store5.MemoryPolicy
import org.mobilenativefoundation.store.store5.StoreBuilder
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import se.gustavkarlsson.skylight.android.core.common.Io
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.time.Time
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal object WeatherModule {
    @Provides
    fun weatherFormatter(): Formatter<Weather> = WeatherFormatter

    @Provides
    fun weatherEvaluator(): ChanceEvaluator<Weather> = WeatherEvaluator

    @Provides
    @Singleton
    fun openWeatherMapApi(okHttpClient: OkHttpClient): OpenWeatherMapApi {
        val json = Json { ignoreUnknownKeys = true }

        @Suppress("EXPERIMENTAL_API_USAGE")
        val converterFactory = json.asConverterFactory("application/json; charset=UTF8".toMediaType())

        return Retrofit.Builder()
            .client(okHttpClient)
            .addConverterFactory(converterFactory)
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build()
            .create(OpenWeatherMapApi::class.java)
    }

    @Provides
    @Singleton
    fun weatherProvider(
        api: OpenWeatherMapApi,
        @Io dispatcher: CoroutineDispatcher,
        time: Time,
    ): WeatherProvider {
        val pollingInterval = 15.minutes
        val fetcher = createOpenWeatherMapFetcher(
            api = api,
            appId = BuildConfig.OPENWEATHERMAP_API_KEY,
            ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
            otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
            pollingInterval = pollingInterval,
            dispatcher = dispatcher,
            time = time,
        )
        val cachePolicy = MemoryPolicy.builder<ApproximatedLocation, Weather>()
            .setExpireAfterWrite(pollingInterval / 2)
            .setMaxSize(CACHE_SIZE)
            .build()
        val store = StoreBuilder.from(fetcher)
            .cachePolicy(cachePolicy)
            .build()
        return StoreWeatherProvider(store = store, approximationMeters = APPROXIMATION_METERS)
    }

    @Provides
    @Singleton
    fun weatherForecastProvider(
        api: OpenWeatherMapApi,
        @Io dispatcher: CoroutineDispatcher,
    ): WeatherForecastProvider {
        val pollingInterval = 30.minutes
        val fetcher = createOpenWeatherMapForecastFetcher(
            api = api,
            appId = BuildConfig.OPENWEATHERMAP_API_KEY,
            ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
            otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
            pollingInterval = pollingInterval,
            dispatcher = dispatcher,
        )
        val cachePolicy = MemoryPolicy.builder<ApproximatedLocation, WeatherForecast>()
            .setExpireAfterWrite(pollingInterval / 2)
            .setMaxSize(CACHE_SIZE)
            .build()
        val store = StoreBuilder.from(fetcher)
            .cachePolicy(cachePolicy)
            .build()
        return StoreWeatherForecastProvider(store = store, approximationMeters = APPROXIMATION_METERS)
    }
}

private val IO_ERROR_RETRY_DELAY = 15.seconds
private val OTHER_ERROR_RETRY_DELAY = 1.minutes
private const val CACHE_SIZE = 16L
private const val APPROXIMATION_METERS = 1000.0
