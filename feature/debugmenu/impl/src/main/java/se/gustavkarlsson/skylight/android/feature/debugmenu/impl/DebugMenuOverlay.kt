package se.gustavkarlsson.skylight.android.feature.debugmenu.impl

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import javax.inject.Inject
import kotlin.math.roundToInt
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.RootOverlay
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightPreview
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState

private val BUTTON_SIZE = 48.dp
private val INITIAL_OFFSET = 50.dp
private val HOT_ZONE_SIZE = 64.dp

/**
 * The always-on trigger for the debug menu: a draggable floating button. Tapping opens [DebugMenuScreen],
 * dragging repositions it, and long-pressing hides it. Once hidden, a long-press on the top-right corner
 * re-shows it. Nothing is shown while [DebugMenuScreen] is on top of the backstack.
 */
internal class DebugMenuOverlay @Inject constructor(
    private val navigator: Navigator,
) : RootOverlay {

    @Composable
    override fun Content() {
        val backstack by navigator.backstack.collectAsLifecycleAwareState()
        Content(
            suppressed = backstack.last() is DebugMenuScreen,
            onOpenClicked = { navigator.goTo(DebugMenuScreen()) },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Content(
    suppressed: Boolean,
    onOpenClicked: () -> Unit,
) {
    val density = LocalDensity.current
    val buttonSizePx = with(density) { BUTTON_SIZE.toPx() }
    val initialOffsetPx = with(density) { INITIAL_OFFSET.toPx() }
    val context = LocalContext.current

    var visible by rememberSaveable { mutableStateOf(true) }
    // NaN marks "not yet placed"; once set, the position survives configuration changes.
    var offsetX by rememberSaveable { mutableStateOf(Float.NaN) }
    var offsetY by rememberSaveable { mutableStateOf(Float.NaN) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeContent)
            .onSizeChanged { size ->
                containerSize = size
                val maxX = (size.width - buttonSizePx).coerceAtLeast(0f)
                val maxY = (size.height - buttonSizePx).coerceAtLeast(0f)
                if (offsetX.isNaN()) {
                    offsetX = initialOffsetPx
                    offsetY = initialOffsetPx
                }
                offsetX = offsetX.coerceIn(0f, maxX)
                offsetY = offsetY.coerceIn(0f, maxY)
            },
    ) {
        when {
            suppressed -> Unit
            visible -> if (!offsetX.isNaN()) {
                FloatingButton(
                    modifier = Modifier.offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) },
                    onClick = onOpenClicked,
                    onLongClick = {
                        visible = false
                        Toast.makeText(context, R.string.debug_menu_hidden_toast, Toast.LENGTH_LONG).show()
                    },
                    onDrag = { delta ->
                        val maxX = (containerSize.width - buttonSizePx).coerceAtLeast(0f)
                        val maxY = (containerSize.height - buttonSizePx).coerceAtLeast(0f)
                        offsetX = (offsetX + delta.x).coerceIn(0f, maxX)
                        offsetY = (offsetY + delta.y).coerceIn(0f, maxY)
                    },
                )
            }
            else -> Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(HOT_ZONE_SIZE)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { visible = true },
                    ),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FloatingButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDrag: (Offset) -> Unit,
) {
    Box(
        modifier = modifier
            .size(BUTTON_SIZE)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount)
                }
            }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(Colors.material.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bug),
            contentDescription = null,
            tint = Colors.material.onPrimary,
        )
    }
}

@Preview
@Composable
private fun PreviewFloatingButton() {
    SkylightPreview {
        FloatingButton(
            onClick = {},
            onLongClick = {},
            onDrag = {},
        )
    }
}
