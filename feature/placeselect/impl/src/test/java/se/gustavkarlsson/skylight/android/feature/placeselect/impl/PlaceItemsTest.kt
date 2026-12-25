package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import com.ioki.textref.TextRef
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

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

        expect(items.map { it.place }).toContainExactly(Place.Current, first, second)
    }

    @Test
    fun `marks the selected place and places with notifications`() {
        val items = createPlaceItems(
            places = listOf(Place.Current, first, second),
            selectedPlaceId = first.id,
            notificationPlaceIds = setOf(PlaceId.Current, second.id),
            currentLocationName = null,
        )

        expect(items.map { it.selected }).toContainExactly(false, true, false)
        expect(items.map { it.notifications }).toContainExactly(true, false, true)
    }

    @Test
    fun `attaches the chance to each place`() {
        val chance = ChanceSummary(TextRef.string("Medium chance"), 0.5, TextRef.string("Weather"))
        val items = createPlaceItems(
            places = listOf(Place.Current, first),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
            chances = mapOf(first.id to chance),
        )

        expect(items[0].chance).toEqual(null)
        expect(items[1].chance).toEqual(chance)
    }

    @Test
    fun `your location without a name has no subtitle`() {
        val current = createPlaceItems(
            places = listOf(Place.Current),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = null,
        ).single()

        expect(current.title).toEqual(TextRef.stringRes(CoreR.string.your_location))
        expect(current.subtitle).toEqual(null)
    }

    @Test
    fun `your location with a name shows the name above your location`() {
        val current = createPlaceItems(
            places = listOf(Place.Current),
            selectedPlaceId = PlaceId.Current,
            notificationPlaceIds = emptySet(),
            currentLocationName = "Umeå",
        ).single()

        expect(current.title).toEqual(TextRef.string("Umeå"))
        expect(current.subtitle).toEqual(TextRef.stringRes(CoreR.string.your_location))
    }
}

private fun savedPlace(id: Long, name: String, sortOrder: Int) = Place.Saved(
    id = PlaceId.Saved(id),
    name = name,
    location = Location(0.0, 0.0),
    sortOrder = sortOrder,
)
