package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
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
        title = { Text(stringResource(R.string.add_place)) },
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            var sheetHeightPx by remember { mutableStateOf(0) }
            val density = LocalDensity.current
            val layoutDirection = LocalLayoutDirection.current
            val sheetHeight = with(density) { sheetHeightPx.toDp() }

            Map(
                modifier = Modifier.matchParentSize(),
                state = state,
                cameraMoves = cameraMoves,
                sheetHeight = sheetHeight,
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding(),
                    bottom = sheetHeight + 8.dp,
                    start = contentPadding.calculateLeftPadding(layoutDirection),
                    end = contentPadding.calculateRightPadding(layoutDirection),
                ),
                onCameraMovedByUser = viewModel::onCameraMovedByUser,
                onClick = { location ->
                    focusManager.clearFocus()
                    viewModel.onClickMap(location)
                },
            )

            if (state.myLocation != null) {
                FindMeButton(
                    onClick = viewModel::onClickFindMe,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = sheetHeight + 16.dp),
                )
            }

            PlaceSheet(
                state = state,
                onNameChange = viewModel::onNameChange,
                onClickSearch = viewModel::onClickSearch,
                onClickSave = viewModel::onClickSave,
                onQueryChange = viewModel::onQueryChange,
                onSearch = { focusManager.clearFocus() },
                onClickSuggestion = { suggestion ->
                    focusManager.clearFocus()
                    viewModel.onClickSuggestion(suggestion)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { sheetHeightPx = it.height },
            )
        }
    }
}

@Composable
private fun FindMeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = Colors.material.surfaceContainerHigh,
        contentColor = Colors.primary,
    ) {
        Icon(
            painter = painterResource(SkylightIcons.MyLocation),
            contentDescription = stringResource(R.string.use_my_location),
        )
    }
}

@Composable
private fun PlaceSheet(
    state: State,
    onNameChange: (String) -> Unit,
    onClickSearch: () -> Unit,
    onClickSave: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClickSuggestion: (PlaceSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Colors.material.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.ime),
            ),
        ) {
            when {
                state.showSearchResults -> SearchingContent(
                    query = state.query,
                    suggestions = state.suggestions,
                    error = state.searchError,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    onClickSuggestion = onClickSuggestion,
                )
                state.selectedLocation != null -> PinnedContent(
                    name = state.name,
                    location = state.selectedLocation,
                    saving = state.saving,
                    onNameChange = onNameChange,
                    onClickSearch = onClickSearch,
                    onClickSave = onClickSave,
                )
                else -> IdleContent(onClickSearch = onClickSearch)
            }
        }
    }
}

@Composable
private fun IdleContent(onClickSearch: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        SearchFieldButton(onClick = onClickSearch)
        Text(
            text = stringResource(R.string.tap_map_to_drop_pin),
            style = Typography.bodySmall,
            color = Colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
    }
}

@Composable
private fun PinnedContent(
    name: String,
    location: Location,
    saving: Boolean,
    onNameChange: (String) -> Unit,
    onClickSearch: () -> Unit,
    onClickSave: () -> Unit,
) {
    val canSave = name.isNotBlank() && !saving
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.name_optional)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (canSave) onClickSave() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = location.toCoordinates(),
            style = Typography.bodySmall,
            color = Colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        SearchFieldButton(onClick = onClickSearch)
        Button(
            onClick = onClickSave,
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
private fun SearchingContent(
    query: String,
    suggestions: List<PlaceSuggestion>,
    error: GeocodingError?,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClickSuggestion: (PlaceSuggestion) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Colors.background,
            border = BorderStroke(1.dp, Colors.material.outlineVariant),
        ) {
            Column {
                TextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text(stringResource(R.string.search_for_a_place)) },
                    leadingIcon = {
                        Icon(painter = painterResource(SkylightIcons.Search), contentDescription = null)
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    painter = painterResource(SkylightIcons.Close),
                                    contentDescription = stringResource(R.string.clear),
                                )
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
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
                if (error != null) {
                    Text(
                        text = stringResource(error.text),
                        style = Typography.bodyMedium,
                        color = Colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(
                            items = suggestions,
                            key = { "${it.location.latitude}_${it.location.longitude}" },
                            contentType = { "suggestion" },
                        ) { suggestion ->
                            ListItem(
                                modifier = Modifier.clickable { onClickSuggestion(suggestion) },
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(SkylightIcons.LocationOn),
                                        contentDescription = null,
                                    )
                                },
                                headlineContent = { Text(suggestion.simpleName) },
                                supportingContent = suggestion.details?.let { details -> { Text(details) } },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFieldButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Colors.background,
        border = BorderStroke(1.dp, Colors.material.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(SkylightIcons.Search),
                contentDescription = null,
                tint = Colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.search_for_a_place),
                style = Typography.bodyLarge,
                color = Colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Map(
    state: State,
    cameraMoves: Flow<CameraMove>,
    sheetHeight: Dp,
    contentPadding: PaddingValues,
    onCameraMovedByUser: () -> Unit,
    onClick: (Location) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), WORLD_ZOOM)
    }
    var pendingMove by remember { mutableStateOf<CameraMove?>(null) }
    LaunchedEffect(cameraPositionState.isMoving) {
        if (cameraPositionState.isMoving &&
            cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
        ) {
            onCameraMovedByUser()
        }
    }
    LaunchedEffect(cameraMoves) {
        cameraMoves.collect { move -> pendingMove = move }
    }
    LaunchedEffect(pendingMove, sheetHeight) {
        val move = pendingMove ?: return@LaunchedEffect
        cameraPositionState.move(move)
        pendingMove = null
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
            myLocationButtonEnabled = false,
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

private fun Location.toCoordinates(): String {
    val latSuffix = if (latitude >= 0) "N" else "S"
    val lngSuffix = if (longitude >= 0) "E" else "W"
    return String.format(Locale.US, "%.2f°%s, %.2f°%s", abs(latitude), latSuffix, abs(longitude), lngSuffix)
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
