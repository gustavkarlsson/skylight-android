package se.gustavkarlsson.skylight.android.service.settings

import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.places.PlaceId

public class Settings(
    public val notificationTriggerLevel: TriggerLevel,
    public val placeIdsWithNotification: Set<PlaceId>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Settings

        if (notificationTriggerLevel != other.notificationTriggerLevel) return false
        if (placeIdsWithNotification != other.placeIdsWithNotification) return false

        return true
    }

    override fun hashCode(): Int {
        var result = notificationTriggerLevel.hashCode()
        result = 31 * result + placeIdsWithNotification.hashCode()
        return result
    }

    override fun toString(): String {
        return "Settings(" +
            "notificationTriggerLevel=$notificationTriggerLevel, " +
            "placeIdsWithNotification=$placeIdsWithNotification" +
            ")"
    }
}
