package se.gustavkarlsson.skylight.android

import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceClearer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState

internal class Renderer @Inject constructor(
    private val navigator: Navigator,
    private val serviceClearer: ServiceClearer,
    private val screenRenderers: Map<Class<*>, @JvmSuppressWildcards ScreenRenderer>,
) {
    fun render(activity: AppCompatActivity) {
        activity.setContent {
            val change by navigator.backstackChanges.collectAsLifecycleAwareState()
            RenderCrossfade(activity, change.new.screens.last()) {
                val removedScreens = change.old.screens - change.new.screens
                val tagsToClear = removedScreens.map { it.toTag() }
                serviceClearer.clear(tagsToClear)
            }
        }
    }

    @Composable
    private fun RenderCrossfade(
        activity: AppCompatActivity,
        screen: Screen,
        onDispose: () -> Unit,
    ) {
        Crossfade(targetState = screen) { renderingScreen ->
            val tag = renderingScreen.toTag()
            DisposableEffect(key1 = tag) {
                onDispose(onDispose)
            }
            val renderer = checkNotNull(screenRenderers[renderingScreen.javaClass]) {
                "No ScreenRenderer bound for ${renderingScreen.javaClass.name}"
            }
            renderer.Content(renderingScreen, activity, tag)
        }
    }
}

private fun Screen.toTag(): ServiceTag = ServiceTag("${javaClass.simpleName}[${hashCode()}]")
