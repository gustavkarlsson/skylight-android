package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.ui.res.painterResource
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.annotation.DrawableRes
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * A full-screen page that asks the user something: an image, a title, a body and actions stacked in a centred,
 * scrollable column.
 *
 * @param contentPadding extra padding, such as from an enclosing scaffold. System bar insets are already handled.
 * @param background an optional decoration drawn behind the content, e.g. a gradient glow.
 * @param snackbarHostState shows snackbars from this state, styled as errors.
 */
@Composable
public fun FullScreenDialog(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    image: @Composable () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
    background: @Composable BoxScope.() -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = modifier.fillMaxSize().background(Colors.background)) {
        background()

        Column(
            modifier = Modifier
                .matchParentSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing.exclude(WindowInsets.ime))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.5f))

            image()

            Spacer(modifier = Modifier.weight(0.25f))
            Spacer(modifier = Modifier.height(16.dp))

            CompositionLocalProvider(
                LocalTextStyle provides Typography.headlineMedium.copy(textAlign = TextAlign.Center),
            ) {
                title()
            }

            Spacer(modifier = Modifier.height(16.dp))

            CompositionLocalProvider(
                LocalTextStyle provides Typography.bodyLarge.copy(textAlign = TextAlign.Center),
            ) {
                body()
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(16.dp))

            actions()
        }

        SnackbarHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .animateContentSize(),
            hostState = snackbarHostState,
        ) { snackbarData ->
            ErrorSnackbar(snackbarData)
        }
    }
}

/** The usual actions of a [FullScreenDialog]: a prominent primary button and a text button below it. */
@Composable
public fun FullScreenDialogActions(
    primaryText: String,
    onPrimaryClick: () -> Unit,
    secondaryText: String,
    onSecondaryClick: () -> Unit,
) {
    ExtendedFloatingActionButton(onClick = onPrimaryClick) {
        Text(primaryText)
    }
    Spacer(modifier = Modifier.height(16.dp))
    TextButton(onClick = onSecondaryClick) {
        Text(secondaryText)
    }
}

/** An icon sized and coloured for the image slot of a [FullScreenDialog]. */
@Composable
public fun FullScreenDialogIcon(@DrawableRes icon: Int) {
    Icon(
        modifier = Modifier.size(160.dp),
        painter = painterResource(icon),
        contentDescription = null,
        tint = Colors.onBackground,
    )
}

@Preview
@Composable
private fun PreviewFullScreenDialog() {
    SkylightPreview {
        FullScreenDialog(
            image = { FullScreenDialogIcon(SkylightIcons.MyLocation) },
            title = { Text(text = "Title") },
            body = {
                Text(text = "Lorem ipsum dolor sit amet consectetur adipiscing elit. Vestibulum ante ipsum primis.")
            },
            actions = {
                FullScreenDialogActions(
                    primaryText = "Primary action",
                    onPrimaryClick = {},
                    secondaryText = "Secondary action",
                    onSecondaryClick = {},
                )
            },
        )
    }
}

@Preview
@Composable
private fun PreviewFullScreenDialogWithSnackbar() {
    SkylightPreview {
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar(message = "Something went wrong", actionLabel = "Dismiss")
        }
        FullScreenDialog(
            image = { FullScreenDialogIcon(SkylightIcons.MyLocation) },
            title = { Text(text = "Title") },
            body = {
                Text(text = "Lorem ipsum dolor sit amet consectetur adipiscing elit. Vestibulum ante ipsum primis.")
            },
            snackbarHostState = snackbarHostState,
        )
    }
}
