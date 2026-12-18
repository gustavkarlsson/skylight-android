package se.gustavkarlsson.skylight.android.service.geomaglocation

import ch.tutteli.atrium.api.fluent.en_GB.toEqual
import ch.tutteli.atrium.api.fluent.en_GB.toHaveSize
import ch.tutteli.atrium.api.verbs.expect
import org.junit.Test

class GeomagLocationOutlookTest {

    @Test
    fun hasOneScoreForEachLatitudeInTheScale() {
        val outlook = GeomagLocation(60.0).outlook()

        expect(outlook.scale).toHaveSize(31)
        expect(outlook.scale.first().first).toEqual(50.0)
        expect(outlook.scale.last().first).toEqual(80.0)
    }

    @Test
    fun usesTheAbsoluteLatitude() {
        val outlook = GeomagLocation(-60.0).outlook()

        expect(outlook.latitude).toEqual(60.0)
    }

    @Test
    fun bestLatitudeIsTheGeomagneticOptimum() {
        val outlook = GeomagLocation(60.0).outlook()

        expect(outlook.bestLatitude).toEqual(67)
    }
}
