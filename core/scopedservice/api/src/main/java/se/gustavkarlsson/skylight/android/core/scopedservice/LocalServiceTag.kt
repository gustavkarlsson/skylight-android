package se.gustavkarlsson.skylight.android.core.scopedservice

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The [ServiceTag] of the screen being composed. Services registered with it are cleared when the screen
 * leaves the backstack.
 */
public val LocalServiceTag: ProvidableCompositionLocal<ServiceTag> = staticCompositionLocalOf {
    error("No ServiceTag provided")
}
