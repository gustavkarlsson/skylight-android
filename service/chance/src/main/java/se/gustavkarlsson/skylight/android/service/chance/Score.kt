package se.gustavkarlsson.skylight.android.service.chance

/**
 * A score between 0 and 1. Values outside that range are clamped.
 */
public class Score(value: Double) : Comparable<Score> {
    public val value: Double = value.coerceIn(LOWEST, HIGHEST)

    public val isPossible: Boolean
        get() = value > LOWEST

    override fun compareTo(other: Score): Int = value.compareTo(other.value)

    override fun equals(other: Any?): Boolean = other is Score && value == other.value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = "Score(value=$value)"

    public operator fun times(other: Score): Score = Score(value * other.value)

    public companion object {
        private const val HIGHEST = 1.0
        private const val LOWEST = 0.0
        public val IMPOSSIBLE: Score = Score(LOWEST)
        public val MAX: Score = Score(HIGHEST)
    }
}
