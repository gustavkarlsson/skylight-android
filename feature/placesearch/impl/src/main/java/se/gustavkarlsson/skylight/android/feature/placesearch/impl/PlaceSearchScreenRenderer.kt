package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingError
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

private const val PLACE_ZOOM = 10f
private const val WORLD_ZOOM = 1f

internal class PlaceSearchScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<PlaceSearchScreen> {

    @Composable
    override fun Content(screen: PlaceSearchScreen) {
        val viewModel = hiltViewModel<PlaceSearchViewModel>()
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(
            state = state,
            cameraMoves = viewModel.cameraMoves,
            onBackClick = { navigator.closeScreen() },
            viewModel = viewModel,
        )
    }
}

@Composable
private fun Content(
    state: State,
    cameraMoves: Flow<CameraMove>,
    onBackClick: () -> Unit,
    viewModel: PlaceSearchViewModel,
) {
    val focusManager = LocalFocusManager.current
    val closeSearch = {
        focusManager.clearFocus()
        viewModel.onCloseSearch()
    }
    BackHandler(enabled = state.showSearchResults, onBack = closeSearch)
    FullScreenScaffold(
        onBackClick = onBackClick,
        title = {
            SearchField(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                onFocused = viewModel::onSearchFocused,
                onSearch = { focusManager.clearFocus() },
            )
        },
        floatingActionButton = {
            if (state.selectedLocation != null && !state.showSearchResults) {
                ExtendedFloatingActionButton(
                    onClick = viewModel::onClickSave,
                    icon = { Icon(painterResource(SkylightIcons.Save), contentDescription = null) },
                    text = { Text(stringResource(R.string.save)) },
                )
            }
        },
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Map(
                modifier = Modifier.matchParentSize(),
                state = state,
                cameraMoves = cameraMoves,
                contentPadding = contentPadding,
                onCameraMovedByUser = viewModel::onCameraMovedByUser,
                onClick = { location ->
                    focusManager.clearFocus()
                    viewModel.onClickMap(location)
                },
            )
            if (state.showSearchResults) {
                SearchResults(
                    modifier = Modifier.matchParentSize(),
                    suggestions = state.suggestions,
                    error = state.searchError,
                    contentPadding = contentPadding,
                    onClick = { suggestion ->
                        focusManager.clearFocus()
                        viewModel.onClickSuggestion(suggestion)
                    },
                )
            }
        }
    }
    state.saveDialogName?.let { name ->
        SaveDialog(
            name = name,
            saving = state.saving,
            onNameChange = viewModel::onSaveDialogNameChange,
            onConfirm = viewModel::onConfirmSave,
            onDismiss = viewModel::onDismissSaveDialog,
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onFocused: () -> Unit,
    onSearch: () -> Unit,
) {
    TextField(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onFocused() },
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_for_a_place)) },
        leadingIcon = { Icon(painterResource(SkylightIcons.Search), contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(SkylightIcons.Close), contentDescription = stringResource(R.string.clear))
                }
            }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun Map(
    state: State,
    cameraMoves: Flow<CameraMove>,
    contentPadding: PaddingValues,
    onCameraMovedByUser: () -> Unit,
    onClick: (Location) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), WORLD_ZOOM)
    }
    LaunchedEffect(cameraPositionState.isMoving) {
        if (cameraPositionState.isMoving &&
            cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
        ) {
            onCameraMovedByUser()
        }
    }
    LaunchedEffect(cameraMoves, cameraPositionState) {
        cameraMoves.collect { move -> cameraPositionState.move(move) }
    }
    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            // Requires the permission, or the map throws
            isMyLocationEnabled = state.locationPermissionGranted,
            maxZoomPreference = 17f,
        ),
        uiSettings = MapUiSettings(
            rotationGesturesEnabled = false,
            tiltGesturesEnabled = false,
            myLocationButtonEnabled = state.locationPermissionGranted,
            zoomControlsEnabled = false,
        ),
        onMapClick = { latLng -> onClick(latLng.toLocation()) },
        onPOIClick = { poi -> onClick(poi.latLng.toLocation()) },
        onMyLocationClick = { location -> onClick(Location(location.latitude, location.longitude)) },
        contentPadding = contentPadding,
        mapColorScheme = ComposeMapColorScheme.DARK,
    ) {
        state.selectedLocation?.let { location ->
            Marker(state = rememberUpdatedMarkerState(position = location.toLatLng()))
        }
    }
}

private suspend fun CameraPositionState.move(move: CameraMove) {
    val update = CameraUpdateFactory.newLatLngZoom(move.location.toLatLng(), PLACE_ZOOM)
    if (move.animate) {
        animate(update)
    } else {
        this.move(update)
    }
}

@Composable
private fun SearchResults(
    suggestions: List<PlaceSuggestion>,
    error: GeocodingError?,
    contentPadding: PaddingValues,
    onClick: (PlaceSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier) {
        if (error != null) {
            Box(modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp)) {
                Text(
                    modifier = Modifier.align(Alignment.TopCenter),
                    text = stringResource(error.text),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.consumeWindowInsets(contentPadding).imePadding(),
                contentPadding = contentPadding,
            ) {
                items(
                    items = suggestions,
                    key = { "${it.location.latitude}_${it.location.longitude}" },
                    contentType = { "suggestion" },
                ) { suggestion ->
                    ListItem(
                        modifier = Modifier.clickable { onClick(suggestion) },
                        leadingContent = {
                            Icon(painterResource(SkylightIcons.LocationOn), contentDescription = null)
                        },
                        headlineContent = { Text(suggestion.simpleName) },
                        supportingContent = suggestion.details?.let { details -> { Text(details) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveDialog(
    name: String,
    saving: Boolean,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val canSave = name.isNotBlank() && !saving
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.save_place)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (canSave) onConfirm() }),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = canSave) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(CoreR.string.cancel))
            }
        },
    )
}

private val GeocodingError.text: Int
    get() = when (this) {
        GeocodingError.Io -> R.string.place_search_failed_io
        GeocodingError.Server -> R.string.place_search_failed_server_response
        GeocodingError.Unknown -> R.string.place_search_failed_generic
    }

/**
 * The full name without the simple name, or null if nothing remains.
 */
private val PlaceSuggestion.details: String?
    get() = fullName
        .removePrefix(simpleName)
        .dropWhile { !it.isLetterOrDigit() }
        .ifBlank { null }

private fun LatLng.toLocation(): Location = Location(latitude, longitude)

private fun Location.toLatLng(): LatLng = LatLng(latitude, longitude)
