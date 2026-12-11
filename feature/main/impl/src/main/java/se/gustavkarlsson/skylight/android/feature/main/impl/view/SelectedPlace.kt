package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.ui.res.painterResource
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.BannerData
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.TimeSliderState
import se.gustavkarlsson.skylight.android.core.ui.compose.Banner
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import androidx.compose.material3.Slider
import androidx.compose.foundation.systemGestureExclusion
import java.util.Locale
import kotlin.math.roundToInt

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlacePortrait() = PreviewSelectedPlace()

@Preview(widthDp = 892, heightDp = 300)
@Composable
private fun PreviewSelectedPlaceLandscape() = PreviewSelectedPlace()

@Composable
private fun PreviewSelectedPlace() = SkylightTheme {
    SelectedPlace(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.background),
        state = ContentState.PlaceSelected(
            chanceLevelText = TextRef.string("Medium chance"),
            errorBannerData = null,
            notificationsButtonState = ToggleButtonState.Enabled(checked = false),
            factorItems = PreviewFactorItems.typical,
            selectedFactor = null,
            timeSlider = TimeSliderState(
                times = listOf(null, null, null),
                selectedIndex = 1,
                label = TextRef.string("Today 23:00"),
                chances = listOf(0.2, 0.5, 0.7),
                bestIndex = 2,
            ),
            onNotificationClickedEvent = Event.Noop,
        ),
        onEvent = {},
    )
}

@Composable
internal fun SelectedPlace(
    modifier: Modifier,
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    Column(modifier = modifier) {
        ErrorBanner(
            modifier = Modifier.fillMaxWidth(),
            errorBannerData = state.errorBannerData,
            onEvent = onEvent,
        )
        BoxWithConstraints(Modifier.weight(1f)) {
            if (maxWidth > maxHeight) {
                Row(Modifier.fillMaxSize()) {
                    Star(Modifier.weight(1f).fillMaxHeight(), state, onEvent)
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Header(state, onEvent)
                        TimeSlider(state, onEvent)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Header(state, onEvent)
                    Star(Modifier.weight(1f).fillMaxWidth(), state, onEvent)
                    TimeSlider(state, onEvent)
                }
            }
        }
    }
}

@Composable
private fun Header(
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.Center)
                // Room for the button, on both sides to keep the text centred
                .padding(horizontal = 48.dp),
            text = textRef(state.chanceLevelText),
            style = Typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        NotificationsButton(
            modifier = Modifier.align(Alignment.CenterEnd),
            state = state.notificationsButtonState,
            onClick = { onEvent(state.onNotificationClickedEvent) },
        )
    }
}

@Composable
private fun Star(
    modifier: Modifier,
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    FactorStar(
        modifier = modifier.padding(16.dp),
        items = state.factorItems,
        shownFactor = state.selectedFactor,
        onFactorClick = { factor ->
            onEvent(Event.SelectFactor(factor.takeUnless { it == state.selectedFactor }))
        },
    )
}

@Composable
private fun TimeSlider(
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    if (state.timeSlider != null) {
        TimeSlider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            state = state.timeSlider,
            onEvent = onEvent,
        )
    }
}

@Composable
private fun TimeSlider(
    modifier: Modifier,
    state: TimeSliderState,
    onEvent: (Event) -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = textRef(state.label),
            style = Typography.titleMedium,
        )
        Slider(
            // Keeps the system back gesture from taking drags that start at the screen edge
            modifier = Modifier.systemGestureExclusion(),
            value = state.selectedIndex.toFloat(),
            onValueChange = { value ->
                val index = value.roundToInt().coerceIn(state.times.indices)
                if (index != state.selectedIndex) {
                    onEvent(Event.SelectTime(state.times[index]))
                }
            },
            // No steps: there are too many to show as ticks. The value still snaps, since it comes from the state.
            valueRange = 0f..state.times.lastIndex.toFloat(),
        )
    }
}

@Composable
private fun ErrorBanner(
    modifier: Modifier,
    errorBannerData: BannerData?,
    onEvent: (Event) -> Unit,
) {
    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = errorBannerData != null,
            enter = slideInVertically(initialOffsetY = { y -> -y }),
            exit = slideOutVertically(targetOffsetY = { y -> -y }),
        ) {
            if (errorBannerData != null) {
                Banner(
                    backgroundColor = Colors.error,
                    icon = {
                        Crossfade(targetState = errorBannerData.icon) { icon ->
                            Icon(
                                modifier = Modifier.size(40.dp),
                                painter = painterResource(icon),
                                contentDescription = null,
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            colors = ButtonDefaults.textButtonColors(contentColor = Colors.onError),
                            onClick = {
                                onEvent(errorBannerData.buttonEvent)
                            },
                        ) {
                            Crossfade(targetState = errorBannerData.buttonText) { text ->
                                Text(
                                    text = textRef(text).uppercase(Locale.ROOT),
                                )
                            }
                        }
                    },
                ) {
                    Text(
                        modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessLow)),
                        text = textRef(errorBannerData.message),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsButton(
    modifier: Modifier,
    state: ToggleButtonState,
    onClick: () -> Unit,
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = state.visible,
    ) {
        IconToggleButton(
            checked = state.checked,
            onCheckedChange = { onClick() },
        ) {
            val icon = if (state.checked) {
                SkylightIcons.NotificationsFilled
            } else {
                SkylightIcons.Notifications
            }
            Icon(painterResource(icon), tint = Colors.primary, contentDescription = null)
        }
    }
}
