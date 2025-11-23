package se.gustavkarlsson.skylight.android.feature.placesearch

import me.tatarka.inject.annotations.Component
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.lib.geocoder.GeocoderComponent
import se.gustavkarlsson.skylight.android.lib.location.LocationComponent
import se.gustavkarlsson.skylight.android.lib.navigation.NavigationComponent
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionsComponent
import se.gustavkarlsson.skylight.android.lib.places.PlacesComponent
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocoderComponent

@Component
@ViewModelScope
internal abstract class PlaceSearchViewModelComponent(
    @Component val placesComponent: PlacesComponent,
    @Component val reverseGeocoderComponent: ReverseGeocoderComponent,
    @Component val geocoderComponent: GeocoderComponent,
    @Component val permissionsComponent: PermissionsComponent,
    @Component val locationComponent: LocationComponent,
    @Component val navigationComponent: NavigationComponent,
) {
    abstract val viewModel: PlaceSearchViewModel

    companion object {
        fun build(): PlaceSearchViewModelComponent = PlaceSearchViewModelComponent::class.create(
            placesComponent = PlacesComponent.instance,
            reverseGeocoderComponent = ReverseGeocoderComponent.instance,
            geocoderComponent = GeocoderComponent.instance,
            permissionsComponent = PermissionsComponent.instance,
            locationComponent = LocationComponent.instance,
            navigationComponent = NavigationComponent.instance,
        )
    }
}
