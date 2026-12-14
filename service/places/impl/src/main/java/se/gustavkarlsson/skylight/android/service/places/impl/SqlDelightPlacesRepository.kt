package se.gustavkarlsson.skylight.android.service.places.impl

import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import arrow.core.NonEmptyList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.places.impl.db.DbPlace
import se.gustavkarlsson.skylight.android.service.places.impl.db.DbPlaceQueries

internal class SqlDelightPlacesRepository(
    private val queries: DbPlaceQueries,
    private val dispatcher: CoroutineDispatcher,
) : PlacesRepository {

    override suspend fun insert(name: String, location: Location): Place.Saved = withContext(dispatcher) {
        queries.transactionWithResult {
            val existing = queries.selectAll().executeAsList()
                .map(DbPlace::toPlace)
                .find { it.name == name && it.location == location }
            if (existing != null) {
                queries.selectById(existing.id.value).executeAsOne()
            } else {
                val sortOrder = queries.selectMaxSortOrder().executeAsOne() + 1
                queries.insert(name, location.latitude, location.longitude, sortOrder)
                queries.selectLastInserted().executeAsOne()
            }
        }.toPlace()
    }

    override suspend fun rename(id: PlaceId.Saved, name: String) {
        withContext(dispatcher) {
            queries.updateName(name, id.value)
        }
    }

    override suspend fun delete(id: PlaceId.Saved): Boolean {
        val changedRows = queries.transactionWithResult {
            queries.deleteById(id.value)
            queries.selectChangedCount().executeAsOne()
        }
        return changedRows > 0
    }

    override suspend fun reorder(ids: List<PlaceId.Saved>) = withContext(dispatcher) {
        queries.transaction {
            ids.forEachIndexed { index, id ->
                queries.updateSortOrder(index.toLong(), id.value)
            }
        }
    }

    override fun stream(): Flow<NonEmptyList<Place>> =
        queries.selectAll()
            .asFlow()
            .mapToList(dispatcher)
            .map { dbPlaces ->
                val places = dbPlaces
                    .sortedBy { it.sortOrder }
                    .map(DbPlace::toPlace)
                NonEmptyList(Place.Current, places)
            }
            .distinctUntilChanged()
}

private fun DbPlace.toPlace(): Place.Saved {
    val placeId = PlaceId.Saved(id)
    val location = Location(latitude, longitude)
    return Place.Saved(placeId, name, location, sortOrder.toInt())
}
