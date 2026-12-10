package se.gustavkarlsson.skylight.android.core.navigation

/**
 * Intercepts every backstack change. Overrides are consulted in descending [priority] order, and the first
 * non-null result replaces [target].
 */
public interface NavigationOverride {
    public val priority: Int

    public fun override(old: List<Screen>, target: List<Screen>): List<Screen>?
}
