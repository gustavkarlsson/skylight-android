package se.gustavkarlsson.skylight.android.lib.aurora

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import se.gustavkarlsson.skylight.android.core.entities.ChanceLevel
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.core.services.Formatter

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AuroraModule {
    @Binds
    abstract fun auroraReportProvider(impl: CombiningAuroraReportProvider): AuroraReportProvider

    @Binds
    abstract fun completeAuroraReportChanceEvaluator(
        impl: CompleteAuroraReportEvaluator,
    ): ChanceEvaluator<CompleteAuroraReport>

    companion object {
        @Provides
        fun chanceLevelFormatter(): Formatter<ChanceLevel> = ChanceLevelFormatter
    }
}
