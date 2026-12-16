package se.gustavkarlsson.skylight.android.feature.intro.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.goTo
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.ui.R as UiR

internal class IntroScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<IntroScreen> {

    @Composable
    override fun Content(screen: IntroScreen) {
        val target = screen.target
        val viewModel = hiltViewModel<IntroViewModel>()
        Content(
            onPrivacyPolicyClicked = {
                navigator.goTo(PrivacyPolicyScreen())
            },
            onContinueClicked = {
                viewModel.registerScreenSeen(target)
            },
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            onPrivacyPolicyClicked = {},
            onContinueClicked = {},
        )
    }
}

@Composable
private fun Content(
    onPrivacyPolicyClicked: () -> Unit,
    onContinueClicked: () -> Unit,
) {
    FullScreenDialog(
        image = {
            Image(
                modifier = Modifier
                    .widthIn(max = 240.dp)
                    .fillMaxWidth(),
                painter = painterResource(UiR.drawable.app_logo),
                contentScale = ContentScale.FillWidth,
                contentDescription = null,
            )
        },
        title = { Text(stringResource(R.string.intro_title)) },
        body = { Text(stringResource(R.string.intro_desc)) },
        background = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Colors.primary.copy(alpha = 0.32f),
                                Colors.tertiary.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        },
        actions = {
            Button(
                onClick = onContinueClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Text(stringResource(R.string.intro_continue))
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onPrivacyPolicyClicked) {
                Text(stringResource(CoreR.string.privacy_policy))
            }
        },
    )
}

@Parcelize
internal data class IntroScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen
