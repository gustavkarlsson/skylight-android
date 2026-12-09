package se.gustavkarlsson.skylight.android.lib.reversegeocoder

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.entities.Loadable
import se.gustavkarlsson.skylight.android.lib.location.Location

public interface ReverseGeocoder {
    public suspend fun get(location: Location): ReverseGeocodingResult
    public fun stream(location: Location): Flow<Loadable<ReverseGeocodingResult>>
}
