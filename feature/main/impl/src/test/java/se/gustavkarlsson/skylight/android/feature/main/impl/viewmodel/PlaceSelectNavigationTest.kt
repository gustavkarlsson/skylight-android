package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import kotlin.time.Instant

class PlaceSelectNavigationTest {

    private val saved = Place.Saved(PlaceId.Saved(1), "Kiruna", Location(67.86, 20.23), Instant.fromEpochMilliseconds(0))
    private val onlyCurrent = listOf(Place.Current)
    private val withSaved = listOf(Place.Current, saved)

    @Test
    fun `stays on main when your location has permission`() {
        assertThat(shouldOpenPlaceSelectOnStart(Place.Current, withSaved, Access.Granted)).isFalse()
    }

    @Test
    fun `stays on main when a saved place is selected`() {
        assertThat(shouldOpenPlaceSelectOnStart(saved, withSaved, Access.DeniedForever)).isFalse()
    }

    @Test
    fun `opens place select when permission is missing and there are saved places`() {
        assertThat(shouldOpenPlaceSelectOnStart(Place.Current, withSaved, Access.Denied)).isTrue()
    }

    @Test
    fun `stays on main to ask for permission when there are no saved places`() {
        assertThat(shouldOpenPlaceSelectOnStart(Place.Current, onlyCurrent, Access.Denied)).isFalse()
    }

    @Test
    fun `opens place select when permission was denied for good and there are no saved places`() {
        assertThat(shouldOpenPlaceSelectOnStart(Place.Current, onlyCurrent, Access.DeniedForever)).isTrue()
    }
}
