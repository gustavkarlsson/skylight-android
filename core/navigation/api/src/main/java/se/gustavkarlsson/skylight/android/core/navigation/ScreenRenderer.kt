package se.gustavkarlsson.skylight.android.core.navigation

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceTag

/**
 * Draws one type of [Screen]. A feature's impl module binds one per screen type into a map keyed by the
 * screen class:
 *
 * ```
 * @Binds @IntoMap @ClassKey(AboutScreen::class)
 * fun aboutScreenRenderer(impl: AboutScreenRenderer): ScreenRenderer
 * ```
 */
public interface ScreenRenderer {
    @Composable
    public fun Content(screen: Screen, activity: AppCompatActivity, tag: ServiceTag)
}
