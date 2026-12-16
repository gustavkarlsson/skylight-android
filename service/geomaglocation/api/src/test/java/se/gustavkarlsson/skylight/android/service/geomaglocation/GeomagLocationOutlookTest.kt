package se.gustavkarlsson.skylight.android.service.geomaglocation

import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import org.junit.Test

class GeomagLocationOutlookTest {

    @Test
    fun hasOneScoreForEachLatitudeInTheScale() {
        val outlook = GeomagLocation(60.0).outlook()

        assertThat(outlook.scale).hasSize(31)
        assertThat(outlook.scale.first().first).isEqualTo(50.0)
        assertThat(outlook.scale.last().first).isEqualTo(80.0)
    }

    @Test
    fun usesTheAbsoluteLatitude() {
        val outlook = GeomagLocation(-60.0).outlook()

        assertThat(outlook.latitude).isEqualTo(60.0)
    }

    @Test
    fun bestLatitudeIsTheGeomagneticOptimum() {
        val outlook = GeomagLocation(60.0).outlook()

        assertThat(outlook.bestLatitude).isEqualTo(67)
    }
}
