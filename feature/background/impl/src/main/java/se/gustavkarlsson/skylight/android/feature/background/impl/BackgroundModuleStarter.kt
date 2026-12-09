package se.gustavkarlsson.skylight.android.feature.background.impl

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.Global
import se.gustavkarlsson.skylight.android.core.common.ModuleStarter
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.NotificationChannelCreator
import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.Scheduler
import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository
import java.io.File

internal class BackgroundModuleStarter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduler: Scheduler,
    private val settingsRepository: SettingsRepository,
    private val notificationChannelCreator: NotificationChannelCreator,
    @Global private val scope: CoroutineScope,
) : ModuleStarter {
    override fun start() {
        deleteOldNotifiedPrefsFile()
        scope.launch {
            notificationChannelCreator.createChannel()
            scheduleBasedOnSettings() // TODO scheduling can be tied to activity lifecycle instead
        }
    }

    private fun deleteOldNotifiedPrefsFile() {
        val file = File(context.applicationInfo.dataDir, "shared_prefs/notified_chance.xml")
        file.delete()
    }

    private suspend fun scheduleBasedOnSettings() {
        settingsRepository.stream()
            .map { settings ->
                settings.placeIdsWithNotification.isNotEmpty()
            }
            .distinctUntilChanged()
            .collect { enable ->
                if (enable) {
                    scheduler.schedule()
                } else {
                    scheduler.unschedule()
                }
            }
    }
}
