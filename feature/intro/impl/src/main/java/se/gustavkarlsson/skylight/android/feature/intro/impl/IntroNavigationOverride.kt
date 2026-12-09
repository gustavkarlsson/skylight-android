package se.gustavkarlsson.skylight.android.feature.intro.impl

import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Backstack
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.runversion.RunVersionManager

internal class IntroNavigationOverride @Inject constructor(
    private val runVersionManager: RunVersionManager,
) : NavigationOverride {
    override val priority = 10

    override fun override(oldBackstack: Backstack, targetBackstack: Backstack): Backstack? {
        val introScreenOnStack = targetBackstack.screens.any { it is IntroScreen }
        return when {
            !introScreenOnStack && isFirstRun() -> Backstack.ofScreen(IntroScreen(targetBackstack))
            else -> null
        }
    }

    private fun isFirstRun() = runBlocking { runVersionManager.isFirstRun() }
}
