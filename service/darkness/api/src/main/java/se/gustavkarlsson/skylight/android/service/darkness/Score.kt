package se.gustavkarlsson.skylight.android.service.darkness

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.math.abs

/**
 * How dark it is for seeing the aurora, from 0 to 1.
 */
public fun Darkness.score(): Score {
    // Technique explained here: https://stackoverflow.com/a/7869457/940731
    val smallestZenithAnglePositive = abs((sunZenithAngle + 180) % 360 - 180) // outcome: 0-180
    val score = 1.0 / 12.0 * smallestZenithAnglePositive - 8.0 // 96-108 maps to 0-1
    return Score(score)
}
