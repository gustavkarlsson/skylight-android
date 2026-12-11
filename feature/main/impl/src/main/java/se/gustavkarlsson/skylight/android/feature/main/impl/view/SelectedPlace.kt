package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.ui.res.painterResource
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.BannerData
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorItem
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.TimeSliderState
import se.gustavkarlsson.skylight.android.core.ui.compose.Banner
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.MultiColorLinearProgressIndicator
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import androidx.compose.material3.Slider
import androidx.compose.foundation.systemGestureExclusion
import java.util.Locale
import kotlin.math.roundToInt

@Preview
@Composable
private fun PreviewSelectedPlace() = SkylightTheme {
    SelectedPlace(
        modifier = Modifier.fillMaxSize(),
        state = ContentState.PlaceSelected(
            chanceLevelText = TextRef.string("What chance?"),
            errorBannerData = null,
            notificationsButtonState = ToggleButtonState.Enabled(checked = false),
            factorItems = listOf(
                FactorItem(
                    title = TextRef.string("Factor 1"),
                    valueText = TextRef.string("High"),
                    descriptionText = TextRef.string("Description..."),
                    valueTextColor = { primary },
                    progress = 0.7,
                    errorText = null,
                ),
            ),
            timeSlider = null,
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
    ConstraintLayout(modifier = modifier) {
        val (errorBanner, placeButtons, centerText, cards) = createRefs()

        ErrorBanner(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .constrainAs(errorBanner) {
                    linkTo(parent.start, parent.top, parent.end, centerText.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
            errorBannerData = state.errorBannerData,
            onEvent = onEvent,
        )

        PlaceButtons(
            modifier = Modifier
                .padding(end = 16.dp, bottom = 8.dp)
                .constrainAs(placeButtons) {
                    bottom.linkTo(cards.top)
                    end.linkTo(parent.end)
                },
            notificationsButtonState = state.notificationsButtonState,
            onNotificationsClicked = { onEvent(state.onNotificationClickedEvent) },
        )

        CenterText(
            modifier = Modifier.constrainAs(centerText) {
                linkTo(parent.start, errorBanner.bottom, parent.end, cards.top)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            },
            title = textRef(textRef = state.chanceLevelText),
        )

        Column(
            modifier = Modifier
                .padding(16.dp, 8.dp, 16.dp, 16.dp)
                .constrainAs(cards) {
                    linkTo(parent.start, centerText.bottom, parent.end, parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
        ) {
            Cards(
                modifier = Modifier.fillMaxWidth(),
                items = state.factorItems,
            )
            if (state.timeSlider != null) {
                TimeSlider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    state = state.timeSlider,
                    onEvent = onEvent,
                )
            }
        }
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
private fun PlaceButtons(
    modifier: Modifier,
    notificationsButtonState: ToggleButtonState,
    onNotificationsClicked: () -> Unit,
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = notificationsButtonState.visible,
    ) {
        IconToggleButton(
            checked = notificationsButtonState.checked,
            onCheckedChange = { onNotificationsClicked() },
        ) {
            val icon = if (notificationsButtonState.checked) {
                SkylightIcons.NotificationsFilled
            } else {
                SkylightIcons.Notifications
            }
            Icon(painterResource(icon), tint = Colors.primary, contentDescription = null)
        }
    }
}

@Composable
private fun CenterText(
    modifier: Modifier,
    title: String,
) {
    Box(modifier) {
        // TODO Add aurora?
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = Typography.headlineMedium,
            )
        }
    }
}

@Composable
private fun Cards(
    modifier: Modifier,
    items: List<FactorItem>,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        var expandedIndex by remember { mutableStateOf<Int?>(null) }
        items.forEachIndexed { index, item ->
            val expanded = index == expandedIndex
            Card(
                item = item,
                expanded = expanded,
                onClick = {
                    expandedIndex = if (expanded) {
                        null
                    } else {
                        index
                    }
                },
            )
        }
    }
}

@Composable
private fun Card(
    item: FactorItem,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    // TODO re-arrange when expanded
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
    ) {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            val (title, valueText, progressIndicator, description, error) = createRefs()
            Text(
                modifier = Modifier.constrainAs(title) {
                    linkTo(start = parent.start, top = parent.top, end = valueText.start, bottom = description.top)
                    width = Dimension.percent(0.35f)
                },
                text = textRef(item.title),
                style = Typography.bodyLarge,
            )

            val getValueTextColor = item.valueTextColor
            Text(
                modifier = Modifier.constrainAs(valueText) {
                    linkTo(start = title.end, end = progressIndicator.start)
                    centerVerticallyTo(title)
                    width = Dimension.percent(0.35f)
                },
                text = textRef(item.valueText),
                color = Colors.getValueTextColor(),
                style = Typography.bodyLarge,
            )

            val actualProgress = item.progress?.toFloat()
            val targetProgress = actualProgress?.coerceAtLeast(0.02F) ?: 0F
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
            )
            val renderProgress = if (actualProgress == null) null else animatedProgress
            MultiColorLinearProgressIndicator(
                modifier = Modifier.constrainAs(progressIndicator) {
                    linkTo(start = valueText.end, end = parent.end)
                    centerVerticallyTo(title)
                    width = Dimension.percent(0.30f)
                },
                progress = renderProgress,
            )

            Box(
                modifier = Modifier.constrainAs(description) {
                    linkTo(start = parent.start, top = title.bottom, end = parent.end, bottom = error.top)
                    width = Dimension.fillToConstraints
                },
            ) {
                if (expanded) {
                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        text = textRef(item.descriptionText),
                        style = Typography.bodyMedium,
                    )
                }
            }

            Box(
                modifier = Modifier.constrainAs(error) {
                    linkTo(start = parent.start, top = description.bottom, end = parent.end, bottom = parent.bottom)
                    width = Dimension.fillToConstraints
                },
            ) {
                if (expanded && item.errorText != null) {
                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        text = textRef(item.errorText),
                        style = Typography.bodyMedium,
                        color = Colors.error,
                    )
                }
            }
        }
    }
}
