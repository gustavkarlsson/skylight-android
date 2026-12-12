package se.gustavkarlsson.skylight.android.feature.main.impl.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.drop
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.core.ui.compose.textRef
import se.gustavkarlsson.skylight.android.feature.main.impl.R
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Event
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorItem
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.FactorSheetState
import se.gustavkarlsson.skylight.android.feature.main.impl.viewmodel.Takeaway
import se.gustavkarlsson.skylight.android.service.aurora.Factor

// Without a peek height, Material drops the collapsed position. This is too small to see.
private val HiddenPeekHeight = 0.1.dp
private val DragHandlePadding = 10.dp
private val DragHandleHeight = 4.dp
private val SummaryBottomPadding = 16.dp

/** How far the sheet is dragged up from its peek until all its content is in place. */
private val RevealDistance = 120.dp
private const val INTERRUPTED_RETRY_MILLIS = 100L

/**
 * Shows [content] with a bottom sheet over it, which explains the factor that [state] says. The sheet peeks, hides or
 * opens along with [state], and reports back when the user drags it. It opens as far as its content needs, and scrolls if
 * that's more than the whole height.
 *
 * @param content What's under the sheet. Gets the space that the sheet takes up while collapsed as padding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FactorSheetScaffold(
    state: FactorSheetState,
    items: List<FactorItem>,
    onEvent: (Event) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = if (state.isOpen) SheetValue.Expanded else SheetValue.PartiallyExpanded,
        enabledValues = setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded),
    )
    KeepInSync(sheetState, state, onEvent)
    BackHandler(enabled = state.isOpen) { onEvent(state.collapse) }

    val shownItem = items.find { it.factor == state.shownFactor }
    val shown = shownItem?.let { ShownFactor(it, isLimiting = it.factor == state.limitingFactor) }
    val lastShown = rememberLastNonNull(shown)

    val density = LocalDensity.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var summaryHeight by remember { mutableIntStateOf(0) }
    val peekHeight by animateDpAsState(
        if (state.canPeek) {
            DragHandlePadding * 2 + DragHandleHeight + with(density) { summaryHeight.toDp() } + bottomInset
        } else {
            HiddenPeekHeight
        },
    )
    var scaffoldHeight by remember { mutableIntStateOf(0) }

    BottomSheetScaffold(
        modifier = modifier.onSizeChanged { scaffoldHeight = it.height },
        scaffoldState = rememberBottomSheetScaffoldState(sheetState),
        sheetPeekHeight = peekHeight,
        sheetContainerColor = Colors.material.surfaceContainer,
        sheetContentColor = Colors.onSurface,
        // The shadow would show while the sheet is hidden
        sheetShadowElevation = 0.dp,
        sheetDragHandle = { DragHandle() },
        sheetSwipeEnabled = state.shownFactor != null,
        containerColor = Color.Transparent,
        contentColor = Colors.onBackground,
        sheetContent = {
            if (lastShown != null) {
                val scrollState = rememberScrollState()
                LaunchedEffect(state.isOpen) {
                    if (!state.isOpen) scrollState.animateScrollTo(0)
                }
                val handleHeight = DragHandlePadding * 2 + DragHandleHeight
                val maxHeight = with(density) { scaffoldHeight.toDp() } - handleHeight
                FactorDetails(
                    modifier = if (scaffoldHeight > 0) Modifier.heightIn(max = maxHeight) else Modifier,
                    item = lastShown.item,
                    isLimiting = lastShown.isLimiting,
                    isOpen = state.isOpen,
                    scrollState = scrollState,
                    revealed = {
                        if (sheetState.hasExpandedState) {
                            with(density) {
                                val visibleHeight = scaffoldHeight - sheetState.requireOffset()
                                ((visibleHeight - peekHeight.toPx()) / RevealDistance.toPx()).coerceIn(0f, 1f)
                            }
                        } else {
                            // Not laid out yet, so there is no offset. Layers are also read for semantics before that.
                            if (state.isOpen) 1f else 0f
                        }
                    },
                    onSummaryHeightChanged = { height ->
                        // An open sheet can be about another factor than the one to peek with. Following its height
                        // would move what's under the sheet.
                        if (!state.isOpen || summaryHeight == 0) summaryHeight = height
                    },
                    onOpen = { onEvent(state.open) },
                    onCollapse = { onEvent(state.collapse) },
                )
            }
        },
    ) {
        content(PaddingValues(bottom = maxOf(peekHeight, bottomInset)))
    }
}

private data class ShownFactor(val item: FactorItem, val isLimiting: Boolean)

/** Keeps the last value for as long as [value] is null, to have something to show while the sheet slides away. */
@Composable
private fun <T : Any> rememberLastNonNull(value: T?): T? {
    var last by remember { mutableStateOf(value) }
    if (value != null && value != last) last = value
    return value ?: last
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeepInSync(
    sheetState: SheetState,
    state: FactorSheetState,
    onEvent: (Event) -> Unit,
) {
    LaunchedEffect(sheetState, state.isOpen) {
        while (true) {
            try {
                if (state.isOpen) sheetState.expand() else sheetState.partialExpand()
                break
            } catch (_: CancellationException) {
                currentCoroutineContext().ensureActive()
                // Touching the sheet interrupted the animation. Finish it once the sheet is let go.
                delay(INTERRUPTED_RETRY_MILLIS)
            }
        }
    }
    val currentState by rememberUpdatedState(state)
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.currentValue }
            .drop(1)
            .collect { value ->
                val isOpen = value == SheetValue.Expanded
                if (isOpen != currentState.isOpen) {
                    currentOnEvent(if (isOpen) currentState.open else currentState.collapse)
                }
            }
    }
}

@Composable
private fun DragHandle() {
    Box(
        Modifier
            .padding(vertical = DragHandlePadding)
            .size(width = 32.dp, height = DragHandleHeight)
            .background(Colors.onSurfaceVariant, CircleShape),
    )
}

/**
 * All about a factor. While the sheet peeks, only the header and the takeaway are visible, right below each other. As
 * the sheet is dragged up, the takeaway moves down to make room for the value, and the rest fades in.
 *
 * @param revealed How much of that has happened, from 0 to 1.
 * @param onSummaryHeightChanged Called with the height of what's visible while peeking.
 */
@Composable
private fun FactorDetails(
    item: FactorItem,
    isLimiting: Boolean,
    isOpen: Boolean,
    scrollState: ScrollState,
    revealed: () -> Float,
    onSummaryHeightChanged: (Int) -> Unit,
    onOpen: () -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var valueHeight by remember { mutableIntStateOf(0) }
    var headerAndTakeawayHeight by remember { mutableIntStateOf(0) }
    LaunchedEffect(valueHeight, headerAndTakeawayHeight, isOpen) {
        onSummaryHeightChanged(headerAndTakeawayHeight - valueHeight)
    }
    Column(modifier.verticalScroll(scrollState)) {
        Column(
            Modifier
                .fillMaxWidth()
                // A disabled clickable would still merge the collapse button into itself for TalkBack
                .then(if (isOpen) Modifier else Modifier.clickable(onClick = onOpen))
                .onSizeChanged { headerAndTakeawayHeight = it.height },
        ) {
            Header(item, isLimiting, isOpen, onCollapse)
            Value(
                modifier = Modifier
                    .onSizeChanged { valueHeight = it.height }
                    .graphicsLayer { alpha = revealed() },
                item = item,
            )
            Text(
                modifier = Modifier
                    .graphicsLayer { translationY = -valueHeight * (1 - revealed()) }
                    .padding(start = 24.dp, end = 24.dp, bottom = SummaryBottomPadding),
                text = highlighted(item.takeaway),
                style = Typography.bodyLarge,
            )
        }
        Column(
            Modifier
                .graphicsLayer { alpha = revealed() }
                .padding(horizontal = 24.dp),
        ) {
            if (item.chart != null) {
                FactorChart(item.chart, Modifier.padding(bottom = 16.dp))
            }
            SectionHeading(stringResource(R.string.factor_description_heading))
            Text(
                modifier = Modifier.padding(bottom = 24.dp),
                text = textRef(item.descriptionText),
                color = Colors.onSurfaceVariant,
                style = Typography.bodyMedium,
            )
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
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

@Composable
private fun Header(
    item: FactorItem,
    isLimiting: Boolean,
    isOpen: Boolean,
    onCollapse: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // As high as the button, to stay the same when it appears
            .heightIn(min = 48.dp)
            .padding(start = 24.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(24.dp),
            painter = painterResource(item.factor.icon),
            tint = item.valueColor,
            contentDescription = null,
        )
        Text(
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
                .padding(horizontal = 12.dp),
            text = textRef(item.title),
            style = Typography.titleLarge,
        )
        if (isLimiting) {
            Text(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .background(Colors.cautionContainer, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                text = stringResource(R.string.factor_limiting),
                color = Colors.onCautionContainer,
                style = Typography.labelMedium,
            )
        }
        AnimatedVisibility(isOpen) {
            IconButton(onClick = onCollapse) {
                Icon(
                    painter = painterResource(SkylightIcons.KeyboardArrowDown),
                    contentDescription = stringResource(R.string.factor_collapse),
                )
            }
        }
    }
}

@Composable
private fun Value(
    item: FactorItem,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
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
}

private val FactorItem.valueColor: Color
    @Composable
    get() = if (chance != null) Colors.chance(chance.toFloat()) else Colors.onSurfaceVariant

@Preview
@Composable
private fun PreviewPeeking() = PreviewFactorSheet(FactorSheetState(Factor.WEATHER, openFactor = null))

@Preview
@Composable
private fun PreviewOpen() = PreviewFactorSheet(FactorSheetState(Factor.WEATHER, openFactor = Factor.WEATHER))

@Preview
@Composable
private fun PreviewOpenNotLimiting() = PreviewFactorSheet(FactorSheetState(Factor.WEATHER, openFactor = Factor.DARKNESS))

@Preview
@Composable
private fun PreviewOpenError() = PreviewFactorSheet(
    state = FactorSheetState(limitingFactor = null, openFactor = Factor.WEATHER),
    items = PreviewFactorItems.loadingAndError,
)

@Preview
@Composable
private fun PreviewHidden() = PreviewFactorSheet(FactorSheetState(limitingFactor = null, openFactor = null))

@Composable
private fun PreviewFactorSheet(
    state: FactorSheetState,
    items: List<FactorItem> = PreviewFactorItems.typical,
) = SkylightTheme {
    Box(
        Modifier
            .size(width = 412.dp, height = 400.dp)
            .background(Colors.background),
    ) {
        FactorSheetScaffold(state, items, onEvent = {}) { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.BottomCenter) {
                Text("Bottom of the content")
            }
        }
    }
}
