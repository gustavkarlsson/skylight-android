package se.gustavkarlsson.skylight.android.feature.about.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.about.AboutScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface AboutModule {
    @Binds
    @IntoMap
    @ClassKey(AboutScreen::class)
    fun screenRenderer(impl: AboutScreenRenderer): ScreenRenderer<*>
}
