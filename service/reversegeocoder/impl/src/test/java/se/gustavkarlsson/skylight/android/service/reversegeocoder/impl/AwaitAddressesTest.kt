package se.gustavkarlsson.skylight.android.service.reversegeocoder.impl

import android.location.Address
import assertk.assertFailure
import assertk.all
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasClass
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

class AwaitAddressesTest {

    @Test
    fun returnsGeocodedAddresses() = runTest {
        val address = Address(Locale.ROOT)

        val addresses = awaitAddresses { listener -> listener.onGeocode(mutableListOf(address)) }

        assertThat(addresses).containsExactly(address)
    }

    @Test
    fun errorBecomesIoException() = runTest {
        assertFailure {
            awaitAddresses { listener -> listener.onError("Network down") }
        }.isInstanceOf<IOException>().hasMessage("Network down")
    }

    @Test
    fun missingCallbackTimesOutWithGenericError() = runTest {
        assertFailure {
            awaitAddresses(timeout = 60.seconds) { }
        }.all {
            hasClass(RuntimeException::class)
            hasMessage("Timed out")
        }
        assertThat(currentTime).isEqualTo(60.seconds.inWholeMilliseconds)
    }
}
