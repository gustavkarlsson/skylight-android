package se.gustavkarlsson.skylight.android

import android.app.Application
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.runBlocking
import se.gustavkarlsson.skylight.android.core.common.ModuleStarter
import se.gustavkarlsson.skylight.android.initializers.initDarkMode
import se.gustavkarlsson.skylight.android.initializers.initLogging
import se.gustavkarlsson.skylight.android.initializers.initStrictMode
import se.gustavkarlsson.skylight.android.initializers.runMigrations
import se.gustavkarlsson.skylight.android.initializers.startAll
import javax.inject.Inject

@Suppress("unused")
@HiltAndroidApp
internal class Skylight : Application() {

    // Lazy so that nothing in the graph is created before logging is initialized
    @Inject
    lateinit var moduleStarters: Lazy<Set<@JvmSuppressWildcards ModuleStarter>>

    override fun onCreate() {
        super.onCreate()
        initLogging()
        runMigrations()
        initDarkMode()
        initStrictMode()
        runBlocking {
            moduleStarters.get().startAll()
        }
    }
}
