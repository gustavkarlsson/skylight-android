package se.gustavkarlsson.skylight.android.feature.main.viewmodel

import android.content.Context
import android.os.Build
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import se.gustavkarlsson.conveyor.Action
import se.gustavkarlsson.conveyor.Store
import se.gustavkarlsson.skylight.android.core.ScreenViewModelComponent
import se.gustavkarlsson.skylight.android.core.ViewModelScope
import se.gustavkarlsson.skylight.android.core.entities.Loading
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.state.ContinuouslySearchAction
import se.gustavkarlsson.skylight.android.feature.main.state.FinishLoadingAction
import se.gustavkarlsson.skylight.android.feature.main.state.LocationServiceStatusAction
import se.gustavkarlsson.skylight.android.feature.main.state.PermissionsAction
import se.gustavkarlsson.skylight.android.feature.main.state.Search
import se.gustavkarlsson.skylight.android.feature.main.state.State
import se.gustavkarlsson.skylight.android.feature.main.state.StreamCurrentLocationAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamCurrentLocationNameAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamPlacesAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamReportsLiveAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamSelectedPlaceAction
import se.gustavkarlsson.skylight.android.feature.main.state.StreamTriggerLevelsAction
import se.gustavkarlsson.skylight.android.lib.aurora.LoadableAuroraReport
import se.gustavkarlsson.skylight.android.lib.permissions.PermissionChecker
import se.gustavkarlsson.skylight.android.lib.ui.compose.SearchFieldState
import javax.inject.Qualifier

@Module
@InstallIn(ScreenViewModelComponent::class)
internal object MainViewModelModule {
    @Provides
    @ViewModelScope
    fun provideSearchChannel(): Channel<SearchFieldState> = Channel(Channel.CONFLATED)

    @Provides
    fun provideSearchSendChannel(
        channel: Channel<SearchFieldState>,
    ): SendChannel<SearchFieldState> = channel

    @Provides
    fun provideSearchReceiveChannel(
        channel: Channel<SearchFieldState>,
    ): ReceiveChannel<SearchFieldState> = channel

    @Provides
    fun startActions(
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
    )

    @Provides
    fun initialState(
        permissionChecker: PermissionChecker,
    ): State = State.Loading(
        permissions = permissionChecker.permissions.value,
        locationServiceStatus = null,
        currentLocation = Loading,
        currentLocationName = Loading,
        selectedPlace = null,
        selectedAuroraReport = LoadableAuroraReport.LOADING,
        search = Search.Inactive,
        places = null,
        settings = null,
    )

    @Provides
    @BackgroundLocationName
    fun provideBackgroundLocationName(@ApplicationContext context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.backgroundPermissionOptionLabel.toString()
        } else {
            context.getString(R.string.allow_all_the_time)
        }
    }

    @Provides
    @ViewModelScope
    fun store(
        initialState: State,
        startActions: List<@JvmSuppressWildcards Action<State>>,
    ): Store<State> = Store(initialState, startActions)
}

@EntryPoint
@InstallIn(ScreenViewModelComponent::class)
internal interface MainViewModelEntryPoint {
    val mainViewModel: MainViewModel
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class BackgroundLocationName
