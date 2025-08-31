package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import android.content.Context
import android.os.Build
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Qualifier
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.CoreComponent
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.core.entities.Loading
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.state.ContinuouslySearchAction
import se.gustavkarlsson.skylight.android.feature.main.state.FinishLoadingAction
import se.gustavkarlsson.skylight.android.feature.main.state.LocationServiceStatusAction
import se.gustavkarlsson.skylight.android.feature.main.state.PermissionsAction
import se.gustavkarlsson.skylight.android.feature.main.state.Search
import se.gustavkarlsson.skylight.android.feature.main.state.SetCurrentTime
import se.gustavkarlsson.skylight.android.feature.main.state.State
import se.gustavkarlsson.skylight.android.feature.main.state.StreamCurrentLocationAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamCurrentLocationNameAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamPlacesAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamReportsLiveAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamSelectedPlaceAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamTriggerLevelsAction
import se.gustavkarlsson.skylight.android.lib.aurora.AuroraComponent
import se.gustavkarlsson.skylight.android.lib.darkness.DarknessComponent
import se.gustavkarlsson.skylight.android.lib.geocoder.GeocoderComponent
import se.gustavkarlsson.skylight.android.lib.geomaglocation.GeomagLocationComponent
import se.gustavkarlsson.skylight.android.lib.kpindex.KpIndexComponent
import se.gustavkarlsson.skylight.android.lib.location.LocationComponent
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionsComponent
import se.gustavkarlsson.skylight.android.lib.places.PlacesComponent
import se.gustavkarlsson.skylight.android.lib.reversegeocoder.ReverseGeocoderComponent
import se.gustavkarlsson.skylight.android.lib.settings.SettingsComponent
import se.gustavkarlsson.skylight.android.lib.time.Time
import se.gustavkarlsson.skylight.android.lib.time.TimeComponent
import se.gustavkarlsson.skylight.android.lib.ui.compose.SearchFieldState
import se.gustavkarlsson.skylight.android.lib.weather.WeatherComponent

@Component
@ViewModelScope
internal abstract class MainViewModelComponent(
    @Component val timeComponent: TimeComponent,
    @Component val coreComponent: CoreComponent,
    @Component val darknessComponent: DarknessComponent,
    @Component val kpIndexComponent: KpIndexComponent,
    @Component val geomagLocationComponent: GeomagLocationComponent,
    @Component val permissionsComponent: PermissionsComponent,
    @Component val weatherComponent: WeatherComponent,
    @Component val locationComponent: LocationComponent,
    @Component val auroraComponent: AuroraComponent,
    @Component val placesComponent: PlacesComponent,
    @Component val geocoderComponent: GeocoderComponent,
    @Component val reverseGeocoderComponent: ReverseGeocoderComponent,
    @Component val settingsComponent: SettingsComponent,
) {
    abstract val viewModel: MainViewModel

    @Provides
    @ViewModelScope
    internal fun provideSearchChannel(): Channel<SearchFieldState> = Channel(Channel.CONFLATED)

    @Provides
    internal fun provideSearchSendChannel(
        channel: Channel<SearchFieldState>,
    ): SendChannel<SearchFieldState> = channel

    @Provides
    internal fun provideSearchReceiveChannel(
        channel: Channel<SearchFieldState>,
    ): ReceiveChannel<SearchFieldState> = channel

    @Provides
    internal fun startActions(
        permissionsAction: PermissionsAction,
        locationServiceStatusAction: LocationServiceStatusAction,
        streamTriggerLevelsAction: StreamTriggerLevelsAction,
        streamSelectedPlaceAction: StreamSelectedPlaceAction,
        streamPlacesAction: StreamPlacesAction,
        streamCurrentLocationAction: StreamCurrentLocationAction,
        continuouslySearchAction: ContinuouslySearchAction,
        streamReportsAction: StreamReportsLiveAction,
        streamCurrentLocationNameAction: StreamCurrentLocationNameAction,
        finishLoadingAction: FinishLoadingAction,
        setCurrentTime: SetCurrentTime,
    ): List<Action<State>> = listOf(
        permissionsAction,
        locationServiceStatusAction,
        streamSelectedPlaceAction,
        streamPlacesAction,
        streamCurrentLocationAction,
        streamReportsAction,
        streamTriggerLevelsAction,
        continuouslySearchAction,
        streamCurrentLocationNameAction,
        finishLoadingAction,
        setCurrentTime,
    )

    @Provides
    internal fun initialState(
        permissionChecker: PermissionChecker,
        time: Time,
    ): State = State.Loading(
        permissions = permissionChecker.permissions.value,
        locationServiceStatus = null,
        currentLocation = Loading,
        currentLocationName = Loading,
        currentTime = time.now(),
        selectedTime = null,
        selectedPlace = null,
        selectedPlaceAuroraReport = Loading,
        selectedPlaceAuroraForecastReport = Loading,
        search = Search.Inactive,
        places = null,
        settings = null,
    )

    @Provides
    @BackgroundLocationName
    internal fun provideBackgroundLocationName(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.backgroundPermissionOptionLabel.toString()
        } else {
            context.getString(R.string.allow_all_the_time)
        }
    }

    @Provides
    @ViewModelScope
    internal fun store(
        initialState: State,
        startActions: List<@JvmSuppressWildcards Action<State>>,
    ): Store<State> = Store(initialState, startActions)

    companion object {
        fun build(): MainViewModelComponent = MainViewModelComponent::class.create(
            timeComponent = TimeComponent.instance,
            coreComponent = CoreComponent.instance,
            weatherComponent = WeatherComponent.instance,
            locationComponent = LocationComponent.instance,
            auroraComponent = AuroraComponent.instance,
            permissionsComponent = PermissionsComponent.instance,
            placesComponent = PlacesComponent.instance,
            darknessComponent = DarknessComponent.instance,
            kpIndexComponent = KpIndexComponent.instance,
            geomagLocationComponent = GeomagLocationComponent.instance,
            geocoderComponent = GeocoderComponent.instance,
            reverseGeocoderComponent = ReverseGeocoderComponent.instance,
            settingsComponent = SettingsComponent.instance,
        )
    }
}

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
internal annotation class BackgroundLocationName
