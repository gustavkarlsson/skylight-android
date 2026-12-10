package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.feature.main.MainScreen



internal class GooglePlayServicesNavigationOverride @Inject constructor(
    private val googlePlayServicesChecker: GmsGooglePlayServicesChecker,
) : NavigationOverride {
    override val priority = 8

    override fun override(
        old: List<Screen>,
        target: List<Screen>,
    ): List<Screen>? {
        return when {
            target.any { it is MainScreen } &&
                target.none { it is GooglePlayServicesScreen } &&
                !googlePlayServicesChecker.isAvailable ->
                listOf(GooglePlayServicesScreen(target))
            else -> null
        }
    }
}
