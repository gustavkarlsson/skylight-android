package se.gustavkarlsson.skylight.android.lib.location

import arrow.core.Either

public typealias LocationResult = Either<LocationError, Location>

internal typealias LocationResultSuccess = Either.Right<Location>
