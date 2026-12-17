package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState

@PreviewScreenSizes
@Composable
private fun PreviewMainTopAppBar() {
    SkylightPreview {
        MainTopAppBar(
            state = AppBarState(TextRef.string("Kiruna")),
            notificationsButtonState = ToggleButtonState.Enabled(checked = false),
            onNotificationClicked = {},
            onPlacesClicked = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainTopAppBar(
    state: AppBarState,
    notificationsButtonState: ToggleButtonState?,
    onNotificationClicked: () -> Unit,
    onPlacesClicked: () -> Unit,
) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Colors.material.surfaceContainerHigh)
                    .clickable(onClick = onPlacesClicked),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(SkylightIcons.List),
                        contentDescription = stringResource(R.string.places),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = textRef(state.title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (notificationsButtonState != null) {
                    NotificationsButton(
                        state = notificationsButtonState,
                        onClick = onNotificationClicked,
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
        },
    )
}

@Composable
private fun NotificationsButton(
    state: ToggleButtonState,
    onClick: () -> Unit,
) {
    AnimatedVisibility(visible = state.visible) {
        IconToggleButton(
            checked = state.checked,
            onCheckedChange = { onClick() },
        ) {
            val icon = if (state.checked) {
                SkylightIcons.NotificationsFilled
            } else {
                SkylightIcons.Notifications
            }
            Icon(painterResource(icon), tint = Colors.primary, contentDescription = null)
        }
    }
}
