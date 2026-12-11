package se.gustavkarlsson.skylight.android.feature.googleplayservices.impl

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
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
import se.gustavkarlsson.skylight.android.core.navigation.setBackstack
import se.gustavkarlsson.skylight.android.core.ui.compose.Colors
import se.gustavkarlsson.skylight.android.core.ui.compose.FullScreenDialog
import se.gustavkarlsson.skylight.android.core.ui.compose.SkylightTheme
import se.gustavkarlsson.skylight.android.core.ui.compose.collectAsLifecycleAwareState
import javax.inject.Inject
import se.gustavkarlsson.skylight.android.core.common.R as CoreR

internal class GooglePlayServicesScreenRenderer @Inject constructor(
    private val navigator: Navigator,
) : ScreenRenderer<GooglePlayServicesScreen> {

    @Composable
    override fun Content(screen: GooglePlayServicesScreen) {
        val activity = checkNotNull(LocalActivity.current)
        val target = screen.target
        val viewModel = hiltViewModel<GooglePlayServicesViewModel>()
        val errorSnackbarVisible = viewModel.error.collectAsLifecycleAwareState()
        LaunchedEffect(viewModel) {
            viewModel.success.collect {
                navigator.setBackstack(target)
            }
        }
        Content(
            errorSnackbarVisible = errorSnackbarVisible.value,
            onInstallClicked = { viewModel.installGooglePlayServices(activity) },
            onErrorSnackbarDismissed = viewModel::clearError,
        )
    }
}

@Composable
@Preview
private fun PreviewContent() {
    SkylightTheme {
        Content(
            errorSnackbarVisible = true,
            onInstallClicked = {},
            onErrorSnackbarDismissed = {},
        )
    }
}

@Composable
private fun Content(
    errorSnackbarVisible: Boolean,
    onInstallClicked: () -> Unit,
    onErrorSnackbarDismissed: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = stringResource(R.string.google_play_services_install_failed)
    val dismissText = stringResource(CoreR.string.dismiss)
    LaunchedEffect(errorSnackbarVisible) {
        if (errorSnackbarVisible && snackbarHostState.currentSnackbarData == null) {
            snackbarHostState.showSnackbar(
                message = messageText,
                actionLabel = dismissText,
                duration = SnackbarDuration.Long,
            )
            onErrorSnackbarDismissed()
        }
    }
    FullScreenDialog(
        image = {
            Image(
                modifier = Modifier
                    .widthIn(max = 240.dp)
                    .fillMaxWidth(),
                painter = painterResource(R.drawable.ic_google_play_store),
                contentScale = ContentScale.FillWidth,
                contentDescription = null,
                colorFilter = ColorFilter.tint(Colors.onBackground),
            )
        },
        title = { Text(stringResource(R.string.google_play_services_title)) },
        body = { Text(stringResource(R.string.google_play_services_desc)) },
        actions = {
            ExtendedFloatingActionButton(onClick = onInstallClicked) {
                Text(stringResource(R.string.google_play_services_install))
            }
        },
        snackbarHostState = snackbarHostState,
    )
}

@Parcelize
internal data class GooglePlayServicesScreen(
    val target: List<Screen>,
    override val screenId: ScreenId = ScreenId.generate(),
) : Screen
