package se.gustavkarlsson.skylight.android.service.aurora.impl

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChance
import se.gustavkarlsson.skylight.android.service.aurora.AuroraChanceEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorChances
import se.gustavkarlsson.skylight.android.service.aurora.activityChance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.Weather

/**
 * The chance is the lowest of weather, darkness, and Kp index times geomagnetic location. The limiting factor is the
 * one behind that lowest term: for the Kp index and location term, whichever of the two is lower. Ties go to the
 * factor that's hardest to fix, as ordered in [TIE_ORDER].
 */
internal class CombiningAuroraChanceEvaluator @Inject constructor(
    private val kpIndexEvaluator: ChanceEvaluator<KpIndex>,
    private val geomagLocationEvaluator: ChanceEvaluator<GeomagLocation>,
    private val weatherEvaluator: ChanceEvaluator<Weather>,
    private val darknessEvaluator: ChanceEvaluator<Darkness>,
) : AuroraChanceEvaluator {

    override fun evaluate(report: CompleteAuroraReport): AuroraChance {
        val factorChances = FactorChances(
            kpIndex = kpIndexEvaluator.evaluate(report.kpIndex),
            geomagLocation = geomagLocationEvaluator.evaluate(report.geomagLocation),
            darkness = darknessEvaluator.evaluate(report.darkness),
            weather = weatherEvaluator.evaluate(report.weather),
        )
        // minBy keeps the first of equal values, so both lists are in TIE_ORDER
        val activityFactor = listOf(Factor.GEOMAG_LOCATION, Factor.KP_INDEX).minBy { factorChances[it] }
        val terms = listOf(
            activityFactor to activityChance(factorChances.kpIndex, factorChances.geomagLocation),
            Factor.DARKNESS to factorChances.darkness,
            Factor.WEATHER to factorChances.weather,
        ).sortedBy { (factor, _) -> TIE_ORDER.indexOf(factor) }
        val (lowestFactor, chance) = terms.minBy { (_, chance) -> chance }
        val limitingFactor = lowestFactor.takeUnless { ChanceLevel.fromChance(chance) == ChanceLevel.HIGH }
        return AuroraChance(chance, factorChances, limitingFactor)
    }

    private companion object {
        /**
         * Hardest to fix first: you'd have to travel far to change your location, wait for night to get dark, or
         * hope for a change in Kp index. Clouds you can sometimes drive away from.
         */
        val TIE_ORDER = listOf(Factor.GEOMAG_LOCATION, Factor.DARKNESS, Factor.KP_INDEX, Factor.WEATHER)
    }
}
