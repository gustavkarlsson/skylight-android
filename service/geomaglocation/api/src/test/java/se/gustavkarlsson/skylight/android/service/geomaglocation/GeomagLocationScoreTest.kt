package se.gustavkarlsson.skylight.android.service.geomaglocation

import ch.tutteli.atrium.api.fluent.en_GB.toBeGreaterThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toBeLessThanOrEqualTo
import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX

class GeomagLocationScoreTest {

    @Test
    fun _0LatitudeEvaluatesToImpossible() {
        expect(GeomagLocation(0.0).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun _90LatitudeEvaluatesToImpossible() {
        expect(GeomagLocation(90.0).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun minus90LatitudeEvaluatesToImpossible() {
        expect(GeomagLocation(-90.0).score()).toEqual(IMPOSSIBLE)
    }

    @Test
    fun bestLatitudeEvaluatesToMax() {
        expect(GeomagLocation(67.0).score()).toEqual(MAX)
    }

    @Test
    fun minusBestLatitudeEvaluatesToMax() {
        expect(GeomagLocation(-67.0).score()).toEqual(MAX)
    }

    @Test
    fun _60LatitudeEvaluatesToMediumScore() {
        expect(GeomagLocation(60.0).score()).toBeGreaterThanOrEqualTo(Score(0.4)).toBeLessThanOrEqualTo(Score(0.6))
    }

    @Test
    fun minus60LatitudeEvaluatesToMediumScore() {
        expect(GeomagLocation(-60.0).score()).toBeGreaterThanOrEqualTo(Score(0.4)).toBeLessThanOrEqualTo(Score(0.6))
    }
}
