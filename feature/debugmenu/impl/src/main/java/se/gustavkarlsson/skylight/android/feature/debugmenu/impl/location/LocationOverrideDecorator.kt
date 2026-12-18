package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location

import arrow.core.left
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.location.LocationError
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.location.LocationResult
import kotlin.time.Duration.Companion.seconds

internal val SLOW_LOCATION_DELAY = 7.seconds

/**
 * Delays or fails "My location" according to the [LocationOverride] mode.
 */
internal class LocationOverrideDecorator @Inject constructor(
    private val locationOverride: LocationOverride,
) : Decorator<LocationProvider> {
    override fun decorate(real: LocationProvider): LocationProvider = OverriddenLocationProvider(real, locationOverride)
}

private class OverriddenLocationProvider(
    private val real: LocationProvider,
    private val locationOverride: LocationOverride,
) : LocationProvider {
    override suspend fun get(fresh: Boolean): LocationResult = when (locationOverride.mode.value) {
        LocationMode.Real -> real.get(fresh)
        LocationMode.Slow -> {
            delay(SLOW_LOCATION_DELAY)
            real.get(fresh)
        }
        LocationMode.Failing -> LocationError.Unknown.left()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun stream(): Flow<Loadable<LocationResult>> =
        locationOverride.mode.flatMapLatest { mode ->
            when (mode) {
                LocationMode.Real -> real.stream()
                LocationMode.Slow -> channelFlow {
                    // Collect the real stream from the start, so it keeps running during the delay.
                    val latest = real.stream().stateIn(this, SharingStarted.Eagerly, Loading)
                    send(Loading)
                    delay(SLOW_LOCATION_DELAY)
                    latest.collect { send(it) }
                }
                LocationMode.Failing -> flowOf(Loaded(LocationError.Unknown.left()))
            }
        }
}
