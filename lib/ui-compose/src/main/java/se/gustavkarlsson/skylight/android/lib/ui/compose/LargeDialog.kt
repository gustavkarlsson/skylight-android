package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
private fun PreviewLargeDialog() {
    LargeDialog(
        image = {
            Icon(
                modifier = Modifier.fillMaxSize(0.3f),
                imageVector = Icons.MyLocation,
                contentDescription = null,
                tint = Colors.onBackground,
            )
        },
        title = "Title",
        description = "This is the description",
        primaryActionText = "Primary action",
        onClickPrimaryAction = {},
        secondaryActionText = "Secondary action",
        onClickSecondaryAction = {},
    )
}

@Composable
fun LargeDialog(
    modifier: Modifier = Modifier,
    image: @Composable ColumnScope.() -> Unit,
    title: String,
    description: String,
    primaryActionText: String,
    onClickPrimaryAction: () -> Unit,
    secondaryActionText: String,
    onClickSecondaryAction: () -> Unit,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    Column(
        modifier = modifier.windowInsetsPadding(windowInsets),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        image()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = Typography.displayMedium,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(description)
        Spacer(modifier = Modifier.weight(1f))
        ExtendedFloatingActionButton(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = onClickPrimaryAction,
        ) {
            Text(primaryActionText)
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = onClickSecondaryAction,
            content = { Text(secondaryActionText) },
        )
    }
}
