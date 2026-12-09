package se.gustavkarlsson.skylight.android.feature.background.impl.notifications

internal interface NotificationEvaluator {
    suspend fun shouldNotify(notification: Notification): Boolean
    suspend fun onNotified(notification: Notification)
}
