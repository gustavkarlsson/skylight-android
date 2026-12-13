package se.gustavkarlsson.skylight.android.service.weather

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class WeatherScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0CloudPercentageEvaluatesToMax() {
        assertThat(Weather(0, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun _100CloudPercentageEvaluatesToImpossible() {
        assertThat(Weather(100, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun minus1CloudPercentageIsClampedToMax() {
        assertThat(Weather(-1, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun _101CloudPercentageIsClampedToImpossible() {
        assertThat(Weather(101, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _50CloudPercentageEvaluatesToMediumScore() {
        assertThat(Weather(25, timestamp).score()).isBetween(Score(0.4), Score(0.6))
    }
}
