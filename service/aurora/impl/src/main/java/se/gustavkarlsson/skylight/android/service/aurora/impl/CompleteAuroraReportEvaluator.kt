package se.gustavkarlsson.skylight.android.service.aurora.impl

import se.gustavkarlsson.skylight.android.service.aurora.CompleteAuroraReport

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator
import se.gustavkarlsson.skylight.android.service.darkness.Darkness
import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.service.weather.Weather

internal class CompleteAuroraReportEvaluator @Inject constructor(
    private val kpIndexEvaluator: ChanceEvaluator<KpIndex>,
    private val geomagLocationEvaluator: ChanceEvaluator<GeomagLocation>,
    private val weatherEvaluator: ChanceEvaluator<Weather>,
    private val darknessEvaluator: ChanceEvaluator<Darkness>,
) : ChanceEvaluator<CompleteAuroraReport> {

    override fun evaluate(value: CompleteAuroraReport): Chance {
        val activityChance = value.kpIndex.fold(
            ifLeft = { Chance.UNKNOWN },
            ifRight = { kpIndex -> kpIndexEvaluator.evaluate(kpIndex) },
        )
        val locationChance = geomagLocationEvaluator.evaluate(value.geomagLocation)
        val weatherChance = value.weather.fold(
            ifLeft = { Chance.UNKNOWN },
            ifRight = { weather -> weatherEvaluator.evaluate(weather) },
        )
        val darknessChance = darknessEvaluator.evaluate(value.darkness)

        val chances = listOf(activityChance, locationChance, weatherChance, darknessChance)

        if (chances.any { !it.isKnown }) {
            return Chance.UNKNOWN
        }

        if (chances.any { !it.isPossible }) {
            return Chance.IMPOSSIBLE
        }

        return listOf(weatherChance, darknessChance, activityChance * locationChance).minOrNull()!!
    }
}
