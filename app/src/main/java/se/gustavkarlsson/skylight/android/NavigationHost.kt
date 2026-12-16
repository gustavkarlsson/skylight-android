package se.gustavkarlsson.skylight.android

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState

internal class NavigationHost @Inject constructor(
    private val navigator: Navigator,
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
                rememberViewModelStoreNavEntryDecorator(),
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
        // Every screen instance gets its own content key, and with it separate state and view models
        return NavEntry(key = screen, contentKey = screen.screenId.value, metadata = renderer.metadata) {
            renderer.Content(it)
        }
    }
}

private const val SPRING_STIFFNESS = Spring.StiffnessMediumLow
private const val PREDICTIVE_SLIDE_IN_OFFSET_RATIO = 0.03 // Ratio of full width/height
private const val PREDICTIVE_SLIDE_OUT_OFFSET_RATIO = 0.06 // Ratio of full width/height
private const val SCALE_SMALLER = 0.95f
private const val SCALE_BIGGER = 1.05f

private val pushEnterTransition =
    fadeIn(spring(stiffness = SPRING_STIFFNESS)) +
        scaleIn(spring(stiffness = SPRING_STIFFNESS), initialScale = SCALE_SMALLER)

private val pushExitTransition =
    fadeOut(spring(stiffness = SPRING_STIFFNESS)) +
        scaleOut(spring(stiffness = SPRING_STIFFNESS), targetScale = SCALE_BIGGER)

private val popEnterTransition =
    fadeIn(spring(stiffness = SPRING_STIFFNESS)) +
        scaleIn(spring(stiffness = SPRING_STIFFNESS), initialScale = SCALE_BIGGER)

private val popExitTransition =
    fadeOut(spring(stiffness = SPRING_STIFFNESS)) +
        scaleOut(spring(stiffness = SPRING_STIFFNESS), targetScale = SCALE_SMALLER)

private fun pushTransition(): ContentTransform =
    ContentTransform(pushEnterTransition, pushExitTransition)

private fun popTransition(): ContentTransform =
    ContentTransform(popEnterTransition, popExitTransition)

private fun getPredictivePopEnterTransition(swipeEdge: @NavigationEvent.SwipeEdge Int): EnterTransition {
    val directionMultiplier =
        when (swipeEdge) {
            NavigationEvent.EDGE_RIGHT -> -1
            NavigationEvent.EDGE_LEFT -> 1
            NavigationEvent.EDGE_NONE -> 1
            else -> 1
        }
    return fadeIn(spring(stiffness = SPRING_STIFFNESS)) +
        slideInHorizontally(spring(stiffness = SPRING_STIFFNESS)) {
            (-it * PREDICTIVE_SLIDE_IN_OFFSET_RATIO * directionMultiplier).toInt()
        } + scaleIn(spring(stiffness = SPRING_STIFFNESS), initialScale = SCALE_BIGGER)
}

private fun getPredictivePopExitTransition(swipeEdge: @NavigationEvent.SwipeEdge Int): ExitTransition {
    val directionMultiplier =
        when (swipeEdge) {
            NavigationEvent.EDGE_RIGHT -> -1
            NavigationEvent.EDGE_LEFT -> 1
            NavigationEvent.EDGE_NONE -> 1
            else -> 1
        }
    return fadeOut(spring(stiffness = SPRING_STIFFNESS)) +
        slideOutHorizontally(spring(stiffness = SPRING_STIFFNESS)) {
            (it * PREDICTIVE_SLIDE_OUT_OFFSET_RATIO * directionMultiplier).toInt()
        } + scaleOut(spring(stiffness = SPRING_STIFFNESS), targetScale = SCALE_SMALLER)
}

private fun predictivePopTransition(@NavigationEvent.SwipeEdge swipeEdge: Int): ContentTransform =
    ContentTransform(getPredictivePopEnterTransition(swipeEdge), getPredictivePopExitTransition(swipeEdge))
