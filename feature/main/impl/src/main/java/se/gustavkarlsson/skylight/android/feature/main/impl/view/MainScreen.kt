package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.activity.compose.LocalActivity
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceCatalog
import se.gustavkarlsson.skylight.android.core.scopedservice.getService
import se.gustavkarlsson.skylight.android.feature.main.MainScreen
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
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
import se.gustavkarlsson.skylight.android.core.common.createViewModelEntryPoint
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.MainViewModel
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.MainViewModelEntryPoint
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.core.permissions.Permission
import se.gustavkarlsson.skylight.android.core.permissions.PermissionRequester
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.core.scopedservice.LocalServiceTag
import se.gustavkarlsson.skylight.android.core.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.core.scopedservice.getOrRegisterService

private val VIEW_MODEL_ID = ServiceId("mainViewModel")

internal class MainScreenRenderer @Inject constructor(
    private val navigator: Navigator,
    private val serviceCatalog: ServiceCatalog,
) : ScreenRenderer<MainScreen> {

    private fun optionalViewModel() = serviceCatalog.getService<MainViewModel>(VIEW_MODEL_ID)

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
        val activity = LocalActivity.current as AppCompatActivity
        val viewModel = serviceCatalog.getOrRegisterService(VIEW_MODEL_ID, LocalServiceTag.current) {
            activity.createViewModelEntryPoint<MainViewModelEntryPoint>().mainViewModel
        }
        val state by viewModel.state.collectAsLifecycleAwareState()
        RefreshLocationPermission(activity)
        Content(
            state = state,
            onClickGrantLocationPermission = {
                requestPermission(activity, Permission.Location)
            },
            onClickGrantBackgroundLocationPermission = {
                requestPermission(activity, Permission.BackgroundLocation)
            },
            onClickOpenSettings = { openAppDetails(activity) },
            onClickTurnOffNotifications = { viewModel.onEvent(Event.TurnOffCurrentLocationNotifications) },
            onSettingsClicked = { navigator.goTo(SettingsScreen()) },
            onEvent = { event -> viewModel.onEvent(event) },
        )
    }

    @Composable
    private fun RefreshLocationPermission(activity: AppCompatActivity) {
        DisposableEffect(key1 = null) {
            val observer = object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    optionalViewModel()?.onEvent(Event.RefreshLocationPermission)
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
private fun PreviewContent() {
    Content(
        state = ViewState.Ready(
            appBar = AppBarState.PlaceSelected(TextRef.string("Some Place")),
            content = ContentState.PlaceSelected(
                chanceLevelText = TextRef.EMPTY,
                errorBannerData = null,
                notificationsButtonState = ToggleButtonState.Enabled(checked = false),
                factorItems = emptyList(),
                onNotificationClickedEvent = Event.Noop,
            ),
        ),
        onClickGrantLocationPermission = {},
        onClickGrantBackgroundLocationPermission = {},
        onClickOpenSettings = {},
        onClickTurnOffNotifications = {},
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
    onSettingsClicked: () -> Unit,
    onEvent: (Event) -> Unit,
) {
    ScreenBackground {
        when (state) {
            ViewState.Loading -> Unit
            is ViewState.Ready -> {
                Ready(
                    state = state,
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
