package se.gustavkarlsson.skylight.android.feature.googleplayservices

import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import se.gustavkarlsson.skylight.android.core.CoreComponent
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationOverride

@Component
public abstract class GooglePlayServicesComponent(
    @Component internal val coreComponent: CoreComponent,
) {
    public abstract val navigationOverride: NavigationOverride

    @Provides
    internal fun navigationOverride(impl: GooglePlayServicesNavigationOverride): NavigationOverride = impl

    public companion object {
        public val instance: GooglePlayServicesComponent = GooglePlayServicesComponent::class.create(
            coreComponent = CoreComponent.instance,
        )
    }
}
