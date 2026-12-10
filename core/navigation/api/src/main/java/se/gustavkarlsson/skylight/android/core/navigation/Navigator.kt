package se.gustavkarlsson.skylight.android.core.navigation

import kotlinx.coroutines.flow.StateFlow

/**
 * Owns the backstack. The last screen is the one shown.
 */
public interface Navigator {
    /**
     * The current backstack. Never empty, and never contains two screens of the same type in a row.
     */
    public val backstack: StateFlow<List<Screen>>

    /**
     * Atomically replaces the backstack with the result of [transform], after applying any
     * [NavigationOverride]s. Of consecutive screens of the same type in the result, only the last
     * (the most recent) is kept, whatever their arguments. A result that would
     * leave the backstack empty is ignored.
     *
     * [transform] and the overrides may run more than once if the backstack is updated concurrently, so they
     * must be free of side effects.
     */
    public fun update(transform: (List<Screen>) -> List<Screen>)
}

public fun Navigator.setBackstack(screens: List<Screen>): Unit = update { screens }

public fun Navigator.goTo(screen: Screen): Unit = update { it + screen }

public fun Navigator.closeScreen(): Unit = update { it.dropLast(1) }

public fun Navigator.closeScreenAndGoTo(screen: Screen): Unit = update { it.dropLast(1) + screen }
