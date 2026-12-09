package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Backstack
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.feature.main.MainScreen



internal class GooglePlayServicesNavigationOverride @Inject constructor(
    private val googlePlayServicesChecker: GmsGooglePlayServicesChecker,
) : NavigationOverride {
    override val priority = 8

    override fun override(
        oldBackstack: Backstack,
        targetBackstack: Backstack,
    ): Backstack? {
        return when {
            targetBackstack.screens.any { it is MainScreen } &&
                targetBackstack.screens.none { it is GooglePlayServicesScreen } &&
                !googlePlayServicesChecker.isAvailable ->
                Backstack.ofScreen(GooglePlayServicesScreen(targetBackstack))
            else -> null
        }
    }
}
