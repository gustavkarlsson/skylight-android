package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingError
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

internal data class State(
    val locationPermissionGranted: Boolean,
    /** Where the user is, if known. */
    val myLocation: Location? = null,
    /** Whether the camera may still move to [myLocation] by itself. Turned off once the user moves it. */
    val autoMoveToMyLocation: Boolean = true,
    val query: String = "",
    val showSearchResults: Boolean = false,
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val searchError: GeocodingError? = null,
    /** Where the marker is. */
    val selectedLocation: Location? = null,
    /** The resolved name of [selectedLocation], from the suggestion or the reverse geocoder. Null until known. */
    val selectedLocationName: String? = null,
    /** The editable name in the save sheet, prefilled from [selectedLocationName]. */
    val name: String = "",
    val saving: Boolean = false,
)

internal fun State.selectMapLocation(location: Location): State = copy(
    autoMoveToMyLocation = false,
    showSearchResults = false,
    selectedLocation = location,
    selectedLocationName = null,
    name = "",
)

internal fun State.selectSuggestion(suggestion: PlaceSuggestion): State = copy(
    autoMoveToMyLocation = false,
    query = suggestion.simpleName,
    showSearchResults = false,
    selectedLocation = suggestion.location,
    selectedLocationName = suggestion.simpleName,
    name = suggestion.simpleName,
)

/** Selects the user's own location, to be named by the reverse geocoder. */
internal fun State.selectMyLocation(): State = copy(
    autoMoveToMyLocation = false,
    showSearchResults = false,
    selectedLocation = myLocation,
    selectedLocationName = null,
    name = "",
)

/**
 * Names the selected location, unless it has changed. Also fills an empty name field.
 */
internal fun State.withReverseGeocodedName(location: Location, name: String): State {
    if (location != selectedLocation) return this
    return copy(
        selectedLocationName = this.selectedLocationName ?: name,
        name = this.name.ifBlank { name },
    )
}
