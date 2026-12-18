package se.gustavkarlsson.skylight.android.service.settings.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import se.gustavkarlsson.skylight.android.service.chance.TriggerLevel
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import se.gustavkarlsson.skylight.android.service.settings.Settings
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

/**
 * A [SettingsRepository] that keeps its [Settings] in memory. [stream] emits the current settings on collection and
 * then each time they change.
 */
public class FakeSettingsRepository(initial: Settings) : SettingsRepository {
    private val settings = MutableStateFlow(initial)

    public val current: Settings get() = settings.value

    override suspend fun setNotificationTriggerLevel(level: TriggerLevel) {
        settings.update { Settings(level, it.placeIdsWithNotification) }
    }

    override suspend fun setPlaceNotification(placeId: PlaceId, enabled: Boolean) {
        settings.update {
            val ids = if (enabled) {
                it.placeIdsWithNotification + placeId
            } else {
                it.placeIdsWithNotification - placeId
            }
            Settings(it.notificationTriggerLevel, ids)
        }
    }

    override fun stream(): Flow<Settings> = settings
}
