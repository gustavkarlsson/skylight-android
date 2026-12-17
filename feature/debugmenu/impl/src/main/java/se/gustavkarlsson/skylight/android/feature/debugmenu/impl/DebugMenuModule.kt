package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.ui.compose.RootOverlay

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface DebugMenuModule {
    @Binds
    fun rootOverlay(impl: DebugMenuOverlay): RootOverlay

    @Binds
    @IntoMap
    @ClassKey(DebugMenuScreen::class)
    fun screenRenderer(impl: DebugMenuRenderer): ScreenRenderer<*>
}
