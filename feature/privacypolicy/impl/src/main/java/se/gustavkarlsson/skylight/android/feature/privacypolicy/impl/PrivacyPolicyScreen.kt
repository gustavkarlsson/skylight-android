package se.gustavkarlsson.skylight.android.feature.privacypolicy.impl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.MarkdownText
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen
import javax.inject.Inject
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
            markdownText = "## Data we use\n\nSkylight uses your location to check aurora conditions.",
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
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = Colors.material.primaryContainer,
                ) {
                    Icon(
                        painter = painterResource(SkylightIcons.PrivacyTip),
                        contentDescription = null,
                        tint = Colors.material.onPrimaryContainer,
                        modifier = Modifier
                            .padding(18.dp)
                            .size(40.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.privacy_hero_title),
                    style = Typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.privacy_hero_subtitle),
                    style = Typography.bodyMedium,
                    color = Colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            HorizontalDivider(color = Colors.material.outlineVariant)
            MarkdownText(
                modifier = Modifier.padding(24.dp),
                markdownText = markdownText,
            )
        }
    }
}
