package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.AutoMirroredIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.Icons
import se.gustavkarlsson.skylight.android.core.ui.compose.SearchField
import se.gustavkarlsson.skylight.android.core.ui.compose.SearchFieldState
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.AppBarState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

@Preview
@Composable
private fun PreviewMainTopAppBar() {
    SkylightTheme {
        MainTopAppBar(
            state = AppBarState.Searching("I'm searchi"),
            onSettingsClicked = {},
            onEvent = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainTopAppBar(
    state: AppBarState,
    onSettingsClicked: () -> Unit,
    onEvent: (Event) -> Unit,
) {
    TopAppBar(
        navigationIcon = {
            val active = state is AppBarState.Searching
            BackHandler(enabled = active) {
                onEvent(Event.SearchChanged(SearchFieldState.Inactive))
            }
            IconButton(
                onClick = {
                    if (active) {
                        onEvent(Event.SearchChanged(SearchFieldState.Inactive))
                    } else {
                        onEvent(Event.SearchChanged(SearchFieldState.Active("")))
                    }
                },
            ) {
                Crossfade(targetState = active) { active ->
                    val imageVector = if (active) {
                        AutoMirroredIcons.ArrowBack
                    } else {
                        Icons.Search
                    }
                    Icon(
                        imageVector = imageVector,
                        contentDescription = null,
                    )
                }
            }
        },
        title = {
            SearchField(
                modifier = Modifier.fillMaxWidth(),
                state = state.toSearchFieldState(),
                inactiveText = textRef(textRef = (state as? AppBarState.PlaceSelected)?.title ?: TextRef.EMPTY),
                placeholderText = stringResource(id = R.string.place_search),
                textStyle = Typography.titleLarge,
                onStateChanged = { state -> onEvent(Event.SearchChanged(state)) },
            )
        },
        actions = {
            IconButton(onClick = onSettingsClicked) {
                Icon(Icons.Settings, contentDescription = stringResource(CoreR.string.settings))
            }
        },
    )
}

private fun AppBarState.toSearchFieldState(): SearchFieldState {
    return when (this) {
        is AppBarState.PlaceSelected -> SearchFieldState.Inactive
        is AppBarState.Searching -> SearchFieldState.Active(query)
    }
}
