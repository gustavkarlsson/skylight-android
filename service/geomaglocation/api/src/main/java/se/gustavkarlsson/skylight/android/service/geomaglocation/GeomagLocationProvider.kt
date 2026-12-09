package se.gustavkarlsson.skylight.android.service.geomaglocation

import se.gustavkarlsson.skylight.android.core.location.Location

public interface GeomagLocationProvider {
    public fun get(location: Location): GeomagLocation
}
