package se.gustavkarlsson.skylight.android.service.chance


public enum class ChanceLevel {
    UNKNOWN,
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    ;

    public infix fun isGreaterOrEqual(triggerLevel: TriggerLevel): Boolean =
        when (this) {
            UNKNOWN, NONE -> false
            LOW -> triggerLevel == TriggerLevel.LOW
            MEDIUM -> triggerLevel in (listOf(TriggerLevel.LOW, TriggerLevel.MEDIUM))
            HIGH -> triggerLevel in (listOf(TriggerLevel.LOW, TriggerLevel.MEDIUM, TriggerLevel.HIGH))
        }

    public companion object {
        public fun fromChance(chance: Chance): ChanceLevel {
            return when (chance) {
                Chance.UNKNOWN -> UNKNOWN
                Chance.IMPOSSIBLE -> NONE
                else -> when (chance.value!!) {
                    in 0.0..0.33 -> LOW
                    in 0.33..0.66 -> MEDIUM
                    else -> HIGH
                }
            }
        }
    }
}
