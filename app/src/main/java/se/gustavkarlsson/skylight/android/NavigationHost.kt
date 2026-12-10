package se.gustavkarlsson.skylight.android

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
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
            predictivePopTransitionSpec = { swipeEdge -> predictivePopTransition(swipeEdge) },
            entryProvider = ::createEntry,
        )
    }

    private fun createEntry(screen: Screen): NavEntry<Screen> {
        val renderer = checkNotNull(screenRenderers[screen.javaClass]) {
            "No ScreenRenderer bound for ${screen.javaClass.name}"
        }
        @Suppress("UNCHECKED_CAST")
        renderer as ScreenRenderer<Screen>
        // Every screen instance gets its own content key, and with it separate state and services
        return NavEntry(key = screen, contentKey = screen.screenId.value, metadata = renderer.metadata) {
            renderer.Content(it)
        }
    }
}

private fun pushTransition(): ContentTransform =
    slideInHorizontally { it } togetherWith slideOutHorizontally { -it / 4 }

private fun popTransition(): ContentTransform =
    slideInHorizontally { -it / 4 } togetherWith slideOutHorizontally { it }

/**
 * Follows the Material predictive back pattern: while the gesture is in progress, the outgoing screen shrinks
 * and nudges away from the edge the swipe started at, with the previous screen in place underneath. Once the
 * gesture is committed, the outgoing screen fades out. The transition is seeked by gesture progress, so the
 * fade, delayed to the end of the transition, only shows after release.
 */
private fun predictivePopTransition(@NavigationEvent.SwipeEdge swipeEdge: Int): ContentTransform {
    val direction = if (swipeEdge == NavigationEvent.EDGE_RIGHT) -1 else 1
    val exit = scaleOut(tween(PREDICTIVE_BACK_DURATION_MS), targetScale = 0.85f) +
        slideOutHorizontally(tween(PREDICTIVE_BACK_DURATION_MS)) { direction * it / 8 } +
        fadeOut(tween(durationMillis = PREDICTIVE_BACK_DURATION_MS / 3, delayMillis = PREDICTIVE_BACK_DURATION_MS * 2 / 3))
    return EnterTransition.None togetherWith exit
}

private const val PREDICTIVE_BACK_DURATION_MS = 300
