package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.compose.runtime.Immutable
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingError
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

@Immutable
internal data class ViewState(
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
    /** The editable name in the save sheet. */
    val name: String = "",
    /** Whether the user has edited [name] for the current [selectedLocation]. */
    val nameEdited: Boolean = false,
    val saving: Boolean = false,
    val onBackClick: () -> Unit = {},
    val onSearchFocused: () -> Unit = {},
    val onCloseSearch: () -> Unit = {},
    val onDismissSearch: () -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onCameraMovedByUser: () -> Unit = {},
    val onClickMap: (Location) -> Unit = {},
    val onClickSuggestion: (PlaceSuggestion) -> Unit = {},
    val onClickFindMe: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onClickSave: () -> Unit = {},
)

internal fun ViewState.selectMapLocation(location: Location): ViewState = copy(
    autoMoveToMyLocation = false,
    showSearchResults = false,
    selectedLocation = location,
    selectedLocationName = null,
    nameEdited = false,
)

internal fun ViewState.selectSuggestion(suggestion: PlaceSuggestion): ViewState = copy(
    autoMoveToMyLocation = false,
    query = "",
    showSearchResults = false,
    selectedLocation = suggestion.location,
    selectedLocationName = suggestion.simpleName,
    name = suggestion.simpleName,
    nameEdited = false,
)

/** Selects the user's own location, to be named by the reverse geocoder. */
internal fun ViewState.selectMyLocation(): ViewState = copy(
    autoMoveToMyLocation = false,
    showSearchResults = false,
    selectedLocation = myLocation,
    selectedLocationName = null,
    nameEdited = false,
)

/**
 * Names the selected location, unless it has changed. Also replaces the name field, unless it has been edited.
 */
internal fun ViewState.withReverseGeocodedName(location: Location, name: String): ViewState {
    if (location != selectedLocation) return this
    return copy(
        selectedLocationName = this.selectedLocationName ?: name,
        name = if (nameEdited) this.name else name,
    )
}
