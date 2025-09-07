package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.FactorItem
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.TimeSliderData
import se.gustavkarlsson.skylight.android.lib.ui.compose.Colors
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.MultiColorLinearProgressIndicator
import se.gustavkarlsson.skylight.android.lib.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.lib.ui.compose.Typography
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

@Preview
@Composable
private fun PreviewCurrent() {
    Success(
        modifier = Modifier.fillMaxSize(),
        state = ContentState.PlaceVisible.Success(
            chanceLevelText = TextRef.string("What chance?"),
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
            onNotificationClickedEvent = Event.Noop,
            timeText = TextRef.string("Tonight"),
            timeSliderData = run {
                val start = Instant.fromEpochSeconds(0)
                val end = start.plus(3.days)
                val value = start.plus(1.days)
                TimeSliderData(start..end, value)
            },
        ),
        onEvent = {},
    )
}

@Composable
internal fun Success(
    modifier: Modifier,
    state: ContentState.PlaceVisible.Success,
    onEvent: (Event) -> Unit,
) {
    ConstraintLayout(modifier = modifier) {
        val (placeButtons, centerText, cards, timeText, slider) = createRefs()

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
                linkTo(parent.start, parent.top, parent.end, cards.top)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            },
            title = textRef(textRef = state.chanceLevelText),
        )

        Cards(
            modifier = Modifier
                .padding(16.dp, 8.dp, 16.dp, 16.dp)
                .constrainAs(cards) {
                    linkTo(parent.start, centerText.bottom, parent.end, timeText.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
            items = state.factorItems,
        )

        Text(
            modifier = Modifier
                .padding(16.dp, 8.dp, 16.dp, 16.dp)
                .constrainAs(timeText) {
                    linkTo(parent.start, cards.bottom, parent.end, slider.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
            text = textRef(state.timeText),
            textAlign = TextAlign.Center,
            style = Typography.displaySmall,
        )

        Slider(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeGestures.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .padding(top = 8.dp)
                .constrainAs(slider) {
                    linkTo(parent.start, timeText.bottom, parent.end, parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.wrapContent
                },
            value = state.timeSliderData.value.epochSeconds.toFloat(),
            onValueChange = {
                val time = Instant.fromEpochSeconds(it.toLong())
                onEvent(Event.SelectTime(time))
            },
            valueRange = state.timeSliderData.range.let {
                val start = it.start.epochSeconds.toFloat()
                val end = it.endInclusive.epochSeconds.toFloat()
                start..end
            },
        )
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
                Icons.Notifications
            } else {
                Icons.NotificationsNone
            }
            Icon(icon, tint = Colors.primary, contentDescription = null)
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
                style = Typography.displayLarge,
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

@OptIn(ExperimentalMaterial3Api::class)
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
            modifier = Modifier.padding(16.dp),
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
