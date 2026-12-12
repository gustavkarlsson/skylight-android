package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.chance.Chance

/**
 * The aurora chance of a report, and what it's made of.
 */
public data class AuroraChance(
    val chance: Chance,
    val factorChances: FactorChances,
    /**
     * The factor that holds the chance back, or null when the chance is high.
     */
    val limitingFactor: Factor?,
)

/**
 * The chance of each [Factor] on its own.
 */
public data class FactorChances(
    val kpIndex: Chance,
    val geomagLocation: Chance,
    val darkness: Chance,
    val weather: Chance,
) {
    public operator fun get(factor: Factor): Chance =
        when (factor) {
            Factor.KP_INDEX -> kpIndex
            Factor.GEOMAG_LOCATION -> geomagLocation
            Factor.DARKNESS -> darkness
            Factor.WEATHER -> weather
        }
}

/**
 * The combined chance of how strong the aurora is and how close the place is to it. A strong aurora can be seen from
 * further away, so neither says much on its own.
 */
public fun activityChance(kpIndex: Chance, geomagLocation: Chance): Chance = kpIndex * geomagLocation
