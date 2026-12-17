package se.gustavkarlsson.skylight.android.feature.placesearch.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import se.gustavkarlsson.skylight.android.core.location.Location
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.feature.placesearch.PlaceSearchScreen
import se.gustavkarlsson.skylight.android.service.geocoder.GeocodingError
import se.gustavkarlsson.skylight.android.service.geocoder.PlaceSuggestion

private const val PLACE_ZOOM = 12f
private const val WORLD_ZOOM = 1f
private const val GENTLE_DURATION_MS = 1200
private const val EASE_SKEW = 0.5
private const val SHEET_ANIMATION_MS = 250

internal class PlaceSearchScreenRenderer @Inject constructor() : ScreenRenderer<PlaceSearchScreen> {

    @Composable
    override fun Content(screen: PlaceSearchScreen) {
        val viewModel = hiltViewModel<PlaceSearchViewModel>()
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(
            state = state,
            cameraMoves = viewModel.cameraMoves,
        )
    }
}

@Composable
private fun Content(
    state: ViewState,
    cameraMoves: Flow<CameraMove>,
    mapContentOverride: (@Composable () -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    val closeSearch = {
        focusManager.clearFocus()
        state.onCloseSearch()
    }
    BackHandler(enabled = state.showSearchResults, onBack = closeSearch)
    FullScreenScaffold(
        onBackClick = state.onBackClick,
        title = { Text(stringResource(R.string.add_place)) },
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            var sheetHeightPx by remember { mutableStateOf(0) }
            val density = LocalDensity.current
            val layoutDirection = LocalLayoutDirection.current
            val sheetProgress by animateFloatAsState(
                targetValue = if (state.selectedLocation != null) 1f else 0f,
                animationSpec = tween(SHEET_ANIMATION_MS),
                label = "sheetProgress",
            )
            val sheetHeight = with(density) { sheetHeightPx.toDp() }
            val bottomInsetPx = WindowInsets.safeDrawing.getBottom(density)
            val sheetVisiblePx = (sheetHeightPx * sheetProgress).roundToInt()
            val obscuredBottom = with(density) { maxOf(sheetVisiblePx, bottomInsetPx).toDp() }

            if (mapContentOverride != null) {
                mapContentOverride()
            } else {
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
                    onCameraMovedByUser = state.onCameraMovedByUser,
                    onClick = { location ->
                        focusManager.clearFocus()
                        state.onClickMap(location)
                    },
                )
            }

            if (state.myLocation != null) {
                FindMeButton(
                    onClick = state.onClickFindMe,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = obscuredBottom + 16.dp),
                )
            }

            PlaceSheet(
                state = state,
                onNameChange = state.onNameChange,
                onClickSave = state.onClickSave,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer { translationY = sheetHeightPx * (1f - sheetProgress) }
                    .onSizeChanged { sheetHeightPx = it.height },
            )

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
                        state.onDismissSearch()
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
                    onSearchFocused = state.onSearchFocused,
                    onQueryChange = state.onQueryChange,
                    onSearch = { focusManager.clearFocus() },
                    onClickSuggestion = { suggestion ->
                        focusManager.clearFocus()
                        state.onClickSuggestion(suggestion)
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
    state: ViewState,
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
                    placeholder = { Text(stringResource(R.string.search_places_tap_map)) },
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
    state: ViewState,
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
    animateTo(position.target, position.zoom, location.toLatLng())
}

private suspend fun CameraPositionState.animateTo(
    start: LatLng,
    startZoom: Float,
    target: LatLng,
) {
    val durationNanos = GENTLE_DURATION_MS * 1_000_000L
    val startTimeNanos = withFrameNanos { it }
    while (true) {
        val finished = withFrameNanos { frameTimeNanos ->
            val t = ((frameTimeNanos - startTimeNanos).toDouble() / durationNanos).coerceIn(0.0, 1.0)
            val p = easeInOut(t)
            val pf = p.toFloat()
            val lat = start.latitude + (target.latitude - start.latitude) * p
            val lng = start.longitude + (target.longitude - start.longitude) * p
            val zoom = startZoom + (PLACE_ZOOM - startZoom) * pf
            move(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lng), zoom))
            t >= 1.0
        }
        if (finished) break
    }
    move(CameraUpdateFactory.newLatLngZoom(target, PLACE_ZOOM))
}

private fun easeInOut(t: Double): Double {
    val x = t.coerceIn(0.0, 1.0)
    val x2 = x * x
    return x2 / (x2 + EASE_SKEW * (1.0 - x) * (1.0 - x))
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

@Composable
@PreviewScreenSizes
private fun PreviewContentInitial() {
    SkylightPreview {
        Content(
            state = ViewState(locationPermissionGranted = false),
            cameraMoves = emptyFlow(),
            mapContentOverride = { PlaceholderMap() },
        )
    }
}

@Composable
@PreviewScreenSizes
private fun PreviewContentLocationSelected() {
    SkylightPreview {
        Content(
            state = ViewState(
                locationPermissionGranted = false,
                selectedLocation = Location(67.8, 20.2),
                name = "Kiruna",
            ),
            cameraMoves = emptyFlow(),
            mapContentOverride = { PlaceholderMap() },
        )
    }
}

@Composable
private fun PlaceholderMap() {
    Box(
        modifier = Modifier.fillMaxSize().background(Colors.material.surfaceContainerLow),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Map",
            style = Typography.bodyMedium,
            color = Colors.onSurfaceVariant,
        )
    }
}
