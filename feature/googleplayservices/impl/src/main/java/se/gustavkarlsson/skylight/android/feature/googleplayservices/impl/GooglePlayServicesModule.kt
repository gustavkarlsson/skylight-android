package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import dagger.multibindings.IntoSet
import se.gustavkarlsson.skylight.android.core.common.ScreenViewModelComponent
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer

@Module
@InstallIn(SingletonComponent::class)
internal interface GooglePlayServicesModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: GooglePlayServicesNavigationOverride): NavigationOverride

    @Binds
    @IntoMap
    @ClassKey(GooglePlayServicesScreen::class)
    fun screenRenderer(impl: GooglePlayServicesScreenRenderer): ScreenRenderer<*>
}

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface GooglePlayServicesViewModelEntryPoint {
    val googlePlayServicesViewModel: GooglePlayServicesViewModel
}
