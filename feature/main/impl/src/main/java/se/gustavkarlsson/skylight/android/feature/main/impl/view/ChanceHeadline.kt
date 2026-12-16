package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography

private const val DIM_ALPHA = 0.725f

/**
 * The forecast's headline: the chance, coloured and glowing by the score, with the selected time under it.
 */
@Composable
internal fun ChanceHeadline(
    title: String,
    subtitle: String,
    score: Float?,
    modifier: Modifier = Modifier,
) {
    val clamped = score?.coerceIn(0f, 1f)
    val color = clamped?.let { Colors.score(it) } ?: Colors.onSurfaceVariant
    val glyphAlpha = clamped?.let { DIM_ALPHA + (1f - DIM_ALPHA) * it } ?: 1f
    val shadow = clamped?.let { c ->
        Shadow(
            color = color.copy(alpha = 0.9f * c),
            offset = Offset.Zero,
            blurRadius = with(LocalDensity.current) { 14.dp.toPx() },
        )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            color = color.copy(alpha = glyphAlpha),
            style = Typography.displaySmall.copy(shadow = shadow),
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            color = Colors.onSurfaceVariant,
            style = Typography.titleMedium,
        )
    }
}

@Preview(widthDp = 412)
@Composable
private fun PreviewChanceHeadline() = SkylightTheme {
    Column(Modifier.background(Colors.background)) {
        ChanceHeadline(title = "High chance", subtitle = "Today 23:00", score = 0.9f)
        ChanceHeadline(title = "No chance", subtitle = "Right now", score = 0f)
    }
}
