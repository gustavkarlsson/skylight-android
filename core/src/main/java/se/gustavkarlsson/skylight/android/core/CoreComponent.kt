package se.gustavkarlsson.skylight.android.core

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import arrow.core.NonEmptyList
import arrow.core.toNonEmptyListOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import java.util.Locale

@Component
@CoreScope
public abstract class CoreComponent internal constructor(
    @get:Provides @get:CoreScope internal val application: Application,
    @get:Provides @get:VersionCode public val versionCode: Int,
    @get:Provides @get:VersionName public val versionName: String,
    @get:Provides public val activityClass: Class<out Activity>,
) {
    public val context: Context
        @Provides get() = application

    @OptIn(DelicateCoroutinesApi::class)
    @get:Provides
    @get:Global
    public val globalScope: CoroutineScope = GlobalScope

    public val mainDispatcher: CoroutineDispatcher
        @Provides
        @Main
        get() = Dispatchers.Main

    public val ioDispatcher: CoroutineDispatcher
        @Provides
        @Io
        get() = Dispatchers.IO

    public abstract val getLocales: () -> NonEmptyList<Locale>

    public abstract val getLocale: () -> Locale

    @Provides
    internal fun getLocales(context: Context): () -> NonEmptyList<Locale> = {
        val locales = context.resources.configuration.locales
        require(!locales.isEmpty) { "locales should not be empty" }
        val list = buildList {
            for (i in 0 until locales.size()) {
                add(locales[i])
            }
        }
        list.toNonEmptyListOrNull() ?: throw IndexOutOfBoundsException("Empty list")
    }

    @Provides
    internal fun getLocale(getLocales: () -> NonEmptyList<Locale>): () -> Locale = {
        getLocales().head
    }

    public companion object {
        @SuppressLint("StaticFieldLeak") // App context is okay
        public lateinit var instance: CoreComponent
    }
}
