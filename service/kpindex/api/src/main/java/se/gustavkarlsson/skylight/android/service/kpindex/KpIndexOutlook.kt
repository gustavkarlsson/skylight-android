package se.gustavkarlsson.skylight.android.service.kpindex

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * What's ahead for the Kp index: the forecast in three-hour blocks, and a rise worth mentioning.
 */
public data class KpIndexOutlook(
    /**
     * The current Kp value.
     */
    public val value: Double,
    /**
     * The score at each whole Kp index from 0 to 9, as (index, score) pairs.
     */
    public val scale: List<Pair<Double, Score>>,
    /**
     * The forecast in blocks of three hours, or empty if there is none.
     */
    public val blocks: List<Block>,
    /**
     * A rise worth mentioning after the selected time, or null if there is none.
     */
    public val risingPeak: RisingPeak?,
) {
    /**
     * @property isPast Whether the block ends before the selected time.
     */
    public data class Block(
        public val time: Instant,
        public val value: Double,
        public val score: Score,
        public val isPast: Boolean,
    )

    public data class RisingPeak(public val time: Instant, public val value: Double)
}

public fun KpIndexForecast.outlook(
    kpIndex: KpIndex,
    now: Instant,
    selectedTime: Instant,
): KpIndexOutlook {
    val blocks = createBlockStarts(now).mapNotNull { start ->
        atTime(maxOf(start, now))?.let { start to it }
    }
    val risingPeak = blocks
        .filter { (start, _) -> start > selectedTime }
        .maxByOrNull { (_, value) -> value.value }
        ?.takeIf { (_, value) -> value.value - kpIndex.value >= MIN_KP_INDEX_RISE }
        ?.let { (start, value) -> KpIndexOutlook.RisingPeak(start, value.value) }
    return KpIndexOutlook(
        value = kpIndex.value,
        scale = KP_INDEX_SCALE.map { it.toDouble() to KpIndex(it.toDouble(), Instant.DISTANT_PAST).score() },
        blocks = blocks.map { (start, value) ->
            KpIndexOutlook.Block(
                time = start,
                value = value.value,
                score = value.score(),
                isPast = start + KP_INDEX_BLOCK <= selectedTime,
            )
        },
        risingPeak = risingPeak,
    )
}

private fun KpIndexForecast.createBlockStarts(now: Instant): List<Instant> {
    val end = values.lastOrNull()?.timestamp ?: return emptyList()
    // Kp indexes are for three hours each, starting at midnight UTC
    val blockMillis = KP_INDEX_BLOCK.inWholeMilliseconds
    val first = Instant.fromEpochMilliseconds(now.toEpochMilliseconds() / blockMillis * blockMillis)
    return generateSequence(first) { it + KP_INDEX_BLOCK }.takeWhile { it <= end }.toList()
}

private val KP_INDEX_SCALE = 0..9
private val KP_INDEX_BLOCK = 3.hours

/** Smaller rises than this aren't worth mentioning. */
private const val MIN_KP_INDEX_RISE = 0.5
