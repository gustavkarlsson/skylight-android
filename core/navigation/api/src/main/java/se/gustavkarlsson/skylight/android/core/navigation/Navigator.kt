package se.gustavkarlsson.skylight.android.core.navigation

import kotlinx.coroutines.flow.StateFlow

public interface Navigator {
    public val backstackChanges: StateFlow<BackstackChange>
    public fun setBackstack(newBackstack: Backstack)
    public fun goTo(screen: Screen)
    public fun closeScreenAndGoTo(screen: Screen)
    public fun closeScopeAndGoTo(scope: String, screen: Screen)
    public fun closeScreen()
    public fun closeScope(scope: String)
}
