package se.gustavkarlsson.skylight.android.feature.placeselect

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.navigation.screens
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.lib.ui.compose.Typography
import se.gustavkarlsson.skylight.android.lib.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.R as CoreR

private val VIEW_MODEL_ID = ServiceId("placeSelectViewModel")

@Parcelize
object PlaceSelectScreen : Screen {

    @IgnoredOnParcel
    override val type: Screen.Type = Screen.Type.PlaceSelect

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODEL_ID, tag) {
            PlaceSelectViewModelComponent.build().viewModel
        }
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(state = state, onSettingsClicked = { navigator.goTo(screens.settings) })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Content(state: ViewState, onSettingsClicked: () -> Unit) {
    FullScreenScaffold {
        Scaffold( // FIXME Remove this scaffold
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            ),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    title = {
                        Text("Places") // FIXME don't hardcode
                    },
                    actions = {
                        IconButton(onClick = onSettingsClicked) {
                            Icon(Icons.Settings, contentDescription = stringResource(CoreR.string.settings))
                        }
                    },
                )
            },
            floatingActionButton = {
                LargeFloatingActionButton(
                    onClick = state.onClickSearchFab,
                ) {
                    Icon(Icons.Search, contentDescription = null)
                }
            },
        ) { contentPadding ->
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = contentPadding) {
                stickyHeader {
                    StickyHeader("Current place") // FIXME don't hardcode
                }
                item {
                    PlaceItem(state.currentPlaceItem)
                }
                if (state.savedItems.isNotEmpty()) {
                    stickyHeader {
                        StickyHeader("Saved places") // FIXME don't hardcode
                    }
                    items(state.savedItems, key = { item -> item.key }) { item ->
                        PlaceItem(item)
                    }
                }
            }
        }
        state.deleteDialogData?.let { dialogData ->
            Dialog(dialogData)
        }
    }
}

@Composable
private fun StickyHeader(text: String) {
    Text(
        modifier = Modifier.padding(horizontal = 16.dp),
        text = text,
        style = Typography.titleMedium,
    )
}

@Composable
private fun LazyItemScope.PlaceItem(item: PlaceItem) {
    ListItem(
        modifier = Modifier
            .animateItem()
            .combinedClickable(
                onClick = item.onClick,
                onLongClick = item.onLongClick,
            ),
        leadingContent = {
            Icon(item.icon, contentDescription = null)
        },
        headlineContent = { Text(textRef(item.title)) },
        supportingContent = item.subtitle?.let { subtitle ->
            {
                Text(textRef(subtitle))
            }
        },
        trailingContent = item.trailingIcon?.let { icon ->
            {
                Icon(icon, contentDescription = null)
            }
        },
    )
}

@Composable
private fun Dialog(data: DeleteDialogData) {
    AlertDialog(
        onDismissRequest = data.onDismiss,
        confirmButton = {
            val containerColor = Colors.errorContainer
            Button(
                onClick = data.onClickConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColorFor(containerColor),
                ),
            ) {
                Text("Delete") // FIXME don't hardcode
            }
        },
        dismissButton = {
            TextButton(onClick = data.onClickCancel) {
                Text("Cancel") // FIXME don't hardcode
            }
        },
        title = {
            Text(textRef(data.title))
        },
    )
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            state = ViewState(
                currentPlaceItem = PlaceItem(
                    key = 1,
                    title = TextRef.string("Somewhere"),
                    subtitle = TextRef.string("Your location"),
                    icon = Icons.MyLocation,
                    trailingIcon = null,
                    onClick = {},
                    onLongClick = null,
                ),
                savedItems = listOf(
                    PlaceItem(
                        key = 2,
                        title = TextRef.string("Saved location 1"),
                        subtitle = null,
                        icon = Icons.History,
                        trailingIcon = Icons.Notifications,
                        onClick = {},
                        onLongClick = null,
                    ),
                    PlaceItem(
                        key = 3,
                        title = TextRef.string("Saved location 2"),
                        subtitle = null,
                        icon = Icons.History,
                        trailingIcon = null,
                        onClick = {},
                        onLongClick = null,
                    ),
                ),
                deleteDialogData = null,
                onClickSearchFab = {},
            ),
            onSettingsClicked = {},
        )
    }
}
