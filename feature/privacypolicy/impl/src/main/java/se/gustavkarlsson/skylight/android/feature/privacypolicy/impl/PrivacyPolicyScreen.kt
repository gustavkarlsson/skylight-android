package se.gustavkarlsson.skylight.android.feature.privacypolicy.impl

import androidx.compose.material3.Text
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import androidx.compose.ui.platform.LocalContext
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.gustavkarlsson.skylight.android.core.ui.compose.MarkdownText
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

internal class PrivacyPolicyScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<PrivacyPolicyScreen> {

    @Composable
    override fun Content(screen: PrivacyPolicyScreen) {
        val context = LocalContext.current
        var markdownText by remember { mutableStateOf("") }
        LaunchedEffect(key1 = null) {
            withContext(Dispatchers.IO) {
                val privacyPolicyMarkdown = context.resources.openRawResource(R.raw.privacy_policy)
                    .bufferedReader()
                    .readText()
                markdownText = privacyPolicyMarkdown
            }
        }
        Content(
            markdownText = markdownText,
            onBackClicked = { navigator.closeScreen() },
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            markdownText = "Line1\nLine2",
            onBackClicked = {},
        )
    }
}

@Composable
private fun Content(
    markdownText: String,
    onBackClicked: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClicked,
        title = { Text(stringResource(CoreR.string.privacy_policy)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(paddingValues),
        ) {
            MarkdownText(
                modifier = Modifier.padding(16.dp),
                markdownText = markdownText,
            )
        }
    }
}
