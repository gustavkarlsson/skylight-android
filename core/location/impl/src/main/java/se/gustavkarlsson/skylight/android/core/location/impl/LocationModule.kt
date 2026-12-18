package se.gustavkarlsson.skylight.android.core.location.impl

import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatusProvider
import se.gustavkarlsson.skylight.android.core.location.LocationSettingsResolver

import android.content.Context
import android.location.LocationManager
import androidx.core.content.getSystemService
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority.PRIORITY_BALANCED_POWER_ACCURACY
import dagger.Binds
import dagger.BindsOptionalOf
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import se.gustavkarlsson.skylight.android.core.common.Decorator
import se.gustavkarlsson.skylight.android.core.common.Global
import se.gustavkarlsson.skylight.android.core.common.Io
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import java.util.Optional
import javax.inject.Singleton
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val locationRequest: LocationRequest =
    LocationRequest.Builder(
        PRIORITY_BALANCED_POWER_ACCURACY,
        10.minutes.inWholeMilliseconds,
    )
        .setMinUpdateIntervalMillis(1.minutes.inWholeMilliseconds)
        .setMaxUpdateDelayMillis(15.minutes.inWholeMilliseconds)
        .setMinUpdateDistanceMeters(200.toFloat())
        .build()

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LocationModule {
    @Binds
    abstract fun locationServiceStatusProvider(impl: LocationManagerStatusProvider): LocationServiceStatusProvider

    @BindsOptionalOf
    abstract fun locationProviderDecorator(): Decorator<LocationProvider>

    companion object {
        @Provides
        @Singleton
        fun locationProvider(
            @ApplicationContext context: Context,
            permissionChecker: PermissionChecker,
            locationServiceStatusProvider: LocationServiceStatusProvider,
            @Global globalScope: CoroutineScope,
            @Io dispatcher: CoroutineDispatcher,
            decorator: Optional<Decorator<LocationProvider>>,
        ): LocationProvider {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val real = GmsLocationProvider(
                client = client,
                locationRequest = locationRequest,
                locationServiceStatusProvider = locationServiceStatusProvider,
                freshLocationRequestPriority = locationRequest.priority,
                permissionChecker = permissionChecker,
                streamRetryDuration = 15.seconds,
                shareScope = globalScope,
                dispatcher = dispatcher,
            )
            return decorator.map { it.decorate(real) }.orElse(real)
        }

        @Provides
        fun locationManager(@ApplicationContext context: Context): LocationManager =
            requireNotNull(context.getSystemService()) {
                "Could not get LocationManager system service"
            }

        @Provides
        fun locationSettingsResolver(): LocationSettingsResolver =
            SettingsClientLocationSettingsResolver(locationRequest)
    }
}
