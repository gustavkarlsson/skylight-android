package se.gustavkarlsson.skylight.android.feature.placesearch

import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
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
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.IconsMirrored
import se.gustavkarlsson.skylight.android.lib.ui.compose.ScreenBackground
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
        val state by viewModel.state.collectAsLifecycleAwareState()
        Content(state, viewModel.cameraMoves)
    }
}

@Composable
private fun Content(state: ViewState, cameraMoves: Flow<Location>) {
    ScreenBackground {
        Column {
            val focusManager = LocalFocusManager.current
            TopBar(
                state = state,
                focusManager = focusManager,
                contentPadding = WindowInsets.safeDrawing
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Start + WindowInsetsSides.End)
                    .asPaddingValues().plus(PaddingValues(16.dp)),
            )
            Box {
                Map(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    cameraMoves = cameraMoves,
                    contentPadding = WindowInsets.safeContent
                        .only(WindowInsetsSides.Bottom)
                        .exclude(WindowInsets.ime)
                        .asPaddingValues(),
                )
                state.onClickSave?.let { onClick ->
                    SaveButton(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing
                                    .only(WindowInsetsSides.Bottom)
                                    .exclude(WindowInsets.ime),
                            )
                            .padding(bottom = 16.dp),
                        onClick = onClick,
                    )
                }
                SearchResults(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    focusManager = focusManager,
                    contentPadding = WindowInsets.safeContent
                        .only(WindowInsetsSides.Bottom)
                        .asPaddingValues(),
                )
            }
        }
        state.saveDialog?.let { dialog ->
            SaveDialog(dialog)
        }
    }
}

@Composable
private fun TopBar(
    state: ViewState,
    focusManager: FocusManager,
    contentPadding: PaddingValues,
) {
    Surface {
        val interactionSource = remember { MutableInteractionSource() }
        LaunchedEffect(interactionSource) {
            interactionSource.interactions.filterIsInstance<FocusInteraction.Focus>().collect {
                state.onFocusSearchField()
            }
        }

        OutlinedTextField(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxWidth(),
            value = state.searchTextFieldValue,
            onValueChange = state.onSearchTextFieldValueChange,
            label = {
                Text("Search for a place") // FIXME string resource
            },
            placeholder = {
                Text("Umeå") // FIXME string resource
            },
            leadingIcon = {
                if (state.showSearch) {
                    Icon(
                        modifier = Modifier.clickable {
                            state.onCloseSearchView()
                            focusManager.clearFocus()
                        },
                        imageVector = IconsMirrored.ArrowBack,
                        contentDescription = null,
                    )
                } else {
                    Icon(imageVector = Icons.LocationOn, contentDescription = null)
                }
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
}

@Composable
private fun Map(
    state: ViewState,
    cameraMoves: Flow<Location>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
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
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = true, maxZoomPreference = 17f),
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
    ) {
        selectedPlaceMarkerState?.let { Marker(it) }
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        modifier = modifier.widthIn(min = 150.dp),
        onClick = onClick,
    ) {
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
        state.onCloseSearchView()
        focusManager.clearFocus()
    }
    val animationSpec = spring(
        stiffness = Spring.StiffnessHigh,
        visibilityThreshold = IntSize.VisibilityThreshold,
    )
    AnimatedVisibility(
        visible = state.showSearch,
        enter = expandVertically(animationSpec, Alignment.Top),
        exit = shrinkVertically(animationSpec, Alignment.Top),
    ) {
        Surface {
            LazyColumn(
                modifier = modifier,
                contentPadding = contentPadding,
            ) {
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
    @OptIn(ExperimentalMaterial3Api::class)
    BasicAlertDialog(onDismissRequest = dialog.onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Save place") // FIXME string resource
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
                Row(modifier = Modifier.align(Alignment.End)) {
                    TextButton(onClick = dialog.onDismiss) {
                        Text("Dismiss") // FIXME string resource
                    }
                    TextButton(
                        onClick = { dialog.onClickSave?.invoke() },
                        enabled = dialog.onClickSave != null,
                    ) {
                        Text("Save") // FIXME string resource
                    }
                }
            }
        }
    }
}

private fun LatLng.toLocation(): Location = Location(latitude, longitude)
private fun AndroidLocation.toLocation(): Location = Location(latitude, longitude)
private fun Location.toLatLng(): LatLng = LatLng(latitude, longitude)
