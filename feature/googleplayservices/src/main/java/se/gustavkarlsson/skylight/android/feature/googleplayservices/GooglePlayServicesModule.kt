package se.gustavkarlsson.skylight.android.feature.googleplayservices

import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import se.gustavkarlsson.skylight.android.core.ScreenViewModelComponent
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationOverride

@Module
@InstallIn(SingletonComponent::class)
internal interface GooglePlayServicesModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: GooglePlayServicesNavigationOverride): NavigationOverride
}

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface GooglePlayServicesViewModelEntryPoint {
    val googlePlayServicesViewModel: GooglePlayServicesViewModel
}
