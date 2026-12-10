package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import dagger.multibindings.IntoSet
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface GooglePlayServicesModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: GooglePlayServicesNavigationOverride): NavigationOverride

    @Binds
    @IntoMap
    @ClassKey(GooglePlayServicesScreen::class)
    fun screenRenderer(impl: GooglePlayServicesScreenRenderer): ScreenRenderer<*>
}
