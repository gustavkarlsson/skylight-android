package se.gustavkarlsson.skylight.android.feature.debugmenu.impl.location

import arrow.core.left
import arrow.core.right
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.common.entities.Loading
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.location.LocationError
import se.gustavkarlsson.skylight.android.core.location.LocationProvider
import se.gustavkarlsson.skylight.android.core.location.LocationResult
import kotlin.time.Duration.Companion.milliseconds

class LocationOverrideDecoratorTest {

    private val realProvider = FakeLocationProvider()
    private val locationOverride = LocationOverride()
    private val provider = LocationOverrideDecorator(locationOverride).decorate(realProvider)

    @Test
    fun getIsRealByDefault() = runTest {
        assertThat(provider.get()).isEqualTo(REAL)
        assertThat(currentTime).isEqualTo(0)
    }

    @Test
    fun getIsRealAfterDelayWhenSlow() = runTest {
        locationOverride.set(LocationMode.Slow)

        val result = async { provider.get() }
        advanceTimeBy(SLOW_LOCATION_DELAY - 1.milliseconds)
        assertThat(result.isCompleted).isEqualTo(false)
        advanceTimeBy(2.milliseconds)

        assertThat(result.await()).isEqualTo(REAL)
    }

    @Test
    fun getFailsWhenFailing() = runTest {
        locationOverride.set(LocationMode.Failing)

        assertThat(provider.get()).isEqualTo(LocationError.Unknown.left())
    }

    @Test
    fun streamIsRealByDefault() = runTest {
        val emitted = collect(provider.stream())

        assertThat(emitted).containsExactly(Loaded(REAL))
    }

    @Test
    fun streamEmitsLoadingThenRealAfterDelayWhenSlow() = runTest {
        locationOverride.set(LocationMode.Slow)
        val emitted = collect(provider.stream())

        advanceTimeBy(SLOW_LOCATION_DELAY - 1.milliseconds)
        assertThat(emitted).containsExactly(Loading)
        advanceTimeBy(2.milliseconds)

        assertThat(emitted).containsExactly(Loading, Loaded(REAL))
    }

    @Test
    fun streamPassesLaterRealUpdatesThroughWithoutDelayWhenSlow() = runTest {
        locationOverride.set(LocationMode.Slow)
        val emitted = collect(provider.stream())
        advanceTimeBy(SLOW_LOCATION_DELAY + 1.milliseconds)

        realProvider.stream.value = Loaded(OTHER)
        runCurrent()

        assertThat(emitted).containsExactly(Loading, Loaded(REAL), Loaded(OTHER))
    }

    @Test
    fun streamStaysSubscribedToRealDuringDelayWhenSlow() = runTest {
        locationOverride.set(LocationMode.Slow)
        collect(provider.stream())

        advanceTimeBy(SLOW_LOCATION_DELAY / 2)

        assertThat(realProvider.stream.subscriptionCount.value).isEqualTo(1)
    }

    @Test
    fun streamEmitsOnlyLatestRealValueAfterDelayWhenSlow() = runTest {
        locationOverride.set(LocationMode.Slow)
        val emitted = collect(provider.stream())

        advanceTimeBy(SLOW_LOCATION_DELAY / 2)
        realProvider.stream.value = Loaded(OTHER)
        advanceTimeBy(SLOW_LOCATION_DELAY)

        assertThat(emitted).containsExactly(Loading, Loaded(OTHER))
    }

    @Test
    fun streamRestartsDelayWhenSwitchingToSlow() = runTest {
        val emitted = collect(provider.stream())

        locationOverride.set(LocationMode.Slow)
        advanceTimeBy(SLOW_LOCATION_DELAY - 1.milliseconds)
        assertThat(emitted).containsExactly(Loaded(REAL), Loading)
        advanceTimeBy(2.milliseconds)

        assertThat(emitted).containsExactly(Loaded(REAL), Loading, Loaded(REAL))
    }

    @Test
    fun streamIsRealImmediatelyWhenSwitchingFromSlowDuringDelay() = runTest {
        locationOverride.set(LocationMode.Slow)
        val emitted = collect(provider.stream())

        advanceTimeBy(SLOW_LOCATION_DELAY / 2)
        locationOverride.set(LocationMode.Real)

        assertThat(emitted).containsExactly(Loading, Loaded(REAL))
    }

    @Test
    fun streamReEmitsWhenModeChanges() = runTest {
        val emitted = collect(provider.stream())

        locationOverride.set(LocationMode.Failing)
        locationOverride.set(LocationMode.Real)

        assertThat(emitted).containsExactly(Loaded(REAL), Loaded(LocationError.Unknown.left()), Loaded(REAL))
    }

    private fun TestScope.collect(flow: Flow<Loadable<LocationResult>>): List<Loadable<LocationResult>> {
        val emitted = mutableListOf<Loadable<LocationResult>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            flow.toList(emitted)
        }
        return emitted
    }

    private class FakeLocationProvider : LocationProvider {
        val stream = MutableStateFlow<Loadable<LocationResult>>(Loaded(REAL))

        override suspend fun get(fresh: Boolean): LocationResult = REAL

        override fun stream(): Flow<Loadable<LocationResult>> = stream
    }

    private companion object {
        val REAL: LocationResult = Location(68.35, 18.83).right()
        val OTHER: LocationResult = Location(69.65, 18.96).right()
    }
}
