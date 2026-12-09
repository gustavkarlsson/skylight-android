package se.gustavkarlsson.skylight.android.feature.intro

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.lib.runversion.RunVersionComponent

@Component
public abstract class IntroComponent(
    @Component internal val runVersionComponent: RunVersionComponent,
) {
    public abstract val navigationOverride: NavigationOverride

    @Provides
    internal fun navigationOverride(impl: IntroNavigationOverride): NavigationOverride = impl

    public companion object {
        public val instance: IntroComponent = IntroComponent::class.create(
            runVersionComponent = RunVersionComponent.instance,
        )
    }
}
