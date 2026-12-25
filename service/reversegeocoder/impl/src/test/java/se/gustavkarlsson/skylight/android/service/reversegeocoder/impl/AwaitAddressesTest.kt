package se.gustavkarlsson.skylight.android.service.reversegeocoder.impl

import android.location.Address
import ch.tutteli.atrium.api.fluent.en_GB.its
import ch.tutteli.atrium.api.fluent.en_GB.message
import ch.tutteli.atrium.api.fluent.en_GB.toBeAFailure
import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import java.util.Locale

class AwaitAddressesTest {

    @Test
    fun returnsGeocodedAddresses() = runTest {
        val address = Address(Locale.ROOT)

        val addresses = awaitAddresses { listener -> listener.onGeocode(mutableListOf(address)) }

        expect(addresses).toContainExactly(address)
    }

    @Test
    fun errorBecomesIoException() = runTest {
        val result = runCatching { awaitAddresses { listener -> listener.onError("Network down") } }

        expect(result).toBeAFailure<IOException> {
            message.toEqual("Network down")
        }
    }

    @Test
    fun missingCallbackTimesOutWithGenericError() = runTest {
        val result = runCatching { awaitAddresses { } }

        expect(result).toBeAFailure<RuntimeException> {
            its { this::class }.toEqual(RuntimeException::class)
            message.toEqual("Timed out")
        }
        expect(currentTime).toEqual(60_000L)
    }
}
