package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import me.tatarka.inject.annotations.Inject
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.logging.logError
import se.gustavkarlsson.skylight.android.feature.main.state.SetSelectedTime
import se.gustavkarlsson.skylight.android.feature.main.state.State
import se.gustavkarlsson.skylight.android.lib.location.LocationSettingsResolver
import se.gustavkarlsson.skylight.android.lib.location.Resolution
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.lib.places.PlaceId
import se.gustavkarlsson.skylight.android.lib.settings.SettingsRepository

@Inject
internal class EventHandler(
    private val store: Store<State>,
    private val settingsRepository: SettingsRepository,
    private val permissionChecker: PermissionChecker,
    private val locationSettingsResolver: LocationSettingsResolver,
) {

    suspend fun onEvent(event: Event) {
        when (event) {
            is Event.SetNotifications -> {
                settingsRepository.setPlaceNotification(event.place.id, event.enabled)
            }

            is Event.ResolveLocationSettings -> {
                val resolution = locationSettingsResolver.resolve(event.activity)
                if (resolution != Resolution.Offered) {
                    logError { "Could not offer location settings resolution" }
                }
            }

            Event.RefreshLocationPermission -> {
                permissionChecker.refresh()
            }

            Event.TurnOffCurrentLocationNotifications -> {
                settingsRepository.setPlaceNotification(PlaceId.Current, false)
            }

            is Event.SelectTime -> {
                store.issue(SetSelectedTime(event.time))
            }

            Event.Noop -> Unit
        }
    }
}
