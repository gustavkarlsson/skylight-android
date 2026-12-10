package se.gustavkarlsson.skylight.android.core.navigation

import androidx.compose.runtime.Composable

/**
 * Draws one type of [Screen]. A feature's impl module binds one per screen type into a map keyed by the
 * screen class:
 *
 * ```
 * @Binds @IntoMap @ClassKey(AboutScreen::class)
 * fun aboutScreenRenderer(impl: AboutScreenRenderer): ScreenRenderer<*>
 * ```
 */
public interface ScreenRenderer<in S : Screen> {
    /**
     * Metadata attached to the screen's navigation entry, for example to override its transitions.
     */
    public val metadata: Map<String, Any> get() = emptyMap()

    @Composable
    public fun Content(screen: S)
}
