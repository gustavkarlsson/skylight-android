package se.gustavkarlsson.skylight.android.service.geomaglocation.impl

import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation

import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.ScoreEvaluator
import kotlin.math.abs

internal object GeomagLocationEvaluator : ScoreEvaluator<GeomagLocation> {

    override fun evaluate(value: GeomagLocation): Score {
        val latitude = value.latitude
        val absoluteLatitude = abs(latitude)
        var score = ((1.0 / FLEX) * absoluteLatitude) - ((BEST - FLEX) / FLEX)
        if (score > 1.0) {
            score = 2.0 - score
        }
        return Score(score)
    }

    internal const val BEST = 67.0
    internal const val FLEX = 13.0
}
