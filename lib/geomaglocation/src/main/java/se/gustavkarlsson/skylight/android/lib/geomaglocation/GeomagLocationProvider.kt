package se.gustavkarlsson.skylight.android.lib.geomaglocation

import se.gustavkarlsson.skylight.android.lib.location.Location

public interface GeomagLocationProvider {
    public fun get(location: Location): GeomagLocation
}
