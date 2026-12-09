package se.gustavkarlsson.skylight.android.lib.reversegeocoder

import android.content.Context
import android.location.Geocoder
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import org.mobilenativefoundation.store.store5.StoreBuilder
import se.gustavkarlsson.skylight.android.core.Io
import java.util.Locale
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal object ReverseGeocoderModule {
    @Provides
    fun getAndroidGeocoder(
        @ApplicationContext context: Context,
        getLocale: @JvmSuppressWildcards () -> Locale,
    ): () -> Geocoder = {
        Geocoder(context, getLocale())
    }

    @Provides
    @Singleton
    fun reverseGeocoder(
        getGeocoder: @JvmSuppressWildcards () -> Geocoder,
        @Io dispatcher: CoroutineDispatcher,
    ): ReverseGeocoder {
        val fetcher = createAndroidReverseGeocoderFetcher(getGeocoder, dispatcher)
        val store = StoreBuilder.from(fetcher)
            .build()
        return StoreReverseGeocoder(store, retryDelay = 10.seconds, approximationMeters = 1000.0)
    }
}
