package se.gustavkarlsson.skylight.android.service.weather

import arrow.core.Either

public typealias WeatherResult = Either<WeatherError, Weather>
