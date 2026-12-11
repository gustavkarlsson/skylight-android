package se.gustavkarlsson.skylight.android.service.darkness.impl

import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.darkness.DarknessForecastProvider
import se.gustavkarlsson.skylight.android.service.darkness.DarknessProvider

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Formatter

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DarknessModule {
    @Binds
    abstract fun darknessProvider(impl: KlausBrunnerDarknessProvider): DarknessProvider

    @Binds
    abstract fun darknessForecastProvider(impl: KlausBrunnerDarknessForecastProvider): DarknessForecastProvider

    companion object {
        @Provides
        fun darknessFormatter(): Formatter<Darkness> = DarknessFormatter

        @Provides
        fun darknessEvaluator(): ChanceEvaluator<Darkness> = DarknessEvaluator
    }
}
