package se.gustavkarlsson.skylight.android.core.location.impl

import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.LocationError
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.location.LocationResult
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatusProvider

import android.annotation.SuppressLint
import android.os.Looper
import androidx.annotation.RequiresPermission
import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.common.logging.logDebug
import se.gustavkarlsson.skylight.android.core.common.logging.logError
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.logging.logWarn
import se.gustavkarlsson.skylight.android.core.permissions.Access
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.PermissionChecker
import kotlin.time.Duration
import android.location.Location as AndroidLocation
import com.google.android.gms.location.LocationResult as GmsLocationResult

internal class GmsLocationProvider(
    private val client: FusedLocationProviderClient,
    private val locationRequest: LocationRequest,
    private val locationServiceStatusProvider: LocationServiceStatusProvider,
    private val freshLocationRequestPriority: Int,
    private val permissionChecker: PermissionChecker,
    private val streamRetryDuration: Duration,
    shareScope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) : LocationProvider {
    override suspend fun get(fresh: Boolean): LocationResult = withContext(dispatcher) {
        logDebug { "Checking location service availability" }
        if (!isLocationServiceEnabled()) {
            logDebug { "Location service disabled" }
            return@withContext LocationError.LocationDisabled.left()
        }
        logDebug { "Checking location permission" }
        if (!hasLocationPermission()) {
            logDebug { "Location permission denied" }
            return@withContext LocationError.NoPermission.left()
        }
        val result = try {
            if (fresh) {
                logInfo { "Getting fresh location" }
                getFreshLocation()
            } else {
                logInfo { "Getting cached location" }
                val cached = getCachedLocation()
                if (cached != null) {
                    cached
                } else {
                    logWarn { "Getting fresh location instead" }
                    getFreshLocation()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            logWarn(e) { "Failed to get location" }
            LocationError.NoPermission.left()
        } catch (e: Exception) {
            logError(e) { "Failed to get location" }
            LocationError.Unknown.left()
        }
        logInfo { "Provided location: $result" }
        result
    }

    private suspend fun getFreshLocation(): LocationResult {
        logDebug { "Trying to get current location" }
        @SuppressLint("MissingPermission")
        val location = client.awaitCurrentLocation(freshLocationRequestPriority)
        return if (location != null) {
            logDebug { "Successfully got current location" }
            location.toLocation().right()
        } else {
            logWarn { "Failed to get current location" }
            LocationError.Unknown.left()
        }
    }

    private suspend fun getCachedLocation(): LocationResultSuccess? {
        logDebug { "Checking if last location is up to date" }
        @SuppressLint("MissingPermission")
        if (!client.awaitIsLocationAvailable()) {
            logWarn { "Last location is not up to date." }
            return null
        }
        logDebug { "Last location is up to date" }
        logDebug { "Trying to get last location" }
        @SuppressLint("MissingPermission")
        val lastLocation = client.awaitLastLocation()
        if (lastLocation == null) {
            logWarn { "Failed to get last location." }
            return null
        }
        logDebug { "Successfully got last location" }
        return LocationResultSuccess(lastLocation)
    }

    private fun hasLocationPermission(): Boolean {
        val permissions = permissionChecker.permissions.value
        val locationPermission = permissions[Permission.Location]
        logDebug { "Location permission is $locationPermission" }
        return locationPermission == Access.Granted
    }

    private suspend fun isLocationServiceEnabled(): Boolean {
        val status = locationServiceStatusProvider.locationServiceStatus.first()
        logDebug { "Location service is $status" }
        return when (status) {
            LocationServiceStatus.Enabled -> true
            LocationServiceStatus.Disabled -> false
        }
    }

    override fun stream(): Flow<Loadable<LocationResult>> = sharedStream

    private val sharedStream: SharedFlow<Loadable<LocationResult>> = client.stream()
        .onStart { logInfo { "Streaming started" } }
        .onEach { logInfo { "Streamed location: $it" } }
        .flowOn(dispatcher)
        .shareIn(shareScope, SharingStarted.WhileSubscribed(), replay = 1)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun FusedLocationProviderClient.stream(): Flow<Loadable<LocationResult>> =
        combine(
            streamLocationPermission(),
            locationServiceStatusProvider.locationServiceStatus,
        ) { permissionGranted, locationServiceStatus ->
            permissionGranted to locationServiceStatus
        }.flatMapLatest { (permissionGranted, locationServiceStatus) ->
            when (locationServiceStatus) {
                LocationServiceStatus.Enabled -> {
                    if (permissionGranted) {
                        logInfo { "Permission granted and service enabled. Starting stream" }
                        streamWhenReady()
                    } else {
                        logInfo { "Permission denied" }
                        flowOf(Loaded(LocationError.NoPermission.left()))
                    }
                }

                LocationServiceStatus.Disabled -> {
                    logInfo { "Location service disabled" }
                    flowOf(Loaded(LocationError.LocationDisabled.left()))
                }
            }
        }

    private fun streamLocationPermission(): Flow<Boolean> = permissionChecker.permissions
        .map { permissions ->
            permissions[Permission.Location] == Access.Granted
        }
        .distinctUntilChanged()

    private fun FusedLocationProviderClient.streamWhenReady(): Flow<Loadable<LocationResult>> = flow {
        val cached = getCachedLocation()
        val firstLocation = if (cached != null) {
            Loaded(cached)
        } else {
            Loading
        }
        emit(firstLocation)
        emitAll(streamWithRetry(locationRequest, streamRetryDuration).map { Loaded(it) })
    }.distinctUntilChanged()
}

@RequiresPermission(anyOf = ["android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"])
private suspend fun FusedLocationProviderClient.awaitCurrentLocation(priority: Int): AndroidLocation? {
    val cancellationSource = CancellationTokenSource()
    return try {
        getCurrentLocation(priority, cancellationSource.token).await()
    } catch (e: CancellationException) {
        cancellationSource.cancel()
        throw e
    }
}

@RequiresPermission(anyOf = ["android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"])
private suspend fun FusedLocationProviderClient.awaitIsLocationAvailable(): Boolean {
    val availability = locationAvailability.await<LocationAvailability?>()
    return availability?.isLocationAvailable == true
}

@RequiresPermission(anyOf = ["android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION"])
private suspend fun FusedLocationProviderClient.awaitLastLocation(): Location? {
    val location = lastLocation.await<AndroidLocation?>()
    return location?.toLocation()
}

private fun FusedLocationProviderClient.streamWithRetry(
    locationRequest: LocationRequest,
    retryDelay: Duration,
): Flow<LocationResult> = flow {
    do {
        emitAll(streamUntilError(locationRequest))
        logDebug { "Stream ended. Retrying in $retryDelay" }
        delay(retryDelay)
    } while (true)
}

private fun FusedLocationProviderClient.streamUntilError(
    locationRequest: LocationRequest,
): Flow<LocationResult> = callbackFlow {
    val callback = LatestLocationCallback { location ->
        val result = location.right()
        logDebug { "Got location update: $result" }
        sendCatching(result)
    }

    try {
        logDebug { "Requesting location updates" }
        // TODO Can we use a looper from a different thread?
        val task = requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
        task.addOnFailureListener { e ->
            val result = if (e is SecurityException) {
                logWarn(e) { "Failed to get location update" }
                LocationError.NoPermission.left()
            } else {
                logError(e) { "Failed to get location update" }
                LocationError.Unknown.left()
            }
            sendCatching(result)
            close(e)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: SecurityException) {
        logWarn(e) { "Failed to request location updates" }
        val result = LocationError.NoPermission.left()
        sendCatching(result)
        close(e)
    } catch (e: Exception) {
        logError(e) { "Failed to request location updates" }
        val result = LocationError.Unknown.left()
        sendCatching(result)
        close(e)
    } finally {
        awaitClose {
            logDebug { "Flow closing. Removing callback" }
            removeLocationUpdates(callback)
        }
    }
}

private class LatestLocationCallback(
    private val onLocation: (Location) -> Unit,
) : LocationCallback() {
    override fun onLocationResult(locationResult: GmsLocationResult) {
        val latestAndroidLocation: AndroidLocation? = locationResult.lastLocation
        if (latestAndroidLocation != null) {
            val location = latestAndroidLocation.toLocation()
            onLocation(location)
        }
    }
}

private fun <T> SendChannel<T>.sendCatching(element: T) = trySendBlocking(element)

private fun AndroidLocation.toLocation(): Location = Location(latitude, longitude)
private typealias LocationResultSuccess = Either.Right<Location>
