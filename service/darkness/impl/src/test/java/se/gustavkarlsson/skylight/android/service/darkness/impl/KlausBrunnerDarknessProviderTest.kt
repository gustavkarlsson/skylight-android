package se.gustavkarlsson.skylight.android.service.darkness.impl

import ch.tutteli.atrium.api.fluent.en_GB.toContainExactly
import ch.tutteli.atrium.api.fluent.en_GB.toEqualWithErrorTolerance
import ch.tutteli.atrium.api.verbs.expect
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import org.junit.Test
import se.gustavkarlsson.skylight.android.core.common.entities.Loaded
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.time.fake.FakeTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class KlausBrunnerDarknessProviderTest {

    private fun provider(timeZone: TimeZone) = KlausBrunnerDarknessProvider(
        time = FakeTime(NOW, timeZone),
    )

    @Test
    fun sunZenithAngleIsPinnedInUtc() {
        val darkness = provider(TimeZone.UTC).get(KIRUNA)

        expect(darkness.sunZenithAngle).toEqualWithErrorTolerance(EXPECTED_ZENITH_ANGLE, TOLERANCE)
    }

    @Test
    fun sunZenithAngleDoesNotDependOnTimeZone() {
        val darkness = provider(TimeZone.of("Pacific/Kiritimati")).get(KIRUNA)

        expect(darkness.sunZenithAngle).toEqualWithErrorTolerance(EXPECTED_ZENITH_ANGLE, TOLERANCE)
    }

    @Test
    fun streamRecalculatesAsSoonAsTheClockChanges() = runTest {
        val time = FakeTime(NOW)
        val emitted = mutableListOf<Any>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            KlausBrunnerDarknessProvider(time).stream(KIRUNA).toList(emitted)
        }

        time.set(NOW + 12.hours)

        expect(emitted).toContainExactly(
            Loaded(getDarkness(KIRUNA, NOW, TimeZone.UTC)),
            Loaded(getDarkness(KIRUNA, NOW + 12.hours, TimeZone.UTC)),
        )
    }

    private companion object {
        val KIRUNA = Location(latitude = 67.8558, longitude = 20.2253)
        val NOW = Instant.parse("2026-12-21T22:00:00Z")
        const val EXPECTED_ZENITH_ANGLE = 135.2076
        const val TOLERANCE = 0.001
    }
}
