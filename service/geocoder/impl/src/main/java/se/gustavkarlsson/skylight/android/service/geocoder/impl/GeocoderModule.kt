package se.gustavkarlsson.skylight.android.service.geocoder.impl

import se.gustavkarlsson.skylight.android.service.geocoder.Geocoder

import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.core.common.Decorator
import java.util.Optional

@Module
@InstallIn(SingletonComponent::class)
internal abstract class GeocoderModule {
    @BindsOptionalOf
    abstract fun geocoderDecorator(): Decorator<Geocoder>

    companion object {
        @Provides
        fun geocoder(real: MapboxGeocoder, decorator: Optional<Decorator<Geocoder>>): Geocoder =
            decorator.map { it.decorate(real) }.orElse(real)
    }
}
