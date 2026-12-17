package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ioki.textref.TextRef
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.PreviewScreenSizes
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorItem
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Takeaway
import se.gustavkarlsson.skylight.android.service.aurora.Factor
import kotlin.math.roundToInt

private const val RING_COUNT = 4
private const val MAX_RADIUS_OF_WIDTH = 0.29f
private const val POLYGON_FILL_ALPHA = 0.18f
private const val GLOW_ALPHA = 0.4f
private const val DIMMED_ALPHA = 0.5f
private const val GRID_ID = "grid"

private val BadgeSize = 40.dp
private val GlowRadius = 34.dp
private val RingWidth = 2.dp
private val ShownRingWidth = 4.5.dp
private val DefaultAnimationSpec = spring<Float>(stiffness = Spring.StiffnessMediumLow)

/**
 * A star diagram of the aurora factors. Each axis is as long as its factor's score, and ends in a badge with the
 * factor's icon and value.
 *
 * @param shownFactor The factor there are details about on screen, if any. Its badge stands out.
 * @param expanded Whether those details are fully open, which dims the other badges.
 * @param starAnimationSpec How the star changes shape when the scores change.
 * @param colorAnimationSpec How the badges change colour and glow when the scores change. It animates the score
 * that the colour stands for, so going from red to green passes amber.
 */
@Composable
internal fun FactorStar(
    items: List<FactorItem>,
    onFactorClick: (Factor) -> Unit,
    modifier: Modifier = Modifier,
    shownFactor: Factor? = null,
    expanded: Boolean = false,
    starAnimationSpec: AnimationSpec<Float> = DefaultAnimationSpec,
    colorAnimationSpec: AnimationSpec<Float> = DefaultAnimationSpec,
    badgeModifier: @Composable (Factor) -> Modifier = { Modifier },
) {
    val starScores = items.associate { item ->
        item.factor to key(item.factor) {
            animateFloatAsState(item.score?.toFloat() ?: 0f, starAnimationSpec)
        }
    }
    Layout(
        modifier = modifier,
        content = {
            StarCanvas(
                modifier = Modifier.layoutId(GRID_ID),
                // A bouncy animation must not push a point past the centre, to the opposite axis
                score = { factor -> starScores[factor]?.value?.coerceAtLeast(0f) ?: 0f },
            )
            items.forEach { item ->
                key(item.factor) {
                    FactorButton(
                        modifier = Modifier.layoutId(item.factor),
                        item = item,
                        colorAnimationSpec = colorAnimationSpec,
                        style = when {
                            item.factor == shownFactor -> if (expanded) BadgeStyle.Expanded else BadgeStyle.Peeking
                            shownFactor != null && expanded -> BadgeStyle.Dimmed
                            else -> BadgeStyle.Normal
                        },
                        onClick = { onFactorClick(item.factor) },
                        badgeModifier = badgeModifier(item.factor),
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val halfBadge = BadgeSize.roundToPx() / 2
        val buttons = measurables.filter { it.layoutId is Factor }.associate { measurable ->
            measurable.layoutId as Factor to measurable.measure(Constraints(maxWidth = width / 2))
        }
        // How far the top and bottom buttons reach beyond the centres of their badges
        val above = (buttons[Factor.KP_INDEX]?.height ?: 0) - halfBadge
        val below = (buttons[Factor.WEATHER]?.height ?: 0) - halfBadge
        val widestSide = maxOf(
            buttons[Factor.GEOMAG_LOCATION]?.width ?: 0,
            buttons[Factor.DARKNESS]?.width ?: 0,
        )
        val radius = minOf(
            (width * MAX_RADIUS_OF_WIDTH).roundToInt(),
            (width - widestSide) / 2,
            (height - above - below) / 2,
        ).coerceAtLeast(0)
        val grid = measurables.first { it.layoutId == GRID_ID }
            .measure(Constraints.fixed(radius * 2, radius * 2))

        layout(width, height) {
            val centerX = width / 2
            val centerY = (height + above - below) / 2
            grid.place(centerX - radius, centerY - radius)
            buttons.forEach { (factor, button) ->
                val badgeX = centerX + (factor.direction.x * radius).roundToInt()
                val badgeY = centerY + (factor.direction.y * radius).roundToInt()
                val badgeTop = if (factor.valueAboveBadge) button.height - halfBadge else halfBadge
                button.place(badgeX - button.width / 2, badgeY - badgeTop)
            }
        }
    }
}

@Composable
private fun StarCanvas(
    score: (Factor) -> Float,
    modifier: Modifier = Modifier,
) {
    val gridColor = Colors.material.outline.copy(alpha = 0.5f)
    val starColor = Colors.primary
    Spacer(
        modifier.drawWithCache {
            val center = size.center
            val radius = size.minDimension / 2
            val gridStyle = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 4.dp.toPx())),
            )
            val gridPaths = (1..RING_COUNT).map { ring ->
                Path().apply { buildStar(center, radius) { ring / RING_COUNT.toFloat() } }
            }
            val star = Path()
            onDrawBehind {
                gridPaths.forEach { drawPath(it, gridColor, style = gridStyle) }
                drawLine(gridColor, Offset(0f, center.y), Offset(size.width, center.y), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(center.x, 0f), Offset(center.x, size.height), strokeWidth = 1.dp.toPx())
                star.rewind()
                star.buildStar(center, radius, score)
                drawPath(star, starColor, alpha = POLYGON_FILL_ALPHA)
                drawPath(star, starColor, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
            }
        },
    )
}

/** Fills [this] path with a point on each axis at [length] (0..1) from the centre, then closes it. */
private fun Path.buildStar(center: Offset, radius: Float, length: (Factor) -> Float) {
    clockwiseFactors.forEachIndexed { index, factor ->
        val point = center + factor.direction * (radius * length(factor))
        if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}

private enum class BadgeStyle(
    val ringWidth: Dp = RingWidth,
    val filled: Boolean = false,
    val alpha: Float = 1f,
) {
    Normal,
    Peeking(ringWidth = ShownRingWidth),
    Expanded(filled = true),
    Dimmed(alpha = DIMMED_ALPHA),
}

@Composable
private fun FactorButton(
    item: FactorItem,
    colorAnimationSpec: AnimationSpec<Float>,
    style: BadgeStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeModifier: Modifier = Modifier,
) {
    val title = textRef(item.title)
    val value = when {
        item.errorText != null -> textRef(item.errorText)
        item.score == null -> stringResource(R.string.factor_loading)
        else -> textRef(item.valueText)
    }
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .widthIn(min = 48.dp)
            .clickable(
                interactionSource = interactionSource,
                // Drawn by the badge
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                contentDescription = title
                stateDescription = value
                selected = style == BadgeStyle.Peeking || style == BadgeStyle.Expanded
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (item.factor.valueAboveBadge) ValuePill(item.valueText)
        Badge(
            icon = item.factor.icon,
            score = item.score?.toFloat(),
            colorAnimationSpec = colorAnimationSpec,
            style = style,
            interactionSource = interactionSource,
            badgeModifier = badgeModifier,
        )
        if (!item.factor.valueAboveBadge) ValuePill(item.valueText)
    }
}

@Composable
private fun Badge(
    @DrawableRes icon: Int,
    score: Float?,
    colorAnimationSpec: AnimationSpec<Float>,
    style: BadgeStyle,
    interactionSource: MutableInteractionSource,
    badgeModifier: Modifier = Modifier,
) {
    val colors = Colors
    val neutral = colors.onSurfaceVariant
    val surface = colors.material.surfaceContainerHigh
    val animatedScore by animateFloatAsState(score ?: 0f, colorAnimationSpec)
    val coloured by animateFloatAsState(if (score != null) 1f else 0f, colorAnimationSpec)
    val filled by animateFloatAsState(if (style.filled) 1f else 0f)
    val alpha by animateFloatAsState(style.alpha)
    val ringWidth by animateDpAsState(style.ringWidth)
    // Dims by blending with the badge's own colour, so that the star stays hidden behind it
    val color = { lerp(surface, lerp(neutral, colors.score(animatedScore), coloured.coerceIn(0f, 1f)), alpha) }
    Box(
        modifier = Modifier
            .size(BadgeSize)
            .then(badgeModifier)
            .drawBehind {
                val glow = color().copy(alpha = (GLOW_ALPHA * animatedScore * coloured * alpha).coerceIn(0f, 1f))
                val radius = GlowRadius.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        BadgeSize / 2 / GlowRadius to glow,
                        // Fades quickly at first, for a soft edge
                        0.75f to glow.copy(alpha = glow.alpha * 0.3f),
                        1f to glow.copy(alpha = 0f),
                        radius = radius,
                    ),
                    radius = radius,
                )
            }
            .drawBehind {
                drawCircle(lerp(surface, color(), filled))
                // Grows outwards, to leave the icon its space
                val width = ringWidth.toPx()
                val inset = RingWidth.toPx()
                drawCircle(color(), radius = size.minDimension / 2 - inset + width / 2, style = Stroke(width))
            }
            .clip(CircleShape)
            .indication(interactionSource, ripple()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(icon),
            tint = { lerp(color(), surface, filled) },
            contentDescription = null,
        )
    }
}

@Composable
private fun ValuePill(text: TextRef) {
    Text(
        modifier = Modifier
            // Above the glow of the badge
            .zIndex(1f)
            // The button around it already says the value
            .clearAndSetSemantics {}
            .background(Colors.material.surfaceContainer, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        text = textRef(text),
        style = Typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The factors in the order of their axes, from the top. */
private val clockwiseFactors = listOf(
    Factor.KP_INDEX,
    Factor.DARKNESS,
    Factor.WEATHER,
    Factor.GEOMAG_LOCATION,
)

private val Factor.direction: Offset
    get() = when (this) {
        Factor.KP_INDEX -> Offset(0f, -1f)
        Factor.DARKNESS -> Offset(1f, 0f)
        Factor.WEATHER -> Offset(0f, 1f)
        Factor.GEOMAG_LOCATION -> Offset(-1f, 0f)
    }

private val Factor.valueAboveBadge: Boolean
    get() = this == Factor.KP_INDEX

@get:DrawableRes
internal val Factor.icon: Int
    get() = when (this) {
        Factor.KP_INDEX -> SkylightIcons.Waves
        Factor.DARKNESS -> SkylightIcons.DarkModeFilled
        Factor.WEATHER -> SkylightIcons.CloudFilled
        Factor.GEOMAG_LOCATION -> SkylightIcons.GlobeFilled
    }

internal object PreviewFactorItems {
    val typical = items(0.6 to "Kp 4", 0.95 to "100%", 0.45 to "Overcast", 0.85 to "65°")
    val high = items(1.0 to "Kp 8", 1.0 to "100%", 1.0 to "Clear", 1.0 to "67°")
    val low = items(0.0 to "Kp 0", 0.0 to "0%", 0.0 to "Very cloudy", 0.0 to "35°")
    val loadingAndError = items(null to "…", 0.95 to "100%", null to "?", 0.85 to "65°")

    /** [values] are clockwise from the top. */
    private fun items(vararg values: Pair<Double?, String>): List<FactorItem> =
        clockwiseFactors.zip(values) { factor, (score, value) ->
            FactorItem(
                factor = factor,
                title = TextRef.string(factor.name),
                valueText = TextRef.string(value),
                detailedValueText = TextRef.string(value),
                valueContextText = TextRef.string("some value · Today 23:00").takeIf { score != null },
                takeaway = when {
                    value == "?" -> Takeaway(TextRef.string("No internet connection"))
                    score == null -> Takeaway(TextRef.string("Loading"))
                    else -> Takeaway(
                        text = TextRef.string("Good enough until 07:50, and again from 16:10."),
                        highlights = listOf(TextRef.string("07:50"), TextRef.string("16:10")),
                    )
                },
                chart = when (factor) {
                    Factor.KP_INDEX -> PreviewFactorCharts.kpIndex
                    Factor.DARKNESS -> PreviewFactorCharts.sunPath
                    Factor.WEATHER -> PreviewFactorCharts.clearSky
                    Factor.GEOMAG_LOCATION -> PreviewFactorCharts.latitude
                }.takeIf { score != null },
                descriptionText = TextRef.string(
                    "This is a longer text about what the factor is and how it affects the aurora. It takes up a " +
                        "few lines, so that it's clear what the details look like with real texts.",
                ),
                score = score,
                errorText = if (value == "?") TextRef.string("No internet connection") else null,
            )
        }
}

@PreviewScreenSizes
@Composable
private fun PreviewTypical() = PreviewFactorStar(PreviewFactorItems.typical)

@PreviewScreenSizes
@Composable
private fun PreviewHigh() = PreviewFactorStar(PreviewFactorItems.high)

@PreviewScreenSizes
@Composable
private fun PreviewLow() = PreviewFactorStar(PreviewFactorItems.low)

@PreviewScreenSizes
@Composable
private fun PreviewLoadingAndError() = PreviewFactorStar(PreviewFactorItems.loadingAndError)

@PreviewScreenSizes
@Composable
private fun PreviewPeeking() = PreviewFactorStar(PreviewFactorItems.typical, shownFactor = Factor.WEATHER)

@PreviewScreenSizes
@Composable
private fun PreviewExpanded() =
    PreviewFactorStar(PreviewFactorItems.typical, shownFactor = Factor.WEATHER, expanded = true)

@Composable
private fun PreviewFactorStar(
    items: List<FactorItem>,
    shownFactor: Factor? = null,
    expanded: Boolean = false,
) = SkylightPreview {
    FactorStar(
        items = items,
        onFactorClick = {},
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        shownFactor = shownFactor,
        expanded = expanded,
    )
}
