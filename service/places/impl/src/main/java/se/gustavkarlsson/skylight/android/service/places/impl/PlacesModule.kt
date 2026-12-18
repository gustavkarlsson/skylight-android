package se.gustavkarlsson.skylight.android.service.places.impl

import se.gustavkarlsson.skylight.android.service.places.PlacesRepository
import se.gustavkarlsson.skylight.android.service.places.SelectedPlaceRepository

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.common.Io
import java.util.Optional
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PlacesModule {
    @Binds
    abstract fun selectedPlaceRepository(impl: PlacesRepoSelectedPlaceRepository): SelectedPlaceRepository

    @BindsOptionalOf
    abstract fun placesRepositoryDecorator(): Decorator<PlacesRepository>

    companion object {
        @Provides
        @Singleton
        fun placesRepository(
            @ApplicationContext context: Context,
            @Io dispatcher: CoroutineDispatcher,
            decorator: Optional<Decorator<PlacesRepository>>,
        ): PlacesRepository {
            val driver = AndroidSqliteDriver(Database.Schema, context, "places.db")
            val database = Database(driver)
            val real = SqlDelightPlacesRepository(database.dbPlaceQueries, dispatcher)
            return decorator.map { it.decorate(real) }.orElse(real)
        }
    }
}
