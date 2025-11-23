package se.gustavkarlsson.skylight.android.feature.main.state

import arrow.core.NonEmptyList
import se.gustavkarlsson.skylight.android.core.entities.Loadable
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraForecastReport
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraReport
import se.gustavkarlsson.skylight.android.lib.location.LocationResult
import se.gustavkarlsson.skylight.android.lib.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.lib.permissions.Permissions
import se.gustavkarlsson.skylight.android.lib.places.Place
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocodingResult
import se.gustavkarlsson.skylight.android.lib.settings.Settings
import kotlin.time.Instant

internal sealed interface State {
    val permissions: Permissions
    val locationServiceStatus: LocationServiceStatus?
    val currentLocation: Loadable<LocationResult>
    val currentLocationName: Loadable<ReverseGeocodingResult>
    val selectedPlaceAuroraReport: Loadable<AuroraReport>
    val selectedPlaceAuroraForecastReport: Loadable<AuroraForecastReport>
    val currentTime: Instant
    val selectedTime: Instant?
    val selectedPlace: Place?
    val places: NonEmptyList<Place>?
    val settings: Settings?

    data class Loading(
        override val permissions: Permissions,
        override val locationServiceStatus: LocationServiceStatus?,
        override val currentLocation: Loadable<LocationResult>,
        override val currentLocationName: Loadable<ReverseGeocodingResult>,
        override val currentTime: Instant,
        override val selectedTime: Instant?,
        override val selectedPlace: Place?,
        override val selectedPlaceAuroraReport: Loadable<AuroraReport>,
        override val selectedPlaceAuroraForecastReport: Loadable<AuroraForecastReport>,
        override val places: NonEmptyList<Place>?,
        override val settings: Settings?,
    ) : State

    data class Ready(
        override val permissions: Permissions,
        override val locationServiceStatus: LocationServiceStatus,
        override val currentLocation: Loadable<LocationResult>,
        override val currentLocationName: Loadable<ReverseGeocodingResult>,
        override val currentTime: Instant,
        override val selectedTime: Instant?,
        override val selectedPlace: Place,
        override val selectedPlaceAuroraReport: Loadable<AuroraReport>,
        override val selectedPlaceAuroraForecastReport: Loadable<AuroraForecastReport>,
        override val places: NonEmptyList<Place>,
        override val settings: Settings,
    ) : State
}
