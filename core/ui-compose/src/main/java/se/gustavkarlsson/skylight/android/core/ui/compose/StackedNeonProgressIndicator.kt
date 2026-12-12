package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** One coloured part of a [StackedNeonProgressIndicator], with [progress] in 0..1. */
public data class ProgressPart(val progress: Float, val color: Color) {
    init {
        require(progress in 0f..1f) {
            "progress must be in 0..1 ($progress)"
        }
    }
}

/**
 * A circular progress indicator that stacks several coloured [ProgressPart]s, each taking an equal share of the
 * circle, with a neon glow around the stroke.
 *
 * Unfinished: parked here from the old m3 branch for the upcoming main screen redesign, and not used yet.
 */
@Composable
public fun StackedNeonProgressIndicator(
    progress: List<ProgressPart>,
    remainingGlowColor: Color,
    strokeWidth: Dp,
    modifier: Modifier = Modifier,
    neonRadius: Dp = strokeWidth * 2,
    neonAlphaMultiplier: Float = 1f,
) {
    val totalProgress = if (progress.isEmpty()) {
        0f
    } else {
        val total = progress.map { it.progress }.sum() / progress.size
        total.coerceIn(0f..1f)
    }
    val strokeWidthPx = with(LocalDensity.current) {
        strokeWidth.toPx()
    }
    val neonRadiusPx = with(LocalDensity.current) {
        neonRadius.toPx()
    }
    val pieces =
        rememberPieces(totalProgress, progress, strokeWidthPx, neonRadiusPx, neonAlphaMultiplier, remainingGlowColor)
    Canvas(
        modifier
            .aspectRatio(1f)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(totalProgress, 0f..1f)
            },
    ) {
        for (piece in pieces) {
            drawCircularIndicator(
                startAngle = piece.startAngle,
                sweepAngle = piece.sweepAngle,
                paint = piece.paint,
            )
        }
    }
}

@Composable
private fun rememberPieces(
    totalProgress: Float,
    progress: List<ProgressPart>,
    strokeWidthPx: Float,
    neonRadiusPx: Float,
    neonAlphaMultiplier: Float,
    remainingGlowColor: Color,
): List<CirclePiece> =
    remember(totalProgress, progress, strokeWidthPx, neonRadiusPx, neonAlphaMultiplier, remainingGlowColor) {
        val startAngle = 270f // Start at 12 o'clock
        val totalSweepAngle = totalProgress * 360f
        // Progress parts
        progress.fold(emptyList<CirclePiece>()) { list, part ->
            val startAngle = list.lastOrNull()?.let { it.startAngle + it.sweepAngle } ?: startAngle
            val sweepAngle = (part.progress * 360f) / progress.size
            val paint = createNeonPaint(
                strokeColor = part.color,
                strokeWidthPx = strokeWidthPx,
                neonColor = part.color.copy(alpha = part.color.alpha * neonAlphaMultiplier),
                neonRadiusPx = neonRadiusPx,
            )
            val piece = CirclePiece(startAngle = startAngle, sweepAngle = sweepAngle, paint = paint)
            list + piece
        } + run {
            // Remaining glow
            val paint = createNeonPaint(
                strokeColor = Color.Transparent,
                strokeWidthPx = strokeWidthPx,
                neonColor = remainingGlowColor.copy(alpha = remainingGlowColor.alpha * neonAlphaMultiplier),
                neonRadiusPx = neonRadiusPx,
            )
            CirclePiece(startAngle = startAngle + totalSweepAngle, sweepAngle = 360f - totalSweepAngle, paint = paint)
        }
    }

private fun createNeonPaint(strokeColor: Color, strokeWidthPx: Float, neonColor: Color, neonRadiusPx: Float): Paint {
    return Paint().also {
        it.color = strokeColor
        it.style = PaintingStyle.Stroke
        it.strokeWidth = strokeWidthPx
        it.nativePaint.setShadowLayer(
            neonRadiusPx,
            0f,
            0f,
            neonColor.toArgb(),
        )
    }
}

private data class CirclePiece(val startAngle: Float, val sweepAngle: Float, val paint: Paint)

private fun DrawScope.drawCircularIndicator(
    startAngle: Float,
    sweepAngle: Float,
    paint: Paint,
) {
    // To draw this circle we need a rect with edges that line up with the midpoint of the stroke.
    // To do this we need to remove half the stroke width from the total diameter for both sides.
    val diameterOffset = paint.strokeWidth / 2
    val arcDiameter = size.width - (2 * diameterOffset)
    drawIntoCanvas { canvas ->
        canvas.drawArc(
            left = diameterOffset,
            top = diameterOffset,
            right = diameterOffset + arcDiameter,
            bottom = diameterOffset + arcDiameter,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            paint = paint,
        )
    }
}

@Preview
@Composable
private fun StackedNeonProgressIndicatorPreview() {
    StackedNeonProgressIndicator(
        modifier = Modifier
            .padding(25.dp)
            .size(100.dp),
        progress = listOf(
            ProgressPart(0.25f, Color.Red),
            ProgressPart(0.5f, Color.Green),
            ProgressPart(1f, Color.Blue),
        ),
        remainingGlowColor = Color.Gray.copy(alpha = 0.3f),
        strokeWidth = 8.dp,
        neonRadius = 15.dp,
    )
}
