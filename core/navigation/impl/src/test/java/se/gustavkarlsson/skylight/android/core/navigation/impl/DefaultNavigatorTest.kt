package se.gustavkarlsson.skylight.android.core.navigation.impl

import android.os.Parcel
import assertk.assertThat
import assertk.assertions.containsExactly
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.closeScreenAndGoTo
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack

class DefaultNavigatorTest {

    @Test
    fun startsWithDefaultScreen() {
        val navigator = DefaultNavigator(A, emptySet())

        assertThat(navigator.backstack.value).containsExactly(A)
    }

    @Test
    fun goToAddsScreen() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)

        assertThat(navigator.backstack.value).containsExactly(A, B)
    }

    @Test
    fun goToSameScreenAsTopDoesNothing() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)
        navigator.goTo(B)

        assertThat(navigator.backstack.value).containsExactly(A, B)
    }

    @Test
    fun nonConsecutiveDuplicatesAreKept() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)
        navigator.goTo(A)

        assertThat(navigator.backstack.value).containsExactly(A, B, A)
    }

    @Test
    fun consecutiveDuplicatesAreCollapsed() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.setBackstack(listOf(A, A, B, B, B, C, A))

        assertThat(navigator.backstack.value).containsExactly(A, B, C, A)
    }

    @Test
    fun closeScreenRemovesTop() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.closeScreen()

        assertThat(navigator.backstack.value).containsExactly(A)
    }

    @Test
    fun closeScreenOnLastScreenIsIgnored() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.closeScreen()

        assertThat(navigator.backstack.value).containsExactly(A)
    }

    @Test
    fun setEmptyBackstackIsIgnored() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.setBackstack(emptyList())

        assertThat(navigator.backstack.value).containsExactly(A, B)
    }

    @Test
    fun closeScreenAndGoToReplacesTop() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.closeScreenAndGoTo(C)

        assertThat(navigator.backstack.value).containsExactly(A, C)
    }

    @Test
    fun overrideAppliesToInitialBackstack() {
        val override = override(priority = 0) { _, target -> listOf(Wrapper(target)) }

        val navigator = DefaultNavigator(A, setOf(override))

        assertThat(navigator.backstack.value).containsExactly(Wrapper(listOf(A)))
    }

    @Test
    fun overrideReplacesTarget() {
        val override = override(priority = 0) { _, target -> if (C in target) listOf(A, B) else null }
        val navigator = DefaultNavigator(A, setOf(override))

        navigator.goTo(C)

        assertThat(navigator.backstack.value).containsExactly(A, B)
    }

    @Test
    fun overrideReceivesOldAndTarget() {
        val calls = mutableListOf<Pair<List<Screen>, List<Screen>>>()
        val override = override(priority = 0) { old, target ->
            calls += old to target
            null
        }
        val navigator = DefaultNavigator(A, setOf(override))

        navigator.goTo(B)

        assertThat(calls.last()).containsExactlyPair(listOf(A), listOf(A, B))
    }

    @Test
    fun highestPriorityOverrideWins() {
        val low = override(priority = 1) { _, _ -> listOf(B) }
        val high = override(priority = 2) { _, _ -> listOf(C) }

        val navigator = DefaultNavigator(A, setOf(low, high))

        assertThat(navigator.backstack.value).containsExactly(C)
    }

    @Test
    fun nullOverrideFallsThroughToLowerPriority() {
        val low = override(priority = 1) { _, _ -> listOf(B) }
        val high = override(priority = 2) { _, _ -> null }

        val navigator = DefaultNavigator(A, setOf(low, high))

        assertThat(navigator.backstack.value).containsExactly(B)
    }

    @Test
    fun overrideResultIsCollapsed() {
        val override = override(priority = 0) { _, target -> if (C in target) listOf(B, B) else null }
        val navigator = DefaultNavigator(A, setOf(override))

        navigator.goTo(C)

        assertThat(navigator.backstack.value).containsExactly(B)
    }
}

private fun override(
    priority: Int,
    block: (old: List<Screen>, target: List<Screen>) -> List<Screen>?,
) = object : NavigationOverride {
    override val priority = priority
    override fun override(old: List<Screen>, target: List<Screen>) = block(old, target)
}

private fun assertk.Assert<Pair<List<Screen>, List<Screen>>>.containsExactlyPair(
    old: List<Screen>,
    target: List<Screen>,
) = given { (actualOld, actualTarget) ->
    assertThat(actualOld).containsExactly(*old.toTypedArray())
    assertThat(actualTarget).containsExactly(*target.toTypedArray())
}

private abstract class TestScreen : Screen {
    override fun describeContents() = 0
    override fun writeToParcel(dest: Parcel, flags: Int) = Unit
}

private data object A : TestScreen()

private data object B : TestScreen()

private data object C : TestScreen()

private data class Wrapper(val target: List<Screen>) : TestScreen()
