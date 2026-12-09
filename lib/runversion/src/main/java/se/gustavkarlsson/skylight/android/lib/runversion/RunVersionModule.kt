package se.gustavkarlsson.skylight.android.lib.runversion

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RunVersionModule {
    @Binds
    fun runVersionManager(impl: DataStoreRunVersionManager): RunVersionManager
}
