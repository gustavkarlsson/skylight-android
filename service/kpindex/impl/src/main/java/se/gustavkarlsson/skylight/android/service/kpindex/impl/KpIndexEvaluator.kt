package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex

import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.ChanceEvaluator

internal object KpIndexEvaluator : ChanceEvaluator<KpIndex> {

    override fun evaluate(value: KpIndex): Chance {
        val kpIndex = value.value
        if (kpIndex < 0 || kpIndex > 9) {
            return Chance.UNKNOWN
        }
        val result = 0.1428571 * kpIndex - 0.1428571 // 1-8 maps to 0-1
        return Chance(result)
    }
}
