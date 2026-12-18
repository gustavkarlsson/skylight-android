package se.gustavkarlsson.skylight.android.service.kpindex

import ch.tutteli.atrium.api.fluent.en_GB.toBeGreaterThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toBeLessThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class KpIndexScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0KpIndexEvaluatesToImpossible() {
        expect(KpIndex(0.0, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _9KpIndexEvaluatesToMax() {
        expect(KpIndex(9.0, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun _4KpIndexEvaluatesToMediumScore() {
        expect(KpIndex(4.0, timestamp).score()).toBeGreaterThanOrEqualTo(Score(0.4)).toBeLessThanOrEqualTo(Score(0.5))
    }

    @Test
    fun minus1KpIndexIsClampedToImpossible() {
        expect(KpIndex(-1.0, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _10KpIndexIsClampedToMax() {
        expect(KpIndex(10.0, timestamp).score()).toEqual(MAX)
    }
}
