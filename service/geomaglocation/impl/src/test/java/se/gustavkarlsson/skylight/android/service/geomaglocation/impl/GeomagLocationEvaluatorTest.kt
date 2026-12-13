package se.gustavkarlsson.skylight.android.service.geomaglocation.impl

import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX
import se.gustavkarlsson.skylight.android.service.geomaglocation.impl.GeomagLocationEvaluator.BEST

class GeomagLocationEvaluatorTest {

    private val impl = GeomagLocationEvaluator

    @Test
    fun _0LatitudeEvaluatesToImpossible() {
        val score = impl.evaluate(GeomagLocation(0.0))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _90LatitudeEvaluatesToImpossible() {
        val score = impl.evaluate(GeomagLocation(90.0))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun minus90LatitudeEvaluatesToImpossible() {
        val score = impl.evaluate(GeomagLocation(-90.0))

        assertThat(score).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun bestLatitudeEvaluatesToMax() {
        val score = impl.evaluate(GeomagLocation(BEST))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun minusBestLatitudeEvaluatesToMax() {
        val score = impl.evaluate(GeomagLocation(-BEST))

        assertThat(score).isEqualTo(MAX)
    }

    @Test
    fun _60LatitudeEvaluatesToMediumScore() {
        val score = impl.evaluate(GeomagLocation(60.0))

        assertThat(score).isBetween(Score(0.4), Score(0.6))
    }

    @Test
    fun minus60LatitudeEvaluatesToMediumScore() {
        val score = impl.evaluate(GeomagLocation(-60.0))

        assertThat(score).isBetween(Score(0.4), Score(0.6))
    }
}
