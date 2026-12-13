package se.gustavkarlsson.skylight.android.service.kpindex

import se.gustavkarlsson.skylight.android.service.chance.Score

/**
 * How good this Kp index is for seeing the aurora, from 0 to 1.
 */
public fun KpIndex.score(): Score {
    val result = 0.1428571 * value - 0.1428571 // 1-8 maps to 0-1
    return Score(result)
}
