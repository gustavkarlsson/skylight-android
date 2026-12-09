package se.gustavkarlsson.skylight.android.lib.geomaglocation

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter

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
