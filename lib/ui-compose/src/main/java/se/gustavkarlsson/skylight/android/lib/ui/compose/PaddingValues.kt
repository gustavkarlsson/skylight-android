package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast

operator fun PaddingValues.plus(other: PaddingValues): PaddingValues {
    return CombinedPaddingValues(this, other)
}

fun PaddingValues.coerceAtLeast(other: PaddingValues): PaddingValues {
    return CoercedPaddingValues(this, other)
}

private data class CombinedPaddingValues(
    private val a: PaddingValues,
    private val b: PaddingValues,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        return a.calculateLeftPadding(layoutDirection) + b.calculateLeftPadding(layoutDirection)
    }

    override fun calculateTopPadding(): Dp {
        return a.calculateTopPadding() + b.calculateTopPadding()
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        return a.calculateRightPadding(layoutDirection) + b.calculateRightPadding(layoutDirection)
    }

    override fun calculateBottomPadding(): Dp {
        return a.calculateBottomPadding() + b.calculateBottomPadding()
    }
}

private data class CoercedPaddingValues(
    private val a: PaddingValues,
    private val b: PaddingValues,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        return a.calculateLeftPadding(layoutDirection).coerceAtLeast(b.calculateLeftPadding(layoutDirection))
    }

    override fun calculateTopPadding(): Dp {
        return a.calculateTopPadding() + b.calculateTopPadding()
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        return a.calculateRightPadding(layoutDirection).coerceAtLeast(b.calculateRightPadding(layoutDirection))
    }

    override fun calculateBottomPadding(): Dp {
        return a.calculateBottomPadding().coerceAtLeast(b.calculateBottomPadding())
    }
}
