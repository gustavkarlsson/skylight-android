package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

@Preview
@Composable
private fun PreviewMainTopAppBar() {
    SkylightTheme {
        MainTopAppBar(
            state = AppBarState(TextRef.string("Kiruna")),
            onPlacesClicked = {},
            onSettingsClicked = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainTopAppBar(
    state: AppBarState,
    onPlacesClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onPlacesClicked) {
                Icon(
                    painter = painterResource(SkylightIcons.List),
                    contentDescription = stringResource(R.string.places),
                )
            }
        },
        title = {
            Text(
                modifier = Modifier.clickable(onClick = onPlacesClicked),
                text = textRef(state.title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            IconButton(onClick = onSettingsClicked) {
                Icon(painterResource(SkylightIcons.Settings), contentDescription = stringResource(CoreR.string.settings))
            }
        },
    )
}
