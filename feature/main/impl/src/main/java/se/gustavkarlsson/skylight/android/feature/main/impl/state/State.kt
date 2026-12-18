package se.gustavkarlsson.skylight.android.feature.main.impl.state

import arrow.core.NonEmptyList
import se.gustavkarlsson.skylight.android.core.common.entities.Loadable
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraForecastReport
import se.gustavkarlsson.skylight.android.service.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.core.location.LocationResult
import se.gustavkarlsson.skylight.android.core.location.LocationServiceStatus
import se.gustavkarlsson.skylight.android.core.permissions.Permissions
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.reversegeocoder.ReverseGeocodingResult
import se.gustavkarlsson.skylight.android.service.settings.Settings
import kotlin.time.Instant

internal sealed interface State {
    val permissions: Permissions
    val locationServiceStatus: LocationServiceStatus?
    val currentLocation: Loadable<LocationResult>
    val currentLocationName: Loadable<ReverseGeocodingResult>
    val selectedAuroraReport: LoadableAuroraReport

    /**
     * Null until there is a location for the selected place.
     */
    val selectedForecastReport: LoadableAuroraForecastReport?

    /**
     * The time to show the score for, or null for now.
     */
    val selectedTime: Instant?

    /**
     * The current time, kept up to date by [StreamNowAction].
     */
    val now: Instant

    /**
     * The factor the user has picked to know more about, or null if none.
     */
    val selectedFactor: Factor?
    val selectedPlace: Place?
    val places: NonEmptyList<Place>?
    val settings: Settings?

    data class Loading(
        override val permissions: Permissions,
        override val locationServiceStatus: LocationServiceStatus?,
        override val currentLocation: Loadable<LocationResult>,
        override val currentLocationName: Loadable<ReverseGeocodingResult>,
        override val selectedPlace: Place?,
        override val selectedAuroraReport: LoadableAuroraReport,
        override val selectedForecastReport: LoadableAuroraForecastReport?,
        override val selectedTime: Instant?,
        override val now: Instant,
        override val selectedFactor: Factor?,
        override val places: NonEmptyList<Place>?,
        override val settings: Settings?,
    ) : State

    data class Ready(
        override val permissions: Permissions,
        override val locationServiceStatus: LocationServiceStatus,
        override val currentLocation: Loadable<LocationResult>,
        override val currentLocationName: Loadable<ReverseGeocodingResult>,
        override val selectedPlace: Place,
        override val selectedAuroraReport: LoadableAuroraReport,
        override val selectedForecastReport: LoadableAuroraForecastReport?,
        override val selectedTime: Instant?,
        override val now: Instant,
        override val selectedFactor: Factor?,
        override val places: NonEmptyList<Place>,
        override val settings: Settings,
    ) : State
}
