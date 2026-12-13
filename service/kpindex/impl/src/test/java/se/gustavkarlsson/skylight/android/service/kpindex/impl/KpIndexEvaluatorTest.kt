package se.gustavkarlsson.skylight.android.service.kpindex.impl

import se.gustavkarlsson.skylight.android.service.kpindex.KpIndex

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class KpIndexEvaluatorTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)
    private val impl = KpIndexEvaluator

    @Test
    fun _0KpIndexEvaluatesToImpossible() {
        val score = impl.evaluate(KpIndex(0.0, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _9KpIndexEvaluatesToMax() {
        val score = impl.evaluate(KpIndex(9.0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun _4KpIndexEvaluatesToMediumScore() {
        val score = impl.evaluate(KpIndex(4.0, timestamp))

        assertThat(score).isBetween(Score(0.4), Score(0.5))
    }

    @Test
    fun minus1KpIndexIsClampedToImpossible() {
        val score = impl.evaluate(KpIndex(-1.0, timestamp))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _10KpIndexIsClampedToMax() {
        val score = impl.evaluate(KpIndex(10.0, timestamp))

        assertThat(score).isEqualTo(MAX)
    }
}
