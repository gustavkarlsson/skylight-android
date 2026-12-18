package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * How "My location" behaves. Held in memory only, so it resets on process death.
 */
@Singleton
internal class LocationOverride @Inject constructor() {
    val mode: StateFlow<LocationMode>
        field = MutableStateFlow(LocationMode.Real)

    fun set(mode: LocationMode) {
        this.mode.value = mode
    }
}

internal enum class LocationMode {
    /** The real location, unchanged. */
    Real,

    /** The real location, after a delay. */
    Slow,

    /** Location lookups fail. */
    Failing,
}
