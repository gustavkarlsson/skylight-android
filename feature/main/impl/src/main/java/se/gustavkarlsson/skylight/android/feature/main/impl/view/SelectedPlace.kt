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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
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
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorSheetState
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import se.gustavkarlsson.skylight.android.core.ui.compose.Banner
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import java.util.Locale

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlacePortrait() = PreviewSelectedPlace()

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlaceOpen() = PreviewSelectedPlace(FactorSheetState(Factor.WEATHER, Factor.WEATHER))

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlaceNothingLimiting() = PreviewSelectedPlace(FactorSheetState(null, null))

@Preview(widthDp = 892, heightDp = 300)
@Composable
private fun PreviewSelectedPlaceLandscape() = PreviewSelectedPlace()

@Composable
private fun PreviewSelectedPlace(
    factorSheet: FactorSheetState = FactorSheetState(limitingFactor = Factor.WEATHER, openFactor = null),
) = SkylightTheme {
    SelectedPlace(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.background),
        state = ContentState.PlaceSelected(
            chanceLevelText = TextRef.string("Medium chance"),
            errorBannerData = null,
            notificationsButtonState = ToggleButtonState.Enabled(checked = false),
            factorItems = PreviewFactorItems.typical,
            factorSheet = factorSheet,
            timeSlider = PreviewTimeSliderState,
            onNotificationClickedEvent = Event.Noop,
        ),
        onEvent = {},
    )
}

/** Leaves room for all badges of the star but the bottom one, to switch between them. */
private const val PORTRAIT_SHEET_FRACTION = 0.53f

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
                    Star(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(WindowInsets.navigationBars.asPaddingValues()),
                        state = state,
                        onEvent = onEvent,
                    )
                    FactorSheet(Modifier.weight(1f), state, onEvent) { padding ->
                        Column(
                            modifier = Modifier.fillMaxSize().padding(padding),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Header(state, onEvent)
                            TimeBar(state, onEvent)
                        }
                    }
                }
            } else {
                FactorSheet(Modifier, state, onEvent, maxOpenFraction = PORTRAIT_SHEET_FRACTION) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding)) {
                        Header(state, onEvent)
                        Star(Modifier.weight(1f).fillMaxWidth(), state, onEvent)
                        TimeBar(state, onEvent)
                    }
                }
            }
        }
    }
}

@Composable
private fun FactorSheet(
    modifier: Modifier,
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
    maxOpenFraction: Float = 1f,
    content: @Composable (PaddingValues) -> Unit,
) {
    FactorSheetScaffold(
        modifier = modifier,
        state = state.factorSheet,
        items = state.factorItems,
        onEvent = onEvent,
        maxOpenFraction = maxOpenFraction,
        content = content,
    )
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
        shownFactor = state.factorSheet.shownFactor,
        expanded = state.factorSheet.isOpen,
        onFactorClick = { factor -> onEvent(state.factorSheet.toggle(factor)) },
    )
}

@Composable
private fun TimeBar(
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    if (state.timeSlider != null) {
        TimeBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            state = state.timeSlider,
            chanceLevelText = state.chanceLevelText,
            onEvent = onEvent,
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
