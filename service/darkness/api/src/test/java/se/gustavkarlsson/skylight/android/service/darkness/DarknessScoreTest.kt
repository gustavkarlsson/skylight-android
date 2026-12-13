package se.gustavkarlsson.skylight.android.service.darkness

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class DarknessScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0ZenithAngleEvaluatesToImpossible() {
        assertThat(Darkness(0.0, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _90ZenithAngleEvaluatesToImpossible() {
        assertThat(Darkness(90.0, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _180ZenithAngleEvaluatesToMax() {
        assertThat(Darkness(180.0, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun minus180ZenithAngleEvaluatesToMax() {
        assertThat(Darkness(-180.0, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun minus360ZenithAngleEvaluatesToMax() {
        assertThat(Darkness(-360.0, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun _100ZenithAngleEvaluatesToMediumScore() {
        assertThat(Darkness(100.0, timestamp).score()).isBetween(Score(0.2), Score(0.4))
    }
}
