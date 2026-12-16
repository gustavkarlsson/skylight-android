package se.gustavkarlsson.skylight.android.feature.about.impl

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import se.gustavkarlsson.skylight.android.core.navigation.Navigator
import se.gustavkarlsson.skylight.android.core.navigation.ScreenRenderer
import se.gustavkarlsson.skylight.android.core.navigation.closeScreen
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenScaffold
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightIcons
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.Typography
import se.gustavkarlsson.skylight.android.feature.about.AboutScreen
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR
import se.gustavkarlsson.skylight.android.core.ui.R as UiR

internal class AboutScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<AboutScreen> {

    @Composable
    override fun Content(screen: AboutScreen) {
        val viewModel = hiltViewModel<AboutViewModel>()
        val context = LocalContext.current
        Content(
            versionName = viewModel.versionName,
            versionCode = viewModel.versionCode,
            showVersionCode = viewModel.showVersionCode,
            onBackClicked = { navigator.closeScreen() },
            onTellAFriendClicked = { shareApp(context) },
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            versionName = "3.4.1",
            versionCode = 89,
            showVersionCode = false,
            onBackClicked = {},
            onTellAFriendClicked = {},
        )
    }
}

@Composable
private fun Content(
    versionName: String,
    versionCode: Int,
    showVersionCode: Boolean,
    onBackClicked: () -> Unit,
    onTellAFriendClicked: () -> Unit,
) {
    FullScreenScaffold(
        onBackClick = onBackClicked,
        title = { Text(stringResource(CoreR.string.about)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Colors.material.surfaceContainerLow,
            ) {
                Image(
                    modifier = Modifier
                        .padding(32.dp)
                        .size(120.dp),
                    painter = painterResource(UiR.drawable.app_logo),
                    contentScale = ContentScale.Fit,
                    contentDescription = null,
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(text = stringResource(CoreR.string.app_name), style = Typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Colors.material.primaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.about_version, versionName),
                    style = Typography.labelLarge,
                    color = Colors.material.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.about_free_and_made_with_love),
                style = Typography.bodyMedium,
                color = Colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (showVersionCode) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.about_version_code, versionCode),
                    style = Typography.bodySmall,
                    color = Colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(32.dp))
            FilledTonalButton(
                onClick = onTellAFriendClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(
                    painter = painterResource(SkylightIcons.Share),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tell_a_friend))
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

private fun shareApp(context: Context) {
    val message = context.getString(R.string.tell_a_friend_message)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(sendIntent, null))
}
