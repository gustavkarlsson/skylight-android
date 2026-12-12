package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.activity.compose.LocalActivity
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.main.MainScreen
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.ioki.textref.TextRef
import kotlinx.coroutines.launch
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorSheetState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.MainViewModel
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.PermissionRequester
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState

internal class MainScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<MainScreen> {

    private fun openAppDetails(activity: Activity) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.setPackage(activity.packageName)
        intent.data = Uri.fromParts("package", activity.packageName, null)
        activity.startActivity(intent)
    }

    private fun requestPermission(activity: FragmentActivity, permission: Permission) {
        activity.lifecycleScope.launch {
            EntryPointAccessors.fromApplication<MainScreenEntryPoint>(activity).permissionRequester
                .request(activity, permission)
        }
    }

    @Composable
    override fun Content(screen: MainScreen) {
        val activity = LocalActivity.current as FragmentActivity
        val viewModel = hiltViewModel<MainViewModel>()
        val state by viewModel.state.collectAsLifecycleAwareState()
        RefreshLocationPermission(activity, viewModel)
        Content(
            state = state,
            onClickGrantLocationPermission = {
                viewModel.onEvent(Event.RequestLocationPermission(activity))
            },
            onClickGrantBackgroundLocationPermission = {
                requestPermission(activity, Permission.BackgroundLocation)
            },
            onClickOpenSettings = { openAppDetails(activity) },
            onClickTurnOffNotifications = { viewModel.onEvent(Event.TurnOffCurrentLocationNotifications) },
            onPlacesClicked = { navigator.goTo(PlaceSelectScreen()) },
            onSettingsClicked = { navigator.goTo(SettingsScreen()) },
            onEvent = { event -> viewModel.onEvent(event) },
        )
    }

    @Composable
    private fun RefreshLocationPermission(activity: FragmentActivity, viewModel: MainViewModel) {
        DisposableEffect(activity, viewModel) {
            val observer = object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    viewModel.onEvent(Event.RefreshLocationPermission)
                }
            }
            activity.lifecycle.addObserver(observer)
            onDispose {
                activity.lifecycle.removeObserver(observer)
            }
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface MainScreenEntryPoint {
    val permissionRequester: PermissionRequester
}

@Composable
@Preview
private fun PreviewContent() = SkylightTheme {
    Content(
        state = ViewState.Ready(
            appBar = AppBarState(TextRef.string("Some Place")),
            content = ContentState.PlaceSelected(
                chanceLevelText = TextRef.EMPTY,
                errorBannerData = null,
                notificationsButtonState = ToggleButtonState.Enabled(checked = false),
                factorItems = PreviewFactorItems.typical,
                factorSheet = FactorSheetState(limitingFactor = null, openFactor = null),
                timeSlider = null,
                onNotificationClickedEvent = Event.Noop,
            ),
        ),
        onClickGrantLocationPermission = {},
        onClickGrantBackgroundLocationPermission = {},
        onClickOpenSettings = {},
        onClickTurnOffNotifications = {},
        onPlacesClicked = {},
        onSettingsClicked = {},
        onEvent = {},
    )
}

@Composable
private fun Content(
    state: ViewState,
    onClickGrantLocationPermission: () -> Unit,
    onClickGrantBackgroundLocationPermission: () -> Unit,
    onClickOpenSettings: () -> Unit,
    onClickTurnOffNotifications: () -> Unit,
    onPlacesClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onEvent: (Event) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(Colors.background)) {
        when (state) {
            ViewState.Loading -> Unit
            is ViewState.Ready -> {
                Ready(
                    state = state,
                    onPlacesClicked = onPlacesClicked,
                    onSettingsClicked = onSettingsClicked,
                    onEvent = onEvent,
                    onClickGrantLocationPermission = onClickGrantLocationPermission,
                    onClickOpenSettings = onClickOpenSettings,
                )
            }

            is ViewState.RequiresBackgroundLocationPermission.UseDialog -> {
                RequiresBackgroundLocationPermissionUseDialog(
                    description = state.description,
                    onClickGrantBackgroundLocationPermission = onClickGrantBackgroundLocationPermission,
                    onClickTurnOffNotifications = onClickTurnOffNotifications,
                )
            }

            is ViewState.RequiresBackgroundLocationPermission.UseAppSettings -> {
                RequiresBackgroundLocationPermissionUseAppSettings(
                    description = state.description,
                    onClickOpenSettings = onClickOpenSettings,
                    onClickTurnOffNotifications = onClickTurnOffNotifications,
                )
            }
        }
    }
}
