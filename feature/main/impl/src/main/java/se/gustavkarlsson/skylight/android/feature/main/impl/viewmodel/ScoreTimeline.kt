package se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.time.Instant

/**
 * The aurora score at each of a time slider's times.
 */
internal data class ScoreTimeline(
    /**
     * One per time, or null where there's no complete report.
     */
    val scores: List<Score?>,
    /**
     * The index of the highest score, or the earliest of them on ties. Null if no time has any score.
     */
    val bestIndex: Int?,
)

/**
 * Returns the score at each of [times], where null is now.
 */
internal fun createScoreTimeline(times: List<Instant?>, scoreAt: (Instant?) -> Score?): ScoreTimeline {
    val scores = times.map(scoreAt)
    val bestIndex = scores.indices
        .filter { scores[it]?.isPossible == true }
        // maxByOrNull keeps the first of equal values
        .maxByOrNull { scores[it]!! }
    return ScoreTimeline(scores, bestIndex)
}
