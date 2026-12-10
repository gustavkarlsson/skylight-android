package se.gustavkarlsson.skylight.android

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceClearer
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState

internal class NavigationHost @Inject constructor(
    private val navigator: Navigator,
    private val serviceClearer: ServiceClearer,
    private val screenRenderers: Map<Class<*>, @JvmSuppressWildcards ScreenRenderer<*>>,
) {
    @Composable
    fun Content() {
        val backstack by navigator.backstack.collectAsLifecycleAwareState()
        NavDisplay(
            backStack = backstack,
            onBack = { navigator.closeScreen() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberScopedServiceNavEntryDecorator(serviceClearer),
            ),
            transitionSpec = { pushTransition() },
            popTransitionSpec = { popTransition() },
            predictivePopTransitionSpec = { predictivePopTransition() },
            entryProvider = ::createEntry,
        )
    }

    private fun createEntry(screen: Screen): NavEntry<Screen> {
        val renderer = checkNotNull(screenRenderers[screen.javaClass]) {
            "No ScreenRenderer bound for ${screen.javaClass.name}"
        }
        @Suppress("UNCHECKED_CAST")
        renderer as ScreenRenderer<Screen>
        // Screens with different arguments get different content keys, and with them separate state and services
        return NavEntry(key = screen, contentKey = screen.toString(), metadata = renderer.metadata) {
            renderer.Content(it)
        }
    }
}

private fun pushTransition(): ContentTransform =
    slideInHorizontally { it } togetherWith slideOutHorizontally { -it / 4 }

private fun popTransition(): ContentTransform =
    slideInHorizontally { -it / 4 } togetherWith slideOutHorizontally { it }

private fun predictivePopTransition(): ContentTransform =
    slideInHorizontally { -it / 4 } togetherWith (scaleOut(targetScale = 0.9f) + slideOutHorizontally { it })
