package se.gustavkarlsson.skylight.android.feature.settings.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen

@Module
@InstallIn(SingletonComponent::class)
internal interface SettingsModule {
    @Binds
    @IntoMap
    @ClassKey(SettingsScreen::class)
    fun screenRenderer(impl: SettingsScreenRenderer): ScreenRenderer<*>
}
