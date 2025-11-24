package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.view.progressindicator.ProgressChunk
import se.gustavkarlsson.skylight.android.feature.main.view.progressindicator.StackedProgressIndicator
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ContentState
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.TimeSliderData
import se.gustavkarlsson.skylight.android.lib.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

// FIXME improve colors
private val factorColors: List<Color>
    @Composable
    get() = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow)

@Composable
internal fun Success(
    modifier: Modifier,
    state: ContentState.PlaceVisible.Success,
    onEvent: (Event) -> Unit,
) {
    Column(
        modifier = modifier // FIXME consider paddings and incoming modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = textRef(state.placeName), // FIXME Upper case in VM
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Aurora chance".uppercase(), // FIXME string resource and upper case in VM
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        // FIXME come up with a more sophisticated way to handle the animation
        val animatedStacks = state.auroraChanceProgressStack.map { chance ->
            val animated by animateFloatAsState(chance)
            animated
        }
        Box(contentAlignment = Alignment.Center) {
            StackedProgressIndicator(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth(0.7f),
                progress = animatedStacks.mapIndexed { i, chance ->
                    ProgressChunk(chance, factorColors[i])
                },
                strokeWidth = 8.dp,
            )
            Column(
                modifier = Modifier.fillMaxWidth(0.8f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = textRef(state.auroraChancePercentage),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = textRef(state.auroraChanceText), // FIXME Upper case in VM
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(0.9f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StackedProgressIndicator(
                progress = emptyList(),
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
            )
            Spacer(Modifier.weight(0.3f))
            StackedProgressIndicator(
                progress = emptyList(),
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
            )
            Spacer(Modifier.weight(0.3f))
            StackedProgressIndicator(
                progress = emptyList(),
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
            )
        }
        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.weight(1f))
        Slider(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                ),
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

@Preview
@Composable
private fun PreviewCurrent() {
    ScreenBackground {
        Success(
            modifier = Modifier.fillMaxSize(),
            state = ContentState.PlaceVisible.Success(
                placeName = TextRef.string("UMEÅ"),
                auroraChanceProgressStack = listOf(0.3f, 0.6f, 1f, 0.5f),
                auroraChancePercentage = TextRef.string("92%"),
                auroraChanceText = TextRef.string("EXCELLENT CHANCE"),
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
}
