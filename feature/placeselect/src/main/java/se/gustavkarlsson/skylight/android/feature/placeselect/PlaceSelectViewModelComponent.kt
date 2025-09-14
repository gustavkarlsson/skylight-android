package se.gustavkarlsson.skylight.android.feature.placeselect

import me.tatarka.inject.annotations.Component
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.lib.location.LocationComponent
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationComponent
import se.gustavkarlsson.skylight.android.lib.places.PlacesComponent
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocoderComponent
import se.gustavkarlsson.skylight.android.lib.settings.SettingsComponent

@Component
@ViewModelScope
internal abstract class PlaceSelectViewModelComponent(
    @Component val placesComponent: PlacesComponent,
    @Component val reverseGeocoderComponent: ReverseGeocoderComponent,
    @Component val locationComponent: LocationComponent,
    @Component val settingsComponent: SettingsComponent,
    @Component val navigationComponent: NavigationComponent,
) {
    abstract val viewModel: PlaceSelectViewModel

    companion object {
        fun build(): PlaceSelectViewModelComponent = PlaceSelectViewModelComponent::class.create(
            placesComponent = PlacesComponent.instance,
            reverseGeocoderComponent = ReverseGeocoderComponent.instance,
            locationComponent = LocationComponent.instance,
            settingsComponent = SettingsComponent.instance,
            navigationComponent = NavigationComponent.instance,
        )
    }
}
