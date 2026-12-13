package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex

import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.ScoreEvaluator

internal object KpIndexEvaluator : ScoreEvaluator<KpIndex> {

    override fun evaluate(value: KpIndex): Score {
        val kpIndex = value.value
        val result = 0.1428571 * kpIndex - 0.1428571 // 1-8 maps to 0-1
        return Score(result)
    }
}
