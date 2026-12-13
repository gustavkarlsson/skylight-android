package se.gustavkarlsson.skylight.android.service.weather.impl

import se.gustavkarlsson.skylight.android.service.weather.Weather

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class WeatherEvaluatorTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)
    private val impl = WeatherEvaluator

    @Test
    fun _0CloudPercentageEvaluatesToMax() {
        val score = impl.evaluate(Weather(0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun _100CloudPercentageEvaluatesToImpossible() {
        val score = impl.evaluate(Weather(100, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun minus1CloudPercentageIsClampedToMax() {
        val score = impl.evaluate(Weather(-1, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun _101CloudPercentageIsClampedToImpossible() {
        val score = impl.evaluate(Weather(101, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _50CloudPercentageEvaluatesToMediumScore() {
        val score = impl.evaluate(Weather(25, timestamp))

        assertThat(score).isBetween(Score(0.4), Score(0.6))
    }
}
