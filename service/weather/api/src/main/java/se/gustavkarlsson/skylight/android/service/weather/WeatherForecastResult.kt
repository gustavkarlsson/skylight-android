package se.gustavkarlsson.skylight.android.service.weather

import arrow.core.Either

public typealias WeatherForecastResult = Either<WeatherError, WeatherForecast>
