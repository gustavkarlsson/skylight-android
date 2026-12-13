package se.gustavkarlsson.skylight.android.service.darkness.impl

import se.gustavkarlsson.skylight.android.service.darkness.Darkness

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class DarknessEvaluatorTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)
    private val impl = DarknessEvaluator

    @Test
    fun _0ZenithAngleEvaluatesToImpossible() {
        val score = impl.evaluate(Darkness(0.0, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _90ZenithAngleEvaluatesToImpossible() {
        val score = impl.evaluate(Darkness(90.0, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _180ZenithAngleEvaluatesToMax() {
        val score = impl.evaluate(Darkness(180.0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun minus180ZenithAngleEvaluatesToMax() {
        val score = impl.evaluate(Darkness(-180.0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun minus360ZenithAngleEvaluatesToMax() {
        val score = impl.evaluate(Darkness(-360.0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun _100ZenithAngleEvaluatesToMediumScore() {
        val score = impl.evaluate(Darkness(100.0, timestamp))

        assertThat(score).isBetween(Score(0.2), Score(0.4))
    }
}
