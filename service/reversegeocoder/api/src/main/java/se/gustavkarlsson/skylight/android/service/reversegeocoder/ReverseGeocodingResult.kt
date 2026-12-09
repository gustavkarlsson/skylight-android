package se.gustavkarlsson.skylight.android.service.reversegeocoder

import arrow.core.Either

public typealias ReverseGeocodingResult = Either<ReverseGeocodingError, String>
