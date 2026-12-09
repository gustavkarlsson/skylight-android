package se.gustavkarlsson.skylight.android.lib.time

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides

@Module
@InstallIn(SingletonComponent::class)
internal object TimeModule {
    @Provides
    fun time(): Time = SystemTime
}
