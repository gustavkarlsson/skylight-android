package se.gustavkarlsson.skylight.android.service.reversegeocoder.impl

import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocoder

import android.content.Context
import android.location.Geocoder
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import org.mobilenativefoundation.store.store5.StoreBuilder
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.common.Io
import java.util.Locale
import java.util.Optional
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ReverseGeocoderModule {
    @BindsOptionalOf
    abstract fun reverseGeocoderDecorator(): Decorator<ReverseGeocoder>

    companion object {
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
            decorator: Optional<Decorator<ReverseGeocoder>>,
        ): ReverseGeocoder {
            val fetcher = createAndroidReverseGeocoderFetcher(getGeocoder, dispatcher)
            val store = StoreBuilder.from(fetcher)
                .build()
            val real = StoreReverseGeocoder(
                store = store,
                ioErrorRetryDelay = 10.seconds,
                otherErrorRetryDelay = 1.minutes,
                approximationMeters = 100.0,
            )
            return decorator.map { it.decorate(real) }.orElse(real)
        }
    }
}
