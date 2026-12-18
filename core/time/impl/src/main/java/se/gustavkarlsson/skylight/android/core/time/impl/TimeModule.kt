package se.gustavkarlsson.skylight.android.core.time.impl

import se.gustavkarlsson.skylight.android.core.time.Time

import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.core.common.Decorator
import java.util.Optional

@Module
@InstallIn(SingletonComponent::class)
internal abstract class TimeModule {
    @BindsOptionalOf
    abstract fun timeDecorator(): Decorator<Time>

    companion object {
        @Provides
        fun time(decorator: Optional<Decorator<Time>>): Time =
            decorator.map { it.decorate(SystemTime) }.orElse(SystemTime)
    }
}
