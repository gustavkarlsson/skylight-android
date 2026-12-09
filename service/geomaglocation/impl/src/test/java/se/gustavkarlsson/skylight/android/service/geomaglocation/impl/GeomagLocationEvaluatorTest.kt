package se.gustavkarlsson.skylight.android.service.geomaglocation.impl

import se.gustavkarlsson.skylight.android.service.geomaglocation.GeomagLocation

import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.Test
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Chance.Companion.IMPOSSIBLE
import se.gustavkarlsson.skylight.android.service.chance.Chance.Companion.MAX
import se.gustavkarlsson.skylight.android.service.geomaglocation.impl.GeomagLocationEvaluator.BEST

class GeomagLocationEvaluatorTest {

    private val impl = GeomagLocationEvaluator

    @Test
    fun _0LatitudeEvaluatesToImpossible() {
        val chance = impl.evaluate(GeomagLocation(0.0))

        assertThat(chance).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun _90LatitudeEvaluatesToImpossible() {
        val chance = impl.evaluate(GeomagLocation(90.0))

        assertThat(chance).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun minus90LatitudeEvaluatesToImpossible() {
        val chance = impl.evaluate(GeomagLocation(-90.0))

        assertThat(chance).isEqualTo(IMPOSSIBLE)
    }

    @Test
    fun bestLatitudeEvaluatesToMax() {
        val chance = impl.evaluate(GeomagLocation(BEST))

        assertThat(chance).isEqualTo(MAX)
    }

    @Test
    fun minusBestLatitudeEvaluatesToMax() {
        val chance = impl.evaluate(GeomagLocation(-BEST))

        assertThat(chance).isEqualTo(MAX)
    }

    @Test
    fun _60LatitudeEvaluatesToMediumChance() {
        val chance = impl.evaluate(GeomagLocation(60.0))

        assertThat(chance).isBetween(Chance(0.4), Chance(0.6))
    }

    @Test
    fun minus60LatitudeEvaluatesToMediumChance() {
        val chance = impl.evaluate(GeomagLocation(-60.0))

        assertThat(chance).isBetween(Chance(0.4), Chance(0.6))
    }
}
