package se.gustavkarlsson.skylight.android.service.chance

public class Chance(value: Double?) : Comparable<Chance> {
    public val value: Double?

    init {
        if (value == null) {
            this.value = null
        } else {
            val coercedValue = value.coerceIn(LOWEST, HIGHEST)
            this.value = coercedValue
        }
    }

    public val isKnown: Boolean
        get() = value != null

    public val isPossible: Boolean
        get() = value != null && value > LOWEST

    override fun compareTo(other: Chance): Int {
        if (value != null && other.value != null) {
            return value.compareTo(other.value)
        }
        if (value == null) {
            return -1
        }
        if (other.value == null) {
            return 1
        }
        return 0
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false

        other as Chance

        if (value != other.value) return false

        return true
    }

    override fun hashCode(): Int = value?.hashCode() ?: 0

    override fun toString(): String = "Chance(value=$value)"

    public companion object {
        private const val HIGHEST = 1.0
        private const val LOWEST = 0.0
        public val UNKNOWN: Chance = Chance(null)
        public val IMPOSSIBLE: Chance = Chance(LOWEST)
        public val MAX: Chance = Chance(HIGHEST)
    }

    public operator fun times(other: Chance): Chance {
        if (value == null || other.value == null) {
            return UNKNOWN
        }
        return Chance(value * other.value)
    }
}
