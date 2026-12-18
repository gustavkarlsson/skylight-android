package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecast
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexForecastProvider
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider

import dagger.BindsOptionalOf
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
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.common.Io
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.core.time.Time
import java.util.Optional
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class KpIndexModule {
    @BindsOptionalOf
    abstract fun kpIndexProviderDecorator(): Decorator<KpIndexProvider>

    @BindsOptionalOf
    abstract fun kpIndexForecastProviderDecorator(): Decorator<KpIndexForecastProvider>

    companion object {
        @Provides
        fun kpIndexFormatter(): Formatter<KpIndex> = KpIndexFormatter

        @Provides
        @Singleton
        fun kpIndexApi(okHttpClient: OkHttpClient): KpIndexApi {
            val json = Json { ignoreUnknownKeys = true }

            @Suppress("EXPERIMENTAL_API_USAGE")
            val converterFactory =
                json.asConverterFactory("application/json; charset=UTF8".toMediaType())

            return Retrofit.Builder().client(okHttpClient).addConverterFactory(converterFactory)
                .baseUrl("https://skylight-api.com/").build().create(KpIndexApi::class.java)
        }

        @Provides
        @Singleton
        fun kpIndexProvider(
            api: KpIndexApi,
            @Io dispatcher: CoroutineDispatcher,
            time: Time,
            decorator: Optional<Decorator<KpIndexProvider>>,
        ): KpIndexProvider {
            val pollingInterval = 15.minutes
            val fetcher = createKpIndexFetcher(
                api = api,
                ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
                otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
                pollingInterval = pollingInterval,
                dispatcher = dispatcher,
                time = time,
            )
            val expiry = (pollingInterval / 2)
            val cachePolicy = MemoryPolicy.builder<Unit, KpIndex>().setExpireAfterWrite(expiry).build()
            val store = StoreBuilder.from(fetcher).cachePolicy(cachePolicy).build()
            val real = StoreKpIndexProvider(store = store)
            return decorator.map { it.decorate(real) }.orElse(real)
        }

        @Provides
        @Singleton
        fun kpIndexForecastProvider(
            api: KpIndexApi,
            @Io dispatcher: CoroutineDispatcher,
            decorator: Optional<Decorator<KpIndexForecastProvider>>,
        ): KpIndexForecastProvider {
            val pollingInterval = 30.minutes
            val fetcher = createKpIndexForecastFetcher(
                api = api,
                ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
                otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
                pollingInterval = pollingInterval,
                dispatcher = dispatcher,
            )
            val expiry = (pollingInterval / 2)
            val cachePolicy = MemoryPolicy.builder<Unit, KpIndexForecast>().setExpireAfterWrite(expiry).build()
            val store = StoreBuilder.from(fetcher).cachePolicy(cachePolicy).build()
            val real = StoreKpIndexForecastProvider(store = store)
            return decorator.map { it.decorate(real) }.orElse(real)
        }
    }
}

private val IO_ERROR_RETRY_DELAY = 15.seconds
private val OTHER_ERROR_RETRY_DELAY = 1.minutes
