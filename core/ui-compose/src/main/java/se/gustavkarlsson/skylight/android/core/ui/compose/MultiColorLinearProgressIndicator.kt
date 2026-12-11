package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val TRACK_ALPHA = 0.24f

@Composable
public fun MultiColorLinearProgressIndicator(
    modifier: Modifier,
    progress: Float?,
) {
    val color = getColor(progress)
    val trackColor = if (progress != null) {
        color.copy(alpha = TRACK_ALPHA)
    } else {
        Colors.onSurface.copy(alpha = TRACK_ALPHA)
    }
    LinearProgressIndicator(
        progress = { progress ?: 0f },
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Composable
private fun getColor(progress: Float?): Color {
    if (progress == null) {
        return Color.Transparent
    }
    return blend(Colors.tertiary, Colors.primary, progress)
}

private fun blend(first: Color, second: Color, ratio: Float): Color {
    val inverseRatio = 1 - ratio
    val alpha = (first.alpha * inverseRatio) + (second.alpha * ratio)
    val red = (first.red * inverseRatio) + (second.red * ratio)
    val green = (first.green * inverseRatio) + (second.green * ratio)
    val blue = (first.blue * inverseRatio) + (second.blue * ratio)
    return Color(red, green, blue, alpha)
}
