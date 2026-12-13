package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Score

/**
 * The combined aurora score at an instant, and what holds it back.
 */
public data class CombinedScore(
    public val score: Score,
    /**
     * The factor that holds the score back, or null when the chance is high.
     */
    public val limitingFactor: Factor?,
) {
    public val chance: Chance get() = Chance.fromScore(score)
}

/**
 * The score of each [Factor] on its own.
 */
public data class FactorScores(
    public val kpIndex: Score,
    public val geomagLocation: Score,
    public val darkness: Score,
    public val weather: Score,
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
