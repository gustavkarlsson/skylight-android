package se.gustavkarlsson.skylight.android.service.aurora

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.time.Instant

/**
 * The combined score over time, sampled on a fixed grid.
 */
public data class ScoreTimeline(
    public val entries: List<Entry>,
    /**
     * The index of the selected time in [entries].
     */
    public val selectedIndex: Int,
    /**
     * The index of the highest score, or the earliest of them on ties. Null if no time has any score.
     */
    public val bestIndex: Int?,
) {
    public data class Entry(
        /**
         * Null for now.
         */
        public val time: Instant?,
        /**
         * The combined score at [time], or null where there is no report.
         */
        public val score: Score?,
    )
}
