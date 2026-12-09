package se.gustavkarlsson.skylight.android.lib.darkness

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DarknessModule {
    @Binds
    abstract fun darknessProvider(impl: KlausBrunnerDarknessProvider): DarknessProvider

    companion object {
        @Provides
        fun darknessFormatter(): Formatter<Darkness> = DarknessFormatter

        @Provides
        fun darknessEvaluator(): ChanceEvaluator<Darkness> = DarknessEvaluator
    }
}
