package se.gustavkarlsson.skylight.android.core.navigation.impl

import se.gustavkarlsson.skylight.android.core.navigation.Backstack
import se.gustavkarlsson.skylight.android.core.navigation.BackstackChange
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen

import arrow.core.NonEmptyList
import arrow.core.getOrElse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.utils.nonEmpty

@Singleton // TODO Scope to Activity instead using a ViewModel?
internal class DefaultNavigator @Inject constructor(
    private val defaultScreen: Screen,
    private val overrides: Set<@JvmSuppressWildcards NavigationOverride>,
) : Navigator {

    private val mutableBackstackChanges = let {
        val targetBackstack = Backstack.ofScreen(defaultScreen)
        val newBackstack = overrideBackstack(targetBackstack, targetBackstack)
        logInfo { "Setting backstack to: $newBackstack" }
        MutableStateFlow(BackstackChange(newBackstack, newBackstack))
    }

    override val backstackChanges: StateFlow<BackstackChange> = mutableBackstackChanges

    override fun setBackstack(newBackstack: Backstack) = changeBackstack {
        logInfo { "Setting backstack to $newBackstack" }
        newBackstack.screens
    }

    override fun goTo(screen: Screen) = changeBackstack { screens ->
        logInfo { "Going to $screen" }
        screens + screen
    }

    override fun closeScreenAndGoTo(screen: Screen) = changeBackstack { screens ->
        logInfo { "Closing screen and going to $screen" }
        val remaining = screens.dropLast(1)
        remaining + screen
    }

    override fun closeScopeAndGoTo(scope: String, screen: Screen) = changeBackstack { screens ->
        logInfo { "Closing scope '$scope' and going to $screen" }
        val remaining = screens.takeWhile { it.scopeStart != scope }
        remaining + screen
    }

    override fun closeScreen() = changeBackstack { screens ->
        logInfo { "Closing screen" }
        screens.dropLast(1)
    }

    override fun closeScope(scope: String) = changeBackstack { screens ->
        logInfo { "Closing scope '$scope'" }
        screens.takeWhile { it.scopeStart != scope }
    }

    // TODO Atomic update
    private fun changeBackstack(change: (screens: NonEmptyList<Screen>) -> List<Screen>) {
        val oldBackstack = backstackChanges.value.new
        val changedScreens = change(oldBackstack.screens)
        val targetScreens = changedScreens.nonEmpty().getOrElse {
            logError { "Attempt to clear entire backstack detected. Aborting navigation" }
            return
        }
        val targetBackstack = Backstack.ofScreens(targetScreens)
        val newBackstack = overrideBackstack(oldBackstack, targetBackstack)
        logInfo { "Setting backstack to: $newBackstack" }
        mutableBackstackChanges.value = BackstackChange(oldBackstack, newBackstack)
    }

    private fun overrideBackstack(oldBackstack: Backstack, newBackstack: Backstack): Backstack {
        val overridden = overrides.asSequence()
            .sortedByDescending { it.priority }
            .mapNotNull { it.override(oldBackstack, newBackstack) }
            .firstOrNull()
        if (overridden != null) {
            logInfo { "Overrode $oldBackstack with $overridden instead of $newBackstack" }
        }
        return overridden ?: newBackstack
    }
}
