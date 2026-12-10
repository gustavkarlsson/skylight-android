package se.gustavkarlsson.skylight.android.feature.main.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.main.MainScreen
import se.gustavkarlsson.skylight.android.feature.main.impl.view.MainScreenRenderer

@Module
@InstallIn(SingletonComponent::class)
internal interface MainModule {
    @Binds
    @IntoMap
    @ClassKey(MainScreen::class)
    fun screenRenderer(impl: MainScreenRenderer): ScreenRenderer<*>
}
