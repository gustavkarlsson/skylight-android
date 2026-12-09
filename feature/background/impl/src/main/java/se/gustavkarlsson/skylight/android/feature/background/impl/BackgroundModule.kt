package se.gustavkarlsson.skylight.android.feature.background.impl

import android.app.KeyguardManager
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import se.gustavkarlsson.skylight.android.core.common.ModuleStarter
import se.gustavkarlsson.skylight.android.service.chance.Formatter
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.Notification
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.NotificationEvaluator
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.NotificationEvaluatorImpl
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.NotificationFormatter
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.Notifier
import se.gustavkarlsson.skylight.android.feature.background.impl.notifications.NotifierImpl
import se.gustavkarlsson.skylight.android.feature.background.impl.persistence.DataStoreLastNotificationRepository
import se.gustavkarlsson.skylight.android.feature.background.impl.persistence.LastNotificationRepository
import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.BackgroundWork
import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.BackgroundWorkImpl
import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.NotifyScheduler
import se.gustavkarlsson.skylight.android.feature.background.impl.scheduling.Scheduler
import javax.inject.Qualifier

@Module
@InstallIn(SingletonComponent::class)
internal abstract class BackgroundModule {
    @Binds
    abstract fun backgroundWork(impl: BackgroundWorkImpl): BackgroundWork

    @Binds
    @IntoSet
    abstract fun moduleStarter(impl: BackgroundModuleStarter): ModuleStarter

    @Binds
    abstract fun scheduler(impl: NotifyScheduler): Scheduler

    @Binds
    abstract fun notificationEvaluator(impl: NotificationEvaluatorImpl): NotificationEvaluator

    @Binds
    abstract fun notificationFormatter(impl: NotificationFormatter): Formatter<Notification>

    @Binds
    abstract fun notifier(impl: NotifierImpl): Notifier

    @Binds
    abstract fun lastNotificationRepository(impl: DataStoreLastNotificationRepository): LastNotificationRepository

    companion object {
        @Provides
        fun notificationManager(@ApplicationContext context: Context): NotificationManager =
            context.getSystemService()!!

        @Provides
        fun keyguardManager(@ApplicationContext context: Context): KeyguardManager =
            context.getSystemService()!!

        @Provides
        @AuroraAlertsChannelName
        fun auroraAlertsChannelName(
            @ApplicationContext context: Context,
        ): String = context.getString(R.string.aurora_alerts_channel_name)

        @Provides
        @AuroraAlertsChannelId
        fun auroraAlertsChannelId(): String = "aurora"
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AuroraAlertsChannelName

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AuroraAlertsChannelId
