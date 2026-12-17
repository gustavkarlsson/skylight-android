package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.runtime.Composable

/**
 * An overlay a feature draws above the app content at the composition root. Features contribute one through Hilt
 * (`@BindsOptionalOf` in `:app`); a build that contributes none simply renders nothing there.
 */
public fun interface RootOverlay {
    @Composable
    public fun Content()
}
