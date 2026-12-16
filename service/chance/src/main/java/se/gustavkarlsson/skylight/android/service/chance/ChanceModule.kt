package se.gustavkarlsson.skylight.android.service.chance

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object ChanceModule {
    @Provides
    fun chanceFormatter(): Formatter<Chance> = ChanceFormatter
}
