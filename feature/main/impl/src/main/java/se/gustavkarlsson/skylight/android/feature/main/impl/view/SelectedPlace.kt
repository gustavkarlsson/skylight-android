package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.Banner
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.ToggleButtonState
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.BannerData
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorDetailsState
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import java.util.Locale

@Composable
internal fun SelectedPlace(
    modifier: Modifier,
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
) {
    BackHandler(enabled = state.factorDetails.isOpen) { onEvent(state.factorDetails.collapse) }
    Column(modifier = modifier) {
        ErrorBanner(
            modifier = Modifier.fillMaxWidth(),
            errorBannerData = state.errorBannerData,
            onEvent = onEvent,
        )
        SharedTransitionLayout(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = state.factorDetails.openFactor,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (targetState != null) {
                        // Opening: main view scales up slightly as it leaves, details scale up into place.
                        (fadeIn() + scaleIn(initialScale = 0.8f)) togetherWith
                            (fadeOut() + scaleOut(targetScale = 1.05f))
                    } else {
                        // Closing: details scale down as they leave, main view scales down into place.
                        (fadeIn() + scaleIn(initialScale = 1.05f)) togetherWith
                            (fadeOut() + scaleOut(targetScale = 0.8f))
                    }
                },
                label = "forecast-details",
            ) { openFactor ->
                if (openFactor == null) {
                    ForecastContent(
                        state = state,
                        onEvent = onEvent,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@AnimatedContent,
                    )
                } else {
                    val item = state.factorItems.first { it.factor == openFactor }
                    with(this@SharedTransitionLayout) {
                        FactorDetailsContent(
                            item = item,
                            onClose = { onEvent(state.factorDetails.collapse) },
                            badgeModifier = Modifier.sharedElement(
                                rememberSharedContentState(key = "factor-${openFactor.name}"),
                                animatedVisibilityScope = this@AnimatedContent,
                            ),
                        )
                    }
                }
            }
        }
        ForecastTimeBar(state, onEvent)
    }
}

@Composable
private fun ForecastContent(
    state: ContentState.PlaceSelected,
    onEvent: (Event) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    val limitingItem = state.factorItems.firstOrNull { it.factor == state.factorDetails.limitingFactor }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val starHeight = maxOf(280.dp, maxHeight * 0.6f)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            ChanceHeadline(
                title = textRef(state.chanceText),
                subtitle = textRef(state.timeText),
                score = state.score?.toFloat(),
            )
            FactorStar(
                items = state.factorItems,
                onFactorClick = { factor -> onEvent(state.factorDetails.toggle(factor)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(starHeight)
                    .padding(horizontal = 16.dp),
                badgeModifier = { factor ->
                    with(sharedTransitionScope) {
                        Modifier.sharedElement(
                            rememberSharedContentState(key = "factor-${factor.name}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                },
            )
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                if (limitingItem != null) {
                    LimitingSummary(
                        item = limitingItem,
                        why = textRef(limitingItem.takeaway.text),
                        onClick = { onEvent(Event.SelectFactor(limitingItem.factor)) },
                    )
                } else if (state.score != null) {
                    GoodConditionsSummary()
                }
            }
        }
    }
}

@Composable
private fun ForecastTimeBar(state: ContentState.PlaceSelected, onEvent: (Event) -> Unit) {
    TimeBar(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        state = state.timeSlider,
        chanceText = state.chanceText,
        onEvent = onEvent,
    )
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

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlaceForecast() = PreviewSelectedPlace(
    score = 0.55,
    chanceText = "Medium chance",
    factorDetails = FactorDetailsState(Factor.WEATHER, null),
)

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlaceDetails() = PreviewSelectedPlace(
    score = 0.55,
    chanceText = "Medium chance",
    factorDetails = FactorDetailsState(Factor.WEATHER, Factor.WEATHER),
)

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewSelectedPlaceGood() = PreviewSelectedPlace(
    score = 0.9,
    chanceText = "High chance",
    factorDetails = FactorDetailsState(null, null),
)

@Composable
private fun PreviewSelectedPlace(
    score: Double,
    chanceText: String,
    factorDetails: FactorDetailsState,
) = SkylightTheme {
    SelectedPlace(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.background),
        state = ContentState.PlaceSelected(
            chanceText = TextRef.string(chanceText),
            score = score,
            timeText = TextRef.string("Today 23:00"),
            errorBannerData = null,
            notificationsButtonState = ToggleButtonState.Enabled(checked = false),
            factorItems = PreviewFactorItems.typical,
            factorDetails = factorDetails,
            timeSlider = PreviewTimeSliderState,
            onNotificationClickedEvent = Event.Noop,
        ),
        onEvent = {},
    )
}
