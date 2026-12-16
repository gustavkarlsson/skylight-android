package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorItem
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Takeaway

private val HorizontalPadding = 24.dp

/** The factor's value colour, following the score ramp, or a muted colour while unknown. */
internal val FactorItem.valueColor: Color
    @Composable
    get() = if (score != null) Colors.score(score.toFloat()) else Colors.onSurfaceVariant

/**
 * The factor's details, in place of the forecast. The badge is the shared element that flies in from the star.
 */
@Composable
internal fun FactorDetailsContent(
    item: FactorItem,
    onClose: () -> Unit,
    badgeModifier: Modifier,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                // The close button has some space of its own
                .padding(start = HorizontalPadding, end = HorizontalPadding - 12.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FactorBadge(item, modifier = badgeModifier)
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .semantics { heading() },
                text = textRef(item.title),
                style = Typography.titleLarge,
            )
            IconButton(onClick = onClose) {
                Icon(
                    painter = painterResource(SkylightIcons.Close),
                    contentDescription = stringResource(R.string.factor_close),
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = HorizontalPadding)) {
            Row(
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    modifier = Modifier.alignByBaseline(),
                    text = textRef(item.detailedValueText),
                    color = item.valueColor,
                    style = Typography.headlineLarge,
                )
                if (item.valueContextText != null) {
                    Text(
                        modifier = Modifier.alignByBaseline(),
                        text = textRef(item.valueContextText),
                        color = Colors.onSurfaceVariant,
                        style = Typography.bodyMedium,
                    )
                }
            }
            Text(
                modifier = Modifier.padding(bottom = 24.dp),
                text = highlighted(item.takeaway),
                style = Typography.bodyLarge,
            )
            if (item.chart != null) {
                FactorChart(item.chart, Modifier.padding(bottom = 24.dp))
            }
            SectionHeading(stringResource(R.string.factor_description_heading))
            Text(
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                text = textRef(item.descriptionText),
                color = Colors.onSurfaceVariant,
                style = Typography.bodyMedium,
            )
        }
    }
}

/**
 * The factor's badge: the same circle and icon as on the star, so it can morph there and back.
 */
@Composable
private fun FactorBadge(item: FactorItem, modifier: Modifier = Modifier) {
    val color = item.valueColor
    Box(
        modifier = modifier
            .size(40.dp)
            .background(Colors.material.surfaceContainerHigh, CircleShape)
            .border(2.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(item.factor.icon),
            tint = color,
            contentDescription = null,
        )
    }
}

/** The takeaway's text, with its highlights in a colour that stands out. */
@Composable
private fun highlighted(takeaway: Takeaway): AnnotatedString {
    val text = textRef(takeaway.text)
    val highlights = takeaway.highlights.map { textRef(it) }
    val style = SpanStyle(color = Colors.tertiary)
    return buildAnnotatedString {
        append(text)
        var searchFrom = 0
        highlights.forEach { highlight ->
            val start = text.indexOf(highlight, searchFrom)
            if (start != -1) {
                searchFrom = start + highlight.length
                addStyle(style, start, searchFrom)
            }
        }
    }
}

@Preview(widthDp = 412, heightDp = 780)
@Composable
private fun PreviewFactorDetails() = SkylightTheme {
    val weather = PreviewFactorItems.typical.first { it.factor == se.gustavkarlsson.skylight.android.service.aurora.Factor.WEATHER }
    Column(Modifier.fillMaxSize().background(Colors.background)) {
        FactorDetailsContent(
            item = weather,
            onClose = {},
            badgeModifier = Modifier,
        )
    }
}
