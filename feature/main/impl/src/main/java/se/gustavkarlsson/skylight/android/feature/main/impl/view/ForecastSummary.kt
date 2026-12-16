package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorItem

private val CardShape = RoundedCornerShape(16.dp)
private val CardBorder = 1.dp

/**
 * A dark card naming the factor that holds the chance back and why. Tapping it opens that factor's details.
 */
@Composable
internal fun LimitingSummary(
    item: FactorItem,
    why: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Colors.material.surfaceContainerLow)
            .border(CardBorder, Colors.material.outline.copy(alpha = 0.35f), CardShape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(28.dp),
            painter = painterResource(item.factor.icon),
            tint = item.valueColor,
            contentDescription = null,
        )
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.factor_limiting_summary, textRef(item.title)),
                style = Typography.titleMedium,
            )
            Text(
                text = why,
                style = Typography.bodyMedium,
                color = Colors.onSurfaceVariant,
            )
        }
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(SkylightIcons.ChevronRight),
            tint = Colors.onSurfaceVariant,
            contentDescription = null,
        )
    }
}

/**
 * The summary shown when nothing limits the chance.
 */
@Composable
internal fun GoodConditionsSummary(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Colors.material.surfaceContainerLow)
            .border(CardBorder, Colors.material.outline.copy(alpha = 0.35f), CardShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(28.dp),
            painter = painterResource(SkylightIcons.StarFilled),
            tint = Colors.score(1f),
            contentDescription = null,
        )
        Text(
            modifier = Modifier.padding(start = 12.dp),
            text = stringResource(R.string.conditions_good),
            style = Typography.titleMedium,
        )
    }
}

@Preview(widthDp = 412)
@Composable
private fun PreviewForecastSummary() = SkylightTheme {
    val weather = PreviewFactorItems.typical.first { it.factor == se.gustavkarlsson.skylight.android.service.aurora.Factor.WEATHER }
    Column(
        Modifier
            .background(Colors.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LimitingSummary(item = weather, why = "Clouds are likely to hide the aurora.", onClick = {})
        GoodConditionsSummary()
    }
}
