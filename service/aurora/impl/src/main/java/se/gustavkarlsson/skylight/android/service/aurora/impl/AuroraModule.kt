package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.AuroraForecastReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.AuroraReportProvider
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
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
    abstract fun completeAuroraReportChanceEvaluator(
        impl: CompleteAuroraReportEvaluator,
    ): ChanceEvaluator<CompleteAuroraReport>

    companion object {
        @Provides
        fun chanceLevelFormatter(): Formatter<ChanceLevel> = ChanceLevelFormatter
    }
}
