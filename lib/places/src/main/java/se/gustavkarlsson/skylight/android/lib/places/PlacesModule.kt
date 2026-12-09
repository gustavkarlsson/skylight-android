package se.gustavkarlsson.skylight.android.lib.places

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import se.gustavkarlsson.skylight.android.core.Io
import se.gustavkarlsson.skylight.android.lib.time.Time
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PlacesModule {
    @Binds
    abstract fun selectedPlaceRepository(impl: PlacesRepoSelectedPlaceRepository): SelectedPlaceRepository

    companion object {
        @Provides
        @Singleton
        fun placesRepository(
            @ApplicationContext context: Context,
            @Io dispatcher: CoroutineDispatcher,
            time: Time,
        ): PlacesRepository {
            val driver = AndroidSqliteDriver(Database.Schema, context, "places.db")
            val database = Database(driver)
            return SqlDelightPlacesRepository(database.dbPlaceQueries, dispatcher, time)
        }
    }
}
