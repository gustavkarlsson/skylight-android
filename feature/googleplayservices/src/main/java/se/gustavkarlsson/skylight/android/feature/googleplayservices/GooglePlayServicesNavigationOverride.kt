package se.gustavkarlsson.skylight.android.feature.googleplayservices

import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.lib.navigation.Backstack
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.lib.navigation.Screen

private val REQUIRING_SCREEN_NAMES = setOf(Screen.Type.Main)

@Inject
internal class GooglePlayServicesNavigationOverride(
    private val googlePlayServicesChecker: GmsGooglePlayServicesChecker,
) : NavigationOverride {
    override val priority = 8

    override fun override(
        oldBackstack: Backstack,
        targetBackstack: Backstack,
    ): Backstack? {
        val someScreenNeedsGps = targetBackstack.screens.any { it.type in REQUIRING_SCREEN_NAMES }
        val gpsIsNotAvailable = !googlePlayServicesChecker.isAvailable
        val gpsScreenIsNotOnStack = targetBackstack.screens.none { it.type == Screen.Type.GooglePlayServices }

        return if (someScreenNeedsGps && gpsIsNotAvailable && gpsScreenIsNotOnStack) {
            // Replace screens thar require GPS with GooglePlayServicesScreen
            val fixedScreens = targetBackstack.screens.map { screen ->
                if (screen.type in REQUIRING_SCREEN_NAMES) {
                    GooglePlayServicesScreen(targetBackstack)
                } else {
                    screen
                }
            }
            Backstack.ofScreens(fixedScreens)
        } else {
            null
        }
    }
}
