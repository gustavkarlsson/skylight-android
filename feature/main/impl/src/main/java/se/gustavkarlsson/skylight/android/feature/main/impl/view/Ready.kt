package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialogActions
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialogIcon
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

@Composable
internal fun Ready(
    state: ViewState.Ready,
    onPlacesClicked: () -> Unit,
    onEvent: (Event) -> Unit,
    onClickGrantLocationPermission: () -> Unit,
    onClickOpenSettings: () -> Unit,
) {
    Scaffold(
        // Insets are handled by the top app bar and the content
        contentWindowInsets = WindowInsets(0),
        topBar = {
            val placeSelected = state.content as? ContentState.PlaceSelected
            MainTopAppBar(
                state = state.appBar,
                notificationsButtonState = placeSelected?.notificationsButtonState,
                onNotificationClicked = { placeSelected?.let { onEvent(it.onNotificationClickedEvent) } },
                onPlacesClicked = onPlacesClicked,
            )
        },
    ) { paddingValues ->
        when (val content = state.content) {
            is ContentState.PlaceSelected -> {
                SelectedPlace(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .windowInsetsPadding(
                            // The top app bar handles the top
                            WindowInsets.systemBars.union(WindowInsets.displayCutout)
                                .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        ),
                    state = content,
                    onEvent = onEvent,
                )
            }
            is ContentState.RequiresLocationPermission.UseDialog -> {
                FullScreenDialog(
                    modifier = Modifier.consumeWindowInsets(paddingValues),
                    contentPadding = paddingValues,
                    image = { FullScreenDialogIcon(SkylightIcons.LocationOn) },
                    title = { Text(stringResource(R.string.location_permission_title)) },
                    body = { Text(stringResource(R.string.location_permission_message)) },
                    actions = {
                        FullScreenDialogActions(
                            primaryText = stringResource(R.string.grant_permission),
                            onPrimaryClick = onClickGrantLocationPermission,
                            secondaryText = stringResource(R.string.location_permission_select_manually),
                            onSecondaryClick = onPlacesClicked,
                        )
                    },
                )
            }
            is ContentState.RequiresLocationPermission.UseAppSettings -> {
                FullScreenDialog(
                    modifier = Modifier.consumeWindowInsets(paddingValues),
                    contentPadding = paddingValues,
                    image = { FullScreenDialogIcon(SkylightIcons.LocationOn) },
                    title = { Text(stringResource(R.string.location_permission_denied_forever_title)) },
                    body = { Text(stringResource(R.string.location_permission_denied_forever_message)) },
                    actions = {
                        FullScreenDialogActions(
                            primaryText = stringResource(R.string.open_settings),
                            onPrimaryClick = onClickOpenSettings,
                            secondaryText = stringResource(R.string.location_permission_select_manually),
                            onSecondaryClick = onPlacesClicked,
                        )
                    },
                )
            }
            is ContentState.RequiresLocationService -> {
                val activity = requireNotNull(LocalActivity.current)
                FullScreenDialog(
                    modifier = Modifier.consumeWindowInsets(paddingValues),
                    contentPadding = paddingValues,
                    image = { FullScreenDialogIcon(SkylightIcons.LocationOn) },
                    title = { Text(stringResource(R.string.location_service_disabled_title)) },
                    body = { Text(stringResource(R.string.location_service_disabled_message)) },
                    actions = {
                        FullScreenDialogActions(
                            primaryText = stringResource(CoreR.string.enable),
                            onPrimaryClick = { onEvent(Event.ResolveLocationSettings(activity)) },
                            secondaryText = stringResource(R.string.location_permission_select_manually),
                            onSecondaryClick = onPlacesClicked,
                        )
                    },
                )
            }
        }
    }
}

