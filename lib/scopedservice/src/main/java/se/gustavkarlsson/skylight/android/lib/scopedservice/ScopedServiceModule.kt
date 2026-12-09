package se.gustavkarlsson.skylight.android.lib.scopedservice

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface ScopedServiceModule {
    @Binds
    fun serviceCatalog(impl: ServiceRegistry): ServiceCatalog

    @Binds
    fun serviceClearer(impl: ServiceRegistry): ServiceClearer
}
