package se.gustavkarlsson.skylight.android.core.navigation

public interface NavigationOverride {
    public val priority: Int
    public fun override(oldBackstack: Backstack, targetBackstack: Backstack): Backstack?
}
