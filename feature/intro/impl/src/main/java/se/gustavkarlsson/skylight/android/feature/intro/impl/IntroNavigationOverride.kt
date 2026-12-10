package se.gustavkarlsson.skylight.android.feature.intro.impl

import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.runversion.RunVersionManager

internal class IntroNavigationOverride @Inject constructor(
    private val runVersionManager: RunVersionManager,
) : NavigationOverride {
    override val priority = 10

    override fun override(old: List<Screen>, target: List<Screen>): List<Screen>? {
        val introScreenOnStack = target.any { it is IntroScreen }
        return when {
            !introScreenOnStack && isFirstRun() -> listOf(IntroScreen(target))
            else -> null
        }
    }

    private fun isFirstRun() = runBlocking { runVersionManager.isFirstRun() }
}
