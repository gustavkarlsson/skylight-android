package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ioki.textref.TextRef
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen
import se.gustavkarlsson.skylight.android.feature.placeselect.PlaceSelectScreen
import se.gustavkarlsson.skylight.android.feature.settings.SettingsScreen
import se.gustavkarlsson.skylight.android.service.places.Place
import se.gustavkarlsson.skylight.android.service.places.PlaceId
import kotlin.time.Instant

internal class PlaceSelectScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<PlaceSelectScreen> {

    @Composable
    override fun Content(screen: PlaceSelectScreen) {
        val viewModel = hiltViewModel<PlaceSelectViewModel>()
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(
            state = state,
            onBackClick = { navigator.closeScreen() },
            onSettingsClick = { navigator.goTo(SettingsScreen()) },
            onAddPlaceClick = { navigator.goTo(PlaceSearchScreen()) },
            onClickPlace = viewModel::onClickPlace,
            onLongClickPlace = viewModel::onLongClickPlace,
            onConfirmDelete = viewModel::onConfirmDelete,
            onDismissDelete = viewModel::onDismissDelete,
        )
    }
}

@Preview
@Composable
private fun PreviewContent() {
    val saved = Place.Saved(PlaceId.Saved(1), "Kiruna", Location(67.8, 20.2), Instant.fromEpochMilliseconds(0))
    SkylightTheme {
        Content(
            state = ViewState(
                items = createPlaceItems(
                    places = listOf(Place.Current, saved),
                    selectedPlaceId = saved.id,
                    notificationPlaceIds = setOf(saved.id),
                    currentLocationName = "Umeå",
                ),
                placeToDelete = null,
            ),
            onBackClick = {},
            onSettingsClick = {},
            onAddPlaceClick = {},
            onClickPlace = {},
            onLongClickPlace = {},
            onConfirmDelete = {},
            onDismissDelete = {},
        )
    }
}

@Composable
private fun Content(
    state: ViewState,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddPlaceClick: () -> Unit,
    onClickPlace: (Place) -> Unit,
    onLongClickPlace: (Place) -> Unit,
    onConfirmDelete: (Place.Saved) -> Unit,
    onDismissDelete: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClick,
        title = { Text(stringResource(R.string.places)) },
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    painter = painterResource(SkylightIcons.Settings),
                    contentDescription = stringResource(CoreR.string.settings),
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPlaceClick,
                icon = { Icon(painterResource(SkylightIcons.Add), contentDescription = null) },
                text = { Text(stringResource(R.string.add_place)) },
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Room for the floating action button
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding() + 88.dp,
            ),
        ) {
            items(state.items, key = { it.place.id.value }, contentType = { "place" }) { item ->
                PlaceListItem(
                    item = item,
                    onClick = { onClickPlace(item.place) },
                    onLongClick = if (item.deletable) {
                        { onLongClickPlace(item.place) }
                    } else {
                        null
                    },
                )
            }
        }
    }
    state.placeToDelete?.let { place ->
        DeleteDialog(
            place = place,
            onConfirm = { onConfirmDelete(place) },
            onDismiss = onDismissDelete,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlaceListItem(
    item: PlaceItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    ListItem(
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
        colors = if (item.selected) {
            ListItemDefaults.colors(containerColor = Colors.material.secondaryContainer)
        } else {
            ListItemDefaults.colors()
        },
        leadingContent = {
            Icon(painter = painterResource(item.icon), contentDescription = null)
        },
        headlineContent = {
            Text(textRef(item.title))
        },
        supportingContent = item.subtitle?.let { subtitle ->
            { Text(textRef(subtitle)) }
        },
        trailingContent = if (item.notifications) {
            {
                Icon(
                    painter = painterResource(SkylightIcons.NotificationsFilled),
                    contentDescription = stringResource(R.string.notifications_on),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun DeleteDialog(
    place: Place.Saved,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(textRef(TextRef.stringRes(R.string.delete_place_question, place.name))) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(CoreR.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(CoreR.string.cancel))
            }
        },
    )
}
