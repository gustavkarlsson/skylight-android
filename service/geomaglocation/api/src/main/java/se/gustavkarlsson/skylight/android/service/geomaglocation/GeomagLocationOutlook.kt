package se.gustavkarlsson.skylight.android.service.geomaglocation

import se.gustavkarlsson.skylight.android.service.chance.Score
import kotlin.math.abs

/**
 * The place's distance to the geomagnetic poles. The hemispheres look the same.
 */
public data class GeomagLocationOutlook(
    /**
     * Degrees from the geomagnetic equator, never negative.
     */
    public val latitude: Double,
    /**
     * The score at each whole degree of the latitude scale (50..80), as (degree, score) pairs.
     */
    public val scale: List<Pair<Double, Score>>,
    public val bestLatitude: Int,
)

public fun GeomagLocation.outlook(): GeomagLocationOutlook {
    val scale = LATITUDE_SCALE.map { degree ->
        degree.toDouble() to GeomagLocation(degree.toDouble()).score()
    }
    return GeomagLocationOutlook(
        latitude = abs(latitude),
        scale = scale,
        bestLatitude = scale.maxBy { it.second }.first.toInt(),
    )
}

private val LATITUDE_SCALE = 50..80
