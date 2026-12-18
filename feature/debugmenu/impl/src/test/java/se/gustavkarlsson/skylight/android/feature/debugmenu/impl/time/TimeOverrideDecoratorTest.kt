package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.time

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.time.Time
import se.gustavkarlsson.skylight.android.core.time.fake.FakeTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class TimeOverrideDecoratorTest {

    private val realTime = FakeTime(REAL_NOW)
    private val timeOverride = TimeOverride()
    private val time = TimeOverrideDecorator(timeOverride).decorate(realTime)

    @Test
    fun nowIsRealWithoutOverride() {
        expect(time.now()).toEqual(REAL_NOW)
    }

    @Test
    fun nowIsFrozenAtOverride() {
        timeOverride.set(FROZEN)
        realTime.set(REAL_NOW + 1.hours)

        expect(time.now()).toEqual(FROZEN)
    }

    @Test
    fun nowIsRealAgainAfterOverrideIsCleared() {
        timeOverride.set(FROZEN)
        timeOverride.set(null)

        expect(time.now()).toEqual(REAL_NOW)
    }

    @Test
    fun timeZoneIsReal() {
        timeOverride.set(FROZEN)

        expect(time.timeZone()).toEqual(realTime.timeZone())
    }

    @Test
    fun nowFlowEmitsImmediatelyWhenOverrideIsSetChangedAndCleared() = runTest {
        val emitted = collectNowFlow(time)

        timeOverride.set(FROZEN)
        timeOverride.set(FROZEN + 1.hours)
        timeOverride.set(null)

        expect(emitted).toContainExactly(REAL_NOW, FROZEN, FROZEN + 1.hours, REAL_NOW)
    }

    @Test
    fun nowFlowKeepsTickingTheFrozenInstant() = runTest {
        timeOverride.set(FROZEN)
        val emitted = collectNowFlow(time)

        advanceTimeBy(INTERVAL * 2 + 1.seconds)

        expect(emitted).toContainExactly(FROZEN, FROZEN, FROZEN)
    }

    @Test
    fun nowFlowRestartsTheIntervalWhenOverrideChanges() = runTest {
        timeOverride.set(FROZEN)
        val emitted = collectNowFlow(time)

        advanceTimeBy(INTERVAL / 2)
        timeOverride.set(FROZEN + 1.hours)
        advanceTimeBy(INTERVAL - 1.seconds)

        expect(emitted).toContainExactly(FROZEN, FROZEN + 1.hours)
    }

    private fun TestScope.collectNowFlow(time: Time): List<Instant> {
        val emitted = mutableListOf<Instant>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            time.nowFlow(INTERVAL).toList(emitted)
        }
        return emitted
    }

    private companion object {
        val REAL_NOW = Instant.parse("2026-06-21T12:00:00Z")
        val FROZEN = Instant.parse("2026-12-21T22:00:00Z")
        val INTERVAL = 1.minutes
    }
}
