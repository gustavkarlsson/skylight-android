package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId

class PlaceSelectNavigationTest {

    private val saved = Place.Saved(PlaceId.Saved(1), "Kiruna", Location(67.86, 20.23), 0)
    private val onlyCurrent = listOf(Place.Current)
    private val withSaved = listOf(Place.Current, saved)

    @Test
    fun `stays on main when your location has permission`() {
        expect(shouldOpenPlaceSelectOnStart(Place.Current, withSaved, Access.Granted)).toEqual(false)
    }

    @Test
    fun `stays on main when a saved place is selected`() {
        expect(shouldOpenPlaceSelectOnStart(saved, withSaved, Access.DeniedForever)).toEqual(false)
    }

    @Test
    fun `opens place select when permission is missing and there are saved places`() {
        expect(shouldOpenPlaceSelectOnStart(Place.Current, withSaved, Access.Denied)).toEqual(true)
    }

    @Test
    fun `stays on main to ask for permission when there are no saved places`() {
        expect(shouldOpenPlaceSelectOnStart(Place.Current, onlyCurrent, Access.Denied)).toEqual(false)
    }

    @Test
    fun `opens place select when permission was denied for good and there are no saved places`() {
        expect(shouldOpenPlaceSelectOnStart(Place.Current, onlyCurrent, Access.DeniedForever)).toEqual(true)
    }
}
