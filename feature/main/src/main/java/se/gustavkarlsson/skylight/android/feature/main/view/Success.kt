package se.gustavkarlsson.skylight.android.feature.main.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ModeNight
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.feature.main.view.progressindicator.ProgressPart
import se.gustavkarlsson.skylight.android.feature.main.view.progressindicator.StackedNeonProgressIndicator
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.AuroraChanceData
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.FactorData
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.PlaceData
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.TimeSliderData
import se.gustavkarlsson.skylight.android.feature.main.viewmodel.ViewState
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.Icons
import se.gustavkarlsson.skylight.android.lib.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.lib.ui.compose.Typography
import se.gustavkarlsson.skylight.android.lib.ui.compose.textRef
import java.util.Locale
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

// FIXME improve colors and save them in theme
private val factorColors: List<Color>
    @Composable
    get() = listOf(
        Color(0xFF0088FF), // Blue
        Color(0xFFFF6AC2), // Pink
        Color(0xFFFFA500), // Orange
        Color(0xFF00FF00), // Green
    ).map { it.whiten(0.40f) }

private fun Color.whiten(factor: Float): Color {
    require(factor in 0f..1f)
    val f = 1.0f - factor
    return copy(
        red = red * f + factor,
        green = green * f + factor,
        blue = blue * f + factor,
    )
}

@Composable
internal fun Success(
    state: ViewState.Ready.PlaceVisible.Success,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier // FIXME consider paddings and incoming modifier. Make sure scrolling works with insets
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.exclude(WindowInsets.ime))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val locale = remember { Locale.getDefault() }
        Text(
            text = "Aurora chance".uppercase(locale), // FIXME string resource
            style = Typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Place(state.place, color = factorColors[0])
        Spacer(Modifier.height(16.dp))
        AuroraChance(state.auroraChance)
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(0.9f),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Factor(
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
                data = state.clouds,
                icon = Icons.CloudQueue,
                color = factorColors[1],
            )
            Spacer(Modifier.weight(0.3f))
            Factor(
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
                data = state.darkness,
                icon = Icons.ModeNight,
                color = factorColors[2],
            )
            Spacer(Modifier.weight(0.3f))
            Factor(
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .weight(1f),
                data = state.kpIndex,
                icon = Icons.Waves,
                color = factorColors[3],
            )
        }
        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.weight(1f))
        TimeSlider(
            data = state.timeSliderData,
            onEvent = onEvent,
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeContent.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                ),
        )
    }
}

@Composable
private fun Place(place: PlaceData, color: Color, modifier: Modifier = Modifier) {
    val locale = remember { Locale.getDefault() }
    Text(
        modifier = modifier,
        text = textRef(place.name).uppercase(locale),
        style = Typography.headlineSmall,
        color = color,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun AuroraChance(data: AuroraChanceData, modifier: Modifier = Modifier) {
    // FIXME come up with a more sophisticated way to handle the animation
    val animatedStacks = data.progressStack.map { chance ->
        val animated by animateFloatAsState(chance)
        animated
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        StackedNeonProgressIndicator(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.7f),
            progress = animatedStacks.mapIndexed { i, chance ->
                ProgressPart(chance, factorColors[i])
            },
            background = Color.Gray,
            strokeWidth = 12.dp,
            neonRadius = 24.dp,
        )
        Column(
            modifier = Modifier.fillMaxWidth(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = textRef(data.percentage),
                style = Typography.displayMedium,
                textAlign = TextAlign.Center,
            )
            val locale = remember { Locale.getDefault() }
            Text(
                text = textRef(data.text).uppercase(locale),
                style = Typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Factor(data: FactorData, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            StackedNeonProgressIndicator(
                progress = listOf(ProgressPart(data.progress, color)),
                background = Color.Gray,
                strokeWidth = 4.dp,
            )
            Icon(
                modifier = Modifier
                    .matchParentSize()
                    .padding(24.dp),
                imageVector = icon,
                contentDescription = null,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = textRef(data.text),
            style = Typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TimeSlider(data: TimeSliderData, onEvent: (Event) -> Unit, modifier: Modifier = Modifier) {
    Slider(
        modifier = modifier,
        value = data.value.epochSeconds.toFloat(),
        onValueChange = {
            val time = Instant.fromEpochSeconds(it.toLong())
            onEvent(Event.SelectTime(time))
        },
        valueRange = data.range.let {
            val start = it.start.epochSeconds.toFloat()
            val end = it.endInclusive.epochSeconds.toFloat()
            start..end
        },
    )
}

@Preview
@Composable
private fun PreviewSuccess() {
    SkylightTheme {
        FullScreenScaffold {
            Success(
                modifier = Modifier.fillMaxSize(),
                state = ViewState.Ready.PlaceVisible.Success(
                    place = PlaceData(TextRef.string("UMEÅ")),
                    auroraChance = AuroraChanceData(
                        progressStack = listOf(0.3f, 0.1f, 1f, 0.7f),
                        percentage = TextRef.string("92%"),
                        text = TextRef.string("EXCELLENT CHANCE"),
                    ),
                    clouds = FactorData(0.1f, TextRef.string("Clear skies")),
                    darkness = FactorData(1f, TextRef.string("Pitch black")),
                    kpIndex = FactorData(0.7f, TextRef.string("6+")),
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
}
