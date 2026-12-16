package se.gustavkarlsson.skylight.android.core.ui.compose

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.core.MarkwonTheme

@Composable
public fun MarkdownText(
    modifier: Modifier = Modifier,
    markdownText: String,
) {
    val context = LocalContext.current
    val textColor = Colors.onBackground
    val linkColor = Colors.primary
    val markwon = remember(context, linkColor) {
        Markwon.builder(context)
            .usePlugin(
                object : AbstractMarkwonPlugin() {
                    override fun configureTheme(builder: MarkwonTheme.Builder) {
                        builder.linkColor(linkColor.toArgb())
                    }
                },
            )
            .build()
    }
    AndroidView(
        modifier = modifier,
        factory = { TextView(it) },
        update = { view ->
            view.setTextColor(textColor.toArgb())
            markwon.setMarkdown(view, markdownText)
        },
    )
}
