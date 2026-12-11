package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * A full-screen page with a top app bar.
 *
 * @param onBackClick shows a back button in the top app bar when not null.
 * @param snackbarHostState shows snackbars from this state, styled as errors.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FullScreenScaffold(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    title: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Colors.background,
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(AutoMirroredIcons.ArrowBack, contentDescription = null)
                        }
                    }
                },
                title = title,
                actions = actions,
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { snackbarData ->
                ErrorSnackbar(snackbarData)
            }
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        content = content,
    )
}

@Preview
@Composable
private fun PreviewFullScreenScaffoldMaximal() {
    SkylightTheme {
        FullScreenScaffold(
            onBackClick = {},
            title = { Text("Title") },
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Settings, contentDescription = null)
                }
            },
        ) { contentPadding ->
            Text(modifier = Modifier.padding(contentPadding), text = "Content")
        }
    }
}

@Preview
@Composable
private fun PreviewFullScreenScaffoldMinimal() {
    SkylightTheme {
        FullScreenScaffold { contentPadding ->
            Text(modifier = Modifier.padding(contentPadding), text = "Content")
        }
    }
}
