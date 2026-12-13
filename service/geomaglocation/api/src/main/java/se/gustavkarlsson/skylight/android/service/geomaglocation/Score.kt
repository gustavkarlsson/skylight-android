package se.gustavkarlsson.skylight.android.service.geomaglocation

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.math.abs

/**
 * How close this location is to the aurora oval, from 0 to 1.
 */
public fun GeomagLocation.score(): Score {
    val absoluteLatitude = abs(latitude)
    var score = ((1.0 / FLEX) * absoluteLatitude) - ((BEST - FLEX) / FLEX)
    if (score > 1.0) {
        score = 2.0 - score
    }
    return Score(score)
}

private const val BEST = 67.0
private const val FLEX = 13.0
