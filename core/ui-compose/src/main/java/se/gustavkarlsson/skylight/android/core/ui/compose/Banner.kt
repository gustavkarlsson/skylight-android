package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
public fun Banner(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Colors.surface,
    contentColor: Color = contentColorFor(backgroundColor),
    icon: @Composable (() -> Unit)? = null,
    actions: @Composable (RowScope) -> Unit,
    text: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 24.dp,
                    start = 16.dp,
                    end = 8.dp,
                    bottom = 8.dp,
                ),
        ) {
            Row {
                if (icon != null) {
                    icon()
                    Spacer(modifier = Modifier.width(16.dp))
                }
                text()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                actions(this)
            }
        }
    }
}

@Preview
@Composable
private fun PreviewBannerWithIcon() {
    SkylightPreview {
        Banner(
            backgroundColor = Colors.error,
            icon = {
                Icon(painter = painterResource(SkylightIcons.Warning), contentDescription = null)
            },
            actions = {
                TextButton(onClick = {}) {
                    Text("Retry")
                }
            },
        ) {
            Text("The forecast could not be loaded.")
        }
    }
}

@Preview
@Composable
private fun PreviewBannerWithoutIcon() {
    SkylightPreview {
        Banner(
            actions = {
                TextButton(onClick = {}) {
                    Text("Action")
                }
            },
        ) {
            Text("A plain banner.")
        }
    }
}
