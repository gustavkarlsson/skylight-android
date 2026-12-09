package se.gustavkarlsson.skylight.android.lib.geocoder

import se.gustavkarlsson.skylight.android.lib.location.Location

public interface Geocoder {
    public suspend fun geocode(locationName: String, biasAround: Location? = null): GeocodingResult
}
