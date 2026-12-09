package se.gustavkarlsson.skylight.android.service.places.impl

import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import arrow.core.NonEmptyList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class PlacesRepoSelectedPlaceRepository @Inject constructor(
    placesRepo: PlacesRepository,
    @ApplicationContext context: Context,
) : SelectedPlaceRepository {

    private val selectedIdDatastore = context.dataStore

    override suspend fun set(placeId: PlaceId) {
        selectedIdDatastore.edit { prefs ->
            prefs[PLACE_ID_KEY] = placeId.value
        }
    }

    private val selectedIdFlow = selectedIdDatastore.data.map { prefs ->
        val existingIdLong = prefs[PLACE_ID_KEY]
        if (existingIdLong != null) {
            PlaceId.fromLong(existingIdLong)
        } else {
            PlaceId.Current
        }
    }

    private val stream = combine(placesRepo.stream(), selectedIdFlow) { places, selectedId ->
        selectBestPlace(places, selectedId)
    }

    override fun stream(): Flow<Place> = stream
}

private fun selectBestPlace(places: NonEmptyList<Place>, selectedId: PlaceId): Place {
    return places.firstOrNull { place ->
        place.id == selectedId
    } ?: places.first()
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "selected_place")

private val PLACE_ID_KEY = longPreferencesKey("place_id")
