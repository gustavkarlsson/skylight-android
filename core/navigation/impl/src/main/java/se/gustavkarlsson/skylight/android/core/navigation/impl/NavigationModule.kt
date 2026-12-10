package se.gustavkarlsson.skylight.android.core.navigation.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.Multibinds
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer

@Module
@InstallIn(ActivityRetainedComponent::class)
internal abstract class NavigationModule {
    @Binds
    abstract fun navigator(impl: DefaultNavigator): Navigator

    @Multibinds
    abstract fun navigationOverrides(): Set<NavigationOverride>

    @Multibinds
    abstract fun screenRenderers(): Map<Class<*>, ScreenRenderer<*>>
}
