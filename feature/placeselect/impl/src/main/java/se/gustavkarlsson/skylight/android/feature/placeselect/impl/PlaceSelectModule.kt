package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface PlaceSelectModule {
    @Binds
    @IntoMap
    @ClassKey(PlaceSelectScreen::class)
    fun screenRenderer(impl: PlaceSelectScreenRenderer): ScreenRenderer<*>
}
