package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndexProvider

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
import se.gustavkarlsson.skylight.android.core.time.Time
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal object KpIndexModule {
    @Provides
    fun kpIndexFormatter(): Formatter<KpIndex> = KpIndexFormatter

    @Provides
    fun kpIndexEvaluator(): ChanceEvaluator<KpIndex> = KpIndexEvaluator

    @Provides
    @Singleton
    fun kpIndexProvider(
        okHttpClient: OkHttpClient,
        @Io dispatcher: CoroutineDispatcher,
        time: Time,
    ): KpIndexProvider {
        val json = Json { ignoreUnknownKeys = true }

        @Suppress("EXPERIMENTAL_API_USAGE")
        val converterFactory =
            json.asConverterFactory("application/json; charset=UTF8".toMediaType())

        val api = Retrofit.Builder().client(okHttpClient).addConverterFactory(converterFactory)
            .baseUrl("https://skylight-api.com/").build().create(KpIndexApi::class.java)

        val pollingInterval = 15.minutes
        val fetcher = createKpIndexFetcher(
            api = api,
            ioErrorRetryDelay = 15.seconds,
            otherErrorRetryDelay = 1.minutes,
            pollingInterval = pollingInterval,
            dispatcher = dispatcher,
            time = time,
        )
        val expiry = (pollingInterval / 2)
        val cachePolicy = MemoryPolicy.builder<Unit, KpIndex>().setExpireAfterWrite(expiry).build()
        val store = StoreBuilder.from(fetcher).cachePolicy(cachePolicy).build()
        return StoreKpIndexProvider(store = store)
    }
}
