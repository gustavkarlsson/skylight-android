package se.gustavkarlsson.skylight.android.feature.intro.impl

import se.gustavkarlsson.skylight.android.core.navigation.goTo
import kotlinx.parcelize.Parcelize

import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceCatalog
import se.gustavkarlsson.skylight.android.feature.privacypolicy.PrivacyPolicyScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.gustavkarlsson.skylight.android.core.common.createViewModelEntryPoint
import se.gustavkarlsson.skylight.android.core.navigation.Screen
import se.gustavkarlsson.skylight.android.core.navigation.Screen.ScreenId
import se.gustavkarlsson.skylight.android.core.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.core.scopedservice.LocalServiceTag
import se.gustavkarlsson.skylight.android.core.ui.compose.LargeDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.ScreenBackground
import se.gustavkarlsson.skylight.android.core.scopedservice.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.ui.R as UiR

private val VIEW_MODEL_ID = ServiceId("introViewModel")

internal class IntroScreenRenderer @Inject constructor(
    private val navigator: Navigator,
    private val serviceCatalog: ServiceCatalog,
) : ScreenRenderer<IntroScreen> {

    @Composable
    override fun Content(screen: IntroScreen) {
        val context = LocalContext.current
        val target = screen.target
        val viewModel = serviceCatalog.getOrRegisterService(VIEW_MODEL_ID, LocalServiceTag.current) {
            context.createViewModelEntryPoint<IntroViewModelEntryPoint>().introViewModel
        }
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
    Content(
        onPrivacyPolicyClicked = {},
        onContinueClicked = {},
    )
}

@Composable
private fun Content(
    onPrivacyPolicyClicked: () -> Unit,
    onContinueClicked: () -> Unit,
) {
    ScreenBackground {
        LargeDialog(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.systemBars.asPaddingValues())
                .padding(vertical = 16.dp, horizontal = 32.dp),
            image = {
                Spacer(modifier = Modifier.height(64.dp))
                Image(
                    modifier = Modifier.fillMaxWidth(0.6f),
                    painter = painterResource(UiR.drawable.app_logo),
                    contentScale = ContentScale.FillWidth,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.height(32.dp))
            },
            title = stringResource(R.string.intro_title),
            description = stringResource(R.string.intro_desc),
            primaryActionText = stringResource(R.string.intro_continue),
            onClickPrimaryAction = onContinueClicked,
            secondaryActionText = stringResource(CoreR.string.privacy_policy),
            onClickSecondaryAction = onPrivacyPolicyClicked,
        )
    }
}

@Parcelize
internal data class IntroScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen
