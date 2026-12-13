package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import se.gustavkarlsson.skylight.android.service.chance.Chance
import kotlin.time.Instant

/**
 * The aurora chance at each of a time slider's times.
 */
internal data class ChanceTimeline(
    /**
     * One per time, or null where there's no complete report.
     */
    val chances: List<Chance?>,
    /**
     * The index of the highest chance, or the earliest of them on ties. Null if no time has any chance.
     */
    val bestIndex: Int?,
)

/**
 * Returns the chance at each of [times], where null is now.
 */
internal fun createChanceTimeline(times: List<Instant?>, chanceAt: (Instant?) -> Chance?): ChanceTimeline {
    val chances = times.map(chanceAt)
    val bestIndex = chances.indices
        .filter { chances[it]?.isPossible == true }
        // maxByOrNull keeps the first of equal values
        .maxByOrNull { chances[it]!! }
    return ChanceTimeline(chances, bestIndex)
}
