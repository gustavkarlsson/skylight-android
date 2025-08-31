package se.gustavkarlsson.skylight.android.core.entities

class Chance(value: Double) : Comparable<Chance> {
    val value: Double = value.coerceIn(LOWEST, HIGHEST)

    val isPossible: Boolean
        get() = value > LOWEST

    override fun compareTo(other: Chance): Int {
        return value.compareTo(other.value)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other?.javaClass != javaClass) return false

        other as Chance

        return value == other.value
    }

    override fun hashCode() = value.hashCode()

    override fun toString() = "Chance(value=$value)"

    companion object {
        private const val HIGHEST = 1.0
        private const val LOWEST = 0.0
        val IMPOSSIBLE = Chance(LOWEST)
        val MAX = Chance(HIGHEST)
    }

    operator fun times(other: Chance): Chance {
        return Chance(value * other.value)
    }
}
