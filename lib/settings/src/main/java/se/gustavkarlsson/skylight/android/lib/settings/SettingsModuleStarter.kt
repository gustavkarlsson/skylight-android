package se.gustavkarlsson.skylight.android.lib.settings

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import se.gustavkarlsson.skylight.android.core.ModuleStarter
import se.gustavkarlsson.skylight.android.core.entities.TriggerLevel
import se.gustavkarlsson.skylight.android.lib.places.PlaceId
import se.gustavkarlsson.skylight.android.lib.settings.db.DbSettingsQueries

internal class SettingsModuleStarter(
    private val oldDriver: SqlDriver,
    private val settingsRepository: SettingsRepository,
    private val dispatcher: CoroutineDispatcher,
) : ModuleStarter {
    override fun start() {
        oldDriver.use { driver ->
            runBlocking {
                migrateFromSqlDelightToDataStore(Database(driver).dbSettingsQueries)
            }
        }
    }

    private suspend fun migrateFromSqlDelightToDataStore(oldQueries: DbSettingsQueries) {
        val oldSettings = getOldSettings(oldQueries)
        migrateNotificationTriggerLevel(oldSettings)
        migratePlacesWithNotification(oldSettings)
        oldQueries.deleteAll()
    }

    private suspend fun getOldSettings(oldQueries: DbSettingsQueries) =
        oldQueries
            .selectAll { placeId, levelId ->
                PlaceId.fromLong(placeId) to triggerLevelFromOldId(levelId)
            }
            .asFlow()
            .mapToList(dispatcher)
            .first()
            .mapNotNull { (placeId, triggerLevel) ->
                if (triggerLevel != null) {
                    placeId to triggerLevel
                } else {
                    null
                }
            }
            .toMap()

    private suspend fun migrateNotificationTriggerLevel(oldSettings: Map<PlaceId, TriggerLevel>) {
        oldSettings.values.minOrNull()?.let { lowestTriggerLevel ->
            settingsRepository.setNotificationTriggerLevel(lowestTriggerLevel)
        }
    }

    private suspend fun migratePlacesWithNotification(oldSettings: Map<PlaceId, TriggerLevel>) {
        oldSettings.keys.forEach { placeId ->
            settingsRepository.setPlaceNotification(placeId, true)
        }
    }
}

private fun triggerLevelFromOldId(id: Long) = when (id) {
    0L -> TriggerLevel.LOW
    1L -> TriggerLevel.MEDIUM
    2L -> TriggerLevel.HIGH
    else -> null
}
