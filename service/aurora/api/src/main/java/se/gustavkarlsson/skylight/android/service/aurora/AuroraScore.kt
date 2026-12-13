package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.chance.Score

/**
 * The aurora score of a report, and what it's made of.
 */
public data class AuroraScore(
    val score: Score,
    val factorScores: FactorScores,
    /**
     * The factor that holds the score back, or null when the score is high.
     */
    val limitingFactor: Factor?,
)

/**
 * The score of each [Factor] on its own.
 */
public data class FactorScores(
    val kpIndex: Score,
    val geomagLocation: Score,
    val darkness: Score,
    val weather: Score,
) {
    public operator fun get(factor: Factor): Score =
        when (factor) {
            Factor.KP_INDEX -> kpIndex
            Factor.GEOMAG_LOCATION -> geomagLocation
            Factor.DARKNESS -> darkness
            Factor.WEATHER -> weather
        }
}

/**
 * The combined score of how strong the aurora is and how close the place is to it. A strong aurora can be seen from
 * further away, so neither says much on its own.
 */
public fun activityScore(kpIndex: Score, geomagLocation: Score): Score = kpIndex * geomagLocation
