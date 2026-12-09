package se.gustavkarlsson.skylight.android.lib.scopedservice

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface ScopedServiceEntryPoint {
    val serviceCatalog: ServiceCatalog
}

public val Context.serviceCatalog: ServiceCatalog
    get() = EntryPointAccessors.fromApplication<ScopedServiceEntryPoint>(this).serviceCatalog
