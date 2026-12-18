package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.time

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Instant

/**
 * The instant the app's clock is frozen at, or null for real time. Held in memory only, so it resets on process death.
 */
@Singleton
internal class TimeOverride @Inject constructor() {
    private val _instant = MutableStateFlow<Instant?>(null)
    val instant: StateFlow<Instant?> = _instant.asStateFlow()

    fun set(instant: Instant?) {
        _instant.value = instant
    }
}
