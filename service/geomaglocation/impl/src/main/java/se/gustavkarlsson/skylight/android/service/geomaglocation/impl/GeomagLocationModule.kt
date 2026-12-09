package se.gustavkarlsson.skylight.android.service.geomaglocation.impl

import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocationProvider

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Formatter

@Module
@InstallIn(SingletonComponent::class)
internal abstract class GeomagLocationModule {
    @Binds
    abstract fun geomagLocationFormatter(impl: GeomagLocationFormatter): Formatter<GeomagLocation>

    companion object {
        @Provides
        fun geomagLocationChanceEvaluator(): ChanceEvaluator<GeomagLocation> = GeomagLocationEvaluator

        @Provides
        fun geomagLocationProvider(): GeomagLocationProvider = GeomagLocationProviderImpl
    }
}
