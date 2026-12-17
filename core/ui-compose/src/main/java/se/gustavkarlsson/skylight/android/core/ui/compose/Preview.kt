package se.gustavkarlsson.skylight.android.core.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * Wraps preview content in the app theme on a full-size background, so a preview stays one line instead of repeating
 * `SkylightTheme { ... }` and a background modifier.
 */
@Composable
public fun SkylightPreview(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    SkylightTheme {
        Box(modifier = modifier.fillMaxSize().background(Colors.background)) {
            content()
        }
    }
}

/**
 * Renders a composable at the screen sizes the app supports: a phone and an unfolded foldable, each in portrait and
 * landscape, plus a tablet. Sizes follow the Compose reference devices.
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Phone", widthDp = 411, heightDp = 891)
@Preview(name = "Phone landscape", widthDp = 891, heightDp = 411)
@Preview(name = "Foldable", widthDp = 673, heightDp = 841)
@Preview(name = "Tablet", widthDp = 1280, heightDp = 800)
public annotation class PreviewScreenSizes

/**
 * Renders a composable at the default and the largest supported font scale.
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "100%", fontScale = 1f)
@Preview(name = "200%", fontScale = 2f)
public annotation class PreviewFontScale
