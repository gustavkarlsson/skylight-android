package se.gustavkarlsson.skylight.android.service.geocoder.impl

import se.gustavkarlsson.skylight.android.service.geocoder.Geocoder

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface GeocoderModule {
    @Binds
    fun geocoder(impl: MapboxGeocoder): Geocoder
}
