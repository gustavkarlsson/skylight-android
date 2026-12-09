package se.gustavkarlsson.skylight.android.core.scopedservice.impl

import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceCatalog
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceClearer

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
