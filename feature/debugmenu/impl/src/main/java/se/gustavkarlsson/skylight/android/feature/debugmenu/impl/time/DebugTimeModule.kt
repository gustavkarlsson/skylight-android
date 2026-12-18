package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.time

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.time.Time

@Module
@InstallIn(SingletonComponent::class)
internal interface DebugTimeModule {
    @Binds
    fun timeDecorator(impl: TimeOverrideDecorator): Decorator<Time>
}
