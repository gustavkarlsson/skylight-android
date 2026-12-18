package se.gustavkarlsson.skylight.android.core.navigation.impl

import android.os.Parcel
import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.navigation.NavigationOverride
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.closeScreenAndGoTo
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack

class DefaultNavigatorTest {

    @Test
    fun startsWithDefaultScreen() {
        val navigator = DefaultNavigator(A, emptySet())

        expect(navigator.backstack.value).toContainExactly(A)
    }

    @Test
    fun goToAddsScreen() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)

        expect(navigator.backstack.value).toContainExactly(A, B)
    }

    @Test
    fun goToSameScreenAsTopDoesNothing() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)
        navigator.goTo(B)

        expect(navigator.backstack.value).toContainExactly(A, B)
    }

    @Test
    fun goToScreenOfSameTypeAsTopReplacesTop() {
        val navigator = DefaultNavigator(A, emptySet())
        val b2 = ScreenB(arg = "other")

        navigator.goTo(B)
        navigator.goTo(b2)

        expect(navigator.backstack.value).toContainExactly(A, b2)
    }

    @Test
    fun nonConsecutiveDuplicatesAreKept() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.goTo(B)
        navigator.goTo(A)

        expect(navigator.backstack.value).toContainExactly(A, B, A)
    }

    @Test
    fun onlyLastOfConsecutiveScreensOfSameTypeIsKept() {
        val navigator = DefaultNavigator(A, emptySet())
        val a2 = ScreenA(arg = "other")
        val b2 = ScreenB(arg = "other")

        navigator.setBackstack(listOf(A, a2, B, ScreenB(), b2, C, A))

        expect(navigator.backstack.value).toContainExactly(a2, b2, C, A)
    }

    @Test
    fun closeScreenRemovesTop() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.closeScreen()

        expect(navigator.backstack.value).toContainExactly(A)
    }

    @Test
    fun closeScreenOnLastScreenIsIgnored() {
        val navigator = DefaultNavigator(A, emptySet())

        navigator.closeScreen()

        expect(navigator.backstack.value).toContainExactly(A)
    }

    @Test
    fun setEmptyBackstackIsIgnored() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.setBackstack(emptyList())

        expect(navigator.backstack.value).toContainExactly(A, B)
    }

    @Test
    fun closeScreenAndGoToReplacesTop() {
        val navigator = DefaultNavigator(A, emptySet())
        navigator.goTo(B)

        navigator.closeScreenAndGoTo(C)

        expect(navigator.backstack.value).toContainExactly(A, C)
    }

    @Test
    fun overrideAppliesToInitialBackstack() {
        val override = override(priority = 0) { _, target -> listOf(Wrapper(target)) }

        val navigator = DefaultNavigator(A, setOf(override))

        val wrapper = navigator.backstack.value.single() as Wrapper
        expect(wrapper.target).toContainExactly(A)
    }

    @Test
    fun overrideReplacesTarget() {
        val override = override(priority = 0) { _, target -> if (C in target) listOf(A, B) else null }
        val navigator = DefaultNavigator(A, setOf(override))

        navigator.goTo(C)

        expect(navigator.backstack.value).toContainExactly(A, B)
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

        expect(calls.last()).toEqual(listOf(A) to listOf(A, B))
    }

    @Test
    fun highestPriorityOverrideWins() {
        val low = override(priority = 1) { _, _ -> listOf(B) }
        val high = override(priority = 2) { _, _ -> listOf(C) }

        val navigator = DefaultNavigator(A, setOf(low, high))

        expect(navigator.backstack.value).toContainExactly(C)
    }

    @Test
    fun nullOverrideFallsThroughToLowerPriority() {
        val low = override(priority = 1) { _, _ -> listOf(B) }
        val high = override(priority = 2) { _, _ -> null }

        val navigator = DefaultNavigator(A, setOf(low, high))

        expect(navigator.backstack.value).toContainExactly(B)
    }

    @Test
    fun overrideResultDropsConsecutiveScreensOfSameType() {
        val b2 = ScreenB(arg = "other")
        val override = override(priority = 0) { _, target -> if (C in target) listOf(B, b2) else null }
        val navigator = DefaultNavigator(A, setOf(override))

        navigator.goTo(C)

        expect(navigator.backstack.value).toContainExactly(b2)
    }
}

private fun override(
    priority: Int,
    block: (old: List<Screen>, target: List<Screen>) -> List<Screen>?,
) = object : NavigationOverride {
    override val priority = priority
    override fun override(old: List<Screen>, target: List<Screen>) = block(old, target)
}

private abstract class TestScreen : Screen {
    override fun describeContents() = 0
    override fun writeToParcel(dest: Parcel, flags: Int) = Unit
}

private data class ScreenA(
    val arg: String = "",
    override val screenId: ScreenId = ScreenId.generate(),
) : TestScreen()

private data class ScreenB(
    val arg: String = "",
    override val screenId: ScreenId = ScreenId.generate(),
) : TestScreen()

private data class ScreenC(
    val arg: String = "",
    override val screenId: ScreenId = ScreenId.generate(),
) : TestScreen()

private val A = ScreenA()

private val B = ScreenB()

private val C = ScreenC()

private data class Wrapper(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : TestScreen()
