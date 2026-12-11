package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

class StateTest {

    private val initial = State(locationPermissionGranted = false)
    private val kiruna = Location(67.86, 20.23)
    private val abisko = Location(68.35, 18.83)

    @Test
    fun `save dialog is prefilled with the suggestion name`() {
        val state = initial
            .selectSuggestion(PlaceSuggestion(kiruna, "Kiruna, Norrbotten, Sweden", "Kiruna"))
            .openSaveDialog()

        assertThat(state.saveDialogName).isEqualTo("Kiruna")
    }

    @Test
    fun `save dialog is prefilled with the reverse geocoded name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .withReverseGeocodedName(kiruna, "Kiruna")
            .openSaveDialog()

        assertThat(state.saveDialogName).isEqualTo("Kiruna")
    }

    @Test
    fun `reverse geocoded name fills in an empty save dialog`() {
        val state = initial
            .selectMapLocation(kiruna)
            .openSaveDialog()
            .withReverseGeocodedName(kiruna, "Kiruna")

        assertThat(state.saveDialogName).isEqualTo("Kiruna")
    }

    @Test
    fun `reverse geocoded name does not replace a typed name`() {
        val state = initial
            .selectMapLocation(kiruna)
            .openSaveDialog()
            .copy(saveDialogName = "Home")
            .withReverseGeocodedName(kiruna, "Kiruna")

        assertThat(state.saveDialogName).isEqualTo("Home")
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
}
