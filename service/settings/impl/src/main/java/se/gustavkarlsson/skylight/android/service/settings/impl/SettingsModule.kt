package se.gustavkarlsson.skylight.android.service.settings.impl

import se.gustavkarlsson.skylight.android.service.settings.SettingsRepository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.multibindings.IntoSet
import kotlinx.coroutines.CoroutineDispatcher
import se.gustavkarlsson.skylight.android.core.common.Io
import se.gustavkarlsson.skylight.android.core.common.ModuleStarter
import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.settings.impl.proto.SettingsMessage

@Module
@InstallIn(SingletonComponent::class)
internal object SettingsModule {
    @Provides
    fun settings(
        @ApplicationContext context: Context,
        placesRepository: PlacesRepository,
    ): SettingsRepository {
        val dataStore = context.settingsDataStore
        return DataStoreSettingsRepository(dataStore, placesRepository)
    }

    @Provides
    @IntoSet
    fun moduleStarter(
        @ApplicationContext context: Context,
        @Io dispatcher: CoroutineDispatcher,
        settingsRepository: SettingsRepository,
    ): ModuleStarter {
        val driver = AndroidSqliteDriver(Database.Schema, context, "settings.db")
        return SettingsModuleStarter(driver, settingsRepository, dispatcher)
    }
}

private val Context.settingsDataStore: DataStore<SettingsMessage> by dataStore(
    fileName = "settings.pb",
    serializer = SettingsSerializer,
)
