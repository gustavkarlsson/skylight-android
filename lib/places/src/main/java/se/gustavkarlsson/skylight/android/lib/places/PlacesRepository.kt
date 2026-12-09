package se.gustavkarlsson.skylight.android.lib.places

import arrow.core.NonEmptyList
import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.lib.location.Location

public interface PlacesRepository {
    public suspend fun insert(name: String, location: Location): Place.Saved
    public suspend fun delete(id: PlaceId.Saved): Boolean
    public suspend fun updateLastChanged(placeId: PlaceId.Saved): Place.Saved
    public fun stream(): Flow<NonEmptyList<Place>>
}
