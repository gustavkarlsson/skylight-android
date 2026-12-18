package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.location.LocationProvider

@Module
@InstallIn(SingletonComponent::class)
internal interface DebugLocationModule {
    @Binds
    fun locationProviderDecorator(impl: LocationOverrideDecorator): Decorator<LocationProvider>
}
