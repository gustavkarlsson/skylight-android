package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
private fun PreviewLargeDialog() {
    LargeDialog(
        modifier = Modifier
            .background(Color.White)
            .size(height = 800.dp, width = 450.dp),
        image = {
            Icon(
                modifier = Modifier.size(160.dp),
                imageVector = Icons.MyLocation,
                contentDescription = null,
                tint = Colors.onBackground,
            )
        },
        title = {
            Text(text = "Title")
        },
        body = {
            Text(text = "Lorem ipsum dolor sit amet consectetur adipiscing elit. Vestibulum ante ipsum primis.")
        },
        actions = {
            ExtendedFloatingActionButton(onClick = {}) {
                Text(text = "Primary action")
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = {},
            ) {
                Text(text = "Secondary action")
            }
        },
    )
}

@Composable
fun LargeDialog(
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable () -> Unit,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        image()

        Spacer(modifier = Modifier.weight(0.25f))
        Spacer(modifier = Modifier.height(16.dp))

        CompositionLocalProvider(LocalTextStyle provides Typography.displaySmall.copy(textAlign = TextAlign.Center)) {
            title()
        }

        Spacer(modifier = Modifier.height(16.dp))

        body()

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(16.dp))

        actions()
    }
}
