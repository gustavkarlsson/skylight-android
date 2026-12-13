package se.gustavkarlsson.skylight.android.service.geomaglocation

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Score
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Score.Companion.MAX

class GeomagLocationScoreTest {

    @Test
    fun _0LatitudeEvaluatesToImpossible() {
        assertThat(GeomagLocation(0.0).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _90LatitudeEvaluatesToImpossible() {
        assertThat(GeomagLocation(90.0).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun minus90LatitudeEvaluatesToImpossible() {
        assertThat(GeomagLocation(-90.0).score()).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun bestLatitudeEvaluatesToMax() {
        assertThat(GeomagLocation(67.0).score()).isEqualTo(MAX)
    }

    @Test
    fun minusBestLatitudeEvaluatesToMax() {
        assertThat(GeomagLocation(-67.0).score()).isEqualTo(MAX)
    }

    @Test
    fun _60LatitudeEvaluatesToMediumScore() {
        assertThat(GeomagLocation(60.0).score()).isBetween(Score(0.4), Score(0.6))
    }

    @Test
    fun minus60LatitudeEvaluatesToMediumScore() {
        assertThat(GeomagLocation(-60.0).score()).isBetween(Score(0.4), Score(0.6))
    }
}
