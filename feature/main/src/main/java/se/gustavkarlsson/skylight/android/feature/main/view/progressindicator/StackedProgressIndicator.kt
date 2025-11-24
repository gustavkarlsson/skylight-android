package se.gustavkarlsson.skylight.android.feature.main.view.progressindicator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ProgressChunk(val progress: Float, val color: Color) {
    init {
        require(progress in 0f..1f) {
            "progress must be in 0..1 ($progress)"
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StackedProgressIndicator(
    progress: List<ProgressChunk>,
    modifier: Modifier = Modifier,
    background: Color = Color.Gray.copy(alpha = 0.5f), // FIXME update
    strokeWidth: Dp = 4.dp,
) {
    val stroke = with(LocalDensity.current) { Stroke(width = strokeWidth.toPx()) }
    val totalProgress = if (progress.isEmpty()) {
        0f
    } else {
        val total = progress.map { it.progress }.sum() / progress.size
        total.coerceIn(0f..1f)
    }
    Canvas(
        modifier
            .aspectRatio(1f)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(totalProgress, 0f..1f)
            },
    ) {
        // Start at 12 o'clock
        val startAngle = 270f
        val totalSweep = totalProgress * 360f
        val pieces = progress.fold(emptyList<CirclePiece>()) { list, chunk ->
            val startAngle = list.lastOrNull()?.let { it.startAngle + it.sweep } ?: startAngle
            val sweep = (chunk.progress * 360f) / progress.size
            val piece = CirclePiece(startAngle = startAngle, sweep = sweep, chunk.color)
            list + piece
        } + CirclePiece(startAngle = startAngle + totalSweep, sweep = 360f - totalSweep, background)

        for (piece in pieces) {
            drawCircularIndicator(
                startAngle = piece.startAngle,
                sweep = piece.sweep,
                color = piece.color,
                stroke = stroke,
            )
        }
    }
}

private data class CirclePiece(val startAngle: Float, val sweep: Float, val color: Color)

private fun DrawScope.drawCircularIndicator(
    startAngle: Float,
    sweep: Float,
    color: Color,
    stroke: Stroke,
) {
    // To draw this circle we need a rect with edges that line up with the midpoint of the stroke.
    // To do this we need to remove half the stroke width from the total diameter for both sides.
    val diameterOffset = stroke.width / 2
    val arcDimen = size.width - 2 * diameterOffset
    drawArc(
        color = color, // FIXME change to brush with gradients
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(diameterOffset, diameterOffset),
        size = Size(arcDimen, arcDimen),
        style = stroke,
    )
}

@Preview
@Composable
private fun StackedProgressIndicatorPreview() {
    StackedProgressIndicator(
        modifier = Modifier.size(100.dp),
        progress = listOf(
            ProgressChunk(0.25f, Color.Red),
            ProgressChunk(0.5f, Color.Green),
            ProgressChunk(1f, Color.Blue),
        ),
    )
}
