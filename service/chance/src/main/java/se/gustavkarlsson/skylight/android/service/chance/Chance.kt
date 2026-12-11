package se.gustavkarlsson.skylight.android.service.chance

/**
 * A chance between 0 and 1. Values outside that range are clamped.
 */
public class Chance(value: Double) : Comparable<Chance> {
    public val value: Double = value.coerceIn(LOWEST, HIGHEST)

    public val isPossible: Boolean
        get() = value > LOWEST

    override fun compareTo(other: Chance): Int = value.compareTo(other.value)

    override fun equals(other: Any?): Boolean = other is Chance && value == other.value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = "Chance(value=$value)"

    public operator fun times(other: Chance): Chance = Chance(value * other.value)

    public companion object {
        private const val HIGHEST = 1.0
        private const val LOWEST = 0.0
        public val IMPOSSIBLE: Chance = Chance(LOWEST)
        public val MAX: Chance = Chance(HIGHEST)
    }
}
