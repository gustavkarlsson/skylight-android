package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.feature.main.MainScreen
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.service.places.Place

/**
 * Whether to open place select when the main screen starts: when your location is selected without permission to
 * use it, and there are saved places to pick instead or the permission can't be asked for. Otherwise, main asks for
 * the permission itself.
 */
internal fun shouldOpenPlaceSelectOnStart(
    selectedPlace: Place,
    places: List<Place>,
    locationAccess: Access,
): Boolean {
    if (selectedPlace != Place.Current) return false
    return when (locationAccess) {
        Access.Granted -> false
        Access.Denied -> places.any { it is Place.Saved }
        Access.DeniedForever -> true
    }
}

/**
 * Opens place select on top of the main screen, unless something else is already on top of it.
 */
internal fun Navigator.openPlaceSelect() {
    update { backstack ->
        if (backstack.lastOrNull() is MainScreen) backstack + PlaceSelectScreen() else backstack
    }
}
