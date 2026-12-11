package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.material3.Text
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialogActions
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialogIcon
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.core.ui.compose.Icons
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef

@Composable
internal fun RequiresBackgroundLocationPermissionUseDialog(
    description: TextRef,
    onClickGrantBackgroundLocationPermission: () -> Unit,
    onClickTurnOffNotifications: () -> Unit,
) {
    FullScreenDialog(
        image = { FullScreenDialogIcon(Icons.MyLocation) },
        title = { Text(stringResource(R.string.background_location_permission_required_title)) },
        body = { Text(textRef(description)) },
        actions = {
            FullScreenDialogActions(
                primaryText = stringResource(R.string.grant_permission),
                onPrimaryClick = onClickGrantBackgroundLocationPermission,
                secondaryText = stringResource(R.string.turn_off_notifications_instead),
                onSecondaryClick = onClickTurnOffNotifications,
            )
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
        image = { FullScreenDialogIcon(Icons.MyLocation) },
        title = { Text(stringResource(R.string.location_permission_denied_forever_title)) },
        body = { Text(textRef(description)) },
        actions = {
            FullScreenDialogActions(
                primaryText = stringResource(R.string.open_settings),
                onPrimaryClick = onClickOpenSettings,
                secondaryText = stringResource(R.string.turn_off_notifications_instead),
                onSecondaryClick = onClickTurnOffNotifications,
            )
        },
    )
}
