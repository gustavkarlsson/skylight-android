package se.gustavkarlsson.skylight.android.feature.intro

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import se.gustavkarlsson.skylight.android.lib.navigation.Backstack
import se.gustavkarlsson.skylight.android.lib.navigation.Screen
import se.gustavkarlsson.skylight.android.lib.navigation.navigator
import se.gustavkarlsson.skylight.android.lib.navigation.screens
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceId
import se.gustavkarlsson.skylight.android.lib.scopedservice.ServiceTag
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.lib.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.lib.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.lib.ui.getOrRegisterService
import se.gustavkarlsson.skylight.android.core.R as CoreR
import se.gustavkarlsson.skylight.android.lib.ui.R as UiR

private val VIEW_MODEL_ID = ServiceId("introViewModel")

@Parcelize
internal data class IntroScreen(private val target: Backstack) : Screen {

    @IgnoredOnParcel
    override val type: Screen.Type = Screen.Type.Intro

    @Composable
    override fun Content(activity: AppCompatActivity, tag: ServiceTag) {
        val viewModel = getOrRegisterService(VIEW_MODEL_ID, tag) {
            IntroViewModelComponent.build().viewModel
        }
        Content(
            onPrivacyPolicyClicked = {
                navigator.goTo(screens.privacyPolicy)
            },
            onContinueClicked = {
                viewModel.registerScreenSeen(target)
            },
        )
    }
}

@Composable
private fun Content(
    onPrivacyPolicyClicked: () -> Unit,
    onContinueClicked: () -> Unit,
    allowBackButton: Boolean = true,
) {
    FullScreenScaffold(allowBackButton = allowBackButton) { contentPadding ->
        FullScreenDialog(
            contentPadding = contentPadding,
            image = {
                Image(
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth(0.6f),
                    painter = painterResource(UiR.drawable.app_logo),
                    contentScale = ContentScale.FillWidth,
                    contentDescription = null,
                )
            },
            title = {
                Text(text = stringResource(R.string.intro_title))
            },
            body = {
                Text(text = stringResource(R.string.intro_desc))
            },
            actions = {
                ExtendedFloatingActionButton(onClick = onContinueClicked) {
                    Text(text = stringResource(R.string.intro_continue))
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = onPrivacyPolicyClicked,
                ) {
                    Text(text = stringResource(CoreR.string.privacy_policy))
                }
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
            allowBackButton = false,
        )
    }
}
