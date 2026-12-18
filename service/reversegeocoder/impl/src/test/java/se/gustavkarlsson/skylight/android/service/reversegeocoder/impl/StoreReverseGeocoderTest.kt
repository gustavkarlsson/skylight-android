package se.gustavkarlsson.skylight.android.service.reversegeocoder.impl

import arrow.core.None
import arrow.core.Option
import arrow.core.left
import arrow.core.right
import arrow.core.toOption
import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mobilenativefoundation.store.store5.Fetcher
import org.mobilenativefoundation.store.store5.FetcherResult
import org.mobilenativefoundation.store.store5.StoreBuilder
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.location.ApproximatedLocation
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocodingError
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class StoreReverseGeocoderTest {

    @Test
    fun ioExceptionIsIoError() = runTest {
        val geocoder = createGeocoder(failure(IOException()))

        expect(geocoder.get(LOCATION)).toEqual(ReverseGeocodingError.Io.left())
    }

    @Test
    fun otherExceptionIsUnknownError() = runTest {
        val geocoder = createGeocoder(failure(RuntimeException("Timed out")))

        expect(geocoder.get(LOCATION)).toEqual(ReverseGeocodingError.Unknown.left())
    }

    @Test
    fun streamRetriesEachErrorAfterItsOwnDelay() = runTest {
        val geocoder = createGeocoder(
            failure(IOException()),
            failure(RuntimeException()),
            success("Kiruna"),
        )
        val emitTimes = mutableListOf<Long>()

        val results = geocoder.stream(LOCATION)
            .map { emitTimes += currentTime; it }
            .toList()

        expect(results).toContainExactly(
            Loading,
            Loaded(ReverseGeocodingError.Io.left()),
            Loaded(ReverseGeocodingError.Unknown.left()),
            Loaded("Kiruna".right()),
        )
        expect(emitTimes).toContainExactly(0L, 0L, 10L, 110L)
    }

    @Test
    fun streamStopsOnNotFound() = runTest {
        val geocoder = createGeocoder(notFound(), success("Kiruna"))

        val results = geocoder.stream(LOCATION).toList()

        expect(results).toContainExactly(
            Loading,
            Loaded(ReverseGeocodingError.NotFound.left()),
        )
    }

    private fun TestScope.createGeocoder(
        vararg outcomes: FetcherResult<Option<String>>,
    ): StoreReverseGeocoder {
        val remaining = ArrayDeque(outcomes.toList())
        val fetcher = Fetcher.ofResult<ApproximatedLocation, Option<String>> { remaining.removeFirst() }
        val store = StoreBuilder.from(fetcher).scope(backgroundScope).build()
        return StoreReverseGeocoder(
            store = store,
            ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
            otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
            approximationMeters = 100.0,
        )
    }

    private fun failure(e: Exception) = FetcherResult.Error.Exception(e)

    private fun success(name: String) = FetcherResult.Data(name.toOption())

    private fun notFound() = FetcherResult.Data<Option<String>>(None)

    private companion object {
        val LOCATION = Location(latitude = 67.85, longitude = 20.22)
        val IO_ERROR_RETRY_DELAY = 10.milliseconds
        val OTHER_ERROR_RETRY_DELAY = 100.milliseconds
    }
}
