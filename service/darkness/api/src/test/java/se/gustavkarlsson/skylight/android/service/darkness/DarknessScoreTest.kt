package se.gustavkarlsson.skylight.android.service.darkness

import ch.tutteli.atrium.api.fluent.en_GB.toBeGreaterThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toBeLessThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import kotlin.time.Instant

class DarknessScoreTest {

    private val timestamp = Instant.fromEpochMilliseconds(0)

    @Test
    fun _0ZenithAngleEvaluatesToImpossible() {
        expect(Darkness(0.0, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _90ZenithAngleEvaluatesToImpossible() {
        expect(Darkness(90.0, timestamp).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _180ZenithAngleEvaluatesToMax() {
        expect(Darkness(180.0, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun minus180ZenithAngleEvaluatesToMax() {
        expect(Darkness(-180.0, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun minus360ZenithAngleEvaluatesToMax() {
        expect(Darkness(-360.0, timestamp).score()).toEqual(MAX)
    }

    @Test
    fun _100ZenithAngleEvaluatesToMediumScore() {
        expect(Darkness(100.0, timestamp).score()).toBeGreaterThanOrEqualTo(Score(0.2)).toBeLessThanOrEqualTo(Score(0.4))
    }
}
