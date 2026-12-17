package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewFontScale
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.DayLabel
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorChart
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val BarSpacing = 4.dp
private val LabelSpacing = 4.dp
private const val PAST_ALPHA = 0.35f
private const val HIGHEST_KP_INDEX = 9.0

/**
 * Draws [chart] under a heading. The factor's value and takeaway say the gist of it in words, so screen readers get no
 * description of the drawing itself.
 */
@Composable
internal fun FactorChart(
    chart: FactorChart,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        when (chart) {
            is FactorChart.ClearSky -> {
                SectionHeading(stringResource(R.string.factor_weather_chart_heading))
                ClearSkyBars(chart)
            }
            is FactorChart.KpIndex -> KpIndexCharts(chart)
            is FactorChart.SunPath -> {
                SectionHeading(stringResource(R.string.factor_darkness_chart_heading))
                SunPathCurve(chart)
                if (chart.note != null) Note(textRef(chart.note))
            }
            is FactorChart.Latitude -> LatitudeCharts(chart)
        }
    }
}

@Composable
internal fun SectionHeading(text: String) {
    Text(
        modifier = Modifier
            .semantics { heading() }
            .padding(top = 4.dp, bottom = 8.dp),
        text = text.uppercase(Locale.ROOT),
        color = Colors.primary,
        style = Typography.labelMedium,
    )
}

@Composable
private fun Note(text: String) {
    Text(
        modifier = Modifier.padding(top = 8.dp),
        text = text,
        style = Typography.bodyMedium,
    )
}

@Composable
private fun ClearSkyBars(chart: FactorChart.ClearSky) {
    val colors = Colors
    val labels = rememberChartLabels()
    val hourLabels = chart.hours.map { textRef(it.label) }
    val clears = stringResource(R.string.factor_weather_clears_mark)
    Canvas(Modifier.fillMaxWidth().height(64.dp + (labels.height + LabelSpacing) * 2)) {
        // The mark's text goes above the bars, and the hours below
        val labelHeight = (labels.height + LabelSpacing).toPx()
        val barsBottom = size.height - labelHeight
        val barsHeight = barsBottom - labelHeight
        val slot = size.width / chart.hours.size
        chart.hours.forEachIndexed { index, hour ->
            drawBar(
                left = slot * index + BarSpacing.toPx() / 2,
                width = slot - BarSpacing.toPx(),
                bottom = barsBottom,
                height = barsHeight * hour.clearFraction,
                color = colors.score(hour.score.toFloat()),
            )
            if (index % 2 == 0) {
                drawLabel(labels, hourLabels[index], centerX = slot * (index + 0.5f), top = size.height - labels.height.toPx())
            }
        }
        if (chart.clearsAt != null) {
            val x = slot * chart.clearsAt
            drawMark(labels, x, top = 0f, bottom = barsBottom, color = colors.tertiary)
            drawLabelBeside(labels, clears, x = x, top = 0f, color = colors.tertiary)
        }
    }
}

@Composable
private fun KpIndexCharts(chart: FactorChart.KpIndex) {
    val scaleRange = chart.scale.first().first.toInt()..chart.scale.last().first.toInt()
    Scale(
        range = scaleRange,
        scores = chart.scale.map { it.second },
        value = chart.value,
        ticks = chart.scale.map { it.first.toInt() },
        formatTick = { it.toString() },
        mark = chart.sufficientValue,
        markText = stringResource(R.string.factor_kp_index_sufficient_mark),
    )
    Note(textRef(chart.sufficientText))
    if (chart.blocks.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        SectionHeading(stringResource(R.string.factor_kp_index_chart_heading))
        KpIndexBars(chart)
    }
}

@Composable
private fun KpIndexBars(chart: FactorChart.KpIndex) {
    val colors = Colors
    val labels = rememberChartLabels()
    val dayLabels = chart.dayLabels.map { it.index to textRef(it.text) }
    Canvas(Modifier.fillMaxWidth().height(56.dp + LabelSpacing + labels.height)) {
        val barsHeight = size.height - LabelSpacing.toPx() - labels.height.toPx()
        val slot = size.width / chart.blocks.size
        val spacing = min(BarSpacing.toPx(), slot / 4)
        chart.blocks.forEachIndexed { index, block ->
            drawBar(
                left = slot * index + spacing / 2,
                width = slot - spacing,
                bottom = barsHeight,
                height = barsHeight * (block.value / HIGHEST_KP_INDEX).toFloat(),
                color = colors.score(block.score.toFloat()).copy(alpha = if (block.isPast) PAST_ALPHA else 1f),
            )
        }
        if (chart.sufficientValue != null) {
            val y = barsHeight * (1 - chart.sufficientValue / HIGHEST_KP_INDEX).toFloat()
            drawDashedLine(labels, colors.onSurface.copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y))
        }
        dayLabels.forEach { (index, text) ->
            drawDay(labels, text, x = slot * index, top = barsHeight, color = colors.material.outline)
        }
    }
}

@Composable
private fun SunPathCurve(chart: FactorChart.SunPath) {
    val colors = Colors
    val labels = rememberChartLabels()
    val path = remember { Path() }
    val hourLabels = chart.hourLabels.map { it.position to textRef(it.text) }
    val horizon = stringResource(R.string.factor_darkness_horizon_mark)
    val darkEnough = stringResource(R.string.factor_darkness_dark_enough_mark)
    Canvas(Modifier.fillMaxWidth().height(104.dp + LabelSpacing + labels.height)) {
        val height = size.height - LabelSpacing.toPx() - labels.height.toPx()
        val dotRadius = 5.dp.toPx()
        // Both lines are always visible, also when the sun stays above or below them
        val highest = max(chart.elevations.max(), 0.0) + 8
        val lowest = min(chart.elevations.min(), chart.darkEnoughElevation) - 8
        fun x(position: Float) = dotRadius + (size.width - dotRadius * 2) * position
        fun y(elevation: Double) = (height * (highest - elevation) / (highest - lowest)).toFloat()

        // Darker means more teal, like the night in the rest of the app
        val nightTop = y(0.0)
        val nightBottom = y(chart.darkEnoughElevation)
        drawRect(
            Brush.verticalGradient(
                listOf(colors.primary.copy(alpha = 0.02f), colors.primary.copy(alpha = 0.16f)),
                startY = nightTop,
                endY = nightBottom,
            ),
            topLeft = Offset(0f, nightTop),
            size = Size(size.width, height - nightTop),
        )
        drawLine(colors.material.outline, Offset(0f, nightTop), Offset(size.width, nightTop), 1.dp.toPx())
        drawDashedLine(labels, colors.material.outline, Offset(0f, nightBottom), Offset(size.width, nightBottom))

        path.rewind()
        chart.elevations.forEachIndexed { index, elevation ->
            val pointX = x(index.toFloat() / chart.elevations.lastIndex)
            if (index == 0) path.moveTo(pointX, y(elevation)) else path.lineTo(pointX, y(elevation))
        }
        drawPath(path, colors.onSurface, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val dot = Offset(x(0f), y(chart.elevations.first()))
        drawCircle(colors.material.surfaceContainer, dotRadius + 2.dp.toPx(), dot)
        drawCircle(colors.tertiary, dotRadius, dot)

        listOf(nightTop to horizon, nightBottom to darkEnough).forEach { (lineY, text) ->
            drawLineLabel(labels, text, lineY, chart.elevations.map { y(it) })
        }
        hourLabels.forEach { (position, text) ->
            drawLabel(labels, text, centerX = x(position), top = size.height - labels.height.toPx())
        }
    }
}

@Composable
private fun LatitudeCharts(chart: FactorChart.Latitude) {
    Row(
        modifier = Modifier.padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PolarMap(chart, Modifier.size(140.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.factor_geomag_location_map_legend), style = Typography.bodyMedium)
            if (chart.isCurrentLocation) {
                Text(
                    modifier = Modifier
                        .background(Colors.material.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    text = stringResource(R.string.factor_geomag_location_only_changes_if_you_move),
                    color = Colors.material.onPrimaryContainer,
                    style = Typography.labelMedium,
                )
            }
        }
    }
    val scaleRange = chart.scale.first().first.toInt()..chart.scale.last().first.toInt()
    Scale(
        range = scaleRange,
        scores = chart.scale.map { it.second },
        value = chart.latitude,
        ticks = listOf(55, 60, chart.bestLatitude, 75),
        formatTick = { "$it°" },
        mark = chart.bestLatitude.toDouble(),
        markText = stringResource(R.string.factor_geomag_location_best),
    )
}

/** The earth from above the geomagnetic pole. Only the distance to the pole means something, not the direction. */
@Composable
private fun PolarMap(
    chart: FactorChart.Latitude,
    modifier: Modifier = Modifier,
) {
    val colors = Colors
    val labels = rememberChartLabels()
    val placeText = stringResource(
        if (chart.isCurrentLocation) {
            R.string.factor_geomag_location_map_you
        } else {
            R.string.factor_geomag_location_map_here
        },
    )
    Canvas(modifier) {
        val radius = size.minDimension / 2
        val outerLatitude = chart.scale.first().first
        fun radiusOf(latitude: Double) = radius * ((90 - latitude) / (90 - outerLatitude)).toFloat()
        drawCircle(colors.material.surfaceContainerHighest, radius)
        val ovalCenter = radiusOf(chart.bestLatitude.toDouble()) / radius
        val oval = colors.primary
        drawCircle(
            Brush.radialGradient(
                ovalCenter - OVAL_WIDTH to oval.copy(alpha = 0f),
                ovalCenter to oval.copy(alpha = 0.6f),
                ovalCenter + OVAL_WIDTH to oval.copy(alpha = 0f),
                center = center,
                radius = radius,
            ),
            radius,
        )
        val dashed = Stroke(1.dp.toPx(), pathEffect = labels.dash)
        listOf(60.0, 70.0, 80.0).forEach { drawCircle(colors.material.outline, radiusOf(it), style = dashed, alpha = 0.6f) }
        drawCircle(colors.onSurfaceVariant, 2.dp.toPx())
        // Too far south is on the edge
        val distance = radiusOf(chart.latitude).coerceAtMost(radius - 4.dp.toPx())
        val angle = Math.toRadians(PLACE_ANGLE_DEGREES)
        val place = center + Offset((cos(angle) * distance).toFloat(), (sin(angle) * distance).toFloat())
        drawCircle(colors.tertiary.copy(alpha = 0.35f), 8.dp.toPx(), place)
        drawCircle(colors.tertiary, 4.dp.toPx(), place)
        val text = labels.measurer.measure(placeText, labels.style.copy(color = colors.onSurface))
        drawText(text, topLeft = Offset(place.x + 10.dp.toPx(), place.y - text.size.height / 2f))
    }
}

private const val OVAL_WIDTH = 0.17f
private const val PLACE_ANGLE_DEGREES = 125.0

/**
 * A line from the first to the last value of [range], coloured by the score at each value.
 *
 * @param value Where to put the thumb. Values outside the range are at the nearest end.
 * @param mark A value to mark with [markText], or null for none.
 */
@Composable
private fun Scale(
    range: IntRange,
    scores: List<Double>,
    value: Double,
    ticks: List<Int>,
    formatTick: (Int) -> String,
    mark: Double?,
    markText: String,
) {
    val colors = Colors
    val labels = rememberChartLabels()
    val trackHeight = 10.dp
    val thumbWidth = 4.dp
    val thumbHeight = 22.dp
    Canvas(Modifier.fillMaxWidth().height(labels.height * 2 + LabelSpacing * 2 + thumbHeight)) {
        val inset = thumbWidth.toPx() / 2
        val width = size.width - inset * 2
        fun x(value: Double) =
            inset + width * ((value - range.first) / (range.last - range.first)).toFloat().coerceIn(0f, 1f)
        val centerY = (labels.height + LabelSpacing + thumbHeight / 2).toPx()
        val trackTop = centerY - trackHeight.toPx() / 2
        drawRoundRect(
            Brush.horizontalGradient(scores.map { colors.score(it.toFloat()) }, startX = inset, endX = inset + width),
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackHeight.toPx()),
            cornerRadius = CornerRadius(trackHeight.toPx() / 2),
        )
        if (mark != null) {
            val markX = x(mark)
            drawMark(labels, markX, top = 0f, bottom = trackTop, color = colors.onSurface)
            drawLabelBeside(labels, markText, markX, top = 0f, color = colors.onSurface)
        }
        val thumb = Size(thumbWidth.toPx(), thumbHeight.toPx())
        val thumbTopLeft = Offset(x(value) - thumb.width / 2, centerY - thumb.height / 2)
        val gap = 2.dp.toPx()
        // A gap around the thumb, to see it on the bright track
        drawRoundRect(
            colors.material.surfaceContainer,
            topLeft = thumbTopLeft - Offset(gap, 0f),
            size = Size(thumb.width + gap * 2, thumb.height),
            cornerRadius = CornerRadius(gap * 2),
        )
        drawRoundRect(colors.onSurface, thumbTopLeft, thumb, CornerRadius(thumb.width / 2))
        ticks.forEach { tick ->
            drawLabel(labels, formatTick(tick), centerX = x(tick.toDouble()), top = size.height - labels.height.toPx())
        }
    }
}

private class ChartLabels(
    val measurer: TextMeasurer,
    val style: TextStyle,
    val height: Dp,
    val dash: PathEffect,
)

@Composable
private fun rememberChartLabels(): ChartLabels {
    val measurer = rememberTextMeasurer()
    val style = Typography.labelSmall.copy(color = Colors.onSurfaceVariant)
    val density = LocalDensity.current
    return remember(measurer, style, density) {
        ChartLabels(
            measurer = measurer,
            style = style,
            height = with(density) { measurer.measure("0", style).size.height.toDp() },
            dash = with(density) { PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())) },
        )
    }
}

/** Draws a label centred on [centerX], but never outside the drawing. */
private fun DrawScope.drawLabel(labels: ChartLabels, text: String, centerX: Float, top: Float) {
    val layout = labels.measurer.measure(text, labels.style)
    val left = (centerX - layout.size.width / 2f).coerceIn(0f, max(0f, size.width - layout.size.width))
    drawText(layout, topLeft = Offset(left, top))
}

/** Draws a label to the right of [x], or to the left of it if there's no room. */
private fun DrawScope.drawLabelBeside(
    labels: ChartLabels,
    text: String,
    x: Float,
    top: Float,
    color: Color,
) {
    val layout = labels.measurer.measure(text, labels.style.copy(color = color))
    val spacing = LabelSpacing.toPx()
    val right = x + spacing
    val left = if (right + layout.size.width <= size.width) right else x - spacing - layout.size.width
    drawText(layout, topLeft = Offset(left, top))
}

/** Draws a label just above a horizontal line, where [curve] (heights, evenly spaced) is the furthest away. */
private fun DrawScope.drawLineLabel(
    labels: ChartLabels,
    text: String,
    lineY: Float,
    curve: List<Float>,
) {
    val layout = labels.measurer.measure(text, labels.style)
    val top = lineY - layout.size.height - 1.dp.toPx()
    val spacing = LabelSpacing.toPx()
    val lefts = listOf(spacing, (size.width - layout.size.width) / 2, size.width - layout.size.width - spacing)
    val left = lefts.maxBy { left ->
        val from = (left / size.width * curve.lastIndex).toInt()
        val to = ((left + layout.size.width) / size.width * curve.lastIndex).toInt() + 1
        curve.subList(from.coerceAtLeast(0), to.coerceAtMost(curve.lastIndex) + 1)
            .minOf { y -> max(top - y, y - lineY) }
    }
    drawText(layout, topLeft = Offset(left, top))
}

/** Draws the name of a day from where it starts, unless it starts too close to the end. */
private fun DrawScope.drawDay(labels: ChartLabels, text: String, x: Float, top: Float, color: Color) {
    val layout = labels.measurer.measure(text, labels.style)
    val left = x + LabelSpacing.toPx()
    if (left + layout.size.width > size.width) return
    drawLine(color, Offset(x, top), Offset(x, top + 4.dp.toPx()), 1.dp.toPx())
    drawText(layout, topLeft = Offset(left, top + LabelSpacing.toPx()))
}

/** Draws a bar with rounded corners at the top. */
private fun DrawScope.drawBar(left: Float, width: Float, bottom: Float, height: Float, color: Color) {
    val radius = 3.dp.toPx()
    // Also nothing at all is a bar, to tell it from a missing one
    val visibleHeight = max(height, 3.dp.toPx())
    val top = bottom - visibleHeight
    clipRect(left = left, top = top, right = left + width, bottom = bottom) {
        drawRoundRect(color, Offset(left, top), Size(width, visibleHeight + radius), CornerRadius(radius))
    }
}

private fun DrawScope.drawMark(labels: ChartLabels, x: Float, top: Float, bottom: Float, color: Color) =
    drawDashedLine(labels, color, Offset(x, top), Offset(x, bottom))

private fun DrawScope.drawDashedLine(labels: ChartLabels, color: Color, start: Offset, end: Offset) =
    drawLine(color, start, end, strokeWidth = 1.dp.toPx(), pathEffect = labels.dash)

internal object PreviewFactorCharts {
    private fun text(text: Any) = TextRef.string(text.toString())

    val clearSky = FactorChart.ClearSky(
        hours = listOf(55, 48, 40, 28, 15, 10, 8, 8, 10, 12, 18, 100).mapIndexed { index, clouds ->
            FactorChart.ClearSky.Hour(
                label = text(((23 + index) % 24).toString().padStart(2, '0')),
                clearFraction = 1 - clouds / 100f,
                score = (1 - clouds / 50.0).coerceAtLeast(0.0),
            )
        },
        clearsAt = 4f,
    )
    val kpIndex = FactorChart.KpIndex(
        value = 4.33,
        scale = (0..9).map { it.toDouble() to ((it - 1) / 7.0).coerceIn(0.0, 1.0) },
        sufficientValue = 3.67,
        sufficientText = text("At this latitude, Kp 4- or more is usually enough."),
        blocks = listOf(4, 4, 4, 3, 3, 2, 2, 3, 3, 3, 3, 3, 4, 5, 6, 6, 5, 4, 3, 3, 2, 1, 0, 1).mapIndexed { index, value ->
            FactorChart.KpIndex.Block(
                value = value.toDouble(),
                score = ((value - 1) / 7.0).coerceIn(0.0, 1.0),
                isPast = index < 2,
            )
        },
        dayLabels = listOf(DayLabel(1, text("Sat")), DayLabel(9, text("Sun")), DayLabel(17, text("Mon"))),
    )
    val kpIndexWithoutForecast = kpIndex.copy(
        value = 0.0,
        sufficientValue = null,
        sufficientText = text("At this latitude, even the highest Kp index is rarely enough."),
        blocks = emptyList(),
        dayLabels = emptyList(),
    )
    val sunPath = sunPath(middle = -22.5, swing = 22.0, note = "It's polar night: the sun doesn't rise.")
    val sunPathWithDay = sunPath(middle = -8.0, swing = 33.0, note = null)
    val sunPathMidnightSun = sunPath(middle = 23.0, swing = 22.0, note = "It's midnight sun: the sun doesn't set.")
    val latitude = FactorChart.Latitude(
        latitude = 65.2,
        scale = (50..80).map { it.toDouble() to (1 - kotlin.math.abs(it - 67) / 13.0) },
        bestLatitude = 67,
        isCurrentLocation = true,
    )
    val latitudeFarAway = latitude.copy(latitude = 31.0, isCurrentLocation = false)

    private fun sunPath(middle: Double, swing: Double, note: String?) = FactorChart.SunPath(
        elevations = List(49) { middle + swing * cos(2 * Math.PI * (22 + it / 2.0 - 12) / 24) },
        hourLabels = List(6) { FactorChart.SunPath.HourLabel((2 + it * 4) / 24f, text((it * 4).toString().padStart(2, '0'))) },
        darkEnoughElevation = -12.0,
        note = note?.let(::text),
    )
}

@PreviewScreenSizes
@Composable
private fun PreviewClearSky() = PreviewFactorChart(PreviewFactorCharts.clearSky)

@PreviewScreenSizes
@Composable
private fun PreviewKpIndex() = PreviewFactorChart(PreviewFactorCharts.kpIndex)

@PreviewScreenSizes
@Composable
private fun PreviewKpIndexWithoutForecast() = PreviewFactorChart(PreviewFactorCharts.kpIndexWithoutForecast)

@PreviewScreenSizes
@Composable
private fun PreviewSunPath() = PreviewFactorChart(PreviewFactorCharts.sunPath)

@PreviewScreenSizes
@Composable
private fun PreviewSunPathWithDay() = PreviewFactorChart(PreviewFactorCharts.sunPathWithDay)

@PreviewScreenSizes
@Composable
private fun PreviewSunPathMidnightSun() = PreviewFactorChart(PreviewFactorCharts.sunPathMidnightSun)

@PreviewScreenSizes
@Composable
private fun PreviewLatitude() = PreviewFactorChart(PreviewFactorCharts.latitude)

@PreviewScreenSizes
@Composable
private fun PreviewLatitudeFarAway() = PreviewFactorChart(PreviewFactorCharts.latitudeFarAway)

@PreviewFontScale
@Composable
private fun PreviewKpIndexLargeFont() = PreviewFactorChart(PreviewFactorCharts.kpIndex)

@Composable
private fun PreviewFactorChart(chart: FactorChart) = SkylightPreview {
    FactorChart(
        chart = chart,
        modifier = Modifier
            .background(Colors.material.surfaceContainer)
            .padding(24.dp),
    )
}
