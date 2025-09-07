package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

@Composable
fun MultiColorLinearProgressIndicator(
    modifier: Modifier,
    progress: Float?,
) {
    val color = getColor(progress)
    val backgroundColor = if (progress != null) {
        color
    } else {
        Colors.onSurface
    }
    LinearProgressIndicator(
        modifier = modifier,
        color = color,
        trackColor = backgroundColor,
        progress = { progress ?: 0f },
    )
}

@Composable
private fun getColor(progress: Float?): Color {
    if (progress == null) {
        return Color.Transparent
    }
    return lerp(Colors.tertiary, Colors.primary, progress)
}
