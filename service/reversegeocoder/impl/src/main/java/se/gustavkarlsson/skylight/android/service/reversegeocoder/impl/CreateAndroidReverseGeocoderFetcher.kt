package se.gustavkarlsson.skylight.android.service.reversegeocoder.impl

import android.location.Address
import android.location.Geocoder
import android.location.Geocoder.GeocodeListener
import android.os.Build
import androidx.annotation.RequiresApi
import arrow.core.Option
import arrow.core.toOption
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.mobilenativefoundation.store.store5.Fetcher
import org.mobilenativefoundation.store.store5.FetcherResult
import se.gustavkarlsson.skylight.android.core.common.logging.logInfo
import se.gustavkarlsson.skylight.android.core.common.logging.logWarn
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration.Companion.seconds

internal fun createAndroidReverseGeocoderFetcher(
    getGeocoder: () -> Geocoder,
    dispatcher: CoroutineDispatcher,
): Fetcher<ApproximatedLocation, Option<String>> = Fetcher.ofResult { location ->
    withContext(dispatcher + CoroutineName("reverseGeocoderFetcher")) {
        val geocoder = getGeocoder()
        try {
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(location, 10)
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(location.latitude, location.longitude, 10) ?: emptyList()
            }
            val bestName = addresses.getBestName()
            logInfo { "Reverse geocoded $location to $bestName" }
            FetcherResult.Data(bestName.toOption())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logWarn(e) { "Failed to reverse geocode: $location" }
            FetcherResult.Error.Exception(e)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private suspend fun Geocoder.getFromLocation(location: ApproximatedLocation, maxResults: Int): List<Address> =
    awaitAddresses { listener ->
        getFromLocation(location.latitude, location.longitude, maxResults, listener)
    }

/**
 * Bridges the async [GeocodeListener] API to a suspending call.
 *
 * Mirrors the platform's own blocking `Geocoder.getFromLocation`, which wraps the same async API:
 * a [GeocodeListener.onError] becomes an [IOException]. Unlike the platform, a missing callback
 * fails with a generic error after [TIMEOUT] rather than an [IOException].
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal suspend fun awaitAddresses(request: (GeocodeListener) -> Unit): List<Address> = withTimeoutOrNull(TIMEOUT) {
    suspendCancellableCoroutine { continuation ->
        val listener = object : GeocodeListener {
            override fun onGeocode(addresses: MutableList<Address>) {
                continuation.resume(addresses)
            }

            override fun onError(errorMessage: String?) {
                continuation.resumeWithException(IOException(errorMessage ?: "Unknown geocoding error"))
            }
        }
        request(listener)
    }
} ?: throw RuntimeException("Timed out")

// Same as the platform's blocking Geocoder.getFromLocation
private val TIMEOUT = 60.seconds

private fun List<Address>.getBestName() = firstNotNullOfOrNull { address ->
    address.subLocality
        ?: address.locality
        ?: address.subAdminArea
        ?: address.adminArea
}
