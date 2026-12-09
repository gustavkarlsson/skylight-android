package se.gustavkarlsson.skylight.android.service.geocoder

import se.gustavkarlsson.skylight.android.core.location.Location

public interface Geocoder {
    public suspend fun geocode(locationName: String, biasAround: Location? = null): GeocodingResult
}
