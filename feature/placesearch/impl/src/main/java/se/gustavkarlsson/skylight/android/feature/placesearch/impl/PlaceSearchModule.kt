package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen

@Module
@InstallIn(ActivityRetainedComponent::class)
internal interface PlaceSearchModule {
    @Binds
    @IntoMap
    @ClassKey(PlaceSearchScreen::class)
    fun screenRenderer(impl: PlaceSearchScreenRenderer): ScreenRenderer<*>
}
