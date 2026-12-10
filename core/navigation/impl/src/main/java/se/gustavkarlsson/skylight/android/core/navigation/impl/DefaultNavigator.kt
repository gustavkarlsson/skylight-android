package se.gustavkarlsson.skylight.android.core.navigation.impl

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen

@Singleton // TODO Scope to the activity (retained) when moving to ViewModels
internal class DefaultNavigator @Inject constructor(
    defaultScreen: Screen,
    overrides: Set<@JvmSuppressWildcards NavigationOverride>,
) : Navigator {
    private val sortedOverrides = overrides.sortedByDescending { it.priority }

    private val mutableBackstack = MutableStateFlow(
        resolve(old = listOf(defaultScreen), target = listOf(defaultScreen)) ?: listOf(defaultScreen),
    ).also { logInfo { "Initial backstack: ${it.value}" } }

    override val backstack: StateFlow<List<Screen>> = mutableBackstack.asStateFlow()

    override fun update(transform: (List<Screen>) -> List<Screen>) {
        mutableBackstack.update { old ->
            val new = resolve(old, transform(old))
            if (new == null) {
                logError { "Attempt to clear entire backstack detected. Aborting navigation" }
                old
            } else {
                new
            }
        }
        logInfo { "Backstack: ${mutableBackstack.value}" }
    }

    private fun resolve(old: List<Screen>, target: List<Screen>): List<Screen>? {
        val overridden = sortedOverrides.firstNotNullOfOrNull { it.override(old, target) }
        if (overridden != null) {
            logInfo { "Overrode $target with $overridden" }
        }
        val new = (overridden ?: target).dropConsecutiveOfSameType()
        return new.ifEmpty { null }
    }
}

private fun List<Screen>.dropConsecutiveOfSameType(): List<Screen> =
    filterIndexed { index, screen -> index == lastIndex || this[index + 1].javaClass != screen.javaClass }
