package se.gustavkarlsson.skylight.android.lib.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ScreenBackground(
    content: @Composable BoxScope.() -> Unit,
) {
    SkylightTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Colors.background),
            content = content,
        )
    }
}
