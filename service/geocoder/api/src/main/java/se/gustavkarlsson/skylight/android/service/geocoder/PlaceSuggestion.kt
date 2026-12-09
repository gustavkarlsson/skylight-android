package se.gustavkarlsson.skylight.android.service.geocoder

import se.gustavkarlsson.skylight.android.core.location.Location

public data class PlaceSuggestion(
    val location: Location,
    val fullName: String,
    val simpleName: String,
)
