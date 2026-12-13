package se.gustavkarlsson.skylight.android.service.weather

import se.gustavkarlsson.skylight.android.service.chance.Score

/**
 * How clear the sky is for seeing the aurora, from 0 to 1.
 */
public fun Weather.score(): Score {
    val score = -1.0 / 50.0 * cloudPercentage.toDouble() + 1.0 // 50-0 maps to 0-1
    return Score(score)
}
