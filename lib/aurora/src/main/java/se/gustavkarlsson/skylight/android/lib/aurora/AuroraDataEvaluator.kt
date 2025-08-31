package se.gustavkarlsson.skylight.android.lib.aurora

import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.skylight.android.core.entities.Chance
import se.gustavkarlsson.skylight.android.core.services.ChanceEvaluator
import se.gustavkarlsson.skylight.android.lib.darkness.Darkness
import se.gustavkarlsson.skylight.android.lib.geomaglocation.GeomagLocation
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndex
import se.gustavkarlsson.skylight.android.lib.weather.Weather

@Inject
internal class AuroraDataEvaluator(
    private val kpIndexEvaluator: ChanceEvaluator<KpIndex>,
    private val geomagLocationEvaluator: ChanceEvaluator<GeomagLocation>,
    private val weatherEvaluator: ChanceEvaluator<Weather>,
    private val darknessEvaluator: ChanceEvaluator<Darkness>,
) : ChanceEvaluator<AuroraData> {

    override fun evaluate(value: AuroraData): Chance {
        val activityChance = kpIndexEvaluator.evaluate(value.kpIndex)
        val locationChance = geomagLocationEvaluator.evaluate(value.geomagLocation)
        val weatherChance = weatherEvaluator.evaluate(value.weather)
        val darknessChance = darknessEvaluator.evaluate(value.darkness)

        val chances = listOf(activityChance, locationChance, weatherChance, darknessChance)

        if (chances.any { !it.isPossible }) {
            return Chance.IMPOSSIBLE
        }

        return listOf(weatherChance, darknessChance, activityChance * locationChance).minOrNull()!!
    }
}
