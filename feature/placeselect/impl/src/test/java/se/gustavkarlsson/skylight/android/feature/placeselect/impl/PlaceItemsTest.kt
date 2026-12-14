package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.ioki.textref.TextRef
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import kotlin.time.Instant

class PlaceItemsTest {

    private val older = savedPlace(1, "Older", lastChangedMillis = 1)
    private val newer = savedPlace(2, "Newer", lastChangedMillis = 2)

    @Test
    fun `your location comes first, then saved places by most recently used`() {
        val items = createPlaceItems(
            places = listOf(older, Place.Current, newer),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
        )

        assertThat(items.map { it.place }).containsExactly(Place.Current, newer, older)
    }

    @Test
    fun `marks the selected place and places with notifications`() {
        val items = createPlaceItems(
            places = listOf(Place.Current, older, newer),
            selectedPlaceId = older.id,
            notificationPlaceIds = setOf(PlaceId.Current, newer.id),
            currentLocationName = null,
        )

        assertThat(items.map { it.selected }).containsExactly(false, false, true)
        assertThat(items.map { it.notifications }).containsExactly(true, true, false)
    }

    @Test
    fun `attaches the chance to each place`() {
        val chance = CombinedScore(Score(0.5), Factor.WEATHER)
        val items = createPlaceItems(
            places = listOf(Place.Current, older),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
            chances = mapOf(older.id to chance),
        )

        assertThat(items[0].chance).isNull()
        assertThat(items[1].chance).isEqualTo(chance)
    }

    @Test
    fun `your location without a name has no subtitle`() {
        val current = createPlaceItems(
            places = listOf(Place.Current),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
        ).single()

        assertThat(current.title).isEqualTo(TextRef.stringRes(CoreR.string.your_location))
        assertThat(current.subtitle).isNull()
    }

    @Test
    fun `your location with a name shows the name above your location`() {
        val current = createPlaceItems(
            places = listOf(Place.Current),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = "Umeå",
        ).single()

        assertThat(current.title).isEqualTo(TextRef.string("Umeå"))
        assertThat(current.subtitle).isEqualTo(TextRef.stringRes(CoreR.string.your_location))
    }
}

private fun savedPlace(id: Long, name: String, lastChangedMillis: Long) = Place.Saved(
    id = PlaceId.Saved(id),
    name = name,
    location = Location(0.0, 0.0),
    lastChanged = Instant.fromEpochMilliseconds(lastChangedMillis),
)
