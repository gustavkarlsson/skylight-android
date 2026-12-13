package se.gustavkarlsson.skylight.android.service.kpindex

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class KpIndexScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0KpIndexEvaluatesToImpossible() {
        assertThat(KpIndex(0.0, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _9KpIndexEvaluatesToMax() {
        assertThat(KpIndex(9.0, timestamp).score()).isEqualTo(MAX)
    }

    @Test
    fun _4KpIndexEvaluatesToMediumScore() {
        assertThat(KpIndex(4.0, timestamp).score()).isBetween(Score(0.4), Score(0.5))
    }

    @Test
    fun minus1KpIndexIsClampedToImpossible() {
        assertThat(KpIndex(-1.0, timestamp).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _10KpIndexIsClampedToMax() {
        assertThat(KpIndex(10.0, timestamp).score()).isEqualTo(MAX)
    }
}
