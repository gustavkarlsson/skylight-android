package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.ioki.textref.TextRef
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId

class PlaceItemsTest {

    private val first = savedPlace(1, "First", sortOrder = 0)
    private val second = savedPlace(2, "Second", sortOrder = 1)

    @Test
    fun `your location comes first, then saved places by sort order`() {
        val items = createPlaceItems(
            places = listOf(second, Place.Current, first),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
        )

        assertThat(items.map { it.place }).containsExactly(Place.Current, first, second)
    }

    @Test
    fun `marks the selected place and places with notifications`() {
        val items = createPlaceItems(
            places = listOf(Place.Current, first, second),
            selectedPlaceId = first.id,
            notificationPlaceIds = setOf(PlaceId.Current, second.id),
            currentLocationName = null,
        )

        assertThat(items.map { it.selected }).containsExactly(false, true, false)
        assertThat(items.map { it.notifications }).containsExactly(true, false, true)
    }

    @Test
    fun `attaches the chance to each place`() {
        val chance = CombinedScore(Score(0.5), Factor.WEATHER)
        val items = createPlaceItems(
            places = listOf(Place.Current, first),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
            chances = mapOf(first.id to chance),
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

private fun savedPlace(id: Long, name: String, sortOrder: Int) = Place.Saved(
    id = PlaceId.Saved(id),
    name = name,
    location = Location(0.0, 0.0),
    sortOrder = sortOrder,
)
