package se.gustavkarlsson.skylight.android.feature.intro.impl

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
internal interface IntroModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: IntroNavigationOverride): NavigationOverride

    @Binds
    @IntoMap
    @ClassKey(IntroScreen::class)
    fun screenRenderer(impl: IntroScreenRenderer): ScreenRenderer<*>
}

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface IntroViewModelEntryPoint {
    val introViewModel: IntroViewModel
}
