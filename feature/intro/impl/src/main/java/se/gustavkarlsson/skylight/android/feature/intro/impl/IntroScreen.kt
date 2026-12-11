package se.gustavkarlsson.skylight.android.feature.intro.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialogActions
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
        actions = {
            FullScreenDialogActions(
                primaryText = stringResource(R.string.intro_continue),
                onPrimaryClick = onContinueClicked,
                secondaryText = stringResource(CoreR.string.privacy_policy),
                onSecondaryClick = onPrivacyPolicyClicked,
            )
        },
    )
}

@Parcelize
internal data class IntroScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen
