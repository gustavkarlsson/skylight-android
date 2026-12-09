package se.gustavkarlsson.skylight.android.core.common

import android.content.Context
import arrow.core.NonEmptyList
import arrow.core.toNonEmptyListOrNull
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import java.util.Locale

@Module
@InstallIn(SingletonComponent::class)
internal object CoreModule {
    @OptIn(DelicateCoroutinesApi::class)
    @Provides
    @Global
    fun globalScope(): CoroutineScope = GlobalScope

    @Provides
    @Main
    fun mainDispatcher(): CoroutineDispatcher = Dispatchers.Main

    @Provides
    @Io
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    fun getLocales(@ApplicationContext context: Context): () -> NonEmptyList<Locale> = {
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
    fun getLocale(
        getLocales: @JvmSuppressWildcards () -> NonEmptyList<Locale>,
    ): () -> Locale = {
        getLocales().head
    }
}
