package se.gustavkarlsson.skylight.android

import android.app.Activity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.VersionCode
import se.gustavkarlsson.skylight.android.core.VersionName
import se.gustavkarlsson.skylight.android.lib.navigation.Screens
import se.gustavkarlsson.skylight.android.navigation.DefaultScreens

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

    @Provides
    fun screens(): Screens = DefaultScreens
}
