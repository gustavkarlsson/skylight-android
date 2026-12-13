package se.gustavkarlsson.skylight.android.core.ui.compose

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.Markwon

@Composable
public fun MarkdownText(
    modifier: Modifier = Modifier,
    markdownText: String,
) {
    val context = LocalContext.current
    val markwon = remember(context) { Markwon.create(context) }
    AndroidView(
        modifier = modifier,
        factory = { TextView(it) },
        update = { view -> markwon.setMarkdown(view, markdownText) },
    )
}
