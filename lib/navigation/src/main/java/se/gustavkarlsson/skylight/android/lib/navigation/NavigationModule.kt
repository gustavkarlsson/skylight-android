package se.gustavkarlsson.skylight.android.lib.navigation

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NavigationModule {
    @Binds
    abstract fun navigator(impl: DefaultNavigator): Navigator

    @Multibinds
    abstract fun navigationOverrides(): Set<NavigationOverride>

    companion object {
        @Provides
        fun defaultScreen(screens: Screens): Screen = screens.main
    }
}
