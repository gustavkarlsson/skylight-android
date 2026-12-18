package se.gustavkarlsson.skylight.android.core.navigation.fake

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen

/**
 * A [Navigator] that keeps its backstack in memory and has no navigation overrides. Like the real one, it keeps only
 * the last of consecutive screens of the same type, and ignores an update that would leave the backstack empty.
 */
public class FakeNavigator(initial: List<Screen>) : Navigator {
    init {
        require(initial.isNotEmpty()) { "The backstack must not be empty" }
    }

    private val _backstack = MutableStateFlow(initial.withoutConsecutiveDuplicateTypes())

    override val backstack: StateFlow<List<Screen>> = _backstack

    override fun update(transform: (List<Screen>) -> List<Screen>) {
        val result = transform(_backstack.value).withoutConsecutiveDuplicateTypes()
        if (result.isNotEmpty()) {
            _backstack.value = result
        }
    }
}

private fun List<Screen>.withoutConsecutiveDuplicateTypes(): List<Screen> =
    filterIndexed { index, screen -> getOrNull(index + 1)?.let { it::class } != screen::class }
