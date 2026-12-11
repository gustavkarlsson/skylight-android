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
    /** The name of [selectedLocation], from the suggestion or the reverse geocoder. Null until known. */
    val selectedLocationName: String? = null,
    /** The contents of the save dialog's name field, or null when the dialog is closed. */
    val saveDialogName: String? = null,
    val saving: Boolean = false,
)

internal fun State.selectMapLocation(location: Location): State = copy(
    autoMoveToMyLocation = false,
    showSearchResults = false,
    selectedLocation = location,
    selectedLocationName = null,
    saveDialogName = null,
)

internal fun State.selectSuggestion(suggestion: PlaceSuggestion): State = copy(
    autoMoveToMyLocation = false,
    query = suggestion.simpleName,
    showSearchResults = false,
    selectedLocation = suggestion.location,
    selectedLocationName = suggestion.simpleName,
    saveDialogName = null,
)

/**
 * Names the selected location, unless it has changed or already has a name. Also fills in an empty save dialog.
 */
internal fun State.withReverseGeocodedName(location: Location, name: String): State {
    if (location != selectedLocation || selectedLocationName != null) return this
    return copy(
        selectedLocationName = name,
        saveDialogName = saveDialogName?.ifEmpty { name },
    )
}

internal fun State.openSaveDialog(): State {
    if (selectedLocation == null) return this
    return copy(saveDialogName = saveDialogName ?: selectedLocationName.orEmpty())
}
