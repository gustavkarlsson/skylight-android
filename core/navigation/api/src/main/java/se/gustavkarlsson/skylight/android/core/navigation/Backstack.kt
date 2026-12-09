package se.gustavkarlsson.skylight.android.core.navigation

import android.os.Parcelable
import arrow.core.NonEmptyList
import arrow.core.nonEmptyListOf
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.common.utils.nonEmptyUnsafe

@Parcelize
public class Backstack private constructor(private val _screens: List<Screen>) : Parcelable {
    public val screens: NonEmptyList<Screen> get() = _screens.nonEmptyUnsafe()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Backstack

        return _screens == other._screens
    }

    override fun hashCode(): Int {
        return _screens.hashCode()
    }

    override fun toString(): String {
        return "Backstack(screens=$screens)"
    }

    public companion object {
        public fun ofScreens(screens: NonEmptyList<Screen>): Backstack = Backstack(screens.toList())
        public fun ofScreen(screen: Screen): Backstack = Backstack(nonEmptyListOf(screen))
    }
}

private fun Backstack.update(block: (NonEmptyList<Screen>) -> NonEmptyList<Screen>): Backstack {
    val newScreens = block(screens)
    return Backstack.ofScreens(newScreens)
}
