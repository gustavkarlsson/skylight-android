package se.gustavkarlsson.skylight.android.feature.intro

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
internal interface IntroModule {
    @Binds
    @IntoSet
    fun navigationOverride(impl: IntroNavigationOverride): NavigationOverride
}

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface IntroViewModelEntryPoint {
    val introViewModel: IntroViewModel
}
