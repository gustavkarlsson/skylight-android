package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.R
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef

@Composable
internal fun RequiresBackgroundLocationPermissionUseDialog(
    description: TextRef,
    onClickGrantBackgroundLocationPermission: () -> Unit,
    onClickTurnOffNotifications: () -> Unit,
) {
    FullScreenDialog(
        modifier = Modifier,
        image = {
            Icon(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.3f),
                imageVector = Icons.MyLocation,
                contentDescription = null,
                tint = Colors.onBackground,
            )
        },
        title = {
            Text(text = stringResource(R.string.background_location_permission_required_title))
        },
        body = {
            Text(text = textRef(description))
        },
        actions = {
            ExtendedFloatingActionButton(onClick = onClickGrantBackgroundLocationPermission) {
                Text(text = stringResource(R.string.grant_permission))
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onClickTurnOffNotifications,
            ) {
                Text(text = stringResource(R.string.turn_off_notifications_instead))
            }
        },
    )
}

@Composable
internal fun RequiresBackgroundLocationPermissionUseAppSettings(
    description: TextRef,
    onClickOpenSettings: () -> Unit,
    onClickTurnOffNotifications: () -> Unit,
) {
    FullScreenDialog(
        modifier = Modifier,
        image = {
            Icon(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth(0.3f),
                imageVector = Icons.MyLocation,
                contentDescription = null,
                tint = Colors.onBackground,
            )
        },
        title = {
            Text(text = stringResource(R.string.location_permission_denied_forever_title))
        },
        body = {
            Text(text = textRef(description))
        },
        actions = {
            ExtendedFloatingActionButton(onClick = onClickOpenSettings) {
                Text(text = stringResource(R.string.open_settings))
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onClickTurnOffNotifications,
            ) {
                Text(text = stringResource(R.string.turn_off_notifications_instead))
            }
        },
    )
}
