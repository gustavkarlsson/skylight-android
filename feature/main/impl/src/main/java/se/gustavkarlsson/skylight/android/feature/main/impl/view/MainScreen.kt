package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.activity.compose.LocalActivity
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.main.MainScreen

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.ioki.textref.TextRef
import kotlinx.coroutines.launch
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorDetailsState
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

internal class MainScreenRenderer @Inject constructor() : ScreenRenderer<MainScreen> {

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
            onClickGrantBackgroundLocationPermission = { requestPermission(activity, Permission.BackgroundLocation) },
            onClickOpenSettings = { openAppDetails(activity) },
        )
    }

    @Composable
    private fun RefreshLocationPermission(activity: FragmentActivity, viewModel: MainViewModel) {
        DisposableEffect(activity, viewModel) {
            val observer = object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    viewModel.onRefreshLocationPermission()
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
@PreviewScreenSizes
private fun PreviewReadyPlaceSelected() = PreviewReady(
    ContentState.PlaceSelected(
        chanceText = TextRef.EMPTY,
        score = null,
        timeText = TextRef.string("Right now"),
        errorBannerData = null,
        notificationsButtonState = ToggleButtonState.Enabled(checked = false),
        factorItems = PreviewFactorItems.typical,
        factorDetails = FactorDetailsState(limitingFactor = null, openFactor = null),
        timeSlider = PreviewTimeSliderState,
        onNotificationClicked = {},
        onSelectFactor = {},
        onCloseFactorDetails = {},
    ),
)

@Composable
@PreviewScreenSizes
private fun PreviewReadyLocationPermissionDialog() = PreviewReady(
    ContentState.RequiresLocationPermission.UseDialog,
)

@Composable
@PreviewScreenSizes
private fun PreviewReadyLocationPermissionAppSettings() = PreviewReady(
    ContentState.RequiresLocationPermission.UseAppSettings,
)

@Composable
@PreviewScreenSizes
private fun PreviewReadyLocationService() = PreviewReady(
    ContentState.RequiresLocationService,
)

@Composable
@PreviewScreenSizes
private fun PreviewBackgroundLocationPermissionDialog() = SkylightPreview {
    Content(
        state = ViewState.RequiresBackgroundLocationPermission.UseDialog(
            description = TextRef.string("Allow Skylight to notify you while the app is closed."),
            onTurnOffNotifications = {},
        ),
        onClickGrantBackgroundLocationPermission = {},
        onClickOpenSettings = {},
    )
}

@Composable
@PreviewScreenSizes
private fun PreviewBackgroundLocationPermissionAppSettings() = SkylightPreview {
    Content(
        state = ViewState.RequiresBackgroundLocationPermission.UseAppSettings(
            description = TextRef.string("Allow Skylight to notify you while the app is closed."),
            onTurnOffNotifications = {},
        ),
        onClickGrantBackgroundLocationPermission = {},
        onClickOpenSettings = {},
    )
}

@Composable
private fun PreviewReady(content: ContentState) = SkylightPreview {
    Content(
        state = ViewState.Ready(
            appBar = AppBarState(TextRef.string("Some Place")),
            content = content,
            onOpenPlaceSelect = {},
            onRequestLocationPermission = {},
            onResolveLocationSettings = {},
        ),
        onClickGrantBackgroundLocationPermission = {},
        onClickOpenSettings = {},
    )
}

@Composable
private fun Content(
    state: ViewState,
    onClickGrantBackgroundLocationPermission: () -> Unit,
    onClickOpenSettings: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(Colors.background)) {
        when (state) {
            ViewState.Loading -> Unit
            is ViewState.Ready -> {
                Ready(
                    state = state,
                    onClickOpenSettings = onClickOpenSettings,
                )
            }

            is ViewState.RequiresBackgroundLocationPermission.UseDialog -> {
                RequiresBackgroundLocationPermissionUseDialog(
                    description = state.description,
                    onClickGrantBackgroundLocationPermission = onClickGrantBackgroundLocationPermission,
                    onClickTurnOffNotifications = state.onTurnOffNotifications,
                )
            }

            is ViewState.RequiresBackgroundLocationPermission.UseAppSettings -> {
                RequiresBackgroundLocationPermissionUseAppSettings(
                    description = state.description,
                    onClickOpenSettings = onClickOpenSettings,
                    onClickTurnOffNotifications = state.onTurnOffNotifications,
                )
            }
        }
    }
}
