package se.gustavkarlsson.skylight.android.feature.placeselect.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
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
import se.gustavkarlsson.skylight.android.service.aurora.CombinedScore
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.service.chance.Chance
import se.gustavkarlsson.skylight.android.service.chance.Score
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
            onAddPlaceClick = { navigator.goTo(PlaceSearchScreen()) },
            onClickPlace = viewModel::onClickPlace,
            onClickEdit = viewModel::onClickEdit,
            onSave = viewModel::onSave,
            onDelete = viewModel::onDelete,
            onDismissDialog = viewModel::onDismissDialog,
        )
    }
}

@Preview
@Composable
private fun PreviewContent() {
    val saved = Place.Saved(PlaceId.Saved(1), "Kiruna", Location(67.8, 20.2), Instant.fromEpochMilliseconds(0))
    val chances = mapOf<PlaceId, CombinedScore?>(
        PlaceId.Current to CombinedScore(Score(0.6), Factor.WEATHER),
        saved.id to CombinedScore(Score(0.92), null),
    )
    SkylightTheme {
        Content(
            state = ViewState(
                items = createPlaceItems(
                    places = listOf(Place.Current, saved),
                    selectedPlaceId = saved.id,
                    notificationPlaceIds = setOf(saved.id),
                    currentLocationName = "Umeå",
                    chances = chances,
                ),
                placeToEdit = null,
            ),
            onBackClick = {},
            onAddPlaceClick = {},
            onClickPlace = {},
            onClickEdit = {},
            onSave = { _, _, _ -> },
            onDelete = {},
            onDismissDialog = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEditDialog() {
    var name by remember { mutableStateOf("Kiruna") }
    var notifications by remember { mutableStateOf(true) }
    SkylightTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Colors.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            FakeDialog(
                content = {
                    EditDialogContent(
                        name = name,
                        onNameChange = { name = it },
                        nameEnabled = true,
                        notifications = notifications,
                        onToggleNotifications = { notifications = !notifications },
                    )
                },
            ) {
                DeleteButton(onDelete = {})
                SaveButton(enabled = name.isNotBlank(), onClick = {})
            }
        }
    }
}

@Preview
@Composable
private fun PreviewEditCurrentLocationDialog() {
    var notifications by remember { mutableStateOf(true) }
    SkylightTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Colors.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            FakeDialog(
                content = {
                    EditDialogContent(
                        name = "Umeå",
                        onNameChange = {},
                        nameEnabled = false,
                        notifications = notifications,
                        onToggleNotifications = { notifications = !notifications },
                    )
                },
            ) {
                SaveButton(enabled = true, onClick = {})
            }
        }
    }
}

@Composable
private fun Content(
    state: ViewState,
    onBackClick: () -> Unit,
    onAddPlaceClick: () -> Unit,
    onClickPlace: (Place) -> Unit,
    onClickEdit: (Place) -> Unit,
    onSave: (Place, String, Boolean) -> Unit,
    onDelete: (Place.Saved) -> Unit,
    onDismissDialog: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClick,
        title = { Text(stringResource(R.string.places)) },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            items(state.items, key = { it.place.id.value }, contentType = { "place" }) { item ->
                PlaceListItem(
                    item = item,
                    onClick = { onClickPlace(item.place) },
                    onClickEdit = { onClickEdit(item.place) },
                )
            }
            item(key = "new-place", contentType = "new-place") {
                NewPlaceItem(onClick = onAddPlaceClick)
            }
        }
    }
    state.placeToEdit?.let { place ->
        val item = state.items.firstOrNull { it.place.id == place.id }
        EditDialog(
            place = place,
            name = if (item == null) "" else textRef(item.title),
            nameEnabled = place is Place.Saved,
            notifications = item?.notifications == true,
            onSave = { name, notifications -> onSave(place, name, notifications) },
            onDelete = if (place is Place.Saved) {
                { onDelete(place) }
            } else {
                null
            },
            onDismiss = onDismissDialog,
        )
    }
}

@Composable
private fun PlaceListItem(
    item: PlaceItem,
    onClick: () -> Unit,
    onClickEdit: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = if (item.selected) {
            ListItemDefaults.colors(containerColor = Colors.material.secondaryContainer)
        } else {
            ListItemDefaults.colors()
        },
        leadingContent = {
            Icon(painter = painterResource(item.icon), contentDescription = null)
        },
        headlineContent = {
            Row(verticalAlignment = Alignment.Top) {
                Text(textRef(item.title))
                if (item.notifications) {
                    Icon(
                        painter = painterResource(SkylightIcons.NotificationsFilled),
                        contentDescription = stringResource(R.string.notifications_on),
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .size(18.dp),
                    )
                }
            }
        },
        supportingContent = {
            Column {
                item.subtitle?.let { subtitle ->
                    Text(textRef(subtitle))
                }
                item.chance?.let { combined ->
                    val color = Colors.score(combined.score.value.toFloat())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(chanceText(combined.chance), color = color)
                        combined.limitingFactor?.let { factor ->
                            Text(
                                text = " · ${limitingFactorText(factor)}",
                                color = Colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        trailingContent = {
            IconButton(onClick = onClickEdit) {
                Icon(
                    painter = painterResource(SkylightIcons.Edit),
                    contentDescription = stringResource(R.string.edit),
                )
            }
        },
    )
}

@Composable
private fun chanceText(chance: Chance): String = stringResource(
    when (chance) {
        Chance.NONE -> CoreR.string.aurora_chance_none
        Chance.LOW -> CoreR.string.aurora_chance_low
        Chance.MEDIUM -> CoreR.string.aurora_chance_medium
        Chance.HIGH -> CoreR.string.aurora_chance_high
    },
)

@Composable
private fun limitingFactorText(factor: Factor): String = stringResource(
    when (factor) {
        Factor.WEATHER -> R.string.limiting_weather
        Factor.DARKNESS -> R.string.limiting_darkness
        Factor.GEOMAG_LOCATION -> R.string.limiting_geomag_location
        Factor.KP_INDEX -> R.string.limiting_kp_index
    },
)

@Composable
private fun NewPlaceItem(onClick: () -> Unit) {
    Column {
        HorizontalDivider(color = Colors.material.outlineVariant)
        ListItem(
            modifier = Modifier.clickable(onClick = onClick),
            leadingContent = {
                Icon(
                    painter = painterResource(SkylightIcons.Add),
                    contentDescription = null,
                    tint = Colors.primary,
                )
            },
            headlineContent = {
                Text(
                    text = stringResource(R.string.new_place),
                    color = Colors.primary,
                )
            },
        )
    }
}

@Composable
private fun EditDialog(
    place: Place,
    name: String,
    nameEnabled: Boolean,
    notifications: Boolean,
    onSave: (name: String, notifications: Boolean) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var editedName by rememberSaveable(place.id.value) { mutableStateOf(name) }
    var notificationsEnabled by rememberSaveable(place.id.value) { mutableStateOf(notifications) }
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            EditDialogContent(
                name = editedName,
                onNameChange = { editedName = it },
                nameEnabled = nameEnabled,
                notifications = notificationsEnabled,
                onToggleNotifications = { notificationsEnabled = !notificationsEnabled },
            )
        },
        confirmButton = {
            SaveButton(
                enabled = !nameEnabled || editedName.isNotBlank(),
                onClick = { onSave(editedName.trim(), notificationsEnabled) },
            )
        },
        dismissButton = onDelete?.let { delete ->
            { DeleteButton(onDelete = delete) }
        },
    )
}

@Composable
private fun EditDialogContent(
    name: String,
    onNameChange: (String) -> Unit,
    nameEnabled: Boolean,
    notifications: Boolean,
    onToggleNotifications: () -> Unit,
) {
    Column {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            enabled = nameEnabled,
            singleLine = true,
            label = { Text(stringResource(R.string.name)) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleNotifications)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(SkylightIcons.Notifications),
                contentDescription = null,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.notifications),
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = notifications,
                onCheckedChange = null,
            )
        }
    }
}

@Composable
private fun SaveButton(
    enabled: Boolean,
    onClick: () -> Unit,
) {
    TextButton(enabled = enabled, onClick = onClick) {
        Text(stringResource(R.string.save))
    }
}

@Composable
private fun DeleteButton(onDelete: () -> Unit) {
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(armed) {
        if (armed) {
            delay(3_000)
            armed = false
        }
    }
    TextButton(
        onClick = {
            if (armed) {
                onDelete()
            } else {
                armed = true
            }
        },
        colors = if (armed) {
            ButtonDefaults.textButtonColors(
                containerColor = Colors.error,
                contentColor = Colors.onError,
            )
        } else {
            ButtonDefaults.textButtonColors(contentColor = Colors.error)
        },
    ) {
        Text(if (armed) stringResource(R.string.really_delete) else stringResource(CoreR.string.delete))
    }
}

@Composable
private fun FakeDialog(
    content: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.width(312.dp),
        shape = RoundedCornerShape(28.dp),
        color = Colors.material.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            content()
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                actions()
            }
        }
    }
}
