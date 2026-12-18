package se.gustavkarlsson.skylight.android.service.weather

import ch.tutteli.atrium.api.fluent.en_GB.toBeGreaterThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toBeLessThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class WeatherScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0CloudPercentageEvaluatesToMax() {
        expect(Weather(0, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun _100CloudPercentageEvaluatesToImpossible() {
        expect(Weather(100, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun minus1CloudPercentageIsClampedToMax() {
        expect(Weather(-1, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun _101CloudPercentageIsClampedToImpossible() {
        expect(Weather(101, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _50CloudPercentageEvaluatesToMediumScore() {
        expect(Weather(25, timestamp).score()).toBeGreaterThanOrEqualTo(Score(0.4)).toBeLessThanOrEqualTo(Score(0.6))
    }
}
