package se.gustavkarlsson.skylight.android.service.chance


public enum class ChanceLevel {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    ;

    public infix fun isGreaterOrEqual(triggerLevel: TriggerLevel): Boolean =
        when (this) {
            NONE -> false
            LOW -> triggerLevel == TriggerLevel.LOW
            MEDIUM -> triggerLevel in (listOf(TriggerLevel.LOW, TriggerLevel.MEDIUM))
            HIGH -> triggerLevel in (listOf(TriggerLevel.LOW, TriggerLevel.MEDIUM, TriggerLevel.HIGH))
        }

    public companion object {
        public fun fromChance(chance: Chance): ChanceLevel {
            return when {
                !chance.isPossible -> NONE
                chance.value <= 0.33 -> LOW
                chance.value <= 0.66 -> MEDIUM
                else -> HIGH
            }
        }
    }
}
