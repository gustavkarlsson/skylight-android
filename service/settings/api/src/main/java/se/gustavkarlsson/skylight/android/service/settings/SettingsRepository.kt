package se.gustavkarlsson.skylight.android.service.settings

import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.places.PlaceId

public interface SettingsRepository {
    public suspend fun setNotificationTriggerLevel(level: TriggerLevel)
    public suspend fun setPlaceNotification(placeId: PlaceId, enabled: Boolean)
    public fun stream(): Flow<Settings>
}
