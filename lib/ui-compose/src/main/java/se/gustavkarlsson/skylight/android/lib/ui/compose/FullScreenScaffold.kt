package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.utils.mapState
import se.gustavkarlsson.skylight.android.lib.navigation.navigator

// FIXME consider always showing the app bar, but allow it to be transparent
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenScaffold(
    modifier: Modifier = Modifier,
    allowBackButton: Boolean = true,
    topBarBackgroundColor: Color = Colors.surface,
    topBarTitle: @Composable () -> Unit = {},
    topBarActions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.background(Colors.background),
        topBar = {
            CenterAlignedTopAppBar(
                expandedHeight = 96.dp,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarBackgroundColor,
                ), // FIXME update colors
                navigationIcon = {
                    if (allowBackButton) {
                        AutomaticBackButton()
                    }
                },
                title = topBarTitle,
                actions = topBarActions,
            )
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
    ) { contentPadding ->
        content(contentPadding)
    }
}

@Composable
private fun AutomaticBackButton(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) {
        BackButton(modifier = modifier, onClick = {})
    } else {
        val showBackButton by navigator.backstackChanges.mapState { it.new.screens.size > 1 }.collectAsState()
        if (showBackButton) {
            BackButton(modifier = modifier, onClick = navigator::closeScreen)
        }
    }
}

@Composable
private fun BackButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(modifier = modifier, onClick = onClick) {
        Icon(IconsMirrored.ArrowBack, contentDescription = null)
    }
}

@Preview
@Composable
private fun PreviewFullScreenScaffoldMaximal() {
    SkylightTheme {
        FullScreenScaffold(
            topBarTitle = { Text("Title") },
            topBarActions = {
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
