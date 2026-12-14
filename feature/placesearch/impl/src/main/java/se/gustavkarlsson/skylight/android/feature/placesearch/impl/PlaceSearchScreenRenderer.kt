package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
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

private const val PLACE_ZOOM = 12f
private const val WORLD_ZOOM = 1f
private const val MIN_GENTLE_ZOOM = 2f
private const val GENTLE_DURATION_MS = 1200
private const val ZOOM_OUT_FRACTION = 0.35f
private const val PAN_THRESHOLD_PX = 2048.0
private const val ZOOM_OUT_FACTOR = 1.5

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
            val imeHeight = with(density) { WindowInsets.ime.getBottom(density).toDp() }
            val obscuredBottom = if (state.selectedLocation != null) sheetHeight else imeHeight

            Map(
                modifier = Modifier.matchParentSize(),
                state = state,
                cameraMoves = cameraMoves,
                sheetHeight = sheetHeight,
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding(),
                    bottom = obscuredBottom + 8.dp,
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
                        .padding(end = 16.dp, bottom = obscuredBottom + 16.dp),
                )
            }

            if (state.selectedLocation != null) {
                PlaceSheet(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onClickSave = viewModel::onClickSave,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { sheetHeightPx = it.height },
                )
            }

            val showResults = state.showSearchResults &&
                (state.suggestions.isNotEmpty() || state.searchError != null)
            AnimatedVisibility(
                visible = showResults,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                Scrim(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.onDismissSearch()
                    },
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = contentPadding.calculateTopPadding()),
            ) {
                SearchBar(
                    query = state.query,
                    showSearchResults = state.showSearchResults,
                    suggestions = state.suggestions,
                    error = state.searchError,
                    onSearchFocused = viewModel::onSearchFocused,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = { focusManager.clearFocus() },
                    onClickSuggestion = { suggestion ->
                        focusManager.clearFocus()
                        viewModel.onClickSuggestion(suggestion)
                    },
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
                )
            }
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
    onClickSave: () -> Unit,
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
            PinnedContent(
                name = state.name,
                saving = state.saving,
                onNameChange = onNameChange,
                onClickSave = onClickSave,
            )
        }
    }
}

@Composable
private fun PinnedContent(
    name: String,
    saving: Boolean,
    onNameChange: (String) -> Unit,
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
            label = { Text(stringResource(R.string.name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (canSave) onClickSave() }),
            modifier = Modifier.fillMaxWidth(),
        )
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
private fun SearchBar(
    query: String,
    showSearchResults: Boolean,
    suggestions: List<PlaceSuggestion>,
    error: GeocodingError?,
    onSearchFocused: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClickSuggestion: (PlaceSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showResults = showSearchResults && (suggestions.isNotEmpty() || error != null)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Colors.background,
        border = if (showSearchResults) {
            BorderStroke(1.dp, Colors.material.outlineVariant)
        } else {
            null
        },
        shadowElevation = 4.dp,
    ) {
        BoxWithConstraints {
            var fieldHeightPx by remember { mutableStateOf(0) }
            val density = LocalDensity.current
            val fieldHeight = with(density) { fieldHeightPx.toDp() }
            val imeHeight = with(density) { WindowInsets.ime.getBottom(density).toDp() }
            val resultsMaxHeight = (maxHeight - fieldHeight - imeHeight - 16.dp).coerceAtMost(560.dp)
            Column {
                TextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) onSearchFocused() }
                        .onSizeChanged { fieldHeightPx = it.height },
                    placeholder = {
                        Text(
                            stringResource(
                                if (showSearchResults) R.string.search_places else R.string.search_places_tap_map,
                            ),
                        )
                    },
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
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                )
                if (showResults) {
                    if (error != null) {
                        Text(
                            text = stringResource(error.text),
                            style = Typography.bodyMedium,
                            color = Colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = resultsMaxHeight)) {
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
}

@Composable
private fun Scrim(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick),
    )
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
    if (move.gentle) {
        moveGently(move.location)
        return
    }
    val update = CameraUpdateFactory.newLatLngZoom(move.location.toLatLng(), PLACE_ZOOM)
    if (move.animate) {
        animate(update)
    } else {
        this.move(update)
    }
}

private suspend fun CameraPositionState.moveGently(location: Location) {
    val start = position
    val target = location.toLatLng()
    val averageZoom = (start.zoom + PLACE_ZOOM) / 2f
    val panDistance = pixelDistance(start.target, target, averageZoom)
    val middleZoom = if (panDistance <= PAN_THRESHOLD_PX) {
        averageZoom
    } else {
        (averageZoom - (ZOOM_OUT_FACTOR * log2(panDistance / PAN_THRESHOLD_PX)).toFloat())
            .coerceAtMost(minOf(start.zoom, PLACE_ZOOM))
            .coerceAtLeast(MIN_GENTLE_ZOOM)
    }
    animateTo(start.target, start.zoom, target, middleZoom)
}

private suspend fun CameraPositionState.animateTo(
    start: LatLng,
    startZoom: Float,
    target: LatLng,
    middleZoom: Float,
) {
    val durationNanos = GENTLE_DURATION_MS * 1_000_000L
    val startTimeNanos = withFrameNanos { it }
    while (true) {
        val finished = withFrameNanos { frameTimeNanos ->
            val t = ((frameTimeNanos - startTimeNanos).toDouble() / durationNanos).coerceIn(0.0, 1.0)
            val p = easeInOutCubic(t)
            val pf = p.toFloat()
            val lat = start.latitude + (target.latitude - start.latitude) * p
            val lng = start.longitude + (target.longitude - start.longitude) * p
            // Zoom out until ZOOM_OUT_FRACTION, then zoom back in.
            val zoom = if (pf < ZOOM_OUT_FRACTION) {
                val u = (ZOOM_OUT_FRACTION - pf) / ZOOM_OUT_FRACTION
                middleZoom + (startZoom - middleZoom) * u * u
            } else {
                val u = (pf - ZOOM_OUT_FRACTION) / (1f - ZOOM_OUT_FRACTION)
                middleZoom + (PLACE_ZOOM - middleZoom) * u * u
            }
            move(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), zoom))
            t >= 1.0
        }
        if (finished) break
    }
    move(CameraUpdateFactory.newLatLngZoom(target, PLACE_ZOOM))
}

private fun easeInOutCubic(t: Double): Double {
    val x = t.coerceIn(0.0, 1.0)
    return 3.0 * x * x - 2.0 * x * x * x
}

private fun pixelDistance(a: LatLng, b: LatLng, zoom: Float): Double {
    val worldSize = 256.0 * 2.0.pow(zoom.toDouble())
    val (ax, ay) = a.toWorldCoordinate()
    val (bx, by) = b.toWorldCoordinate()
    val dx = (bx - ax) * worldSize
    val dy = (by - ay) * worldSize
    return sqrt(dx * dx + dy * dy)
}

private fun LatLng.toWorldCoordinate(): Pair<Double, Double> {
    val x = (longitude + 180.0) / 360.0
    val sinLat = sin(latitude * PI / 180.0)
    val y = 0.5 - ln((1.0 + sinLat) / (1.0 - sinLat)) / (4.0 * PI)
    return x to y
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
