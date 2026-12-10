package se.gustavkarlsson.skylight.android.feature.privacypolicy.impl

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen

@Module
@InstallIn(SingletonComponent::class)
internal interface PrivacyPolicyModule {
    @Binds
    @IntoMap
    @ClassKey(PrivacyPolicyScreen::class)
    fun screenRenderer(impl: PrivacyPolicyScreenRenderer): ScreenRenderer<*>
}
