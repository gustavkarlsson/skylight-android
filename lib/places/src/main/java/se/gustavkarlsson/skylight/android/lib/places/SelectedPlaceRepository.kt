package se.gustavkarlsson.skylight.android.lib.places

import kotlinx.coroutines.flow.Flow

public interface SelectedPlaceRepository {
    public suspend fun set(placeId: PlaceId)
    public fun stream(): Flow<Place>
}
