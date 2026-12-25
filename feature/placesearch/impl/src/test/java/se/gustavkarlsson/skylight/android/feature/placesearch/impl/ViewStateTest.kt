package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

class ViewStateTest {

    private val initial = ViewState(locationPermissionGranted = false)
    private val kiruna = Location(67.86, 20.23)
    private val abisko = Location(68.35, 18.83)

    @Test
    fun `name is prefilled with the suggestion name`() {
        val state = initial.selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))

        expect(state.name).toEqual("Kiruna")
    }

    @Test
    fun `selecting a suggestion clears the query`() {
        val state = initial
            .copy(query = "Kiruna")
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))

        expect(state.query).toEqual("")
    }

    @Test
    fun `name is prefilled with the reverse geocoded name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .withReverseGeocodedName(kiruna, "Kiruna")

        expect(state.name).toEqual("Kiruna")
    }

    @Test
    fun `selecting a map location retains the previous name until reverse geocoded`() {
        val state = initial
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))
            .selectMapLocation(abisko)

        expect(state.name).toEqual("Kiruna")
    }

    @Test
    fun `reverse geocoded name does not replace a typed name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .copy(name = "Home", nameEdited = true)
            .withReverseGeocodedName(kiruna, "Kiruna")

        expect(state.name).toEqual("Home")
    }

    @Test
    fun `reverse geocoded name of an earlier location is ignored`() {
        val state = initial
            .selectMapLocation(kiruna)
            .selectMapLocation(abisko)
            .withReverseGeocodedName(kiruna, "Kiruna")

        expect(state.selectedLocationName).toEqual(null)
    }

    @Test
    fun `reverse geocoded name does not replace the suggestion name`() {
        val state = initial
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))
            .withReverseGeocodedName(kiruna, "Kiruna C")

        expect(state.selectedLocationName).toEqual("Kiruna")
    }

    @Test
    fun `select my location selects the known location`() {
        val state = initial
            .copy(myLocation = kiruna)
            .selectMyLocation()

        expect(state.selectedLocation).toEqual(kiruna)
    }
}
