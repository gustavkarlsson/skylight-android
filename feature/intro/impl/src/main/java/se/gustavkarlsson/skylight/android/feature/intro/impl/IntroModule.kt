package se.gustavkarlsson.skylight.android.feature.intro.impl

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
internal interface IntroModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: IntroNavigationOverride): NavigationOverride

    @Binds
    @IntoMap
    @ClassKey(IntroScreen::class)
    fun screenRenderer(impl: IntroScreenRenderer): ScreenRenderer<*>
}
