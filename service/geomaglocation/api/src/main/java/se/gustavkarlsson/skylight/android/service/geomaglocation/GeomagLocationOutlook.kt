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
     * The score at each whole degree of the latitude scale (50..80).
     */
    public val scaleScores: List<Score>,
    public val bestLatitude: Int,
)

public fun GeomagLocation.outlook(): GeomagLocationOutlook {
    val scores = LATITUDE_SCALE.associateWith { latitude ->
        GeomagLocation(latitude.toDouble()).score()
    }
    return GeomagLocationOutlook(
        latitude = abs(latitude),
        scaleScores = scores.values.toList(),
        bestLatitude = scores.maxBy { it.value }.key,
    )
}

private val LATITUDE_SCALE = 50..80
