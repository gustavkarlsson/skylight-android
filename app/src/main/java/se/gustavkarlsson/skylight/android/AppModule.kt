package se.gustavkarlsson.skylight.android

import android.app.Activity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.common.VersionCode
import se.gustavkarlsson.skylight.android.core.common.VersionName
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.feature.main.MainScreen

@Module
@InstallIn(SingletonComponent::class)
internal object AppModule {
    @Provides
    @VersionCode
    fun versionCode(): Int = BuildConfig.VERSION_CODE

    @Provides
    @VersionName
    fun versionName(): String = BuildConfig.VERSION_NAME

    @Provides
    fun activityClass(): Class<out Activity> = MainActivity::class.java

    // The screen the app starts on
    @Provides
    fun defaultScreen(): Screen = MainScreen()
}
