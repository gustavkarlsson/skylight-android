package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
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

        assertThat(state.name).isEqualTo("Kiruna")
    }

    @Test
    fun `selecting a suggestion clears the query`() {
        val state = initial
            .copy(query = "Kiruna")
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))

        assertThat(state.query).isEqualTo("")
    }

    @Test
    fun `name is prefilled with the reverse geocoded name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .withReverseGeocodedName(kiruna, "Kiruna")

        assertThat(state.name).isEqualTo("Kiruna")
    }

    @Test
    fun `selecting a map location retains the previous name until reverse geocoded`() {
        val state = initial
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))
            .selectMapLocation(abisko)

        assertThat(state.name).isEqualTo("Kiruna")
    }

    @Test
    fun `reverse geocoded name does not replace a typed name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .copy(name = "Home", nameEdited = true)
            .withReverseGeocodedName(kiruna, "Kiruna")

        assertThat(state.name).isEqualTo("Home")
    }

    @Test
    fun `reverse geocoded name of an earlier location is ignored`() {
        val state = initial
            .selectMapLocation(kiruna)
            .selectMapLocation(abisko)
            .withReverseGeocodedName(kiruna, "Kiruna")

        assertThat(state.selectedLocationName).isNull()
    }

    @Test
    fun `reverse geocoded name does not replace the suggestion name`() {
        val state = initial
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))
            .withReverseGeocodedName(kiruna, "Kiruna C")

        assertThat(state.selectedLocationName).isEqualTo("Kiruna")
    }

    @Test
    fun `select my location selects the known location`() {
        val state = initial
            .copy(myLocation = kiruna)
            .selectMyLocation()

        assertThat(state.selectedLocation).isEqualTo(kiruna)
    }
}
