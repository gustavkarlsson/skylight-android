package se.gustavkarlsson.skylight.android

import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import se.gustavkarlsson.skylight.android.core.ui.compose.RootOverlay

@Module
@InstallIn(ActivityRetainedComponent::class)
internal abstract class OverlayModule {
    @BindsOptionalOf
    abstract fun rootOverlay(): RootOverlay
}
