package se.gustavkarlsson.skylight.android.lib.weather

import arrow.core.Either

public typealias WeatherResult = Either<WeatherError, Weather>
