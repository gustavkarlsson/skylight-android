package se.gustavkarlsson.skylight.android.service.places

import kotlinx.coroutines.flow.Flow

public interface SelectedPlaceRepository {
    public suspend fun set(placeId: PlaceId)
    public fun stream(): Flow<Place>
}
