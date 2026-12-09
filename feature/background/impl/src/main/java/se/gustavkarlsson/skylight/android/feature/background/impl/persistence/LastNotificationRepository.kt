package se.gustavkarlsson.skylight.android.feature.background.impl.persistence

import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.Notification

internal interface LastNotificationRepository {
    suspend fun get(): NotificationRecord?
    suspend fun insert(notification: Notification)
}
