package se.gustavkarlsson.skylight.android.lib.settings

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.entities.TriggerLevel
import se.gustavkarlsson.skylight.android.lib.places.PlaceId

public interface SettingsRepository {
    public suspend fun setNotificationTriggerLevel(level: TriggerLevel)
    public suspend fun setPlaceNotification(placeId: PlaceId, enabled: Boolean)
    public fun stream(): Flow<Settings>
}
