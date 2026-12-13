package se.gustavkarlsson.skylight.android.service.aurora.impl

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.aurora.AuroraScore
import se.gustavkarlsson.skylight.android.service.aurora.AuroraScoreEvaluator
import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.FactorScores
import se.gustavkarlsson.skylight.android.service.aurora.activityScore
import se.gustavkarlsson.skylight.android.service.chance.ScoreEvaluator
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.Weather

/**
 * The score is the lowest of weather, darkness, and Kp index times geomagnetic location. The limiting factor is the
 * one behind that lowest term: for the Kp index and location term, whichever of the two is lower. Ties go to the
 * factor that's hardest to fix, as ordered in [TIE_ORDER].
 */
internal class CombiningAuroraScoreEvaluator @Inject constructor(
    private val kpIndexEvaluator: ScoreEvaluator<KpIndex>,
    private val geomagLocationEvaluator: ScoreEvaluator<GeomagLocation>,
    private val weatherEvaluator: ScoreEvaluator<Weather>,
    private val darknessEvaluator: ScoreEvaluator<Darkness>,
) : AuroraScoreEvaluator {

    override fun evaluate(report: CompleteAuroraReport): AuroraScore {
        val factorScores = FactorScores(
            kpIndex = kpIndexEvaluator.evaluate(report.kpIndex),
            geomagLocation = geomagLocationEvaluator.evaluate(report.geomagLocation),
            darkness = darknessEvaluator.evaluate(report.darkness),
            weather = weatherEvaluator.evaluate(report.weather),
        )
        // minBy keeps the first of equal values, so both lists are in TIE_ORDER
        val activityFactor = listOf(Factor.GEOMAG_LOCATION, Factor.KP_INDEX).minBy { factorScores[it] }
        val terms = listOf(
            activityFactor to activityScore(factorScores.kpIndex, factorScores.geomagLocation),
            Factor.DARKNESS to factorScores.darkness,
            Factor.WEATHER to factorScores.weather,
        ).sortedBy { (factor, _) -> TIE_ORDER.indexOf(factor) }
        val (lowestFactor, score) = terms.minBy { (_, score) -> score }
        val limitingFactor = lowestFactor.takeUnless { Chance.fromScore(score) == Chance.HIGH }
        return AuroraScore(score, factorScores, limitingFactor)
    }

    private companion object {
        /**
         * Hardest to fix first: you'd have to travel far to change your location, wait for night to get dark, or
         * hope for a change in Kp index. Clouds you can sometimes drive away from.
         */
        val TIE_ORDER = listOf(Factor.GEOMAG_LOCATION, Factor.DARKNESS, Factor.KP_INDEX, Factor.WEATHER)
    }
}
