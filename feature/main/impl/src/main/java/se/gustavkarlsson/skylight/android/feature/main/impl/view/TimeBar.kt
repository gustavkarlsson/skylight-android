package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.DayLabel
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.TimeSliderState
import kotlin.math.roundToInt
import kotlin.math.sin

private const val GLOW_ALPHA = 0.7f
private const val STAR_GLOW_ALPHA = 0.5f

private val TrackHeight = 8.dp
private val GlowRadius = 20.dp
private val ThumbWidth = 4.dp
private val ThumbHeight = 30.dp
private val StarSize = 14.dp
private val StarGlowRadius = 12.dp
private val StarDistance = 20.dp
private val ResetButtonSize = 40.dp
private val DayTickWidth = 3.dp
private val DayTickHeight = 8.dp

/**
 * A slider over the times in [state], with its track coloured by the aurora score at each of them.
 */
@Composable
internal fun TimeBar(
    state: TimeSliderState,
    chanceText: TextRef,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        TimeHeader(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            state = state,
            onEvent = onEvent,
        )
        TimeSlider(
            modifier = Modifier.padding(horizontal = 24.dp),
            state = state,
            chanceText = chanceText,
            onEvent = onEvent,
        )
        DayLabels(
            modifier = Modifier
                .fillMaxWidth()
                // The slider's touch target leaves a bit too much space
                .offset(y = (-2).dp)
                // The track is inset by half the thumb
                .padding(horizontal = 24.dp + ThumbWidth / 2),
            labels = state.dayLabels,
            lastIndex = state.times.lastIndex,
        )
    }
}

@Composable
private fun TimeHeader(
    state: TimeSliderState,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        ArrowButton(
            icon = SkylightIcons.ChevronLeft,
            description = stringResource(R.string.time_earlier),
            event = state.selectEarlier,
            onEvent = onEvent,
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ResetButton(event = state.selectNow, onEvent = onEvent)
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = textRef(state.label),
                style = Typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            // Keeps the text centred
            Spacer(Modifier.size(ResetButtonSize))
        }
        ArrowButton(
            icon = SkylightIcons.ChevronRight,
            description = stringResource(R.string.time_later),
            event = state.selectLater,
            onEvent = onEvent,
        )
    }
}

/** Takes up the same space when there is no [event], so that the text next to it stays still. */
@Composable
private fun ResetButton(event: Event?, onEvent: (Event) -> Unit) {
    Box(Modifier.size(ResetButtonSize)) {
        if (event != null) {
            IconButton(
                modifier = Modifier.size(ResetButtonSize),
                onClick = { onEvent(event) },
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    painter = painterResource(SkylightIcons.RestartAlt),
                    tint = Colors.onSurfaceVariant,
                    contentDescription = stringResource(R.string.time_reset),
                )
            }
        }
    }
}

@Composable
private fun ArrowButton(
    @DrawableRes icon: Int,
    description: String,
    event: Event?,
    onEvent: (Event) -> Unit,
) {
    IconButton(
        enabled = event != null,
        onClick = { event?.let(onEvent) },
    ) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

@Composable
private fun TimeSlider(
    state: TimeSliderState,
    chanceText: TextRef,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.time_slider)
    val value = "${textRef(state.label)}, ${textRef(chanceText)}"
    val lastIndex = state.times.lastIndex
    // No steps: there are too many to show as ticks. The value still snaps, since it comes from the state.
    val sliderState = remember(lastIndex) { SliderState(trackRange = 0f..lastIndex.toFloat()) }
    sliderState.value = state.selectedIndex.toFloat()
    Slider(
        state = sliderState,
        modifier = modifier
            // Keeps the system back gesture from taking drags that start at the screen edge
            .systemGestureExclusion()
            .semantics {
                contentDescription = title
                stateDescription = value
            },
        onValueChange = { newValue ->
            val index = newValue.roundToInt().coerceIn(state.times.indices)
            if (index != state.selectedIndex) {
                onEvent(Event.SelectTime(state.times[index]))
            }
        },
        thumb = {
            Box(
                Modifier
                    .size(ThumbWidth, ThumbHeight)
                    .background(Colors.onSurface, CircleShape),
            )
        },
        track = { Track(scores = state.scores, bestIndex = state.bestIndex) },
    )
}

@Composable
private fun Track(
    scores: List<Double?>,
    bestIndex: Int?,
) {
    val colors = Colors
    val unknown = colors.material.surfaceContainerHighest
    val starColor = colors.tertiary
    val star = painterResource(SkylightIcons.StarFilled)
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(TrackHeight)
            .drawWithCache {
                val trackColors = scores.map { score -> score?.let { colors.score(it.toFloat()) } ?: unknown }
                // The cube makes only the good hours glow
                val glowColors = trackColors.zip(scores) { color, score ->
                    val strength = (score ?: 0.0).toFloat()
                    color.copy(alpha = GLOW_ALPHA * strength * strength * strength)
                }
                val trackBrush = Brush.horizontalGradient(
                    if (trackColors.size >= 2) trackColors else listOf(unknown, unknown),
                )
                val glowBrush = Brush.horizontalGradient(
                    if (glowColors.size >= 2) glowColors else listOf(Color.Transparent, Color.Transparent),
                )
                onDrawBehind {
                    val mirrored = layoutDirection == LayoutDirection.Rtl
                    scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f) {
                        drawGlow(glowBrush)
                        drawTrack(trackBrush)
                        if (bestIndex != null && scores.size >= 2) {
                            val x = size.width * bestIndex / scores.lastIndex
                            val center = Offset(x, this.center.y - StarDistance.toPx())
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0f to starColor.copy(alpha = STAR_GLOW_ALPHA),
                                    1f to starColor.copy(alpha = 0f),
                                    center = center,
                                    radius = StarGlowRadius.toPx(),
                                ),
                                radius = StarGlowRadius.toPx(),
                                center = center,
                            )
                            val starSize = StarSize.toPx()
                            translate(center.x - starSize / 2, center.y - starSize / 2) {
                                with(star) { draw(Size(starSize, starSize), colorFilter = ColorFilter.tint(starColor)) }
                            }
                        }
                    }
                }
            },
    )
}

private fun DrawScope.drawTrack(brush: Brush) {
    drawRoundRect(brush, cornerRadius = CornerRadius(size.height / 2))
}

/** Draws [brush] fading out around the track. A real blur needs Android 12. */
private fun DrawScope.drawGlow(brush: Brush) {
    val radius = GlowRadius.toPx()
    val bounds = Rect(Offset.Zero, size).inflate(radius - size.height / 2)
    val canvas = drawContext.canvas
    // The masks must only affect the glow, not what's already behind it
    canvas.saveLayer(bounds, Paint())
    drawRect(brush, bounds.topLeft, bounds.size)
    drawMask(
        bounds,
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.25f to Color.Black.copy(alpha = 0.2f),
            0.5f to Color.Black,
            0.75f to Color.Black.copy(alpha = 0.2f),
            1f to Color.Transparent,
            startY = bounds.top,
            endY = bounds.bottom,
        ),
    )
    val fade = radius / bounds.width
    drawMask(
        bounds,
        Brush.horizontalGradient(
            0f to Color.Transparent,
            fade to Color.Black,
            1f - fade to Color.Black,
            1f to Color.Transparent,
            startX = bounds.left,
            endX = bounds.right,
        ),
    )
    canvas.restore()
}

private fun DrawScope.drawMask(bounds: Rect, brush: Brush) {
    drawRect(brush, bounds.topLeft, bounds.size, blendMode = BlendMode.DstIn)
}

/** The days, each from where it starts on the track. A day that starts too close to the end gets no label. */
@Composable
private fun DayLabels(
    labels: List<DayLabel>,
    lastIndex: Int,
    modifier: Modifier = Modifier,
) {
    val tickColor = Colors.material.outline
    Layout(
        // The slider says the day of the selected time
        modifier = modifier.clearAndSetSemantics {},
        content = {
            labels.forEach { label ->
                Text(
                    modifier = Modifier
                        .drawWithCache {
                            onDrawBehind {
                                val x = if (layoutDirection == LayoutDirection.Rtl) size.width else 0f
                                drawLine(
                                    color = tickColor,
                                    start = Offset(x, 0f),
                                    end = Offset(x, DayTickHeight.toPx()),
                                    strokeWidth = DayTickWidth.toPx(),
                                )
                            }
                        }
                        .padding(start = 6.dp),
                    text = textRef(label.text),
                    style = Typography.labelMedium,
                    color = Colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            // Holds the height while there are no labels, such as while loading
            Text(text = "", style = Typography.labelMedium)
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        layout(constraints.maxWidth, placeables.maxOf { it.height }) {
            labels.forEachIndexed { i, label ->
                val placeable = placeables[i]
                val x = (constraints.maxWidth * label.index.toFloat() / lastIndex).roundToInt()
                if (x + placeable.width <= constraints.maxWidth) placeable.placeRelative(x, 0)
            }
        }
    }
}

internal val PreviewTimeSliderState = run {
    val scores = List(145) { index -> (0.5 + 0.45 * sin(index / 12.0)).takeIf { index > 0 } }
    TimeSliderState(
        times = scores.map { null },
        selectedIndex = 2,
        label = TextRef.string("Today 23:00"),
        scores = scores,
        bestIndex = 94,
        dayLabels = listOf(
            DayLabel(4, TextRef.string("Sat")),
            DayLabel(52, TextRef.string("Sun")),
            DayLabel(100, TextRef.string("Mon")),
        ),
    )
}

@PreviewScreenSizes
@Composable
private fun PreviewTimeBar() = PreviewTimeBar(PreviewTimeSliderState)

@PreviewScreenSizes
@Composable
private fun PreviewTimeBarNarrow() = PreviewTimeBar(
    PreviewTimeSliderState.copy(
        label = TextRef.string("Tomorrow 10:30 PM"),
    ),
)

@PreviewScreenSizes
@Composable
private fun PreviewTimeBarNoBestTime() = PreviewTimeBar(
    PreviewTimeSliderState.copy(
        selectedIndex = 0,
        label = TextRef.string("Right now"),
        scores = PreviewTimeSliderState.scores.map { 0.0 },
        bestIndex = null,
    ),
)

@PreviewScreenSizes
@Composable
private fun PreviewTimeBarLoading() = PreviewTimeBar(
    TimeSliderState(
        times = listOf(null),
        selectedIndex = 0,
        label = TextRef.string("Right now"),
        scores = listOf(null),
        bestIndex = null,
        dayLabels = emptyList(),
    ),
)

@Composable
private fun PreviewTimeBar(state: TimeSliderState) = SkylightPreview {
    TimeBar(
        state = state,
        chanceText = TextRef.string("Medium chance"),
        onEvent = {},
    )
}
