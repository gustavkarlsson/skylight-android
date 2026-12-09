package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Chance.Companion.UNKNOWN
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator

internal object WeatherEvaluator : ChanceEvaluator<Weather> {

    override fun evaluate(value: Weather): Chance {
        val clouds = value.cloudPercentage
        if (clouds < 0 || clouds > 100) {
            return UNKNOWN
        }
        val chance = -1.0 / 50.0 * clouds.toDouble() + 1.0 // 50-0 maps to 0-1
        return Chance(chance)
    }
}
