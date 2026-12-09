package se.gustavkarlsson.skylight.android.service.reversegeocoder

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.location.Location

public interface ReverseGeocoder {
    public suspend fun get(location: Location): ReverseGeocodingResult
    public fun stream(location: Location): Flow<Loadable<ReverseGeocodingResult>>
}
