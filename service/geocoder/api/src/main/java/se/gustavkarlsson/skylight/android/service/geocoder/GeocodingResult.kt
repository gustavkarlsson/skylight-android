package se.gustavkarlsson.skylight.android.service.geocoder

import arrow.core.Either

public typealias GeocodingResult = Either<GeocodingError, List<PlaceSuggestion>>
