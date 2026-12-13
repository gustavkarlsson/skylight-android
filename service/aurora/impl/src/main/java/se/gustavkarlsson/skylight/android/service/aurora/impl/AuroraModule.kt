package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.AuroraScoreEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.AuroraReportProvider

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Formatter

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AuroraModule {
    @Binds
    abstract fun auroraReportProvider(impl: CombiningAuroraReportProvider): AuroraReportProvider

    @Binds
    abstract fun auroraForecastReportProvider(
        impl: CombiningAuroraForecastReportProvider,
    ): AuroraForecastReportProvider

    @Binds
    abstract fun auroraScoreEvaluator(impl: CombiningAuroraScoreEvaluator): AuroraScoreEvaluator

    companion object {
        @Provides
        fun chanceFormatter(): Formatter<Chance> = ChanceFormatter
    }
}
