package se.gustavkarlsson.skylight.android.core.common.utils

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class PollingFlowTest {

    @Test
    fun waitsDelayMatchingEachOutcome() = runTest {
        val outcomes = ArrayDeque(
            listOf<() -> String>(
                { "a" },
                { throw IOException() },
                { throw IllegalStateException() },
                { "b" },
            ),
        )
        val emitTimes = mutableListOf<Long>()

        val results = pollingFlow(
            pollingInterval = POLLING_INTERVAL,
            ioErrorRetryDelay = IO_ERROR_RETRY_DELAY,
            otherErrorRetryDelay = OTHER_ERROR_RETRY_DELAY,
        ) { outcomes.removeFirst()() }
            .map { result ->
                emitTimes += currentTime
                result.getOrNull() ?: result.exceptionOrNull()!!::class.simpleName
            }
            .take(4)
            .toList()

        expect(results).toContainExactly("a", "IOException", "IllegalStateException", "b")
        expect(emitTimes).toContainExactly(0L, 10L, 30L, 130L)
    }

    private companion object {
        val POLLING_INTERVAL = 10.milliseconds
        val IO_ERROR_RETRY_DELAY = 20.milliseconds
        val OTHER_ERROR_RETRY_DELAY = 100.milliseconds
    }
}
