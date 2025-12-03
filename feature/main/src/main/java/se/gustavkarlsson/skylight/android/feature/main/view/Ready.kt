package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.IconsMirrored
import se.gustavkarlsson.skylight.android.core.R as CoreR

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Ready(
    state: ViewState.Ready,
    onEvent: (Event) -> Unit,
    onClickGrantLocationPermission: () -> Unit,
    onClickOpenSettings: () -> Unit,
) {
    FullScreenScaffold {
        Scaffold(
            // FIXME Remove this scaffold
            // FIXME Align with other top bars
            topBar = {
                val onBack = if (LocalInspectionMode.current) {
                    {}
                } else {
                    navigator::closeScreen
                }
                IconButton(
                    modifier = Modifier.safeDrawingPadding(),
                    onClick = onBack,
                ) {
                    Icon(IconsMirrored.ArrowBack, contentDescription = null)
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            ),
        ) { paddingValues ->
            when (state) {
                ViewState.Ready.PlaceVisible.Loading -> {
                    // FIXME loading state
                }

                ViewState.Ready.PlaceVisible.Retry -> {
                    // FIXME retry state
                }

                is ViewState.Ready.PlaceVisible.Success -> {
                    Success(
                        modifier = Modifier.padding(paddingValues),
                        state = state,
                        onEvent = onEvent,
                    )
                }

                is ViewState.Ready.RequiresLocationPermission.UseDialog -> {
                    FullScreenDialog(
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
                                onClick = { /* FIXME navigate back to place selection */ },
                            ) {
                                Text(text = stringResource(R.string.location_permission_select_manually))
                            }
                        },
                    )
                }

                is ViewState.Ready.RequiresLocationPermission.UseAppSettings -> {
                    FullScreenDialog(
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
                                onClick = { /* FIXME navigate back to place selection */ },
                            ) {
                                Text(text = stringResource(R.string.location_permission_select_manually))
                            }
                        },
                    )
                }

                is ViewState.Ready.RequiresLocationService -> {
                    val activity = requireNotNull(LocalActivity.current)
                    FullScreenDialog(
                        modifier = Modifier.padding(paddingValues),
                        image = { LocationIcon() },
                        title = {
                            Text(text = stringResource(R.string.location_service_disabled_title))
                        },
                        body = {
                            Text(text = stringResource(R.string.location_service_disabled_message))
                        },
                        actions = {
                            ExtendedFloatingActionButton(
                                onClick = { onEvent(Event.ResolveLocationSettings(activity)) },
                            ) {
                                Text(text = stringResource(CoreR.string.enable))
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            TextButton(
                                onClick = { /* FIXME navigate back to place selection */ },
                            ) {
                                Text(text = stringResource(R.string.location_permission_select_manually))
                            }
                        },
                    )
                }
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
