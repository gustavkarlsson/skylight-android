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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
        title = "Title",
        description = "Lorem ipsum dolor sit amet consectetur adipiscing elit. Vestibulum ante ipsum primis.",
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

        Text(
            text = title,
            style = Typography.displaySmall,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(description)

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(16.dp))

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
