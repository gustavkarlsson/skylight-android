package se.gustavkarlsson.skylight.android.lib.geocoder

import arrow.core.Either

public typealias GeocodingResult = Either<GeocodingError, List<PlaceSuggestion>>
