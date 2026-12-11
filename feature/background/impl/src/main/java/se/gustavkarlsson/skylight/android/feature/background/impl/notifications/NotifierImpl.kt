package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

import android.app.Activity
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Intent
import androidx.core.app.NotificationCompat
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.service.chance.ChanceLevel
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.feature.background.impl.AuroraAlertsChannelId
import se.gustavkarlsson.skylight.android.feature.background.impl.R
import se.gustavkarlsson.skylight.android.service.places.setPlaceId

internal class NotifierImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: NotificationManager,
    private val notificationFormatter: Formatter<Notification>,
    private val activityClass: Class<out Activity>,
    @AuroraAlertsChannelId private val channelId: String,
) : Notifier {

    override fun notify(notification: Notification) {
        val androidNotification = NotificationCompat.Builder(context, channelId).run {
            setSmallIcon(R.drawable.app_logo_small)
            setContentTitle(context.getString(R.string.possible_aurora))
            color = createColor()
            setText(notification)
            setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            setAutoCancel(true)
            priority = createPriority(notification)
            setDefaults(NotificationCompat.DEFAULT_ALL)
            setContentIntent(createActivityPendingIntent(notification))
            build()
        }

        notificationManager.notify(1, androidNotification)
    }

    private fun NotificationCompat.Builder.setText(notification: Notification) {
        val lines = createText(notification).lines()
        setContentText(lines.first())
        val inboxStyle = NotificationCompat.InboxStyle()
        lines.forEach {
            inboxStyle.addLine(it)
        }
        setStyle(inboxStyle)
    }

    private fun createPriority(notification: Notification): Int =
        when (notification.placesWithChance.map { it.chanceLevel }.maxOrNull()) {
            ChanceLevel.HIGH -> NotificationCompat.PRIORITY_HIGH
            ChanceLevel.MEDIUM -> NotificationCompat.PRIORITY_DEFAULT
            ChanceLevel.LOW -> NotificationCompat.PRIORITY_LOW
            ChanceLevel.NONE, null -> NotificationCompat.PRIORITY_MIN
        }

    private fun createColor(): Int = context.getColor(R.color.notification)

    private fun createText(notification: Notification) =
        notificationFormatter.format(notification).resolve(context)

    private fun createActivityPendingIntent(notification: Notification): PendingIntent {
        val intent = Intent(context, activityClass).apply {
            setPlaceId(notification.placesWithChance.head.place.id)
        }
        return PendingIntent.getActivity(
            context,
            -1,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
