package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.ScoreEvaluator

internal object WeatherEvaluator : ScoreEvaluator<Weather> {

    override fun evaluate(value: Weather): Score {
        val clouds = value.cloudPercentage
        val score = -1.0 / 50.0 * clouds.toDouble() + 1.0 // 50-0 maps to 0-1
        return Score(score)
    }
}
