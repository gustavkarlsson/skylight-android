package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.LargeDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.SearchFieldState
import se.gustavkarlsson.skylight.android.core.R as CoreR

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Ready(
    state: ViewState.Ready,
    onSettingsClicked: () -> Unit,
    onEvent: (Event) -> Unit,
    onClickGrantLocationPermission: () -> Unit,
    onClickOpenSettings: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        topBar = {
            TopAppBar(
                state = state.appBar,
                onSettingsClicked = onSettingsClicked,
                onEvent = onEvent,
            )
        },
    ) { paddingValues ->
        when (val content = state.content) {
            ContentState.PlaceVisible.Loading -> {
                // FIXME loading state
            }

            ContentState.PlaceVisible.Retry -> {
                // FIXME retry state
            }

            is ContentState.PlaceVisible.Success -> {
                Success(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    state = content,
                    onEvent = onEvent,
                )
            }

            is ContentState.Searching -> {
                SearchResults(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    state = content,
                    onEvent = onEvent,
                )
            }

            is ContentState.RequiresLocationPermission.UseDialog -> {
                LargeDialog(
                    modifier = Modifier.padding(paddingValues),
                    image = { LocationIcon() },
                    title = {
                        Text(text = stringResource(R.string.location_permission_title))
                    },
                    body = {
                        Text(text = stringResource(R.string.location_permission_message))
                    },
                    actions = {
                        ExtendedFloatingActionButton(onClick = onClickGrantLocationPermission) {
                            Text(text = stringResource(R.string.grant_permission))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { onEvent(Event.SearchChanged(SearchFieldState.Active(""))) },
                        ) {
                            Text(text = stringResource(R.string.location_permission_select_manually))
                        }
                    },
                )
            }

            is ContentState.RequiresLocationPermission.UseAppSettings -> {
                LargeDialog(
                    modifier = Modifier.padding(paddingValues),
                    image = { LocationIcon() },
                    title = {
                        Text(text = stringResource(R.string.location_permission_denied_forever_title))
                    },
                    body = {
                        Text(text = stringResource(R.string.location_permission_denied_forever_message))
                    },
                    actions = {
                        ExtendedFloatingActionButton(onClick = onClickOpenSettings) {
                            Text(text = stringResource(R.string.open_settings))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { onEvent(Event.SearchChanged(SearchFieldState.Active(""))) },
                        ) {
                            Text(text = stringResource(R.string.location_permission_select_manually))
                        }
                    },
                )
            }

            is ContentState.RequiresLocationService -> {
                val activity = requireNotNull(LocalActivity.current)
                LargeDialog(
                    modifier = Modifier.padding(paddingValues),
                    image = { LocationIcon() },
                    title = {
                        Text(text = stringResource(R.string.location_service_disabled_title))
                    },
                    body = {
                        Text(text = stringResource(R.string.location_service_disabled_message))
                    },
                    actions = {
                        ExtendedFloatingActionButton(onClick = { onEvent(Event.ResolveLocationSettings(activity)) }) {
                            Text(text = stringResource(CoreR.string.enable))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(
                            onClick = { onEvent(Event.SearchChanged(SearchFieldState.Active(""))) },
                        ) {
                            Text(text = stringResource(R.string.location_permission_select_manually))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun LocationIcon() {
    Icon(
        modifier = Modifier
            .widthIn(max = 500.dp)
            .fillMaxWidth(0.3f),
        imageVector = Icons.LocationOn,
        contentDescription = null,
        tint = Colors.onBackground,
    )
}
