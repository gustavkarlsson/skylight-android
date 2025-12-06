package se.gustavkarlsson.skylight.android.feature.placesearch

import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.lib.location.Location
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.IconsMirrored
import se.gustavkarlsson.skylight.android.lib.ui.compose.collectAsLifecycleAwareState
import se.gustavkarlsson.skylight.android.lib.ui.compose.plus
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService
import android.location.Location as AndroidLocation

private val VIEW_MODEL_ID = ServiceId("placeSearchViewModel")

@Parcelize
object PlaceSearchScreen : Screen {

    @IgnoredOnParcel
    override val type: Screen.Type = Screen.Type.PlaceSearch

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODEL_ID, tag) {
            PlaceSearchViewModelComponent.build().viewModel
        }
        LaunchedEffect(null) {
            viewModel.requestLocationPermission(activity)
        }
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(state, viewModel.cameraMoves)
    }
}

@Composable
private fun Content(state: ViewState, cameraMoves: Flow<Location>) {
    val focusManager = LocalFocusManager.current
    FullScreenScaffold(
        topBarTitle = {
            TopBarContent(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                state = state,
                focusManager = focusManager,
            )
        },
        allowBackButton = false,
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Map(
                modifier = Modifier.matchParentSize(),
                state = state,
                cameraMoves = cameraMoves,
                contentPadding = contentPadding,
            )
            state.onClickSave?.let { onClick ->
                SaveButton(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(contentPadding)
                        .padding(bottom = 16.dp),
                    onClick = onClick,
                )
            }
            SearchResults(
                modifier = Modifier.matchParentSize(),
                state = state,
                focusManager = focusManager,
                contentPadding = contentPadding + WindowInsets.ime.asPaddingValues(),
            )
        }
    }
    state.saveDialog?.let { dialog ->
        SaveDialog(dialog)
    }
}

@Composable
private fun TopBarContent(
    state: ViewState,
    focusManager: FocusManager,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.filterIsInstance<FocusInteraction.Focus>().collect {
            state.onFocusSearchField()
        }
    }
    OutlinedTextField(
        modifier = modifier,
        value = state.searchTextFieldValue,
        onValueChange = state.onSearchTextFieldValueChange,
        leadingIcon = {
            IconButton(
                onClick = {
                    focusManager.clearFocus()
                    state.onBack()
                },
            ) {
                Icon(IconsMirrored.ArrowBack, contentDescription = null)
            }
        },
        label = {
            Text("Search for a place") // FIXME string resource
        },
        placeholder = {
            Text("Umeå") // FIXME string resource
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            autoCorrectEnabled = true,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search,
            showKeyboardOnFocus = false,
        ),
        singleLine = true,
        interactionSource = interactionSource,
    )
}

@Composable
private fun Map(
    state: ViewState,
    cameraMoves: Flow<Location>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        var mapLoaded by remember { mutableStateOf(false) }
        if (!mapLoaded) {
            // Loading indicator
            val infinite = rememberInfiniteTransition(label = "infinite")
            val animatedMapLoadingIconAlpha by infinite.animateFloat(
                initialValue = 0.3f,
                targetValue = 0.6f,
                animationSpec = infiniteRepeatable(
                    tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse,
                ),
                label = "alpha",
            )
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxSize(0.3f)
                    .alpha(animatedMapLoadingIconAlpha),
                imageVector = Icons.Map,
                contentDescription = null,
            )
        }
        val cameraPositionState = rememberCameraPositionState()
        LaunchedEffect(cameraPositionState, cameraPositionState.isMoving) {
            if (cameraPositionState.isMoving) {
                state.onCameraMoving()
            }
        }
        LaunchedEffect(cameraMoves) {
            cameraMoves.collect { location ->
                val update = CameraUpdateFactory.newLatLngZoom(location.toLatLng(), 13f)
                cameraPositionState.animate(update)
            }
        }
        val selectedPlaceMarkerState = state.selectedLocation?.let {
            rememberUpdatedMarkerState(position = it.toLatLng())
        }
        GoogleMap(
            modifier = Modifier
                .matchParentSize()
                .alpha(if (mapLoaded) 1f else 0f),
            onMapLoaded = { mapLoaded = true },
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = state.enableMyLocation,
                maxZoomPreference = 17f,
            ),
            uiSettings = MapUiSettings(
                rotationGesturesEnabled = false,
                tiltGesturesEnabled = false,
                myLocationButtonEnabled = state.onClickMyLocationButton != null,
            ),
            onMapClick = { latLng ->
                state.onClickMapLocation(latLng.toLocation())
            },
            onMyLocationClick = { latLng ->
                state.onClickMapLocation(latLng.toLocation())
            },
            onMyLocationButtonClick = state.onClickMyLocationButton?.let { onClick ->
                {
                    onClick()
                    true
                }
            },
            onPOIClick = { poi ->
                state.onClickMapLocation(poi.latLng.toLocation())
            },
            contentPadding = contentPadding,
            mapColorScheme = ComposeMapColorScheme.DARK,
        ) {
            selectedPlaceMarkerState?.let { Marker(it) }
        }
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        modifier = modifier,
        onClick = onClick,
    ) {
        Icon(Icons.Save, contentDescription = null)
        Spacer(Modifier.width(4.dp))
        Text("Save") // FIXME string resource
    }
}

@Composable
private fun SearchResults(
    state: ViewState,
    focusManager: FocusManager,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = state.showSearch) {
        focusManager.clearFocus()
        state.onBack()
    }
    val animationSpec = spring(
        stiffness = Spring.StiffnessHigh,
        visibilityThreshold = IntSize.VisibilityThreshold,
    )
    AnimatedVisibility(
        modifier = modifier,
        visible = state.showSearch,
        enter = expandVertically(animationSpec, Alignment.Top),
        exit = shrinkVertically(animationSpec, Alignment.Top),
    ) {
        Surface {
            // FIXME empty state and maybe loading state
            LazyColumn(
                contentPadding = contentPadding,
            ) {
                // TODO Show something when no result could be found
                items(state.searchResults) { result ->
                    ListItem(
                        modifier = Modifier.clickable {
                            result.onClick()
                            focusManager.clearFocus()
                        },
                        headlineContent = { Text(result.title) },
                        supportingContent = { Text(result.subTitle) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveDialog(dialog: SaveDialog) {
    AlertDialog(
        onDismissRequest = dialog.onDismiss,
        confirmButton = {
            Button(
                onClick = { dialog.onClickSave?.invoke() },
                enabled = dialog.onClickSave != null,
            ) {
                Text("Save") // FIXME string resource
            }
        },
        dismissButton = {
            TextButton(onClick = dialog.onDismiss) {
                Text("Cancel") // FIXME string resource
            }
        },
        title = {
            Text("Save place") // FIXME string resource
        },
        text = {
            OutlinedTextField(
                value = dialog.textFieldValue,
                onValueChange = dialog.onTextFieldValue,
                label = {
                    Text("Name") // FIXME string resource
                },
                placeholder = {
                    Text("Umeå") // FIXME string resource
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    autoCorrectEnabled = true,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Go,
                ),
                singleLine = true,
            )
        },
    )
}

private fun LatLng.toLocation(): Location = Location(latitude, longitude)
private fun AndroidLocation.toLocation(): Location = Location(latitude, longitude)
private fun Location.toLatLng(): LatLng = LatLng(latitude, longitude)
